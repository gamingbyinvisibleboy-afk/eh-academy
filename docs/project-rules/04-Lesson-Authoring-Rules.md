# Lesson Authoring Rules

## Lesson Folder Structure (Rule 6)

Every lesson is a self-contained folder. No exceptions.

```
lesson_003_first_command/
    Metadata.kt          ← ID, title, course, stage, difficulty, XP, minutes, tags
    Lesson.kt            ← section() { include() } structure
    blocks/
        WhyBlock.kt
        ConceptBlock.kt
        ExampleBlock.kt
        CommandBlock.kt
        HintBlock.kt
        SummaryBlock.kt
```

A lesson folder owns everything it needs. It imports nothing from other lessons.

---

## Required Metadata Fields

`Metadata.kt` must define all of the following:

```kotlin
object Metadata {
    const val ID                 = "tx_first_command_pwd"       // snake_case, unique
    const val TITLE              = "Your First Command"
    const val COURSE_ID          = "termux-explorer"
    const val STAGE              = "FOUNDATION"
    const val XP_REWARD          = 50
    const val ESTIMATED_MINUTES  = 5
    val DIFFICULTY               = Difficulty.BEGINNER
    val TAGS                     = listOf("terminal", "pwd", "navigation")
    val PREREQUISITES            = listOf<String>()             // stable IDs of prereqs
}
```

Missing any of these fields is an authoring defect.

---

## Lesson Structure in `Lesson.kt`

Lessons are divided into sections. Each section groups related blocks.

```kotlin
val LESSON_FIRST_COMMAND: Lesson = lesson(Metadata.ID, Metadata.TITLE) {
    xpReward         = Metadata.XP_REWARD
    estimatedMinutes = Metadata.ESTIMATED_MINUTES
    tags             = Metadata.TAGS
    courseId         = Metadata.COURSE_ID
    stage            = Metadata.STAGE
    prerequisites    = Metadata.PREREQUISITES
    difficulty       = Metadata.DIFFICULTY
    isPublished      = true
    version          = 1

    section("Why This Matters") {
        include(WhyBlock)
        include(ConceptBlock)
    }
    section("See It First") {
        include(ExampleBlock)
    }
    section("Try It") {
        include(CommandBlock)
        include(HintBlock)
    }
    section("Wrap Up") {
        include(SummaryBlock)
    }
}
```

---

## Block Selection Guide

Choose blocks based on purpose, not quantity.

| Purpose | Block |
|---|---|
| Explain motivation | `Why` |
| Define a term or system | `Concept` |
| Explain underlying mechanics | `Theory` |
| Show syntax | `Usage` |
| Show a concrete example | `Example` |
| Show what output looks like | `Output` |
| Connect to professional context | `RealWorld` |
| Flag a danger | `Warning` |
| Give a shortcut or insight | `Tip` |
| Provide a follow-up hint | `Hint` |
| Show the answer | `Solution` |
| Close the lesson | `Summary` |
| Require a terminal command | `CommandInput` |
| Require a text answer | `TextQuestion` |
| Require a choice | `MultipleChoice` |
| Pose an open-ended task | `Challenge` |
| Measure mastery | `Assessment` |

---

## Lesson Length Guidelines

| Metric | Target |
|---|---|
| Blocks per lesson | 4–10 |
| Interactive blocks per lesson | 1–3 |
| Estimated minutes | 3–10 |
| Sections | 2–4 |

A lesson with more than 10 blocks should be split into two lessons.

A lesson with zero interactive blocks teaches nothing students will retain.

---

## Isolation Rules (Rule 6)

```kotlin
// FORBIDDEN — lessons importing from each other
import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_002_terminal_basics.ConceptBlock

// FORBIDDEN — sharing blocks between lessons
include(lesson_002_terminal_basics.ConceptBlock)
```

If two lessons need the same content, the content belongs in a `Concept` block written independently in each lesson, or the lessons need to be restructured.

---

## Prerequisites

Prerequisites are stable IDs of lessons the student should have completed:

```kotlin
val PREREQUISITES = listOf("LESSON.TX_TERMINAL_BASICS", "LESSON.TX_WHAT_IS_TERMUX")
```

- Use the full stable ID (`LESSON.` prefix)
- Only list direct prerequisites, not transitive ones
- If a lesson has no prerequisites, use `listOf()`

---

## Publishing

A lesson with `isPublished = false` is visible to developers but hidden from students.

Set `isPublished = true` only when:
- All blocks have complete, reviewed content
- The interactive block has been tested against a real SSH connection
- The stable ID is final
- The lesson is registered in the course index

---

## Registration

After writing the lesson, register it in the course's lesson index and in `LessonRegistry`:

```kotlin
// In the course file or Application
LessonRegistry.register(LESSON_FIRST_COMMAND)
```

An unregistered lesson does not exist to the platform (Rule 4).
