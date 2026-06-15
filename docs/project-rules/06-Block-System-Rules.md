# Block System Rules

## What a Block Is

A block is the smallest unit of lesson content. Every lesson is an ordered `List<LessonBlock>`.

The engine renders blocks in order. Interactive blocks pause rendering and wait for student input before advancing.

---

## The Two Categories

**Read-only blocks** — display information, advance automatically:
`Why` `Concept` `Theory` `Usage` `Example` `RealWorld` `Warning` `Tip` `Hint` `Output` `Solution` `Summary`

**Interactive blocks** — require student input, drive lesson flow:
`CommandInput` `TextQuestion` `MultipleChoice` `Challenge` `Assessment`

---

## Block File Rules

Every block is a `val` in its own `.kt` file inside the lesson's `blocks/` folder.

```kotlin
// blocks/WhyBlock.kt
internal val WhyBlock = LessonBlock.Why(
    id      = "tx03_why",
    heading = "Why start with pwd?",
    body    = "Before you do anything in a terminal...",
)
```

Rules:
- One block per file
- File name matches the `val` name (`WhyBlock.kt` → `val WhyBlock`)
- `id` is unique within the lesson, stable across releases
- The `internal` modifier keeps it package-private

---

## Renderer Safety (Rule 9)

`RenderBlock` in `BlockRenderers.kt` is a `when(block)` expression that must cover all `LessonBlock` subtypes.

Kotlin's sealed class exhaustiveness check enforces this at compile time.

**Adding a new block type requires adding a renderer case.** The build will fail without it.

```kotlin
// In BlockRenderers.kt — must handle every LessonBlock subtype
@Composable
fun RenderBlock(block: LessonBlock, ...) = when (block) {
    is LessonBlock.Why           -> WhyBlockRenderer(block)
    is LessonBlock.Concept       -> ConceptBlockRenderer(block)
    // ...every type must appear here
}
```

---

## How to Add a Read-Only Block Type

1. Add a `data class` extending `LessonBlock` in `LessonBlock.kt`
2. Add one case to `RenderBlock` in `BlockRenderers.kt`
3. Create the renderer composable in `blocks/read/`
4. Add the type name to `KNOWN_BLOCK_TYPES` in `parse_registry.py`

That is all. No engine changes, no ViewModel changes.

---

## How to Add an Interactive Block Type

1. Add a `data class` extending `LessonBlock.Interactive` in `LessonBlock.kt`
   - Override: `id`, `isRequired`, `onSuccess`, `onFailure`
   - Set `requiresSsh = true` if it needs SSH
   - Set `requiresChoice = true` if it uses `selectedChoice`
2. Add one case to `RenderBlock` in `BlockRenderers.kt`
3. Create the renderer composable in `blocks/interactive/`
4. Add one branch in `LessonEngineViewModel.submitAnswer()` or `onCommandExecuted()`
5. Add the type name to `KNOWN_BLOCK_TYPES` in `parse_registry.py`

The engine, `ActionArea`, and completion logic need no changes.

---

## Block ID Rules

Block IDs follow the lesson prefix convention:

```
lesson_003_first_command → prefix: tx03
    tx03_why
    tx03_concept
    tx03_example
    tx03_cmd
    tx03_hint
    tx03_summary
```

Block IDs are used in:
- User progress records
- Analytics events
- Stable IDs (`LESSON.TX_FIRST_COMMAND_PWD.BLOCK.TX03_CMD`)

Do not change block IDs after a lesson is published.

---

## Output Format Selection

`LessonBlock.Output` has five formats. Choose the right one:

| Format | Use When |
|---|---|
| `TERMINAL` | Shell output, general command results |
| `TREE` | Directory listings, `find` output, file hierarchies |
| `TABLE` | Aligned columns (`ps aux`, `netstat`, `ls -la`) |
| `CODE` | Programming language output, scripts |
| `NETWORK` | IP addresses, ports, `nmap` output |

Default is `TERMINAL`. Use the correct format so the color and visual treatment match student expectations.

---

## CommandInput Match Strategy

`CommandInput` has three match strategies. Choose the right one:

| Strategy | Use When |
|---|---|
| `PREFIX` | The command must start correctly; extra flags allowed (default) |
| `EXACT` | The command must match character-for-character |
| `REGEX` | The command matches a pattern (e.g., either `pwd` or `pwd -P`) |

Default is `PREFIX`. This is correct for most commands.

Use `EXACT` only when a specific flag order matters. Use `REGEX` for commands with optional variants.

---

## Interactive Block Flow Actions

```kotlin
onSuccess = FlowAction.NextBlock         // advance to next block
onSuccess = FlowAction.MarkComplete      // mark lesson complete
onSuccess = FlowAction.ShowSolution      // reveal solution block
onFailure = FlowAction.ShowHint          // reveal hint block
onFailure = FlowAction.ShowRecommendations // suggest related lessons
```

For most blocks: `onSuccess = FlowAction.NextBlock`, `onFailure = FlowAction.ShowHint`.
