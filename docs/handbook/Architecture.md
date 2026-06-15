# EH Academy — System Architecture

## Mental Model

The system is built on one rule:

> **Implement it. Register it. The system handles the rest.**

A developer who adds a new course, block type, or terminal backend does not touch navigation files, documentation, home screens, or search indexes. They implement the feature, drop it into the correct registry, and it appears everywhere the system already knows to look.

---

## The Five Layers

```
┌──────────────────────────────────────────────────────────────┐
│  ENGINE LAYER                                                │
│  Defines learning primitives: LessonBlock, Lesson, FlowAction│
│  Location: feature/feature-lesson/.../engine/                │
├──────────────────────────────────────────────────────────────┤
│  REGISTRY LAYER                                              │
│  Tracks what exists at runtime: CourseRegistry,              │
│  TerminalConnectionRegistry                                  │
│  Location: core/core-registry/, core/core-terminal/          │
├──────────────────────────────────────────────────────────────┤
│  RENDERER LAYER                                              │
│  Maps block types to UI: RenderBlock dispatcher,             │
│  per-type renderer composables, validators                   │
│  Location: feature/feature-lesson/.../ui/                    │
├──────────────────────────────────────────────────────────────┤
│  APPLICATION LAYER                                           │
│  Wires everything together at startup                        │
│  Location: app/                                              │
├──────────────────────────────────────────────────────────────┤
│  AUTOMATION LAYER  [planned]                                 │
│  Build-time doc and catalog generation from registry data    │
│  Location: build-logic/, docs/generated/                     │
└──────────────────────────────────────────────────────────────┘
```

---

## Layer 1 — Engine Layer

**Location:** `feature/feature-lesson/src/main/kotlin/com/ethicalhacking/feature/lesson/engine/`

The engine defines the vocabulary of the learning system. Nothing in this layer knows about UI or navigation.

| File | Purpose |
|---|---|
| `LessonBlock.kt` | Sealed class — every possible content unit |
| `Lesson.kt` | An ordered list of blocks with metadata |
| `FlowAction.kt` | What happens after a student interaction |
| `BlockMetadata.kt` | Optional tagging: difficulty, time, icon, tags |
| `LessonDsl.kt` | Author-facing builder DSL (`lesson { }`) |
| `LessonEngineViewModel.kt` | State machine: drives block reveal and flow |

**Key invariant:** Adding a new block type requires editing only `LessonBlock.kt`. Every other file that needs to handle the new type will fail to compile until it is updated — the Kotlin `when` exhaustiveness check is the enforcement mechanism.

---

## Layer 2 — Registry Layer

**Location:** `core/core-registry/`, `core/core-terminal/`, `core/core-navigation/`

Registries are the system's discovery mechanism. They are plain Kotlin `object`s. Nothing in the system hardcodes a list of courses or terminal types — it asks the registry.

### CourseRegistry

```kotlin
// core/core-registry/.../CourseRegistry.kt
object CourseRegistry {
    fun register(vararg entries: CourseEntry)
    val all: List<CourseEntry>
    fun findById(id: String): CourseEntry?
    fun search(query: String): List<CourseEntry>
}
```

**Who consumes it:** `HomeScreen`, `PathScreen`, `SearchIndex`, `AppNavGraph`.  
**Who populates it:** `EthicalHackingApplication.onCreate()` via the `courseEntries` list in `AppNavGraph.kt`.

### TerminalConnectionRegistry

```kotlin
// core/core-terminal/.../TerminalConnectionFactory.kt
object TerminalConnectionRegistry {
    fun register(vararg f: TerminalConnectionFactory)
    fun create(config: ConnectionConfig): TerminalConnection
    fun supportedTypes(): List<ConnectionType>
}
```

**Who consumes it:** `TerminalSessionManager`.  
**Who populates it:** `EthicalHackingApplication.onCreate()` — one `register()` call per backend type.

### CourseEntry (the registration contract)

```kotlin
// core/core-navigation/.../CourseEntry.kt
interface CourseEntry {
    val id: String
    val title: String
    val subtitle: String
    val icon: String
    val route: String
    val color: Long
    fun registerRoutes(builder: NavGraphBuilder, nav: NavController)
}
```

Every course is a class that implements this interface. The interface IS the registration contract: implement it, and the system immediately knows the course's identity, routing, and display data.

---

## Layer 3 — Renderer Layer

**Location:** `feature/feature-lesson/src/main/kotlin/com/ethicalhacking/feature/lesson/ui/`

The renderer layer translates engine data into Compose UI. It is organized in a mirror of the engine layer.

