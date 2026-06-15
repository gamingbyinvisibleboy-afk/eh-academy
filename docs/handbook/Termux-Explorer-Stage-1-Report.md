# Termux Explorer — Stage 1 Validation Report

**10 production lessons, ~85 files, 0 compile errors.**

This report covers findings discovered while authoring the first 10 lessons of the Termux Explorer course. The purpose of Stage 1 was not only to teach Termux — it was to stress-test the platform architecture under real content creation conditions.

---

## 1. Architecture Friction

### 1.1 lesson() DSL signature mismatch with lesson-first workflow

**Finding:** The `lesson()` function requires `id` and `title` as positional parameters:

```kotlin
fun lesson(id: String, title: String, init: LessonScope.() -> Unit): Lesson
```

But when using the lesson-first folder pattern where a `Metadata.kt` file holds all lesson constants, the natural ergonomic form is:

```kotlin
val LESSON_FOO = lesson {
    id    = Metadata.ID
    title = Metadata.TITLE
}
```

This does NOT compile. The `LessonScope` class stores `id` and `title` as `private val` constructor params. Content authors must write:

```kotlin
val LESSON_FOO = lesson(Metadata.ID, Metadata.TITLE) {
    xpReward = Metadata.XP_REWARD
    ...
}
```

**Impact:** Every Lesson.kt created with the intuitive pattern fails to compile. The correct form is non-obvious — `id` and `title` *look* like DSL vars but they are function parameters.

**Recommendation:** Either (a) make `id` and `title` into DSL `var` fields so the lambda-assignment form works, or (b) add `val lesson(metadata: LessonMetadata, init: LessonScope.() -> Unit)` overload so authors can pass the whole Metadata object at once. Option (b) aligns better with the lesson-first workflow.

---

### 1.2 LessonBlock.Example has no format field

**Finding:** `LessonBlock.Output` supports `OutputFormat.TERMINAL` but `LessonBlock.Example` does not. An example showing terminal output (like `ls -la`) is visually identical to `Output`, but authors expect to use `Example` when showing command + output together. Adding `format` to `Example` or adding a dedicated `TerminalExample` subtype would be cleaner.

**Impact:** Minor — can use `Output` instead of `Example` for formatted output, but the semantics differ (Output implies observation, Example implies instruction).

**Recommendation:** Add `val format: OutputFormat = OutputFormat.TERMINAL` to `LessonBlock.Example`. This is additive and non-breaking.

---

### 1.3 LessonRegistry.register() takes vararg or Collection, not List directly

**Finding:** `LessonRegistry.register(TERMUX_EXPLORER_LESSONS)` compiles fine because the `register(lessons: Collection<Lesson>)` overload accepts `List<Lesson>`. No issue in practice, but the API surface has two overloads that do the same thing and the vararg form (`*list.toTypedArray()`) is unnecessary since the Collection overload exists.

**Impact:** None — just API redundancy. No action needed unless the API is externalized.

---

## 2. Authoring Friction

### 2.1 The 5-step workflow works exactly as designed

**Finding:** Creating a lesson followed the Content-Author-Quick-Start.md exactly:

1. Create `lesson_NNN_slug/` folder ✅
2. Add `Metadata.kt` ✅
3. Create blocks in `blocks/` ✅
4. Assemble `Lesson.kt` ✅
5. Register in `TermuxExplorerLessons.kt` ✅

No engine changes. No renderer changes. No navigation changes. The architecture held under 10 consecutive lessons.

### 2.2 Block name collisions across lessons require internal visibility

**Finding:** All block vals (e.g. `WhyBlock`, `CommandBlock`, `SummaryBlock`) use the same names in every lesson. This only works because each block file uses the lesson's own package and `internal` visibility. If `internal` were removed, the names would collide across lessons at the app module level.

**Impact:** None currently — `internal` is correct. But new content authors who omit `internal` will get confusing duplicate symbol errors at app build time, not at the lesson module level. The error message will not clearly identify the cause.

**Recommendation:** Add a check to `Architectural-Rules.md` explicitly requiring `internal` on all block vals. Consider a lint rule or KSP processor to enforce this.

### 2.3 Multiple-file blocks (ExampleBlocks.kt) vs single-file blocks

**Finding:** Lessons with multiple examples (004, 008, 010) needed either multiple `ExampleBlock.kt` files or a single `ExampleBlocks.kt` file holding multiple vals. The `ExampleBlocks.kt` pattern was used and worked cleanly. However, there is no convention for when to split vs combine.

**Recommendation:** Document in `Content-Author-Quick-Start.md`: one file per conceptually distinct block; combine multiple examples of the same type in one file named `ExampleBlocks.kt`, `CommandBlocks.kt`, etc.

### 2.4 The section() DSL adds zero friction

**Finding:** `section("Introduction") { include(WhyBlock); include(ConceptBlock) }` is exactly as readable as it looks. No boilerplate, no registration, no configuration. Sections are completely transparent to the engine.

**Verdict:** Section architecture is production-ready. No changes needed.

---

## 3. UX Friction

