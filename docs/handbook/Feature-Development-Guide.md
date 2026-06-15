# Feature Development Guide

This is the workflow reference for adding new features to EH Academy. Every category of extension follows the same three-step pattern: **implement → register → build**. The specific files differ per category; the pattern does not.

---

## The Universal Rule

> To add anything new: implement it, register it, build. Do not update documentation, home screens, navigation, or search indexes manually. The system reads from registries.

---

## Category 1: Adding a New Course

A course is a feature module with a screen, a ViewModel, and a `CourseEntry`. The entry is the registration contract.

### Step 1 — Create the module

Create `feature/feature-<name>/` following the pattern of any existing feature module (`feature/feature-recon/` is the simplest example). Apply convention plugins in `build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.eh.android.library)
    alias(libs.plugins.eh.android.compose)
    alias(libs.plugins.eh.android.hilt)
}
```

### Step 2 — Create the screen

`<Name>Screen.kt` — a Composable that accepts `onBack: () -> Unit` and builds the course UI.

### Step 3 — Implement CourseEntry

```kotlin
// feature/feature-<name>/src/.../NameEntry.kt
class NameEntry : CourseEntry {
    override val id       = "name"            // unique, stable — used in progress tracking
    override val title    = "Course Title"
    override val subtitle = "One-line description"
    override val icon     = "🔧"              // single emoji
    override val route    = "course/name"     // unique route string
    override val color    = 0xFF00FF88L       // ARGB hex

    override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {
        builder.composable(route) {
            NameScreen(onBack = { nav.popBackStack() })
        }
    }
}
```

If the course has nested screens (lesson list → lesson detail), `registerRoutes` registers all of them. The nav graph does not need to know about them.

### Step 4 — Add to courseEntries

Open `app/src/main/kotlin/com/ethicalhacking/app/navigation/AppNavGraph.kt` and add one line:

```kotlin
val courseEntries: List<CourseEntry> = listOf(
    PentestEntry(),
    ReconEntry(),
    NameEntry(),   // ← add this
    // ...
)
```

**This is the only file that changes in the app module.** No other changes are needed.

### What happens automatically:
- `EthicalHackingApplication.onCreate()` registers the entry in `CourseRegistry`
- `HomeScreen` displays it in the course grid
- `PathScreen` includes it in the learning path
- `SearchIndex` makes it searchable by title and subtitle
- Navigation to the course works via `course.route`

---

## Category 2: Adding a New Lesson to an Existing Course

Lessons are pure Kotlin data — no UI files, no navigation changes, no engine changes.

The lesson-first architecture means every lesson lives in its own folder. A lesson folder is complete and self-contained. See [Lesson-Structure-Guide.md](Lesson-Structure-Guide.md) for the full reference.

### Step 1 — Create the lesson folder

```
courses/<course-slug>/lessons/
└── lesson_NNN_<slug>/        ← NNN is zero-padded: 001, 002, 047
    ├── Metadata.kt
    ├── Lesson.kt
    └── blocks/               ← or sections/ for large lessons (15+ blocks)
        ├── WhyBlock.kt
        ├── ConceptBlock.kt
        └── CommandBlock.kt
```

The lesson number determines curriculum order. The slug is for human navigation.

### Step 2 — Write Metadata.kt

```kotlin
// lesson_047_nmap/Metadata.kt
package com.ethicalhacking.content.linux.courses.linuxfundamentals.lessons.lesson_047_nmap

import com.ethicalhacking.feature.lesson.engine.Difficulty

internal object Metadata {
    const val ID                = "linux_nmap_scan"  // stable forever — never change after shipping
    const val COURSE_ID         = "linux-fundamentals"
    const val TITLE             = "Host Discovery with Nmap"
    const val XP_REWARD         = 20
    const val ESTIMATED_MINUTES = 5
    val DIFFICULTY              = Difficulty.BEGINNER
    val TAGS                    = listOf("nmap", "recon", "network")
    val PREREQUISITES           = listOf("linux_ping")  // lesson IDs that must be done first
    const val STAGE             = "network-recon"
}
```

### Step 3 — Write block files

One `.kt` file per block (or per closely related group). All block vals are `internal`.

