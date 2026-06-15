# Add Your First Lesson

**You can complete this guide without reading the architecture documentation.**
Follow every step in order. At the end, your lesson will appear in the app, be discoverable in Platform Search, and be visible in the Platform Tree.

---

## Prerequisites

- You know which course the lesson belongs to
- You have the app building locally (`./gradlew assembleDebug`)

---

## Step 1 — Find the course's lesson folder

All lessons for the Termux Explorer course live here:

```
feature/feature-debug-lab/src/main/kotlin/com/ethicalhacking/feature/debuglab/
└── courses/
    └── termuxexplorer/
        └── lessons/
            ├── lesson_001_what_is_termux/
            ├── lesson_002_terminal_basics/
            ├── lesson_003_first_command/   ← example to reference
            ├── ...
            └── TermuxExplorerLessons.kt    ← course index (you will edit this)
```

This is the only folder you will work in.

---

## Step 2 — Create your lesson folder

Create a new folder following the numbering convention:

```
lessons/
└── lesson_011_your_topic/
```

The number determines order in the course. Keep it sequential.

---

## Step 3 — Create Metadata.kt

Create `lesson_011_your_topic/Metadata.kt`:

```kotlin
package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_011_your_topic

import com.ethicalhacking.feature.lesson.engine.Difficulty

internal object Metadata {
    const val ID                 = "tx_your_topic"          // unique across ALL lessons
    const val COURSE_ID          = "termux-explorer"        // must match the course id
    const val TITLE              = "Your Topic Title"
    const val XP_REWARD          = 15
    const val ESTIMATED_MINUTES  = 4
    val DIFFICULTY               = Difficulty.BEGINNER
    val TAGS                     = listOf("your", "tags", "here")
    val PREREQUISITES            = listOf("tx_navigate_cd") // lesson IDs that must be done first
    const val STAGE              = "filesystem"             // logical group within the course
}
```

**ID rules:**
- Must be unique across every lesson in the entire app
- Use a prefix matching the course (`tx_` for termux-explorer)
- Use snake_case
- Never change this ID after the lesson ships

---

## Step 4 — Create your blocks

Create a `blocks/` folder inside your lesson folder. Each block is its own file.

**Example read-only block** — `blocks/WhyBlock.kt`:

```kotlin
package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_011_your_topic

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val WhyBlock = LessonBlock.Why(
    id      = "tx11_why",
    heading = "Why this matters",
    body    = "Explain to the student why they should care about this topic.",
)
```

**Example interactive block** — `blocks/CommandBlock.kt`:

```kotlin
package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_011_your_topic

import com.ethicalhacking.feature.lesson.engine.FlowAction
import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val CommandBlock = LessonBlock.CommandInput(
    id                     = "tx11_cmd",
    prompt                 = "Tell the student what to type.",
    command                = "ls",                          // expected command
    expectedOutputContains = listOf("/"),                   // stdout must contain this
    hint                   = "Type: ls — then press Enter",
    alternateCommands      = listOf("ls -la"),              // also accepted
    onSuccess              = FlowAction.NextBlock,
    onFailure              = FlowAction.ShowHint,
)
```

**Block ID rules:**
- Unique within the lesson (does not need to be globally unique)
- Use a prefix matching your lesson number (`tx11_`)
- Never change a block ID after the lesson ships

**All available block types:**

| Type | Purpose |
|---|---|
| `LessonBlock.Why` | Why this topic matters |
| `LessonBlock.Concept` | Introduces a concept |
| `LessonBlock.Theory` | Detailed explanation |
| `LessonBlock.Example` | Code or command with optional output |
| `LessonBlock.Usage` | Syntax reference |
| `LessonBlock.RealWorld` | Real-world scenario |
| `LessonBlock.Tip` | Helpful tip |
| `LessonBlock.Warning` | Important warning |
| `LessonBlock.Hint` | Revealed after a failed attempt |
| `LessonBlock.Output` | Terminal output display |
| `LessonBlock.Solution` | Reveals the correct answer |
| `LessonBlock.Summary` | Key takeaways at the end |
| `LessonBlock.CommandInput` | Student types a command over SSH |
| `LessonBlock.TextQuestion` | Student types a short answer |
| `LessonBlock.MultipleChoice` | Student picks from options |
| `LessonBlock.Challenge` | Open-ended task |

---

## Step 5 — Create Lesson.kt

Create `lesson_011_your_topic/Lesson.kt`:

```kotlin
package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_011_your_topic

import com.ethicalhacking.feature.lesson.engine.Lesson
import com.ethicalhacking.feature.lesson.engine.lesson

val LESSON_YOUR_TOPIC: Lesson = lesson(Metadata.ID, Metadata.TITLE) {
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
    }

    section("Try It") {
        include(CommandBlock)
    }
}
```

`section()` is a content-authoring grouping only. The engine sees a flat list of blocks. Use sections when a lesson has many blocks and you want logical groups. For small lessons you can use `include()` directly without sections.

---

## Step 6 — Register in the course index

Open `lessons/TermuxExplorerLessons.kt` and add your lesson:

```kotlin
import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_011_your_topic.LESSON_YOUR_TOPIC

val TERMUX_EXPLORER_LESSONS: List<Lesson> = listOf(
    LESSON_WHAT_IS_TERMUX,
    LESSON_TERMINAL_BASICS,
    LESSON_FIRST_COMMAND,
    LESSON_COMMAND_OUTPUT,
    LESSON_RUNNING_SAFELY,
    LESSON_GETTING_HELP,
    LESSON_WORKING_DIRECTORY,
    LESSON_LISTING_FILES,
    LESSON_HIDDEN_FILES,
    LESSON_NAVIGATE_CD,
    LESSON_YOUR_TOPIC,         // ← add here, in the order students see it
)
```

This is the only file outside your lesson folder that you need to change.

---

## What happens automatically

After you add to `TermuxExplorerLessons.kt`:

- Your lesson is stored in `LessonRegistry`
- Every block gets a stable platform ID in `BlockRegistry` (`LESSON.TX_YOUR_TOPIC.BLOCK.TX11_CMD`)
- Your lesson appears in `RegistryHub` and is searchable in Platform Search
- Your lesson appears in Platform Tree under its course
- Your lesson is visible to the lesson engine and can be launched

No other files need to change.

---

## Final folder structure

```
lesson_011_your_topic/
├── Metadata.kt
├── Lesson.kt
└── blocks/
    ├── WhyBlock.kt
    └── CommandBlock.kt
```

---

## Files you changed

| File | What you did |
|---|---|
| `lesson_011_your_topic/Metadata.kt` | Created — lesson identity and curriculum data |
| `lesson_011_your_topic/blocks/*.kt` | Created — all content blocks |
| `lesson_011_your_topic/Lesson.kt` | Created — assembled the lesson from blocks |
| `lessons/TermuxExplorerLessons.kt` | Modified — added lesson to course index |

---

## Verify your lesson

Build the app and open the Terminal Debug Lab course. Your lesson should appear in the course list. Open Platform Search and type your lesson ID — it should appear with all its blocks listed beneath it.
