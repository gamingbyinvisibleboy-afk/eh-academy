'use strict';

const { Pool } = require('pg');
const { eventBus, EVENTS } = require('../../event-bus/index');

const pool = new Pool({ connectionString: process.env.DATABASE_URL });

// DELETE /v1/auth/me — GDPR right to erasure
async function deleteAccount(req, res) {
  const userId = req.user.id;

  const client = await pool.connect();
  try {
    await client.query('BEGIN');

    // Cascade: delete all user data in topological order
    await client.query('DELETE FROM purchases          WHERE user_id = $1', [userId]);
    await client.query('DELETE FROM lesson_completions WHERE user_id = $1', [userId]);
    await client.query('DELETE FROM quiz_results        WHERE user_id = $1', [userId]);
    await client.query('DELETE FROM user_progress       WHERE user_id = $1', [userId]);
    await client.query('DELETE FROM fcm_tokens          WHERE user_id = $1', [userId]);
    // Anonymise rather than hard-delete to preserve referential integrity in leaderboard history
    await client.query(
      \`UPDATE users SET
        email        = 'deleted-' || $1 || '@ehacademy.app',
        display_name = 'Deleted User',
        device_uuid  = NULL,
        deleted_at   = NOW()
       WHERE id = $1\`,
      [userId]
    );

    await client.query('COMMIT');

    await eventBus.publish(EVENTS.ACCOUNT_DELETED, { userId });

    res.status(200).json({ message: 'Account deleted. Your data will be purged within 30 days.' });
  } catch (err) {
    await client.query('ROLLBACK');
    console.error('[GDPR] deleteAccount error:', err);
    res.status(500).json({ error: 'Failed to delete account' });
  } finally {
    client.release();
  }
}

// GET /v1/auth/export — GDPR right to data portability
async function exportData(req, res) {
  const userId = req.user.id;

  const [user, progress, completions, quizResults] = await Promise.all([
    pool.query('SELECT id, email, display_name, created_at FROM users WHERE id = $1', [userId]),
    pool.query('SELECT * FROM user_progress WHERE user_id = $1', [userId]),
    pool.query('SELECT * FROM lesson_completions WHERE user_id = $1 ORDER BY completed_at DESC', [userId]),
    pool.query('SELECT * FROM quiz_results WHERE user_id = $1 ORDER BY completed_at DESC', [userId]),
  ]);

  const exportData = {
    exported_at: new Date().toISOString(),
    user: user.rows[0],
    progress: progress.rows[0],
    lesson_completions: completions.rows,
    quiz_results: quizResults.rows,
  };

  res.setHeader('Content-Disposition', 'attachment; filename="ehacademy-data-export.json"');
  res.setHeader('Content-Type', 'application/json');
  res.status(200).json(exportData);
}

module.exports = { deleteAccount, exportData };