```kotlin
// blocks/WhyBlock.kt
internal val WhyBlock = LessonBlock.Why(
    id      = "nmap_why",
    heading = "Why this matters",
    body    = "Before exploiting a target, you must know which hosts are alive.",
)

// blocks/CommandBlock.kt
internal val CommandBlock = LessonBlock.CommandInput(
    id        = "nmap_cmd",
    prompt    = "Scan the local subnet.",
    command   = "nmap 192.168.1.0/24",
    hint      = "Type: nmap 192.168.1.0/24",
    isRequired = true,
    onSuccess  = FlowAction.NextBlock,
    onFailure  = FlowAction.ShowHint,
)
```

### Step 4 — Assemble Lesson.kt

`Lesson.kt` contains block order and metadata only. No content strings.

```kotlin
// lesson_047_nmap/Lesson.kt
val LESSON_NMAP = lesson(Metadata.ID, Metadata.TITLE) {
    xpReward         = Metadata.XP_REWARD
    estimatedMinutes = Metadata.ESTIMATED_MINUTES
    tags             = Metadata.TAGS
    courseId         = Metadata.COURSE_ID
    stage            = Metadata.STAGE
    difficulty       = Metadata.DIFFICULTY
    prerequisites    = Metadata.PREREQUISITES

    include(WhyBlock)
    include(ConceptBlock)
    include(UsageBlock)
    include(CommandBlock)
    include(SummaryBlock)
}
```

### Step 5 — Register in the course index

Open the course's lesson index (e.g. `LinuxFundamentalsLessons.kt`) and add one line:

```kotlin
val LINUX_FUNDAMENTALS_LESSONS: List<Lesson> = listOf(
    LESSON_INTRO,
    LESSON_PWD,
    LESSON_LS,
    LESSON_NMAP,   // ← add this
)
```

**This is the only file that changes when a lesson is added to a course.** No engine changes. No navigation changes. No renderer changes. No documentation updates.

### What should NOT change when adding a lesson

| File | Should change? |
|---|---|
| `LessonEngineViewModel.kt` | No |
| `RenderBlock.kt` | No |
| Any renderer in `ui/blocks/` | No |
| `AppNavGraph.kt` | No |
| Any other lesson's files | No |
| `docs/handbook/` files | No |

---

## Category 3: Adding a New Terminal Backend

A terminal backend is a connection type: SSH today, Docker or cloud lab tomorrow.

### Step 1 — Extend the connection type enum

```kotlin
// core/core-terminal/.../ConnectionType.kt
enum class ConnectionType { SSH, DOCKER, CLOUDLAB }   // add your type
```

### Step 2 — Add a ConnectionConfig subclass

```kotlin
// core/core-terminal/.../ConnectionConfig.kt
sealed class ConnectionConfig {
    abstract val type: ConnectionType
    data class Ssh(...)    : ConnectionConfig()
    data class Docker(...) : ConnectionConfig()   // add your subclass
}
```

### Step 3 — Implement TerminalConnectionFactory

```kotlin
class DockerConnectionFactory : TerminalConnectionFactory {
    override val supportedType = ConnectionType.DOCKER
    override fun create(config: ConnectionConfig): TerminalConnection {
        config as ConnectionConfig.Docker
        return DockerConnection(config)
    }
}
```

Implement `TerminalConnection` (the SSH implementation is the reference).

### Step 4 — Register at startup

```kotlin
// EthicalHackingApplication.onCreate()
TerminalConnectionRegistry.register(
    SshConnectionFactory(),
    DockerConnectionFactory(),   // add this
)
```

**Nothing else changes.** `TerminalSessionManager.getOrConnect()` already dispatches via the registry.

---

## Category 4: Adding a New Block Type

See the full workflow in `Block-System-Guide.md`. Short version:

1. Add subclass to `LessonBlock.kt`
2. Create renderer in `ui/blocks/read/` or `ui/blocks/interactive/<name>/`
3. Add one line to `RenderBlock.kt`
4. Optionally add a DSL function to `LessonDsl.kt`
5. Optionally create a validator in `ui/blocks/interactive/<name>/`

The compiler guides you. Step 2 and 3 are required — the compiler will not let you forget them.

---

## Category 5: Adding an Extension System

Extension systems (voice narration, animations, AI tutors, achievements, certifications) attach to the platform without modifying the lesson engine. Every extension system follows the same four-step pattern.

### The pattern

```
Interface → Registry → Metadata → Implementation
```