### 3.1 Lessons 001, 002, 004, 005 have no CommandInput block

**Finding:** Four lessons are read-only (no interactive command). From a student UX perspective, the lesson ends on a SummaryBlock with no clear completion trigger.

**Impact:** The engine needs a way to mark a read-only lesson as complete without a `CommandInput.isRequired = true` block. Currently unclear whether the engine auto-completes on reaching the last block or requires an explicit `MarkComplete` action.

**Recommendation:** Verify that the `LessonEngineViewModel` auto-marks complete when all non-interactive blocks are rendered and there are no `isRequired` blocks pending. If it does not, add a `LessonBlock.Completion` read-only block (a "tap to finish" button) for read-only lessons.

### 3.2 Lesson 010's ChallengeBlock uses a fixed acceptedCommands list for cd

**Finding:** `ChallengeBlock.acceptedCommands` for lesson 010 lists:
```kotlin
acceptedCommands = listOf("cd", "cd ~", "cd ~/", "cd /data/data/com.termux/files/home")
```
The Termux home path is device-specific. On some devices or configurations it could differ. The `MatchStrategy.PREFIX` approach on `CommandInput` (checking that output contains `/`) is more robust than listing exact commands.

**Impact:** Students on non-standard Termux configurations who navigate home via the correct absolute path may fail validation if their home path differs.

**Recommendation:** Either (a) use `MatchStrategy.REGEX` with pattern `^cd(\s+~.*)?$` to accept any `cd` or `cd ~` variant, or (b) add engine support for `ChallengeBlock` to verify by command output rather than command text.

### 3.3 Lesson 006 CommandBlock: pwd --help output varies by shell

**Finding:** `expectedOutputContains = listOf("pwd")` for `pwd --help` is intentionally minimal. However, some shells (fish, zsh) respond to `--help` differently or return nothing. The check will pass any output containing "pwd" — including the prompt itself if the shell echoes the command.

**Impact:** Low risk given that Termux defaults to bash. The check is already intentionally permissive.

**Recommendation:** Document in `Scalability-Architecture.md` that `--help` commands use `expectedOutputContains = emptyList()` or minimal substring checks to accommodate shell variation.

---

## 4. Engine Limitations Discovered

### 4.1 No built-in output-based validation for ChallengeBlock

`ChallengeBlock` validates by checking if the student's typed command matches one of `acceptedCommands`. It cannot validate by output. For `cd` specifically, the correct validation would be: "after the command runs, does `pwd` return the home directory?" The engine has no mechanism for post-command state verification.

**Workaround used:** Accept multiple known-correct command forms.

**Recommendation (future):** Add `verifyAfter: CommandSpec?` to `ChallengeBlock` — a command to run after the student's answer to validate the resulting state.

### 4.2 No sequenced multi-command block

Lesson 010 ideally should verify: `cd /tmp` → confirm `pwd` returns `/tmp` → then `cd ~` → confirm `pwd` returns home. This requires running two commands in sequence and verifying state between them. `CommandInput` with `MULTI_LINE` mode can accept multiple commands in one block, but `expectedOutputContains` checks all output together, not per-command output.

**Recommendation (future):** Add `LessonBlock.CommandSequence` — an ordered list of `CommandSpec` entries where each step has its own `expectedOutputContains`. This unlocks navigation lessons that verify each step independently.

### 4.3 Warning and RealWorld blocks have no acknowledged/read state

`LessonBlock.Warning` and `LessonBlock.RealWorld` are read-only. There is no mechanism for the student to confirm they have read/acknowledged these blocks. For high-stakes safety content (lesson 005's dangerous command list), an acknowledgment tap would increase engagement and confirm comprehension.

**Recommendation (future):** Add `LessonBlock.Acknowledgment` — a read-only block with a required tap to proceed. Engine support: when an `Acknowledgment` block is the current block, show a "Got it" button; advance to `NextBlock` on tap. No SSH needed.

---

## 5. Recommended Improvements (Priority Order)

| Priority | Item | Effort |
|---|---|---|
| P1 | Fix `lesson()` DSL to support lambda-style `id`/`title` assignment or Metadata overload | Small |
| P1 | Add `format: OutputFormat` parameter to `LessonBlock.Example` | Tiny |
| P2 | Verify engine auto-completes read-only lessons; add `LessonBlock.Completion` if not | Small–Medium |
| P2 | Add `LessonBlock.Acknowledgment` for safety content | Small |
| P3 | Add regex/output-based validation for `ChallengeBlock` | Medium |
| P3 | Add `LessonBlock.CommandSequence` for multi-step navigation verification | Medium |
| P4 | Add KSP lint rule enforcing `internal` on block vals | Medium |

---

## 6. Platform Verdict

The lesson-first architecture survived 10 production lessons without any engine changes, renderer changes, or navigation changes. Every piece of friction found in this report is:

- Either a **DSL ergonomics issue** (P1 items) that does not prevent authoring
- Or a **future capability gap** (P2–P4 items) that does not block current content

The architecture is ready to scale to the full Termux Explorer course (30+ lessons) and beyond.
