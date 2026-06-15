package com.ethicalhacking.core.gamification

import com.ethicalhacking.core.gamification.engine.XpEngine
import com.ethicalhacking.core.gamification.engine.LevelSystem
import com.ethicalhacking.core.testing.FakeGamificationRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class XpEngineTest {

    private lateinit var engine: XpEngine
    private lateinit var repo: FakeGamificationRepository

    @Before fun setUp() {
        repo = FakeGamificationRepository()
        engine = XpEngine(repo)
    }

    @Test fun `award xp updates total`() = runTest {
        engine.awardXp(50, "lesson")
        assertThat(repo.totalXp).isEqualTo(50)
    }

    @Test fun `level 1 starts at 0 xp`() {
        assertThat(LevelSystem.forXp(0).level).isEqualTo(1)
    }

    @Test fun `level 2 at 100 xp`() {
        assertThat(LevelSystem.forXp(100).level).isEqualTo(2)
    }

    @Test fun `streak increment`() = runTest {
        engine.recordStudyDay()
        assertThat(repo.currentStreak).isEqualTo(1)
    }
}
