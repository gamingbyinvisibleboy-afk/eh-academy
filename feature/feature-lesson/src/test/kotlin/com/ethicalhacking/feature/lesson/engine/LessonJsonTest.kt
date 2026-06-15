package com.ethicalhacking.feature.lesson.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Verifies the lessons-as-data seam: JSON → engine [Lesson] model. */
class LessonJsonTest {

    private val json = """
        {
          "id": "dns_basics", "courseId": "network", "module": "net_fundamentals",
          "title": "What is DNS?", "xpReward": 15, "estimatedMinutes": 4, "difficulty": "beginner",
          "tags": ["dns", "network"],
          "blocks": [
            { "type": "Mission", "id": "m", "missionNumber": 1, "objective": "See how a name becomes an address",
              "target": "google.com", "tool": "nslookup", "xpReward": 15 },
            { "type": "Concept", "id": "c", "title": "DNS", "body": "google.com = 142.251.37.142. That's DNS." },
            { "type": "Output", "id": "o", "label": "$ nslookup google.com", "format": "TERMINAL",
              "text": "Address: 142.251.37.142" },
            { "type": "CommandInput", "id": "ci", "prompt": "Your turn", "command": "nslookup github.com" },
            { "type": "Why", "id": "w", "body": "Every connection starts here." },
            { "type": "MultipleChoice", "id": "q", "question": "What came back?",
              "options": ["An IP", "A password"], "correctIndex": 0 }
          ]
        }
    """.trimIndent()

    @Test fun parsesLessonMetadata() {
        val lesson = LessonJson.parse(json)
        assertEquals("dns_basics", lesson.id)
        assertEquals("What is DNS?", lesson.title)
        assertEquals(15, lesson.xpReward)
        assertEquals("network", lesson.metadata.courseId)
        assertEquals("net_fundamentals", lesson.metadata.stage)
        assertEquals(Difficulty.BEGINNER, lesson.metadata.difficulty)
    }

    @Test fun parsesAllSixBlocksInOrder() {
        val blocks = LessonJson.parse(json).blocks
        assertEquals(6, blocks.size)
        assertTrue(blocks[0] is LessonBlock.Mission)
        assertEquals("See how a name becomes an address", (blocks[0] as LessonBlock.Mission).objective)
        assertTrue(blocks[2] is LessonBlock.Output)
        assertTrue((blocks[2] as LessonBlock.Output).text.contains("142.251.37.142"))
        assertTrue(blocks[3] is LessonBlock.CommandInput)
        assertEquals("nslookup github.com", (blocks[3] as LessonBlock.CommandInput).command)
        assertEquals(0, (blocks[5] as LessonBlock.MultipleChoice).correctIndex)
    }

    @Test(expected = IllegalArgumentException::class)
    fun unknownBlockTypeThrows() {
        LessonJson.parse("""{"id":"x","title":"x","blocks":[{"type":"Bogus","id":"b"}]}""")
    }
}
