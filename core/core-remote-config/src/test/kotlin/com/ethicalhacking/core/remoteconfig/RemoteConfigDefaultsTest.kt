package com.ethicalhacking.core.remoteconfig

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RemoteConfigDefaultsTest {

    @Test fun `default max hearts is 5`() {
        assertThat(RemoteConfigDefaults.MAX_HEARTS).isEqualTo(5)
    }

    @Test fun `xp values are positive`() {
        assertThat(RemoteConfigDefaults.XP_PER_LESSON).isGreaterThan(0)
        assertThat(RemoteConfigDefaults.XP_PER_QUIZ_CORRECT).isGreaterThan(0)
        assertThat(RemoteConfigDefaults.XP_PER_DRILL_CORRECT).isGreaterThan(0)
    }

    @Test fun `heart refill time is positive`() {
        assertThat(RemoteConfigDefaults.HEART_REFILL_MINUTES).isGreaterThan(0L)
    }

    @Test fun `league thresholds are ascending`() {
        val thresholds = listOf(
            RemoteConfigDefaults.SILVER_XP_THRESHOLD,
            RemoteConfigDefaults.GOLD_XP_THRESHOLD,
            RemoteConfigDefaults.PLATINUM_XP_THRESHOLD,
            RemoteConfigDefaults.DIAMOND_XP_THRESHOLD,
        )
        for (i in 0 until thresholds.size - 1) {
            assertThat(thresholds[i]).isLessThan(thresholds[i + 1])
        }
    }
}
