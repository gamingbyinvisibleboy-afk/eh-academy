package com.ethicalhacking.core.gamification.model

enum class XpEvent(val xp: Int, val label: String) {
    LESSON_COMPLETE(15,    "+15 XP  Lesson completed"),
    QUIZ_PASS(25,          "+25 XP  Quiz passed"),
    QUIZ_PERFECT(50,       "+50 XP  Perfect score!"),
    COURSE_COMPLETE(150,   "+150 XP  Course completed!"),
    FIRST_LESSON_OF_DAY(5, "+5 XP   Daily bonus"),
    STREAK_BONUS(10,       "+10 XP  Streak bonus"),
    NOTE_WRITTEN(5,        "+5 XP   Note saved"),
    BOOKMARK_ADDED(2,      "+2 XP   Bookmarked"),
}
