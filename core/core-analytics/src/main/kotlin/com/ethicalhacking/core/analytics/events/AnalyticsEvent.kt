package com.ethicalhacking.core.analytics.events

sealed class AnalyticsEvent(val name: String, val params: Map<String, Any> = emptyMap()) {

    // ── Onboarding ────────────────────────────────────────────────────────────
    data object OnboardingStarted : AnalyticsEvent("onboarding_started")
    data class  OnboardingCompleted(val goalType: String, val placementScore: Int) :
        AnalyticsEvent("onboarding_completed", mapOf("goal_type" to goalType, "placement_score" to placementScore))
    data class  PlacementTestCompleted(val score: Int, val routed_to: String) :
        AnalyticsEvent("placement_test_completed", mapOf("score" to score, "routed_to" to routed_to))

    // ── Learning ──────────────────────────────────────────────────────────────
    data class LessonStarted(val courseId: String, val lessonId: String) :
        AnalyticsEvent("lesson_started", mapOf("course_id" to courseId, "lesson_id" to lessonId))
    data class LessonCompleted(val courseId: String, val lessonId: String, val durationMs: Long) :
        AnalyticsEvent("lesson_completed", mapOf("course_id" to courseId, "lesson_id" to lessonId, "duration_ms" to durationMs))
    data class CourseCompleted(val courseId: String, val totalXp: Int) :
        AnalyticsEvent("course_completed", mapOf("course_id" to courseId, "total_xp" to totalXp))

    // ── Quiz / Drill ──────────────────────────────────────────────────────────
    data class QuizStarted(val quizId: String) :
        AnalyticsEvent("quiz_started", mapOf("quiz_id" to quizId))
    data class QuizPassed(val quizId: String, val score: Int, val xpEarned: Int) :
        AnalyticsEvent("quiz_passed", mapOf("quiz_id" to quizId, "score" to score, "xp_earned" to xpEarned))
    data class QuizFailed(val quizId: String, val score: Int, val heartsLost: Int) :
        AnalyticsEvent("quiz_failed", mapOf("quiz_id" to quizId, "score" to score, "hearts_lost" to heartsLost))
    data class DrillCorrect(val courseId: String, val drillId: String, val attemptNumber: Int) :
        AnalyticsEvent("drill_correct", mapOf("course_id" to courseId, "drill_id" to drillId, "attempt" to attemptNumber))
    data class DrillIncorrect(val courseId: String, val drillId: String) :
        AnalyticsEvent("drill_incorrect", mapOf("course_id" to courseId, "drill_id" to drillId))
    data class DrillSessionCompleted(val courseId: String, val accuracy: Float, val xpEarned: Int) :
        AnalyticsEvent("drill_session_completed", mapOf("course_id" to courseId, "accuracy" to accuracy, "xp_earned" to xpEarned))

    // ── Gamification ─────────────────────────────────────────────────────────
    data class XpEarned(val amount: Int, val source: String) :
        AnalyticsEvent("xp_earned", mapOf("amount" to amount, "source" to source))
    data class LevelUp(val newLevel: Int, val totalXp: Int) :
        AnalyticsEvent("level_up", mapOf("new_level" to newLevel, "total_xp" to totalXp))
    data class StreakExtended(val streakDays: Int) :
        AnalyticsEvent("streak_extended", mapOf("streak_days" to streakDays))
    data class StreakBroken(val streakDays: Int) :
        AnalyticsEvent("streak_broken", mapOf("streak_days" to streakDays))
    data class StreakFreezeUsed(val remainingFreezes: Int) :
        AnalyticsEvent("streak_freeze_used", mapOf("remaining" to remainingFreezes))
    data object DailyGoalMet : AnalyticsEvent("daily_goal_met")
    data class HeartLost(val currentHearts: Int) :
        AnalyticsEvent("heart_lost", mapOf("current_hearts" to currentHearts))
    data object HeartsRanOut : AnalyticsEvent("hearts_ran_out")

    // ── Badges & Achievements ─────────────────────────────────────────────────
    data class BadgeEarned(val badgeId: String) :
        AnalyticsEvent("badge_earned", mapOf("badge_id" to badgeId))

    // ── Missions ──────────────────────────────────────────────────────────────
    data class MissionStarted(val missionId: String) :
        AnalyticsEvent("mission_started", mapOf("mission_id" to missionId))
    data class MissionCompleted(val missionId: String, val xpEarned: Int) :
        AnalyticsEvent("mission_completed", mapOf("mission_id" to missionId, "xp_earned" to xpEarned))

    // ── Challenges ────────────────────────────────────────────────────────────
    data class ChallengeCompleted(val challengeId: String, val isDaily: Boolean) :
        AnalyticsEvent("challenge_completed", mapOf("challenge_id" to challengeId, "is_daily" to isDaily))

    // ── League ────────────────────────────────────────────────────────────────
    data class LeaguePromoted(val fromLeague: String, val toLeague: String) :
        AnalyticsEvent("league_promoted", mapOf("from" to fromLeague, "to" to toLeague))
    data class LeagueDemoted(val fromLeague: String, val toLeague: String) :
        AnalyticsEvent("league_demoted", mapOf("from" to fromLeague, "to" to toLeague))

    // ── Shop ──────────────────────────────────────────────────────────────────
    data class ShopItemPurchased(val itemId: String, val xpCost: Int) :
        AnalyticsEvent("shop_item_purchased", mapOf("item_id" to itemId, "xp_cost" to xpCost))

    // ── Review (spaced repetition) ────────────────────────────────────────────
    data class ReviewSessionCompleted(val itemsReviewed: Int, val accuracy: Float) :
        AnalyticsEvent("review_session_completed", mapOf("items_reviewed" to itemsReviewed, "accuracy" to accuracy))

    // ── Monetisation ─────────────────────────────────────────────────────────
    data class PurchaseInitiated(val sku: String) :
        AnalyticsEvent("purchase_initiated", mapOf("sku" to sku))
    data class PurchaseCompleted(val sku: String) :
        AnalyticsEvent("purchase_completed", mapOf("sku" to sku))
    data class PurchaseFailed(val sku: String, val reason: String) :
        AnalyticsEvent("purchase_failed", mapOf("sku" to sku, "reason" to reason))

    // ── Navigation ────────────────────────────────────────────────────────────
    data class ScreenViewed(val screen: String) :
        AnalyticsEvent("screen_viewed", mapOf("screen" to screen))

    // ── Errors ────────────────────────────────────────────────────────────────
    data class AppCrash(val message: String) :
        AnalyticsEvent("app_crash", mapOf("message" to message))
    data class NetworkError(val endpoint: String, val code: Int) :
        AnalyticsEvent("network_error", mapOf("endpoint" to endpoint, "code" to code))
}
