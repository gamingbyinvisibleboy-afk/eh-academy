const express = require('express');
const { Pool } = require('pg');
const auth = require('../../shared/middleware/auth');
const { standard } = require('../../shared/middleware/rateLimit');

const app = express();
app.use(express.json());
const db = new Pool({ connectionString: process.env.DATABASE_URL });

// POST /v1/progress/sync  — Android app sends its local state, server merges
app.post('/v1/progress/sync', auth, standard, async (req, res) => {
    const { totalXp, weeklyXp, streakDays, longestStreak, lastStudyDate, completedCourses } = req.body;
    const userId = req.user.userId;
    try {
        const result = await db.query(
            `INSERT INTO user_progress (user_id, total_xp, weekly_xp, streak_days, longest_streak, last_study_date, completed_courses)
             VALUES ($1, $2, $3, $4, $5, $6, $7)
             ON CONFLICT (user_id) DO UPDATE SET
               total_xp         = GREATEST(user_progress.total_xp, EXCLUDED.total_xp),
               weekly_xp        = EXCLUDED.weekly_xp,
               streak_days      = EXCLUDED.streak_days,
               longest_streak   = GREATEST(user_progress.longest_streak, EXCLUDED.longest_streak),
               last_study_date  = EXCLUDED.last_study_date,
               completed_courses= EXCLUDED.completed_courses,
               updated_at       = NOW()
             RETURNING *`,
            [userId, totalXp, weeklyXp, streakDays, longestStreak, lastStudyDate, completedCourses],
        );
        res.json(result.rows[0]);
    } catch (err) {
        console.error(err);
        res.status(500).json({ error: 'Sync failed' });
    }
});

// GET /v1/progress  — fetch server-side progress (for restore after reinstall)
app.get('/v1/progress', auth, async (req, res) => {
    const result = await db.query('SELECT * FROM user_progress WHERE user_id = $1', [req.user.userId]);
    res.json(result.rows[0] || null);
});

app.listen(process.env.PORT || 3002, () =>
    console.log(`progress-service running on :${process.env.PORT || 3002}`));
