# Block System Guide

## What Is a Block?

A block is the smallest unit of learning content. A lesson is an ordered list of blocks. The lesson engine renders them one by one — revealing read-only blocks immediately and pausing at interactive blocks until the student provides a correct answer.

```
Lesson
 ├── Why block         ← rendered immediately
 ├── Concept block     ← rendered immediately
 ├── Example block     ← rendered immediately
 ├── CommandInput      ← PAUSE: student must type a command
 ├── Hint block        ← revealed by FlowAction.ShowHint on failure
 └── Summary block     ← rendered after CommandInput is passed
```

The engine, the ViewModel, and the action area all work generically on blocks. They do not contain any per-block-type logic. All block-specific behavior lives in the block definition and its renderer + validator.

---

## Block Types

Defined in `feature/feature-lesson/.../engine/LessonBlock.kt` as a sealed class hierarchy.

### Read-only blocks (12)

These are rendered and scrolled past. They require no student input and do not affect lesson completion.

| Type | Purpose | Key fields |
|---|---|---|
| `Why` | Why this skill matters | `heading`, `body` |
| `Concept` | Core concept explanation | `title`, `body` |
| `Theory` | Extended theory | `title`, `body` |
| `Usage` | Command syntax reference | `description`, `syntax` |
| `Example` | Worked example with optional output | `code`, `label`, `output` |
| `RealWorld` | Real-world attack/defense scenario | `scenario`, `relevance` |
| `Warning` | Critical warning or safety note | `text` |
| `Tip` | Useful tip or shortcut | `text` |
| `Hint` | Revealed on failure via `FlowAction.ShowHint` | `text` |
| `Output` | Expected command output | `text`, `label`, `format: OutputFormat` |
| `Solution` | Shown after enough failures | `command`, `explanation` |
| `Summary` | Lesson takeaways | `heading`, `points: List<String>` |

### Interactive blocks (5)

These pause the lesson. The engine waits for a correct response before revealing subsequent blocks. Each interactive block extends `LessonBlock.Interactive` and carries `isRequired`, `onSuccess`, `onFailure`, and optionally `hint`.

| Type | Input mechanism | Validator |
|---|---|---|
| `CommandInput` | SSH terminal (single-line, multi-line, or script) | `CommandInputValidator` |
| `MultipleChoice` | Tap one of N options | `MultipleChoiceValidator` |
| `TextQuestion` | Type a short text answer | `TextQuestionValidator` |
| `Challenge` | SSH terminal, free-form, any of N accepted commands | `CommandInputValidator.commandMatchesSpec` |
| `Assessment` | Multi-question mini-test | `LessonEngineViewModel` (internal) |

---

## CommandInput in Detail

`CommandInput` is the most feature-rich block. Key fields:

```kotlin
data class CommandInput(
    val command: String,                    // primary expected command
    val alternateCommands: List<String>,    // any one is also accepted
    val matchStrategy: MatchStrategy,       // PREFIX (default), EXACT, or REGEX
    val expectedOutputContains: List<String>, // stdout must contain all of these
    val mode: CommandInputMode,             // SINGLE_LINE, MULTI_LINE, SCRIPT
    val expectedLines: Int,                 // renderer height hint
    val hint: String,                       // shown in IncorrectBar on failure
)
```

**MatchStrategy values:**

| Value | Behaviour | Example |
|---|---|---|
| `PREFIX` | Input starts with spec (default). Extra flags allowed. | Spec `ls` accepts `ls -la` |
| `EXACT` | Input must match spec character-for-character | Spec `cd /tmp` requires exactly `cd /tmp` |
| `REGEX` | Spec is a Kotlin regex; input must contain a match | Spec `pwd(-P)?` accepts `pwd` and `pwd -P` |

**CommandInputMode values:**

| Value | UI rendered | Validator behaviour |
|---|---|---|
| `SINGLE_LINE` | Single-line terminal prompt (default) | Applies `MatchStrategy` to the whole input |
| `MULTI_LINE` | Taller textarea | Validates each line of input against each line of spec |
| `SCRIPT` | Dark editor with traffic-light dots | Script content match |

---

## The FlowAction System

After every student interaction, the engine applies a `FlowAction`:

| Action | Effect |
|---|---|
| `NextBlock` | Reveal more blocks up to the next interactive one |
| `ShowHint` | Insert the next `Hint` block into the visible list (default on failure) |
| `JumpTo(blockId)` | Jump to a specific block by ID |
| `InsertBlocks(blocks)` | Insert a list of blocks at the current position |
| `MarkComplete` | Mark the lesson as complete and persist it |
| `Retry` | Reset the current block back to `Question` phase |
| `ShowRecommendations` | Future: show remedial content for a failed assessment |

Every interactive block carries `onSuccess: FlowAction` and `onFailure: FlowAction`. Defaults are `NextBlock` and `ShowHint`. The engine calls these; it does not decide what they do.

---

## The Renderer System

### Dispatcher: RenderBlock.kt

```
ui/RenderBlock.kt
```

This file contains a single `when(block)` expression that covers every `LessonBlock` subtype. It is the only file in the UI layer that is aware of all block types simultaneously. It imports nothing else; each case just calls the appropriate renderer.

**The Kotlin `when` expression is exhaustive.** The compiler enforces that every sealed subtype is handled. If a developer adds a new `LessonBlock` subtype and forgets to add it to `RenderBlock.kt`, the build fails with a clear error. This is the block system's safety net.

### Renderer files

Each block type has its own file under `ui/blocks/`:

