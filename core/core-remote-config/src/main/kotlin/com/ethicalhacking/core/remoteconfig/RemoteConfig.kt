package com.ethicalhacking.core.remoteconfig

data class RemoteConfig(
    // Hearts
    val maxHearts: Int               = RemoteConfigDefaults.MAX_HEARTS,
    val heartRefillMinutes: Long     = RemoteConfigDefaults.HEART_REFILL_MINUTES,
    val heartsEnabled: Boolean       = RemoteConfigDefaults.HEARTS_ENABLED,

    // XP
    val xpLessonComplete: Int        = RemoteConfigDefaults.XP_LESSON_COMPLETE,
    val xpQuizPass: Int              = RemoteConfigDefaults.XP_QUIZ_PASS,
    val xpQuizPerfect: Int           = RemoteConfigDefaults.XP_QUIZ_PERFECT,
    val xpCourseComplete: Int        = RemoteConfigDefaults.XP_COURSE_COMPLETE,
    val xpDailyFirstLesson: Int      = RemoteConfigDefaults.XP_DAILY_FIRST_LESSON,
    val xpStreakBonus: Int            = RemoteConfigDefaults.XP_STREAK_BONUS,
    val xpDrillCorrect: Int          = RemoteConfigDefaults.XP_DRILL_CORRECT,
    val xpMissionStep: Int           = RemoteConfigDefaults.XP_MISSION_STEP,
    val xpBoostMultiplier: Double    = RemoteConfigDefaults.XP_BOOST_MULTIPLIER,

    // Levels
    val levelXpThresholds: List<Int> = RemoteConfigDefaults.LEVEL_XP_THRESHOLDS.toList(),
    val leagueWeeklyXp: List<Int>    = RemoteConfigDefaults.LEAGUE_WEEKLY_XP.toList(),

    // Feature flags
    val featureShopEnabled: Boolean        = RemoteConfigDefaults.FEATURE_SHOP_ENABLED,
    val featureMissionsEnabled: Boolean    = RemoteConfigDefaults.FEATURE_MISSIONS_ENABLED,
    val featureDrillsEnabled: Boolean      = RemoteConfigDefaults.FEATURE_DRILLS_ENABLED,
    val featureReviewEnabled: Boolean      = RemoteConfigDefaults.FEATURE_REVIEW_ENABLED,
    val featureChallengesEnabled: Boolean  = RemoteConfigDefaults.FEATURE_CHALLENGES_ENABLED,
    val featureLeaderboardOnline: Boolean  = RemoteConfigDefaults.FEATURE_LEADERBOARD_ONLINE,
    val featureSocialEnabled: Boolean      = RemoteConfigDefaults.FEATURE_SOCIAL_ENABLED,

    // Content
    val minAppVersion: Int           = RemoteConfigDefaults.MIN_APP_VERSION,
    val contentVersion: Int          = RemoteConfigDefaults.CONTENT_VERSION,
    val forceUpdateMessage: String   = RemoteConfigDefaults.FORCE_UPDATE_MESSAGE,

    // Challenges
    val challengeDailyLessons: Int   = RemoteConfigDefaults.CHALLENGE_DAILY_LESSONS,
    val challengeDailyDrills: Int    = RemoteConfigDefaults.CHALLENGE_DAILY_DRILLS,
    val challengeWeeklyLessons: Int  = RemoteConfigDefaults.CHALLENGE_WEEKLY_LESSONS,
    val challengeWeeklyXp: Int       = RemoteConfigDefaults.CHALLENGE_WEEKLY_XP,
)