1. **Interface** — defines what the system does, lives in `core-common` or `feature-lesson`
2. **Registry** — holds registered implementations, lives in `core-registry`
3. **Metadata** — carries the opt-in data per lesson or block, added to `LessonMetadata` or `BlockMetadata`
4. **Implementation** — the concrete system, lives in its own module

The engine calls the interface. It never calls the implementation directly. If no implementation is registered, the engine renders default behavior. The platform continues to function.

### Example: adding a voice narration system

**Step 1 — Define the interface** (in `core-common` or `feature-lesson/engine/`)

```kotlin
interface VoiceProvider {
    fun getNarration(blockId: String, lessonId: String): NarrationClip?
}

data class NarrationClip(
    val audioUrl: String,
    val durationMs: Int,
    val transcript: String = "",
)
```

**Step 2 — Create the registry** (in `core-registry/`)

```kotlin
object VoiceRegistry {
    private var _provider: VoiceProvider? = null

    fun register(provider: VoiceProvider) { _provider = provider }
    fun active(): VoiceProvider? = _provider
}
```

**Step 3 — Add metadata opt-in** (in `BlockMetadata` or `LessonMetadata`)

```kotlin
// BlockMetadata.kt
data class BlockMetadata(
    // ... existing fields ...
    val voiceKey: String? = null,   // ← non-null means this block has narration
)
```

**Step 4 — Create the implementation** (in its own module, e.g. `feature-voice/`)

```kotlin
class ElevenLabsVoiceProvider(private val apiKey: String) : VoiceProvider {
    override fun getNarration(blockId: String, lessonId: String): NarrationClip? {
        // fetch or cache narration for this block
    }
}
```

**Registration at startup:**

```kotlin
VoiceRegistry.register(ElevenLabsVoiceProvider(BuildConfig.VOICE_API_KEY))
```

**Engine usage** (in a block renderer):

```kotlin
val narration = VoiceRegistry.active()?.getNarration(block.id, lessonId)
if (narration != null) {
    AudioPlayer.play(narration.audioUrl)
}
// No provider registered → nothing plays → lesson renders normally
```

### Extension systems checklist

- [ ] Interface defined in `core-common` or `feature-lesson`
- [ ] Registry implemented in `core-registry` following the `CourseRegistry` / `LessonRegistry` pattern
- [ ] Metadata field added with a `null` default (existing lessons opt out by default)
- [ ] Implementation in its own module; imports only the interface, not the engine
- [ ] Engine code queries the registry; it never imports the implementation module
- [ ] Platform compiles and runs correctly with the implementation module absent

---

## Category 6: Creating a Content Module

When the platform grows to 100+ lessons across multiple topic areas, each topic area becomes its own Gradle module — a **content module**. Content modules follow the naming convention `content-<topic>`.

A content module is the full owner of one or more courses. It is independent: a developer working on Linux content never rebuilds Security content.

### When to create a content module

Create a new content module when:
- A new major topic area is being developed (Linux Fundamentals, Web Security, Cloud)
- A separate content team will own it
- It will eventually contain 30+ lessons

Do not create a content module for every course. Group related courses within one content module.

### Step 1 — Create the Gradle module

```
content/content-linux/
├── build.gradle.kts
└── src/main/kotlin/com/ethicalhacking/content/linux/
    ├── LinuxFundamentalsEntry.kt    ← CourseEntry implementation
    └── courses/
        └── linux-fundamentals/
            └── lessons/
                ├── LinuxFundamentalsLessons.kt
                └── lesson_001_intro/
                    ├── Metadata.kt
                    ├── Lesson.kt
                    └── blocks/
```

**`build.gradle.kts`** — applies the lesson content convention:

```kotlin
plugins {
    alias(libs.plugins.eh.android.library)
    alias(libs.plugins.eh.android.compose)
    alias(libs.plugins.eh.android.hilt)
}

android {
    namespace = "com.ethicalhacking.content.linux"
}

dependencies {
    implementation(project(":feature:feature-lesson"))
    implementation(project(":core:core-navigation"))
    implementation(project(":core:core-registry"))
}
```

### Step 2 — Implement CourseEntry