```
ui/blocks/
├── shared/BlockPrimitives.kt          ← InfoCard, LabelText, CodeBox, CodeLine
├── read/
│   ├── WhyBlockRenderer.kt
│   ├── ConceptBlockRenderer.kt
│   └── ... (12 files, one per read-only type)
└── interactive/
    ├── commandinput/
    │   ├── CommandInputRenderer.kt    ← handles all 3 CommandInputMode variants
    │   └── CommandInputValidator.kt   ← stateless correctness logic
    ├── multiplechoice/
    │   ├── MultipleChoiceRenderer.kt
    │   └── MultipleChoiceValidator.kt
    ├── textquestion/
    │   ├── TextQuestionRenderer.kt
    │   └── TextQuestionValidator.kt
    ├── challenge/ChallengeRenderer.kt
    └── assessment/AssessmentRenderer.kt
```

**Why one file per block?** At 17 block types, one-file-per-type keeps each file under 100 lines and self-contained. At 60+ block types (the target for a full course catalog), a single `BlockRenderers.kt` would be 2000+ lines. Per-file also means git history for a block's renderer is clean and attributable.

### Validators

Validators are `internal object` singletons in the interactive block's package. They contain all correctness logic and nothing else — no Compose, no ViewModel, no coroutines.

The `LessonEngineViewModel` calls validators:
```kotlin
is LessonBlock.MultipleChoice -> {
    val isCorrect = MultipleChoiceValidator.isCorrect(block, choice)
    // ...
}
```

The ViewModel never contains `choice == block.correctIndex`. That logic is the validator's responsibility.

---

## BlockMetadata

Every block inherits `open val metadata: BlockMetadata = BlockMetadata()` from the sealed class. The data class is in `engine/BlockMetadata.kt`:

```kotlin
data class BlockMetadata(
    val title: String? = null,
    val subtitle: String? = null,
    val icon: String? = null,
    val difficulty: Difficulty? = null,
    val estimatedSeconds: Int? = null,
    val tags: List<String> = emptyList(),
)
enum class Difficulty { BEGINNER, INTERMEDIATE, ADVANCED, EXPERT }
```

**No data class needs to change today.** The default is inherited. When a block needs non-default metadata, add one constructor override to that block class only:

```kotlin
data class CommandInput(
    override val id: String,
    // ... existing fields ...
    override val metadata: BlockMetadata = BlockMetadata(),  // add this when needed
) : Interactive()
```

---

## How to Add a New Block Type

### Read-only block (no student input)

**1. Define the block in `engine/LessonBlock.kt`:**

```kotlin
data class SortingBlock(
    override val id: String,
    val items: List<String>,
    val label: String = "Sort these items",
) : LessonBlock()
```

**2. Create the renderer:**

```kotlin
// ui/blocks/read/SortingBlockRenderer.kt
package com.ethicalhacking.feature.lesson.ui.blocks.read

@Composable
internal fun SortingBlockRenderer(block: LessonBlock.SortingBlock) {
    InfoCard {
        LabelText("SORT")
        block.items.forEachIndexed { i, item ->
            Text("${i + 1}. $item", color = TextBody)
        }
    }
}
```

**3. Add one line to `RenderBlock.kt`:**

```kotlin
is LessonBlock.SortingBlock -> SortingBlockRenderer(block)
```

**4. Optionally add a DSL function to `LessonDsl.kt`:**

```kotlin
fun sorting(id: String, vararg items: String, label: String = "Sort these items") {
    blocks += LessonBlock.SortingBlock(id = id, items = items.toList(), label = label)
}
```

Done. The compiler verifies steps 2 and 3 are not missing.

### Interactive block (requires student input)

**1. Define the block in `engine/LessonBlock.kt`:**

```kotlin
data class DragDropBlock(
    override val id: String,
    val prompt: String,
    val items: List<String>,
    val correctOrder: List<Int>,
    override val hint: String = "",
    override val isRequired: Boolean = true,
    override val onSuccess: FlowAction = FlowAction.NextBlock,
    override val onFailure: FlowAction = FlowAction.ShowHint,
) : Interactive() {
    override val requiresChoice: Boolean get() = true
}
```

**2. Create the validator:**

```kotlin
// ui/blocks/interactive/dragdrop/DragDropValidator.kt
internal object DragDropValidator {
    fun isCorrect(block: LessonBlock.DragDropBlock, studentOrder: List<Int>): Boolean =
        studentOrder == block.correctOrder
}
```

**3. Create the renderer:**

```kotlin
// ui/blocks/interactive/dragdrop/DragDropRenderer.kt
@Composable
internal fun DragDropRenderer(
    block: LessonBlock.DragDropBlock,
    uiState: LessonEngineUiState,
    onSelectChoice: (Int) -> Unit,
) { /* composable UI */ }
```

**4. Add to `RenderBlock.kt`:**

```kotlin
is LessonBlock.DragDropBlock -> DragDropRenderer(
    block = block, uiState = uiState, onSelectChoice = onSelectChoice,
)
```

**5. Add to `LessonEngineViewModel.submitAnswer()`:**

```kotlin
is LessonBlock.DragDropBlock -> {
    val order = /* get from state */
    val isCorrect = DragDropValidator.isCorrect(block, order)
    applyInteraction(block.id, BlockInteraction(block.id, order.toString(), "", isCorrect))
}
```

**6. Add DSL function if needed.**

Total files touched: `LessonBlock.kt` (1 addition), `RenderBlock.kt` (1 line), `LessonEngineViewModel.kt` (1 branch). Three new files: validator, renderer, optional DSL.

---

## Invariants the Block System Maintains

1. `LessonBlock.kt` is the single source of truth for what block types exist.
2. `RenderBlock.kt` is the only file that imports all renderer types.
3. Every interactive block's correctness logic lives in a validator object — never inline.
4. `LessonEngineViewModel` has no block-type-specific correctness logic — only validator calls.
5. The compiler catches any new block type that has no renderer before the app ships.
