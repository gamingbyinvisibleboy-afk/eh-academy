# Content Author Quick Start

You are adding a lesson. This is the complete workflow.

You will not touch the lesson engine. You will not touch navigation. You will not touch any other lesson.

---

## What you create

```
lesson_NNN_<slug>/
├── Metadata.kt          ← who this lesson is
├── Lesson.kt            ← what order the blocks appear
└── blocks/              ← what the lesson teaches (one file per block)
    ├── WhyBlock.kt
    ├── ConceptBlock.kt
    ├── ExampleBlock.kt
    ├── CommandBlock.kt
    └── SummaryBlock.kt
```

That is the complete lesson. Everything is self-contained.

---

## Step 1 — Decide the lesson number and slug

Lesson numbers are 3-digit zero-padded. Look at the existing lessons in the course folder and pick the next number.

```
lesson_001_pwd/    existing
lesson_002_ls/     existing
lesson_003_cd/     existing
lesson_004_cat/    ← yours
```

The slug is a short, lowercase, hyphen-free description of the command or topic.

---

## Step 2 — Write Metadata.kt

```kotlin
package com.ethicalhacking.content.<module>.courses.<course>.lessons.lesson_004_cat

import com.ethicalhacking.feature.lesson.engine.Difficulty

internal object Metadata {
    const val ID                = "<course_abbreviation>_cat"   // never change this after shipping
    const val COURSE_ID         = "<course-id>"                 // matches the CourseEntry id
    const val TITLE             = "Read File Contents"
    const val XP_REWARD         = 10
    const val ESTIMATED_MINUTES = 3
    val DIFFICULTY              = Difficulty.BEGINNER
    val TAGS                    = listOf("files", "basics", "filesystem")
    val PREREQUISITES           = listOf("<previous_lesson_id>")  // the lesson that must come first
    const val STAGE             = "foundations"
}
```

**The ID is a database key. Never change it after the lesson ships.**

---

## Step 3 — Write block files

One file per block. One block per file. Keep them small.

```kotlin
// blocks/WhyBlock.kt
package com.ethicalhacking.content.<module>.courses.<course>.lessons.lesson_004_cat

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val WhyBlock = LessonBlock.Why(
    id      = "cat_why",
    heading = "Why this matters",
    body    = "Reading file contents is one of the most fundamental Linux skills. cat is the fastest way to view a file without opening an editor.",
)
```

```kotlin
// blocks/CommandBlock.kt
package ...

import com.ethicalhacking.feature.lesson.engine.FlowAction
import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val CommandBlock = LessonBlock.CommandInput(
    id        = "cat_cmd",
    prompt    = "Display the contents of /etc/hostname.",
    command   = "cat /etc/hostname",
    hint      = "Type: cat /etc/hostname",
    isRequired = true,
    onSuccess  = FlowAction.NextBlock,
    onFailure  = FlowAction.ShowHint,
)
```

Block val names (`WhyBlock`, `CommandBlock`) are visible to `Lesson.kt` because they're in the same package. They are `internal` — invisible outside the module.

---

## Step 4 — Write Lesson.kt

`Lesson.kt` contains block order and lesson configuration. No content strings.

```kotlin
// Lesson.kt
package com.ethicalhacking.content.<module>.courses.<course>.lessons.lesson_004_cat

import com.ethicalhacking.feature.lesson.engine.lesson

val LESSON_CAT = lesson(Metadata.ID, Metadata.TITLE) {
    xpReward         = Metadata.XP_REWARD
    estimatedMinutes = Metadata.ESTIMATED_MINUTES
    tags             = Metadata.TAGS
    courseId         = Metadata.COURSE_ID
    stage            = Metadata.STAGE
    difficulty       = Metadata.DIFFICULTY
    prerequisites    = Metadata.PREREQUISITES

    include(WhyBlock)
    include(ConceptBlock)
    include(ExampleBlock)
    include(CommandBlock)
    include(SummaryBlock)
}
```

