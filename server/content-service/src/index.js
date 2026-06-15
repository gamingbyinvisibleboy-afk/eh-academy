const express = require('express');
const path = require('path');

const app = express();

// Serves updated drills, missions, and quizzes JSON over-the-air.
// Android app checks contentVersion from RemoteConfig — if newer than cached, fetches here.
// This lets us add new drills/missions without an app store update.

app.use(express.static(path.join(__dirname, '../content'), {
    maxAge: '1h',
    setHeaders: (res) => {
        res.set('Cache-Control', 'public, max-age=3600');
    },
}));

// GET /v1/content/drills/{courseId}  → {courseId}_drills.json
// GET /v1/content/missions           → missions.json
// GET /v1/content/placement          → placement_test.json

app.listen(process.env.PORT || 3006, () =>
    console.log(`content-service running on :${process.env.PORT || 3006}`));
