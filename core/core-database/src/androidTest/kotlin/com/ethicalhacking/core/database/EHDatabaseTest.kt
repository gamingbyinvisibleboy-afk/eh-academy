package com.ethicalhacking.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ethicalhacking.core.database.entity.DrillResultEntity
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EHDatabaseTest {

    private lateinit var db: EHDatabase

    @Before fun setUp() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, EHDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After fun tearDown() = db.close()

    @Test fun insertAndReadDrillResult() = runTest {
        val result = DrillResultEntity(
            courseId    = "pentest",
            drillId     = "nmap-basic",
            userInput   = "nmap -sV 192.168.1.1",
            isCorrect   = true,
            attemptedAt = System.currentTimeMillis(),
        )
        db.drillResultDao().insert(result)

        val saved = db.drillResultDao().getForCourse("pentest")
        assertThat(saved).hasSize(1)
        assertThat(saved[0].drillId).isEqualTo("nmap-basic")
        assertThat(saved[0].isCorrect).isTrue()
    }
}
