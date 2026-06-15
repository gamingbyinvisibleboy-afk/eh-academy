package com.ethicalhacking.core.gamification.model

data class DailyGoal(
    val lessonsTarget: Int,
    val label: String,
    val subtitle: String,
) {
    companion object {
        val CASUAL  = DailyGoal(1, "Casual",  "1 lesson/day · ~5 min")
        val REGULAR = DailyGoal(3, "Regular", "3 lessons/day · ~15 min")
        val INTENSE = DailyGoal(5, "Intense", "5 lessons/day · ~25 min")

        fun fromLessons(n: Int) = when (n) {
            1    -> CASUAL
            5    -> INTENSE
            else -> REGULAR
        }
    }
}

data class DailyProgress(
    val date: String,           // "yyyy-MM-dd"
    val lessonsCompleted: Int,
    val goal: DailyGoal,
) {
    val isGoalMet: Boolean get() = lessonsCompleted >= goal.lessonsTarget
    val fraction: Float get() = (lessonsCompleted.toFloat() / goal.lessonsTarget).coerceIn(0f, 1f)
}