```
ui/
├── RenderBlock.kt                          ← dispatcher (one line per block type)
├── LessonEngineScreen.kt                   ← top-level screen
├── LessonColors.kt                         ← shared color palette
└── blocks/
    ├── shared/
    │   └── BlockPrimitives.kt              ← InfoCard, LabelText, CodeBox, CodeLine
    ├── read/
    │   ├── WhyBlockRenderer.kt
    │   ├── ConceptBlockRenderer.kt
    │   └── ...                             ← one file per read-only block type
    └── interactive/
        ├── commandinput/
        │   ├── CommandInputRenderer.kt     ← handles SINGLE_LINE, MULTI_LINE, SCRIPT
        │   └── CommandInputValidator.kt    ← stateless validation object
        ├── multiplechoice/
        │   ├── MultipleChoiceRenderer.kt
        │   └── MultipleChoiceValidator.kt
        ├── textquestion/
        │   ├── TextQuestionRenderer.kt
        │   └── TextQuestionValidator.kt
        ├── challenge/ChallengeRenderer.kt
        └── assessment/AssessmentRenderer.kt
```

**`RenderBlock.kt` as the compile-time block registry:** This file contains an exhaustive `when(block)` expression covering all 17 block types. The Kotlin compiler requires every sealed subtype to be handled. Adding a new `LessonBlock` subtype causes a compile error in `RenderBlock.kt` until it is addressed — this is intentional, not a side effect.

---

## Layer 4 — Application Layer

**Location:** `app/`

The application layer is the only place where all modules are visible simultaneously. Its job is to wire registries at startup and define navigation.

### Startup wiring (`EthicalHackingApplication.kt`)

```kotlin
override fun onCreate() {
    CourseRegistry.register(*courseEntries.toTypedArray())
    TerminalConnectionRegistry.register(SshConnectionFactory())
    // ...
}
```

### Course list (`AppNavGraph.kt`)

```kotlin
val courseEntries: List<CourseEntry> = listOf(
    PentestEntry(),
    ReconEntry(),
    NetworkEntry(),
    // add new courses here
)
```

This is the **only** file a developer touches when adding a new course. The entry in this list is the single source of truth for the course's existence in the running application.

### Navigation registration

```kotlin
courseEntries.forEach { course ->
    course.registerRoutes(this, navController)
}
```

Each `CourseEntry` registers its own routes. The nav graph itself does not enumerate routes — it delegates to entries.

---

## Layer 5 — Automation Layer (planned)

The automation layer does not exist yet. It is the natural next step: a Gradle task that reads registry metadata at build time and generates human-readable documents — block catalogs, course lists, API references — from the code rather than from manually-maintained files.

**Target architecture:**

```
./gradlew generateDocs
   ↓
DocGenerator reads:
  - CourseRegistry entries  → docs/generated/courses.md
  - LessonBlock subtypes    → docs/generated/blocks.md
  - BlockMetadata values    → docs/generated/metadata-catalog.md
```

**Why it matters:** When this layer is built, documentation becomes a build artifact, not a maintenance task. The rule becomes: if a block is in `LessonBlock.kt` and has a renderer, it is automatically documented. No human step required.

---

## How the Layers Connect: Full Trace

**Adding a new course:**

```
Developer creates ReconEntry implements CourseEntry
    → adds ReconEntry() to courseEntries in AppNavGraph.kt
    → Application.onCreate() calls CourseRegistry.register(...)
    → HomeScreen reads CourseRegistry.all → course appears in grid
    → PathScreen reads CourseRegistry.all → course appears in path
    → SearchIndex reads CourseRegistry.all → course is searchable
    → courseEntries.forEach { course.registerRoutes(...) } → navigation works
```

**Adding a new block type:**

```
Developer adds SortingBlock to LessonBlock.kt
    → Kotlin compiler fails on RenderBlock.kt: when() is not exhaustive
    → Developer creates SortingBlockRenderer.kt in ui/blocks/read/
    → Developer adds one line to RenderBlock.kt
    → Compiler passes
    → Block is immediately available in any lesson via LessonDsl
    → BlockMetadata.difficulty, .tags etc. already work (inherited from base)
```

**Adding a new terminal backend:**

```
Developer implements DockerConnectionFactory : TerminalConnectionFactory
    → Developer adds DOCKER to ConnectionType enum
    → Developer adds ConnectionConfig.Docker subclass
    → Developer calls TerminalConnectionRegistry.register(DockerConnectionFactory())
        in Application.onCreate()
    → TerminalSessionManager now creates Docker connections automatically
    → No other code needs to change
```

---

## Architecture Constraints

These are not guidelines. Violating them creates maintenance debt that grows with lesson count.

1. **The engine layer has no UI imports.** `engine/` files import nothing from Compose or Android UI packages.

2. **The renderer layer has no validation logic.** Validators live in `blocks/interactive/<type>/`. Renderers call validators; they do not implement the logic.

3. **`LessonEngineViewModel` has no block-type validation logic.** It calls validators. It does not evaluate correctness directly.

4. **`RenderBlock.kt` is the only file that imports all renderer types.** Feature screens and individual renderers are never aware of other block types.

5. **Registration happens at one point.** Course registration = `courseEntries` list. Terminal backend registration = `Application.onCreate()`. There is no other mechanism.
