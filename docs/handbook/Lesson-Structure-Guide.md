# Lesson Structure Guide

## The Problem This Solves

A lesson defined inline in a single file is fine for 5 blocks. At 20 blocks — a realistic count for an advanced lesson with theory, examples, multiple challenges, hints, a real-world scenario, and an assessment — it becomes a 400-line file that is hard to navigate, impossible to split across multiple developers, and difficult to review in a pull request.

The platform targets 300+ lessons. A single-file approach does not survive that scale.

---

## The Rule

> **Every lesson is a mini-feature. It owns its content, metadata, and block order inside its own folder. The registry sees only the assembled result.**

A lesson should be structured so that:

- A developer can find any piece of content in under 10 seconds
- Two developers can work on the same lesson simultaneously without merge conflicts
- A reviewer can see what a lesson teaches just from the file names
- A lesson can grow from 5 blocks to 30 blocks without redesigning anything

---

## The Required Folder Structure

```
courses/
└── <course-id>/
    └── lessons/
        └── lesson_NNN_<slug>/
            ├── Lesson.kt        ← block order + lesson config only
            ├── Metadata.kt      ← identity, curriculum data, tags
            └── blocks/
                ├── WhyBlock.kt
                ├── ConceptBlock.kt
                ├── UsageBlock.kt
                ├── ExampleBlock.kt
                ├── CommandBlock.kt
                ├── HintBlock.kt
                └── SummaryBlock.kt
```

### Naming convention

| Element | Pattern | Example |
|---|---|---|
| Course folder | kebab-case slug | `termux-explorer` → `termuxexplorer/` |
| Lesson folder | `lesson_NNN_slug` | `lesson_001_pwd` |
| Lesson number | 3-digit zero-padded | `001`, `002`, `023` |
| Block files | `{Type}Block.kt` | `CommandBlock.kt`, `ExampleBlock.kt` |

The lesson number determines curriculum order. The slug makes the folder human-readable in a file browser. When two lessons need to swap order, only the index in `TermuxExplorerLessons.kt` changes — the folders stay where they are.

---

## Purpose of Each File

### `Lesson.kt`

Contains **block order and lesson configuration only**. No content.

```kotlin
val LESSON_PWD = lesson(Metadata.ID, Metadata.TITLE) {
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
    include(TipBlock)
    include(CommandBlock)
    include(HintBlock)
    include(SummaryBlock)
}
```

Reading this file answers: "what does this lesson teach, in what order?" in under 30 seconds. It contains zero content strings.

**To add a block:** create `blocks/NewBlock.kt` and add one `include(NewBlock)` line in the desired position. No other file in this folder changes.

### `Metadata.kt`

Contains **lesson identity and curriculum data only**. No blocks.

```kotlin
internal object Metadata {
    const val ID                = "eng_pwd"
    const val COURSE_ID         = "termux-explorer"
    const val TITLE             = "Print Working Directory"
    const val XP_REWARD         = 10
    const val ESTIMATED_MINUTES = 3
    val DIFFICULTY              = Difficulty.BEGINNER
    val TAGS                    = listOf("navigation", "basics", "filesystem")
    val PREREQUISITES: List<String> = emptyList()
    const val STAGE             = "foundations"
}
```

`Metadata` is `internal object` — visible within the module but not outside it. The lesson's `id` field is the only field that must **never change after a lesson ships** — it is the progress tracking key stored in the learner's database. Everything else can be updated freely.

The `COURSE_ID`, `STAGE`, `DIFFICULTY`, and `PREREQUISITES` fields are wired into `LessonMetadata` by the `Lesson.kt` DSL, making this lesson discoverable via `LessonRegistry` queries.

### `blocks/`

Each file contains **one block or one closely-related group of blocks**. No lesson logic.

```kotlin
// blocks/CommandBlock.kt
internal val CommandBlock = LessonBlock.CommandInput(
    id       = "pwd_cmd",
    prompt   = "Run the pwd command to see your current working directory.",
    command  = "pwd",
    hint     = "Just type: pwd  (no flags needed)",
    onSuccess = FlowAction.NextBlock,
    onFailure = FlowAction.ShowHint,
)
```