```kotlin
class LinuxFundamentalsEntry : CourseEntry {
    override val id       = "linux-fundamentals"
    override val title    = "Linux Fundamentals"
    override val subtitle = "Master the command line"
    override val icon     = "🐧"
    override val route    = "course/linux-fundamentals"
    override val color    = 0xFF4CAF50L

    override val metadata = CourseMetadata(
        description    = "Essential Linux skills for security professionals.",
        stages         = listOf("foundations", "file-system", "processes", "networking"),
        estimatedHours = 12,
        tags           = listOf("linux", "terminal", "beginner"),
    )

    override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {
        // register course overview + lesson screens
    }
}
```

### Step 3 — Register the module

Three files change, one line each:

```kotlin
// settings.gradle.kts
include(":content:content-linux")

// app/build.gradle.kts
implementation(project(":content:content-linux"))

// AppNavGraph.kt
val courseEntries: List<CourseEntry> = listOf(
    TermuxExplorerEntry(),
    LinuxFundamentalsEntry(),   // ← add this
)
```

### Step 4 — Register lessons at startup

In `EthicalHackingApplication.onCreate()`:

```kotlin
LessonRegistry.register(*LINUX_FUNDAMENTALS_LESSONS.toTypedArray())
```

### What the content module boundary enforces

- A developer working on `content-linux` never opens `content-security` files
- Changes to Linux lessons never trigger `content-security` recompilation  
- `content-linux` tests cover Linux content only
- The app module is the only module that imports all content modules

---

## What You Must NEVER Do

### Never update these files when adding a course:
- `HomeScreen.kt` — reads the registry
- `PathScreen.kt` — reads the registry
- `SearchIndex.kt` — reads the registry
- Any `when(course.id)` switch — if you need this, something is wrong

### Never add documentation entries manually:
- Do not add your new course to a `docs/courses.md` list
- Do not add your new block to a `docs/blocks.md` list
- These files should not exist until they are auto-generated

### Never duplicate registry data in comments or annotations:
- The registry entry IS the documentation for what the feature is
- A comment saying "courses: pentest, recon, network" will be wrong within a week

---

## Checklist for Common Operations

### New course
- [ ] Feature module created with correct convention plugins
- [ ] `CourseEntry` implemented with stable, unique `id`
- [ ] `registerRoutes` registers all nested screens
- [ ] Single entry added to `courseEntries` in `AppNavGraph.kt`
- [ ] Build passes

### New lesson (lesson-first architecture)
- [ ] `lesson_NNN_slug/` folder created
- [ ] `Metadata.kt` written — stable `ID`, correct `COURSE_ID`, `PREREQUISITES` list
- [ ] Block files created in `blocks/` (or `sections/*/` for 15+ blocks)
- [ ] `Lesson.kt` assembles blocks via `include()` and passes all metadata fields
- [ ] Lesson added to the course index (e.g. `LinuxFundamentalsLessons.kt`) — one line
- [ ] `LessonRegistry.register()` called at startup for this lesson
- [ ] Only the lesson folder and the course index changed
- [ ] Build passes

### New terminal backend
- [ ] `ConnectionType` enum updated
- [ ] `ConnectionConfig` subclass added
- [ ] `TerminalConnectionFactory` + `TerminalConnection` implemented
- [ ] Factory registered in `Application.onCreate()`
- [ ] Build passes

### New block type
- [ ] Subclass added to `LessonBlock.kt`
- [ ] Renderer created in correct `ui/blocks/` subdirectory
- [ ] One line added to `RenderBlock.kt`
- [ ] DSL function added to `LessonDsl.kt` (optional but recommended)
- [ ] Validator created if block is interactive
- [ ] Build passes

### New extension system (voice, animation, AI, etc.)
- [ ] Interface defined in `core-common` or `feature-lesson/engine/`
- [ ] Registry created in `core-registry/`
- [ ] Metadata field added with null default (existing content opts out)
- [ ] Implementation in its own module
- [ ] Registration in `Application.onCreate()`
- [ ] Platform compiles and runs correctly with implementation absent
- [ ] Build passes

### New content module
- [ ] `content/content-<topic>/build.gradle.kts` created
- [ ] Module added to `settings.gradle.kts`
- [ ] Dependency added to `app/build.gradle.kts`
- [ ] `CourseEntry` implemented with stable `id` and complete `CourseMetadata`
- [ ] One line added to `courseEntries` in `AppNavGraph.kt`
- [ ] `LessonRegistry.register()` wired in `Application.onCreate()`
- [ ] Build passes
