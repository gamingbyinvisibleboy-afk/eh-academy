const express = require('express');
const { Pool } = require('pg');
const { google } = require('googleapis');
const auth = require('../../shared/middleware/auth');
const { strict } = require('../../shared/middleware/rateLimit');

const app = express();
app.use(express.json());
const db = new Pool({ connectionString: process.env.DATABASE_URL });

// IMPORTANT: Server-side purchase verification — NEVER trust client for purchase status.
// Android app sends purchase token → this service verifies with Google Play API.
// Only mark course as unlocked AFTER server confirms receipt is valid and unused.

async function verifyGooglePlayPurchase(packageName, productId, purchaseToken) {
    const auth = new google.auth.GoogleAuth({
        keyFile: process.env.GOOGLE_SERVICE_ACCOUNT_JSON,
        scopes: ['https://www.googleapis.com/auth/androidpublisher'],
    });
    const androidPublisher = google.androidpublisher({ version: 'v3', auth });
    try {
        const res = await androidPublisher.purchases.products.get({
            packageName,
            productId,
            token: purchaseToken,
        });
        return res.data.purchaseState === 0; // 0 = purchased
    } catch { return false; }
}

// POST /v1/purchase/verify
app.post('/v1/purchase/verify', auth, strict, async (req, res) => {
    const { store, productId, purchaseToken, orderId } = req.body;
    const userId = req.user.userId;

    if (!store || !productId || !purchaseToken) {
        return res.status(400).json({ error: 'Missing required fields' });
    }

    // Check for duplicate token (replay attack prevention)
    const existing = await db.query('SELECT id, verified FROM purchases WHERE purchase_token = $1', [purchaseToken]);
    if (existing.rows.length) {
        return res.json({ verified: existing.rows[0].verified, duplicate: true });
    }

    let verified = false;
    if (store === 'google_play') {
        verified = await verifyGooglePlayPurchase(
            process.env.GOOGLE_PLAY_PACKAGE_NAME, productId, purchaseToken,
        );
    }
    // else if (store === 'huawei_iap') { TODO: HMS IAP verification }

    await db.query(
        `INSERT INTO purchases (user_id, store, product_id, purchase_token, order_id, verified, verified_at)
         VALUES ($1, $2, $3, $4, $5, $6, $7)`,
        [userId, store, productId, purchaseToken, orderId, verified, verified ? new Date() : null],
    );

    res.json({ verified, productId, userId });
});

// GET /v1/purchase/entitlements  — list all verified purchases for this user
app.get('/v1/purchase/entitlements', auth, async (req, res) => {
    const result = await db.query(
        'SELECT product_id FROM purchases WHERE user_id = $1 AND verified = true',
        [req.user.userId],
    );
    res.json({ productIds: result.rows.map(r => r.product_id) });
});

app.listen(process.env.PORT || 3004, () =>
    console.log(`purchase-service running on :${process.env.PORT || 3004}`));