Block vals are `internal` — they cannot leak outside the module. The only way to use a block is to `include()` it in `Lesson.kt`.

**When a lesson has two examples:** put both in `ExampleBlock.kt` with descriptive names:

```kotlin
internal val ExampleBasicBlock  = LessonBlock.Example(id = "ls_example_basic", ...)
internal val ExampleFlagsBlock  = LessonBlock.Example(id = "ls_example_la", ...)
```

Then include both in `Lesson.kt`:

```kotlin
include(ExampleBasicBlock)
include(ExampleFlagsBlock)
```

---

## The `include()` Function

`include()` is a function on `LessonScope` in `LessonDsl.kt`:

```kotlin
fun include(block: LessonBlock)          // add one pre-built block
fun include(vararg blocks: LessonBlock)  // add multiple at once
```

It accepts any `LessonBlock` instance — a `val` defined in a block file, a computed value, or an inline block for one-off situations.

Inline blocks (using `why()`, `concept()`, etc.) and `include()` can be mixed freely in the same lesson. A lesson that has mostly pre-built blocks but one quick inline tip is valid:

```kotlin
val LESSON = lesson(...) {
    include(WhyBlock)
    include(ConceptBlock)
    tip("quick-tip", "A quick note that doesn't warrant its own file.")
    include(CommandBlock)
}
```

The rule: if you write the same content string twice across different files, it belongs in its own block file.

---

## Course-Level Index

Each course has one index file that lists its lessons in curriculum order:

```
courses/termuxexplorer/lessons/TermuxExplorerLessons.kt
```

```kotlin
val TERMUX_EXPLORER_LESSONS: List<Lesson> = listOf(
    LESSON_PWD,     // lesson_001_pwd/Lesson.kt
    LESSON_LS,      // lesson_002_ls/Lesson.kt
)
```

**This is the only file that changes when adding a new lesson to a course.** It is equivalent to a module's `AppNavGraph.kt` — one registration list, nothing else.

The consuming file (`NewLessonData.kt` in the feature module) imports from here:

```kotlin
val NEW_LESSONS: List<Lesson> = TERMUX_EXPLORER_LESSONS
```

When a second course is added:

```kotlin
val NEW_LESSONS: List<Lesson> = TERMUX_EXPLORER_LESSONS + LINUX_BASICS_LESSONS
```

---

## Visibility Rules

| Declaration | Visibility | Reason |
|---|---|---|
| Block vals (`WhyBlock`, `CommandBlock`, etc.) | `internal` | Must not leak outside the module |
| `Metadata` object | `internal` | Identity data owned by the lesson folder |
| `LESSON_PWD` (top-level in `Lesson.kt`) | default (public) | Must be importable by the course index |
| `TERMUX_EXPLORER_LESSONS` | default (public) | Must be importable by the feature module |

---

## Large Lessons: Section-Based Architecture

When a lesson has 20+ blocks, the flat `blocks/` directory becomes hard to navigate. Use `sections/` instead:

```
lesson_087_privilege_escalation/
├── Metadata.kt
├── Lesson.kt
└── sections/
    ├── 01_introduction/
    │   ├── WhyBlock.kt
    │   └── ConceptBlock.kt
    ├── 02_enumeration/
    │   ├── TheoryBlock.kt
    │   ├── CommandIdBlock.kt
    │   └── ExampleBlocks.kt
    └── 03_exploitation/
        ├── ChallengeBlock.kt
        └── HintBlock.kt
```

In `Lesson.kt`, use the `section()` DSL function:

```kotlin
section("Introduction") {
    include(WhyBlock)
    include(ConceptBlock)
}
section("Enumeration") {
    include(TheoryBlock)
    include(CommandIdBlock)
    include(ExampleBlocks)
}
```

All section files declare the **lesson root package** — the same as `Lesson.kt`. Section directories are navigation aids only. The engine receives a flat `List<LessonBlock>` and is unaware of sections.

