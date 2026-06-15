package com.ethicalhacking.core.gamification.model

const val MAX_HEARTS = 5
const val HEART_REFILL_MINUTES = 30L   // 1 heart refills every 30 min

data class HeartsState(
    val current: Int = MAX_HEARTS,
    val nextRefillAt: Long = 0L,        // epoch ms when next heart arrives
) {
    val isFull: Boolean get() = current >= MAX_HEARTS
    val isEmpty: Boolean get() = current <= 0
    val minutesUntilRefill: Long get() {
        if (isFull) return 0L
        val diff = nextRefillAt - System.currentTimeMillis()
        return if (diff <= 0) 0L else diff / 60_000L
    }
}
