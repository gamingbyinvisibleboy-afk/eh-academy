# How The Engine Works

This page explains how a lesson goes from data to a running interactive experience on screen. You do not need to understand this to author lessons, but it is essential reading before modifying rendering or block behavior.

---

## Core principle

> Content creates data. Engine renders data.

A lesson is a Kotlin data structure — an ordered list of blocks. The engine does not know what the blocks mean in terms of topic, course, or learning objective. It only knows how to render each block type and how to advance through the sequence.

Content authors and engine developers work in completely separate layers. Adding 500 lessons does not require a single engine change.

---

## The rendering pipeline

```
Lesson (data)
    │
    │  List<LessonBlock>
    ▼
LessonEngineScreen
    │
    │  renders current block
    ▼
RenderBlock (dispatcher)
    │
    │  when (block) { ... }
    ▼
Individual block renderers
    │  ConceptBlockRenderer
    │  CommandInputBlockRenderer
    │  MultipleChoiceBlockRenderer
    │  SummaryBlockRenderer
    │  ...
    ▼
Student sees the block on screen
```

`LessonEngineScreen` drives the top-level layout: TopAppBar, scrollable block list, and a pinned ActionArea at the bottom. It does not know what kind of block it is displaying.

`RenderBlock` is a single `when(block)` dispatcher. It receives one `LessonBlock` and delegates to the correct renderer composable.

Each renderer knows only how to display one block type. A `ConceptBlockRenderer` knows nothing about `CommandInput`. A `SummaryBlockRenderer` knows nothing about `MultipleChoice`.

---

## How the engine advances through blocks

The engine maintains state:

```
currentBlockIndex  ← which block is active
phase              ← IDLE / WAITING / CORRECT / INCORRECT / COMPLETE
interactions       ← student's answers so far
```

For read-only blocks (`Why`, `Concept`, `Theory`, etc.): the block renders and the lesson advances automatically to the next block.

For interactive blocks (`CommandInput`, `TextQuestion`, `MultipleChoice`): the engine waits. The ActionArea shows a context-sensitive button:

| Block phase | Button shown |
|---|---|
| Waiting for SSH command | **Run** |
| Waiting for text or choice | **Check** |
| Last answer was correct | **Continue** |
| Last answer was incorrect | **Try Again** |
| All required blocks complete | **Complete** |

When the student submits a correct answer, the block's `onSuccess: FlowAction` fires. When incorrect, `onFailure: FlowAction` fires.

---

## FlowAction

`FlowAction` is the signal a block sends to the engine when the student interacts with it:

| FlowAction | What happens |
|---|---|
| `NextBlock` | Advance to the next block (default for success) |
| `ShowHint` | Reveal the nearest `Hint` block (default for failure) |
| `MarkComplete` | Mark the lesson complete immediately |
| `ShowRecommendations` | Show recommended lessons (used by Assessment on fail) |
| `JumpTo(blockId)` | Jump to a specific block by ID |
| `RepeatBlock` | Re-show the current block |

The engine reads `FlowAction` generically. Adding a new block type with custom flow does not require engine changes — the block declares its `onSuccess` and `onFailure`, and the engine executes them.

---

## How CommandInput works

`CommandInput` is the most complex block type because it requires an active SSH connection.

```
Student types command
    │
    ▼
ActionArea "Run" button
    │
    ▼
LessonEngineViewModel.onCommandExecuted(input)
    │
    ├── Send command over SSH via GlobalConnectionViewModel
    │
    ▼
SSH output received
    │
    ├── Check: does input start with / match / regex CommandInput.command?
    ├── Check: does output contain all strings in expectedOutputContains?
    │
    ├── Yes → onSuccess FlowAction
    └── No  → onFailure FlowAction
```

`requiresSsh = true` on `CommandInput` causes the engine to show "Connect to SSH" if there is no active connection, instead of showing the command input field.

---

## How to add a new block type

**Read-only block (no student input required):**

1. Add a `data class` to `LessonBlock.kt`:
   ```kotlin
   data class Diagram(
       override val id: String,
       val title: String,
       val assetPath: String,
   ) : LessonBlock()
   ```
2. Add one case to the `when(block)` in `BlockRenderers.kt`:
   ```kotlin
   is LessonBlock.Diagram -> DiagramBlockRenderer(block)
   ```
3. Create `DiagramBlockRenderer.kt` in `ui/blocks/read/`

That is everything. The engine, ActionArea, ViewModel, and all other blocks need no changes.

**Interactive block (requires student input):**

1. Add a `data class` extending `LessonBlock.Interactive` to `LessonBlock.kt`
   - Override: `id`, `isRequired`, `onSuccess`, `onFailure`
   - Set `requiresSsh = true` if it needs an SSH connection
   - Set `requiresChoice = true` if it uses `selectedChoice` instead of `inputText`
2. Add one case to `BlockRenderers.kt`
3. Create a renderer composable
4. Add one branch to `LessonEngineViewModel.submitAnswer()` or `onCommandExecuted()` for validation logic

The engine's ActionArea, completion logic, and progress tracking need no changes.

---

## The ViewModel

`LessonEngineViewModel` holds all mutable lesson state:

```
lessonId           → which lesson is loaded
lesson             → the full Lesson object from LessonRegistry
currentBlockIndex  → which block the student is on
phase              → current BlockPhase
inputText          → what the student has typed
selectedChoice     → which option the student selected (MultipleChoice)
interactions       → history of all block interactions
connectionState    → current SSH connection state
```

The ViewModel reads the lesson from `LessonRegistry.find(lessonId)` — it does not receive the lesson as a parameter. This means lesson navigation only requires passing an ID string.

---

## What content authors do not control

Content authors define the data. They do not control:

- How blocks are visually rendered (colours, fonts, layout)
- How the ActionArea behaves
- How progress is saved
- How XP and achievements are awarded
- How SSH connection state is managed

All of that is owned by the engine. If you want to change how a block type looks, you change its renderer composable. If you want to change lesson flow logic, you change the ViewModel or FlowAction handling.

You never need to change block data classes to modify rendering.

---

## Engine boundary

The engine's boundary is `LessonRegistry.find(lessonId)`.

Everything inside that boundary is the engine's responsibility. Everything that produces a `Lesson` object is the content's responsibility. The two sides meet at that single call, and nothing else.