See [Scalability-Architecture.md](Scalability-Architecture.md) for the full section-based design and decision rules.

---

## What Goes in `assets/` (future)

```
lesson_001_pwd/
└── assets/
    ├── images/      ← diagrams, screenshots
    ├── diagrams/    ← architecture diagrams (Mermaid or SVG)
    └── references/  ← cheatsheets, man pages, links
```

Assets are not yet loaded by the engine. This directory is reserved so future lessons that need images or diagrams have an obvious place to put them without restructuring.

---

## What Goes in `tests/` (future)

```
lesson_001_pwd/
└── tests/
    └── LessonTest.kt
```

Tests live adjacent to the lesson they test, not in a top-level test directory. A test for lesson-001-pwd verifies that the lesson has required blocks, that the command block's `command` field is correct, and that metadata is complete.

```kotlin
// test source set
class LessonPwdTest {
    @Test fun `lesson has a CommandInput block`() {
        assertThat(LESSON_PWD.requiredInteractiveBlocks).isNotEmpty()
    }
    @Test fun `lesson id is stable`() {
        assertThat(LESSON_PWD.id).isEqualTo("eng_pwd")
    }
}
```

Tests currently live in the debug-lab test source set until a formal lesson testing infrastructure is added.

---

## Full Example — What the Folder Looks Like After 3 Lessons

```
feature/feature-debug-lab/src/main/kotlin/.../
└── courses/
    └── termuxexplorer/
        └── lessons/
            ├── TermuxExplorerLessons.kt          ← course index (one entry per lesson)
            ├── lesson_001_pwd/
            │   ├── Lesson.kt                     ← 25 lines: block order + config
            │   ├── Metadata.kt                   ← 15 lines: id, title, tags, difficulty
            │   └── blocks/
            │       ├── WhyBlock.kt               ← 10 lines: one block
            │       ├── ConceptBlock.kt           ← 10 lines
            │       ├── ExampleBlock.kt           ← 10 lines
            │       ├── TipBlock.kt               ← 8 lines
            │       ├── CommandBlock.kt           ← 14 lines
            │       ├── HintBlock.kt              ← 8 lines
            │       └── SummaryBlock.kt           ← 12 lines
            ├── lesson_002_ls/
            │   ├── Lesson.kt
            │   ├── Metadata.kt
            │   └── blocks/
            │       ├── WhyBlock.kt
            │       ├── ConceptBlock.kt
            │       ├── UsageBlock.kt
            │       ├── ExampleBlock.kt           ← contains ExampleBasicBlock + ExampleFlagsBlock
            │       ├── TipBlock.kt
            │       ├── CommandBlock.kt
            │       ├── HintBlock.kt
            │       └── SummaryBlock.kt
            └── lesson_003_cd/
                ├── Lesson.kt
                ├── Metadata.kt
                └── blocks/
                    └── ...
```

No file in this tree exceeds 40 lines. A developer new to the project can find any piece of content without opening more than two files.

---

## How This Scales

| Metric | Single-file lesson | Folder-per-lesson |
|---|---|---|
| 5 blocks | ✅ Easy | ✅ Easy |
| 20 blocks | ⚠️ Getting long | ✅ Unchanged |
| 30 blocks + images + tests | ❌ Unmanageable | ✅ Each concern in its own file |
| 2 developers on same lesson | ❌ Merge conflicts on the one file | ✅ Different block files, no conflict |
| PR review for a content change | ❌ One large diff | ✅ One small file changed |
| Finding where a specific block is | ❌ Ctrl+F through hundreds of lines | ✅ File name tells you immediately |
| Reordering lesson blocks | ❌ Cut/paste inside a large file | ✅ Reorder `include()` calls in Lesson.kt |
| Adding a block to an existing lesson | ❌ Edit and extend the large file | ✅ New file + one line in Lesson.kt |

The registry sees only the final assembled `Lesson` object. The folder structure is invisible to the engine, the ViewModel, and the renderer. Restructuring a lesson's internal folder layout requires zero engine changes.
