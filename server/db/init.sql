-- ── Users ────────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    device_uuid   VARCHAR(64) UNIQUE NOT NULL,   -- anonymous ID from Android
    display_name  VARCHAR(50) NOT NULL DEFAULT 'Hacker',
    avatar_emoji  VARCHAR(10) NOT NULL DEFAULT '🐱',
    email         VARCHAR(255) UNIQUE,
    google_id     VARCHAR(128) UNIQUE,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ── Progress ──────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS user_progress (
    user_id          UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    total_xp         INTEGER NOT NULL DEFAULT 0,
    weekly_xp        INTEGER NOT NULL DEFAULT 0,
    streak_days      INTEGER NOT NULL DEFAULT 0,
    longest_streak   INTEGER NOT NULL DEFAULT 0,
    last_study_date  DATE,
    completed_courses TEXT[] NOT NULL DEFAULT '{}',
    weekly_reset_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ── Lesson completions ────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS lesson_completions (
    id         BIGSERIAL PRIMARY KEY,
    user_id    UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    course_id  VARCHAR(50) NOT NULL,
    topic_id   VARCHAR(50) NOT NULL,
    lesson_id  VARCHAR(100) NOT NULL,
    xp_earned  INTEGER NOT NULL DEFAULT 0,
    completed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(user_id, course_id, lesson_id)
);

-- ── Quiz results ─────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS quiz_results (
    id           BIGSERIAL PRIMARY KEY,
    user_id      UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    course_id    VARCHAR(50) NOT NULL,
    topic_id     VARCHAR(50) NOT NULL,
    score        INTEGER NOT NULL,
    total        INTEGER NOT NULL,
    xp_earned    INTEGER NOT NULL DEFAULT 0,
    completed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ── Purchases (receipt verification log) ─────────────────────────────────────
CREATE TABLE IF NOT EXISTS purchases (
    id              BIGSERIAL PRIMARY KEY,
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    store           VARCHAR(20) NOT NULL,     -- 'google_play' | 'huawei_iap'
    product_id      VARCHAR(100) NOT NULL,
    purchase_token  TEXT NOT NULL,
    order_id        VARCHAR(100),
    verified        BOOLEAN NOT NULL DEFAULT false,
    verified_at     TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE(purchase_token)
);

-- ── Indexes ────────────────────────────────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_progress_weekly_xp ON user_progress(weekly_xp DESC);
CREATE INDEX IF NOT EXISTS idx_progress_total_xp  ON user_progress(total_xp DESC);
CREATE INDEX IF NOT EXISTS idx_completions_user   ON lesson_completions(user_id);

-- ── Replication user ──────────────────────────────────────────────────────────
CREATE USER replicator WITH REPLICATION ENCRYPTED PASSWORD 'REPLACE_WITH_SECRET';
GRANT CONNECT ON DATABASE ehacademy TO replicator;

-- ── pg_hba.conf line required on primary (add via postgres ConfigMap) ─────────
-- host  replication  replicator  0.0.0.0/0  md5

-- ── Indexes for million-user scale ───────────────────────────────────────────
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_user_progress_total_xp
    ON user_progress (total_xp DESC);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_user_progress_weekly_xp
    ON user_progress (weekly_xp DESC);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_lesson_completions_user_date
    ON lesson_completions (user_id, completed_at DESC);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_purchases_user_status
    ON purchases (user_id, status);
CREATE INDEX CONCURRENTLY IF NOT EXISTS idx_users_device_uuid
    ON users (device_uuid) WHERE device_uuid IS NOT NULL;
