const express = require('express');
const { Pool } = require('pg');
const jwt = require('jsonwebtoken');
const { v4: uuidv4 } = require('uuid');
const { strict: strictLimit } = require('../../shared/middleware/rateLimit');

const app = express();
app.use(express.json());

const db = new Pool({ connectionString: process.env.DATABASE_URL });

// POST /v1/auth/anonymous  — create or retrieve anonymous user by device UUID
app.post('/v1/auth/anonymous', strictLimit, async (req, res) => {
    const { deviceUuid, displayName = 'Hacker', avatarEmoji = '🐱‍💻' } = req.body;
    if (!deviceUuid) return res.status(400).json({ error: 'deviceUuid required' });

    try {
        // Upsert user — first call creates, subsequent calls return existing
        const result = await db.query(
            `INSERT INTO users (device_uuid, display_name, avatar_emoji)
             VALUES ($1, $2, $3)
             ON CONFLICT (device_uuid) DO UPDATE SET updated_at = NOW()
             RETURNING id, display_name, avatar_emoji`,
            [deviceUuid, displayName, avatarEmoji],
        );
        const user = result.rows[0];
        const token = jwt.sign({ userId: user.id, type: 'anonymous' }, process.env.JWT_SECRET,
            { expiresIn: process.env.JWT_EXPIRES_IN || '30d' });
        res.json({ userId: user.id, token, displayName: user.display_name, avatarEmoji: user.avatar_emoji });
    } catch (err) {
        console.error(err);
        res.status(500).json({ error: 'Internal error' });
    }
});

// POST /v1/auth/refresh
app.post('/v1/auth/refresh', strictLimit, async (req, res) => {
    // TODO: refresh token flow
    res.status(501).json({ error: 'Not implemented yet' });
});

// GET /v1/auth/me
const authMiddleware = require('../../shared/middleware/auth');
app.get('/v1/auth/me', authMiddleware, async (req, res) => {
    const result = await db.query('SELECT id, display_name, avatar_emoji FROM users WHERE id = $1', [req.user.userId]);
    if (!result.rows.length) return res.status(404).json({ error: 'User not found' });
    res.json(result.rows[0]);
});

app.listen(process.env.PORT || 3001, () =>
    console.log(`auth-service running on :${process.env.PORT || 3001}`));
