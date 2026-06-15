const express = require('express');
const { Pool } = require('pg');
const Redis = require('ioredis');
const auth = require('../../shared/middleware/auth');

const app = express();
app.use(express.json());
const db    = new Pool({ connectionString: process.env.DATABASE_URL });
const redis = new Redis(process.env.REDIS_URL);
const CACHE_TTL = 60; // seconds — leaderboard is eventually consistent

// GET /v1/leaderboard/global?limit=50
app.get('/v1/leaderboard/global', auth, async (req, res) => {
    const limit = Math.min(parseInt(req.query.limit || '50'), 200);
    const cacheKey = `leaderboard:global:${limit}`;
    const cached = await redis.get(cacheKey);
    if (cached) return res.json(JSON.parse(cached));

    const result = await db.query(
        `SELECT u.id, u.display_name, u.avatar_emoji, p.total_xp,
                ROW_NUMBER() OVER (ORDER BY p.total_xp DESC) AS rank
         FROM user_progress p
         JOIN users u ON u.id = p.user_id
         ORDER BY p.total_xp DESC LIMIT $1`,
        [limit],
    );
    await redis.setex(cacheKey, CACHE_TTL, JSON.stringify(result.rows));
    res.json(result.rows);
});

// GET /v1/leaderboard/weekly?limit=50
app.get('/v1/leaderboard/weekly', auth, async (req, res) => {
    const limit = Math.min(parseInt(req.query.limit || '50'), 200);
    const cacheKey = `leaderboard:weekly:${limit}`;
    const cached = await redis.get(cacheKey);
    if (cached) return res.json(JSON.parse(cached));

    const result = await db.query(
        `SELECT u.id, u.display_name, u.avatar_emoji, p.weekly_xp,
                ROW_NUMBER() OVER (ORDER BY p.weekly_xp DESC) AS rank
         FROM user_progress p
         JOIN users u ON u.id = p.user_id
         WHERE p.weekly_xp > 0
         ORDER BY p.weekly_xp DESC LIMIT $1`,
        [limit],
    );
    await redis.setex(cacheKey, CACHE_TTL, JSON.stringify(result.rows));
    res.json(result.rows);
});

app.listen(process.env.PORT || 3003, () =>
    console.log(`leaderboard-service running on :${process.env.PORT || 3003}`));
