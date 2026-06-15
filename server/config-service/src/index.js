const express = require('express');
const fs = require('fs');
const path = require('path');

const app = express();

// GET /  — returns the remote config JSON
// Android app polls this at startup (with 1-hour cache)
app.get('/', (req, res) => {
    const configPath = path.join(__dirname, '../config/remote_config.json');
    const config = JSON.parse(fs.readFileSync(configPath, 'utf8'));
    res.set('Cache-Control', 'public, max-age=3600');  // CDN caches for 1 hour
    res.json(config);
});

app.listen(process.env.PORT || 3005, () =>
    console.log(`config-service running on :${process.env.PORT || 3005}`));
