package com.ethicalhacking.core.remoteconfig

object RemoteConfigDefaults {

    // ── Hearts / Lives ────────────────────────────────────────────────────
    const val MAX_HEARTS               = 5
    const val HEART_REFILL_MINUTES     = 30L
    const val HEARTS_ENABLED           = true

    // ── XP values ─────────────────────────────────────────────────────────
    const val XP_LESSON_COMPLETE       = 15
    const val XP_QUIZ_PASS             = 25
    const val XP_QUIZ_PERFECT          = 50
    const val XP_COURSE_COMPLETE       = 150
    const val XP_DAILY_FIRST_LESSON    = 5
    const val XP_STREAK_BONUS          = 10
    const val XP_NOTE_WRITTEN          = 5
    const val XP_BOOKMARK_ADDED        = 2
    const val XP_DRILL_CORRECT         = 20
    const val XP_MISSION_STEP          = 30
    const val XP_BOOST_MULTIPLIER      = 2.0

    // ── Level / Rank thresholds ────────────────────────────────────────────
    val LEVEL_XP_THRESHOLDS            = intArrayOf(0, 100, 250, 500, 900, 1400, 2000, 3000, 4500, 6500)

    // ── League weekly XP thresholds ────────────────────────────────────────
    val LEAGUE_WEEKLY_XP               = intArrayOf(0, 100, 300, 700, 1500)   // Bronze..Diamond

    // ── Feature flags ─────────────────────────────────────────────────────
    const val FEATURE_SHOP_ENABLED        = true
    const val FEATURE_MISSIONS_ENABLED    = true
    const val FEATURE_DRILLS_ENABLED      = true
    const val FEATURE_REVIEW_ENABLED      = true
    const val FEATURE_CHALLENGES_ENABLED  = true
    const val FEATURE_LEADERBOARD_ONLINE  = false   // offline until backend is live
    const val FEATURE_SOCIAL_ENABLED      = false   // disabled until friend system is built

    // ── Content versioning ────────────────────────────────────────────────
    const val MIN_APP_VERSION          = 1          // versionCode below this → force update
    const val CONTENT_VERSION          = 1          // bump to trigger lesson content refresh
    const val FORCE_UPDATE_MESSAGE     = ""         // empty = no force update

    // ── Onboarding ────────────────────────────────────────────────────────
    const val PLACEMENT_TEST_ENABLED   = true
    const val ONBOARDING_SKIP_ALLOWED  = true

    // ── Daily challenge targets ───────────────────────────────────────────
    const val CHALLENGE_DAILY_LESSONS  = 3
    const val CHALLENGE_DAILY_DRILLS   = 2
    const val CHALLENGE_WEEKLY_LESSONS = 15
    const val CHALLENGE_WEEKLY_XP      = 500
}
