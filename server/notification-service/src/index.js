const express = require('express');
const cron = require('node-cron');
const { Pool } = require('pg');
// const admin = require('firebase-admin');  // Uncomment when Firebase is configured

const app = express();
app.use(express.json());
const db = new Pool({ connectionString: process.env.DATABASE_URL });

// POST /v1/notifications/register  — store FCM token for user
app.post('/v1/notifications/register', async (req, res) => {
    const { userId, fcmToken, platform } = req.body;  // platform: 'android' | 'huawei'
    // TODO: store fcmToken in a push_tokens table, keyed by userId
    res.json({ success: true });
});

// Streak reminder cron — runs at 8 PM UTC daily
// Sends push to users who haven't studied today
cron.schedule('0 20 * * *', async () => {
    console.log('Running streak reminder job...');
    // TODO:
    // 1. Query users where last_study_date < TODAY
    // 2. For each, send FCM push via firebase-admin
    // 3. For HMS users, use HMS Push Kit REST API
    console.log('Streak reminder job complete');
});

// League reset cron — runs every Monday at 00:00 UTC
cron.schedule('0 0 * * 1', async () => {
    console.log('Running weekly league reset...');
    await db.query('UPDATE user_progress SET weekly_xp = 0, weekly_reset_at = NOW()');
    console.log('League reset complete');
});

app.listen(process.env.PORT || 3007, () =>
    console.log(`notification-service running on :${process.env.PORT || 3007}`));
