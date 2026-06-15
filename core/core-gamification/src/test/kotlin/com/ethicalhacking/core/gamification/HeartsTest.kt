package com.ethicalhacking.core.gamification

import com.ethicalhacking.core.gamification.model.Hearts
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class HeartsTest {

    @Test fun `full hearts at start`() {
        assertThat(Hearts.MAX_HEARTS).isEqualTo(5)
    }

    @Test fun `hearts refill after delay`() {
        val refillMs = Hearts.HEART_REFILL_MINUTES * 60 * 1000
        assertThat(refillMs).isEqualTo(30L * 60 * 1000)
    }
}