Reading this file answers "what does this lesson teach, in what order?" in under 30 seconds.

---

## Step 5 — Register in the course index

Open the course's lesson index file (e.g. `TermuxExplorerLessons.kt`) and add one line:

```kotlin
val TERMUX_EXPLORER_LESSONS: List<Lesson> = listOf(
    LESSON_PWD,
    LESSON_LS,
    LESSON_CD,
    LESSON_CAT,   // ← add this. Import resolves automatically.
)
```

**This is the only file outside your lesson folder that changes.**

---

## What changes. What does not.

| What you touch | What you don't touch |
|---|---|
| `lesson_004_cat/` (new folder) | `LessonEngineViewModel.kt` |
| `TermuxExplorerLessons.kt` (one line) | Any renderer in `ui/blocks/` |
| | `AppNavGraph.kt` |
| | Any other lesson folder |
| | Any docs in `docs/handbook/` |

---

## Block types available

| Block | Use for |
|---|---|
| `LessonBlock.Why` | Opening hook — why should the student care? |
| `LessonBlock.Concept` | Single idea with a title and explanation |
| `LessonBlock.Theory` | Deeper technical background |
| `LessonBlock.Usage` | Command syntax reference |
| `LessonBlock.Example` | Code + optional output |
| `LessonBlock.RealWorld` | Security scenario + relevance |
| `LessonBlock.Warning` | Danger or gotcha |
| `LessonBlock.Tip` | Shortcut or pro tip |
| `LessonBlock.Hint` | Progressive hint (shown on demand) |
| `LessonBlock.Output` | Terminal output display |
| `LessonBlock.Solution` | Revealed solution with explanation |
| `LessonBlock.Summary` | Bullet-point takeaways |
| `LessonBlock.CommandInput` | Interactive: student types a command |
| `LessonBlock.MultipleChoice` | Interactive: student picks from options |
| `LessonBlock.TextQuestion` | Interactive: student types a short answer |
| `LessonBlock.Challenge` | Interactive: open-ended, multiple accepted answers |
| `LessonBlock.Assessment` | Scored: multiple questions, pass/fail |

---

## Large lessons (15+ blocks)

If your lesson has 15 or more blocks, organize them into sections instead of a flat `blocks/` folder:

```
lesson_087_privilege_escalation/
├── Metadata.kt
├── Lesson.kt
└── sections/
    ├── 01_introduction/   WhyBlock.kt, ConceptBlock.kt
    ├── 02_enumeration/    TheoryBlock.kt, CommandIdBlock.kt
    ├── 03_exploitation/   ChallengeBlock.kt, HintBlock.kt
    └── 04_summary/        SummaryBlock.kt
```

In `Lesson.kt`, use `section()` instead of `include()` at the top level:

```kotlin
section("Introduction")  { include(WhyBlock);    include(ConceptBlock)   }
section("Enumeration")   { include(TheoryBlock);  include(CommandIdBlock) }
section("Exploitation")  { include(ChallengeBlock); include(HintBlock)   }
section("Summary")       { include(SummaryBlock) }
```

All section files use the same package as `Lesson.kt`. Sections are invisible to the engine — it receives a flat `List<LessonBlock>`.

---

## Where to go for more

| Topic | Document |
|---|---|
| Full lesson folder reference | [Lesson-Structure-Guide.md](Lesson-Structure-Guide.md) |
| Section-based architecture | [Scalability-Architecture.md](Scalability-Architecture.md) |
| Adding a new block type | [Block-System-Guide.md](Block-System-Guide.md) |
| Adding a new course | [Feature-Development-Guide.md](Feature-Development-Guide.md) Category 1 |
| Creating a content module | [Feature-Development-Guide.md](Feature-Development-Guide.md) Category 6 |
| Platform architecture | [Platform-Architecture.md](Platform-Architecture.md) |
| What is and isn't allowed | [Architectural-Rules.md](Architectural-Rules.md) |
