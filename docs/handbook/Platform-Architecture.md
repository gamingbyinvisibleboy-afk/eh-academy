# Platform Architecture

## What We Are Building

This is not a course app. A course app has a fixed list of courses, a fixed list of lessons, and a fixed set of screens. It is built once and maintained forever.

We are building a **learning platform**. A platform grows continuously. New course types get added. New block types get added. New delivery mechanisms (voice, video, cloud labs, AI tutoring) get added. New learner tracks get added. Teams work on different parts simultaneously. The platform must remain as maintainable on lesson 5,000 as it is on lesson 5.

Every architectural decision must be evaluated against this constraint: **does it survive a 100× scale increase without requiring redesign?**

---

## Architecture Status

| Component | Status | Location |
|---|---|---|
| Sealed block hierarchy | ✅ Built | `feature-lesson/engine/LessonBlock.kt` |
| Lesson DSL | ✅ Built | `feature-lesson/engine/LessonDsl.kt` |
| Lesson engine (ViewModel + renderer) | ✅ Built | `feature-lesson/` |
| Per-block renderer files | ✅ Built | `feature-lesson/ui/blocks/` |
| `CourseEntry` interface | ✅ Built | `core-navigation/CourseEntry.kt` |
| `CourseRegistry` | ✅ Built | `core-registry/CourseRegistry.kt` |
| `LessonRegistry` | ✅ Built | `feature-lesson/engine/LessonRegistry.kt` |
| `LessonMetadata` | ✅ Built | `feature-lesson/engine/LessonMetadata.kt` |
| `CourseMetadata` | ✅ Built | `core-navigation/CourseMetadata.kt` |
| `BlockMetadata` | ✅ Built | `feature-lesson/engine/BlockMetadata.kt` |
| Lesson-first folder structure | ✅ Built | `feature-debug-lab/courses/` |
| Section-based lesson architecture | ✅ Built | `lesson_003_cd/sections/` |
| Reserved asset directories | ✅ Built | `assets/`, `tests/`, `docs/` in each lesson |
| `BlockRegistry` | 🔲 Planned | `core-registry/` |
| `FeatureRegistry` | 🔲 Planned | `core-registry/` |
| `AssessmentRegistry` | 📋 Pattern defined | — |
| `LabRegistry` | 📋 Pattern defined | — |
| `ThemeRegistry` | 📋 Pattern defined | — |
| `VoiceRegistry` | 🔮 Future | — |
| `AnimationRegistry` | 🔮 Future | — |

---

## Core Principles

### 1. Every entity is a package

A course is a package. A lesson is a package. A block is a package. An assessment is a package.

Each package is self-contained — it owns its content, its metadata, its tests, and its assets. Packages communicate through defined interfaces (registry entries, metadata classes). They do not reach into each other.

The result: adding a new lesson touches only that lesson's folder. Adding a new course touches only that course's module. Nothing else in the platform needs to know.

### 2. The engine knows as little as possible

The lesson engine receives `Lesson` and renders `List<LessonBlock>`. That is its entire contract. It does not know:
- How lessons are organized into sections
- Where assets are stored
- What makes a lesson belong to a course
- How progress is persisted long-term
- What future block types will look like

When new block types are added (VideoBlock, CloudLabBlock), the engine gets one new renderer file and one new `when` branch. No existing code changes.

### 3. Discovery through registries, never through lists

The application must never contain a manually maintained list of known courses or lessons. A list that someone has to update is a list that someone will forget to update.

All discovery goes through registries. Registries are populated at startup by the modules themselves. The core engine queries registries; it never imports from feature modules.

### 4. Metadata drives everything

Metadata is the contract between content authors and the platform systems (search, analytics, recommendations, skill trees, progress tracking). If a property is not in a metadata class, the platform cannot use it systematically.

Every entity that the platform reasons about — courses, lessons, blocks — has a metadata class. Metadata classes grow over time; they never shrink. All fields have defaults so existing content remains valid.

### 5. Extension layers, not core rewrites

Voice narration is not embedded in the lesson engine. Animation is not embedded in the lesson engine. AI tutoring is not embedded in the lesson engine. These are optional layers that attach to lesson content through metadata and registries.

The test for any new system: can the platform function correctly with this system completely absent? If yes, the system is an extension layer. If no, it belongs in the core.

### 6. IDs are forever

`Lesson.id`, `LessonBlock.id`, and `CourseEntry.id` are stored in the learner's database. Changing an ID after a lesson ships breaks progress tracking for every existing user of that lesson. IDs are assigned once and never changed. The `version` field in metadata signals content updates without changing IDs.

---

## Layer Map

```
┌─────────────────────────────────────────────────────────────┐
│                        Application Layer                     │
│  EthicalHackingApplication — startup, registration, DI      │
└──────────────────────────────┬──────────────────────────────┘
                               │
┌──────────────────────────────▼──────────────────────────────┐
│                        Registry Layer                        │
│  CourseRegistry  LessonRegistry  BlockRegistry (planned)    │
│  FeatureRegistry  AssessmentRegistry  LabRegistry (planned) │
└──────────────────────────────┬──────────────────────────────┘
                               │
┌──────────────────────────────▼──────────────────────────────┐
│                         Engine Layer                         │
│  LessonEngineViewModel — receives Lesson, drives block flow  │
│  RenderBlock — dispatches to per-block renderers             │
│  BlockRenderers — one file per block type                    │
└──────────────────────────────┬──────────────────────────────┘
                               │
┌──────────────────────────────▼──────────────────────────────┐
│                        Content Layer                         │
│  course-module/                                              │
│    courses/course-slug/                                      │
│      lessons/lesson_NNN_slug/                                │
│        Metadata.kt  Lesson.kt  sections/  assets/           │
└─────────────────────────────────────────────────────────────┘
```

The dependency arrows point downward only. The content layer knows about the engine. The engine knows about the registry. The registry knows about the interfaces. Nothing in a lower layer knows about the layer above it.

---

## Registry Catalog

A registry is a singleton `object` that accepts registrations at startup and serves discovery queries at runtime. Every major entity category has a registry.

### Current registries

**`CourseRegistry`** (`core-registry`)
Holds all `CourseEntry` instances. Populated by `EthicalHackingApplication.onCreate()`. Used by the home screen to render the course list.

```kotlin
CourseRegistry.register(*courseEntries.toTypedArray())
CourseRegistry.findById("debug_lab")
CourseRegistry.search("network")
```

**`LessonRegistry`** (`feature-lesson/engine`)
Holds all `Lesson` instances across all courses. Populated at startup alongside `CourseRegistry`. Used for prerequisite checking, skill trees, and deep linking.

```kotlin
LessonRegistry.register(*TERMUX_EXPLORER_LESSONS.toTypedArray())
LessonRegistry.findByCourse("termux-explorer")
LessonRegistry.isUnlocked("eng_ls", completedIds)
LessonRegistry.findPrerequisites("eng_ls")
```

### Planned registries

**`BlockRegistry`** (`core-registry`)
Maps block type IDs to metadata and optional extension renderers. Powers the lesson authoring tool's block type picker and supports dynamically loaded block types. Required before any third-party course content is supported.

**`FeatureRegistry`** (`core-registry`)
Maps feature flag IDs to enable/disable state per user cohort. Required before any beta features or A/B testing are deployed to production.

**`AssessmentRegistry`** (`core-registry`)
Tracks all assessments across the platform — lesson assessments, module assessments, course assessments, certifications. Required when cross-lesson assessment reporting is needed.

**`LabRegistry`** (`core-registry`)
Maps lab environment types (Termux, SSH, Container, Cloud) to their connection factories. Required when more than one lab environment type is in use simultaneously.

### Future registries

**`ThemeRegistry`** — registers visual theme implementations.
**`VoiceRegistry`** — registers voice narration providers per lesson or block.
**`AnimationRegistry`** — registers block-level animation schemes.

All future registries follow the same pattern: singleton object, `register()` at startup, typed query methods.

---

## Metadata Catalog

Metadata classes carry structured data about platform entities. They are the contract between content authors and platform systems.

### Current metadata classes

**`CourseMetadata`** (`core-navigation`)
Carries curriculum-level data about a course: description, stages, estimated hours, tags, prerequisite courses.

```kotlin
// In a CourseEntry implementation:
override val metadata = CourseMetadata(
    description    = "Master Linux navigation, file operations, and process management.",
    stages         = listOf("foundations", "file-system", "processes"),
    estimatedHours = 8,
    tags           = listOf("linux", "terminal", "beginner"),
    prerequisites  = emptyList(),
)
```

**`LessonMetadata`** (`feature-lesson/engine`)
Carries curriculum-level data about a lesson: course ID, stage, prerequisites, difficulty, published state.

**`BlockMetadata`** (`feature-lesson/engine`)
Carries presentation hints for a single block: display title, difficulty, estimated seconds, tags. Optional — only set for blocks that need explicit metadata overrides.

### Planned metadata classes

**`SectionMetadata`** — describes a lesson section: title, block count, estimated minutes. Enables section-level progress tracking and lesson maps.

**`AssessmentMetadata`** — describes an assessment's scope, pass threshold, retake policy, and certificate eligibility.

**`LabMetadata`** — describes a lab environment's requirements: minimum CPU/RAM, network requirements, cloud credentials needed.

### Metadata design rules

1. All fields have defaults — existing content never breaks when new fields are added
2. No fields are removed — removal requires a migration path
3. Fields that affect behavior (prerequisites, isPublished) are loaded at startup via registries
4. Fields that affect display (description, tags, estimatedHours) are consumed on demand

---

## The Package Model

### Course as a package

A course is an independent module. It knows nothing about other courses. It registers itself at startup.

```
feature/feature-linux-fundamentals/
├── build.gradle.kts           ← module Gradle config
├── LinuxFundamentalsEntry.kt  ← CourseEntry implementation
└── src/main/kotlin/.../
    └── courses/linux-fundamentals/
        └── lessons/
            ├── LinuxFundamentalsLessons.kt    ← course index
            ├── lesson_001_pwd/
            ├── lesson_002_ls/
            └── lesson_003_cd/
```

No course folder imports from another course folder. The `CourseRegistry` is the only shared point of contact.

### Lesson as a package

A lesson is a self-contained folder. See [Lesson-Structure-Guide.md](Lesson-Structure-Guide.md) for the full structure.

For large lessons (20+ blocks), sections are used. See [Scalability-Architecture.md](Scalability-Architecture.md) for section rules.

The lesson exposes exactly one thing to the outside world: a top-level `val LESSON_XYZ: Lesson`. Everything else (block vals, `Metadata` object) is `internal`.

### Block as a package

A block is a data object in a `.kt` file within a lesson's `blocks/` or `sections/*/` directory. It is `internal` — it cannot be referenced from outside the module. The only way to include a block in a lesson is to call `include(BlockName)` from that lesson's `Lesson.kt`.

Blocks are never shared between lessons. If two lessons need the same concept explained, each lesson has its own copy. Independent maintainability is worth more than DRY here.

---

## Block System Extensibility

The block hierarchy is a Kotlin sealed class. This is a deliberate choice.

**Why sealed:** The compiler rejects any `when(block)` expression that is not exhaustive. Adding a new block type without adding a renderer is a compile error. This is enforced at build time, not at runtime.

**The extensibility path for first-party blocks:** Every foreseeable new block type (VideoBlock, AudioBlock, AnimationBlock, AIInteractionBlock) is added as a new subclass of `sealed class LessonBlock`. This adds:
- One data class in `LessonBlock.kt`
- One renderer file in `ui/blocks/`
- One `when` branch in `RenderBlock.kt`

The compiler tells you every place that needs updating. Nothing is missed.

**The extensibility path for dynamic/third-party blocks:** When the platform eventually supports dynamically loaded block content (e.g., from a CMS or a course authored by an external team), a `LessonBlock.Extension` subtype provides the escape hatch:

```kotlin
// Future, not yet implemented:
data class Extension(
    override val id: String,
    val typeId: String,
    val payload: Map<String, Any> = emptyMap(),
) : LessonBlock()
```

`RenderBlock.kt` handles `Extension` by querying `BlockRegistry` for a registered renderer. First-party blocks remain sealed and compiler-safe. Extension blocks bypass the sealed hierarchy for dynamic content only.

**The rule:** All block types that the platform's own team creates go into the sealed class. `Extension` is only for content that arrives at runtime and cannot be anticipated at compile time.

---

## Extension Layer Architecture

Some platform capabilities are optional layers that decorate lesson content. They must not require lesson rewrites to add or remove.

### Theme system (planned)

Themes control colors, typography, and spacing. Lesson content is theme-agnostic — it has no hardcoded colors or font sizes. The engine passes a theme context to renderers; renderers read from it.

Pattern:
```
ThemeRegistry.register("cyber-theme", CyberThemeImpl())
ThemeRegistry.register("minimal", MinimalThemeImpl())
val theme = ThemeRegistry.activeTheme()
```

### Voice narration (future)

Each block can declare an optional `voiceKey` in its metadata. A `VoiceRegistry` maps voice keys to audio files or TTS scripts. The engine checks for a voice key when rendering a block and plays narration if present. Lessons that have no voice keys function identically.

### Animation system (future)

Animations are declared in `BlockMetadata.animationScheme`. The `AnimationRegistry` provides the actual animation implementation for a given scheme ID. Renderers check for an animation scheme and wrap their content in the animation if present. No animation scheme = no wrapper = identical render output.

### Plugin pattern

Any future system (AI tutor, achievements, cloud infrastructure, multiplayer labs) must follow this pattern:
1. Define an interface for the plugin (`AiTutorPlugin`, `AchievementPlugin`)
2. Register implementations in a registry
3. The engine calls the interface; it never calls the implementation directly
4. The platform functions correctly with zero implementations registered

---

## Assessment Architecture

Assessments are a first-class concept, not just a block type.

### Current state

The `Assessment` block type supports per-lesson assessments. It holds a list of questions, a pass mark, and a scope (`LESSON`, `MODULE`, `COURSE`, `STAGE`).

### Assessment levels

| Level | Scope | Example |
|---|---|---|
| Block | Single question | `MultipleChoice`, `TextQuestion` |
| Lesson | End-of-lesson summary test | `Assessment(scope = LESSON)` |
| Module | Multi-lesson topic test | Future: `ModuleAssessment` |
| Course | Final course exam | Future: `CourseAssessment` |
| Certification | Platform-wide credential | Future: `CertificationAssessment` |

### Knowledge-skip path

A learner who passes a course assessment without completing every lesson should receive credit for the content they demonstrated mastery of. The `AssessmentRegistry` + `LessonRegistry` together enable this: the platform can check which lesson IDs map to the assessment's question topics and mark them as satisfied.

This is not yet implemented. The architecture supports it.

---

## Lab Architecture

Labs are interactive environments that go beyond the command input block. A command input block asks the user to type a specific command. A lab gives the user a full environment.

### Lab types

| Type | Current state |
|---|---|
| Termux (local device) | ✅ SSH connection via `TerminalConnectionRegistry` |
| Remote SSH | ✅ `TerminalConnectionRegistry` supports remote targets |
| Container lab | 📋 Architecture pattern defined |
| Cloud lab | 🔮 Future |

### Lab registry pattern

```kotlin
LabRegistry.register("termux-local", TermuxLabFactory())
LabRegistry.register("ssh-remote", SshLabFactory())
// Future:
LabRegistry.register("docker", DockerLabFactory())
LabRegistry.register("cloud-kali", CloudLabFactory())
```

A lesson's `Metadata.kt` declares which lab type it requires. The engine checks `LabRegistry` for the factory, initializes the environment, and passes the connection handle to the interactive blocks.

---

## Implementation Roadmap

This roadmap describes the order in which platform capabilities should be built. Not everything needs to be built immediately. Each layer enables the next.

### Layer 1 — Foundation (done)

- ✅ Sealed block hierarchy
- ✅ Lesson DSL and lesson-first folder structure
- ✅ `CourseRegistry`, `LessonRegistry`
- ✅ `LessonMetadata`, `CourseMetadata`, `BlockMetadata`
- ✅ Section-based lesson architecture
- ✅ Reserved asset directories

### Layer 2 — Scalable content (next)

The first 20–30 real lessons should be authored using the existing architecture. The goal is to stress-test the lesson folder structure and the DSL at real content scale before adding more platform infrastructure.

- Register lessons in `LessonRegistry` at startup (wire into `Application.onCreate()`)
- Populate `CourseMetadata` for all course entries
- Add `findByCourse()` and prerequisite queries to real lesson navigation

### Layer 3 — Registry infrastructure

When the course catalog grows to 5+ courses and 50+ lessons:

- `BlockRegistry` — maps block type IDs to metadata; required before tooling
- `FeatureRegistry` — maps feature flags to enable state; required before A/B testing
- Centralize `Difficulty` enum in `core-common` (currently in `feature-lesson`)

### Layer 4 — Assessment platform

When the first complete course is ready for learner testing:

- Module-level and course-level assessments
- `AssessmentRegistry`
- Progress gates (lesson unlock based on prerequisite completion)
- Knowledge-skip path for advanced learners

### Layer 5 — Multimedia

When the content library has 100+ lessons and multimedia assets are authored:

- Asset loading in the engine (`assets/images/`, `assets/videos/`)
- `VideoBlock` renderer
- `AnimationBlock` renderer
- Voice narration layer via `VoiceRegistry`

### Layer 6 — Lab infrastructure

When cloud or container labs are designed:

- `LabRegistry` with factory pattern
- `CloudLabBlock` block type
- Container environment management

### Layer 7 — Intelligence

When sufficient learner data exists:

- AI tutor integration via plugin interface
- Recommendation engine (course and lesson suggestions)
- Adaptive learning paths based on assessment history

### Layer 8 — Content-Engine Separation

When the content library reaches 200+ lessons across multiple topic areas, separate content from the engine at the Gradle module level.

**Current structure** (engine + content in the same module):

```
feature/
├── feature-lesson/          ← engine: ViewModel, renderers, DSL
└── feature-debug-lab/       ← first content module (currently named for the lab tool)
    └── courses/termuxexplorer/
```

**Target structure** (content modules as first-class units):

```
feature/
└── feature-lesson/          ← engine only — no content

content/
├── content-termux/          ← Termux Explorer course
│   └── courses/termux-explorer/
├── content-linux/           ← Linux Fundamentals course
│   └── courses/linux-fundamentals/
├── content-networking/      ← Networking Fundamentals course
│   └── courses/networking-fundamentals/
├── content-security/        ← Web and Mobile Security courses
│   └── courses/web-security/
│   └── courses/mobile-security/
└── content-cloud/           ← Cloud and Container courses
    └── courses/cloud-labs/
```

**Why this matters at scale:**

When a developer is working on Linux lesson 047, they should only need to recompile `content-linux`. They should never wait for `content-networking` or `content-security` to recompile. In a mono-repo with 1,000+ lessons, build times become a significant productivity factor. Content module separation means:

- A networking content author never rebuilds security content
- Adding 50 new Linux lessons does not slow down CI for the security team
- Content modules can have independent release schedules
- Teams can own entire content modules without coordination overhead

**The migration is mechanical.** Each content module is created following the same pattern as `feature-debug-lab`, but under `content/` instead of `feature/`. Lessons move folder by folder. The `LessonRegistry` and `CourseRegistry` registrations move with the lessons. The engine in `feature-lesson` never changes.

---

## Anti-Patterns

These patterns appear convenient and will cause problems at scale. Do not introduce them.

| Anti-pattern | Why it breaks | Correct approach |
|---|---|---|
| Hardcoded lesson list in the engine | Requires engine change to add a lesson | `LessonRegistry` populated at startup |
| Lesson imports a block from another lesson | Creates cross-lesson coupling | Each lesson owns its own copies of all blocks |
| Block content in the ViewModel | Content and presentation logic entangled | Block content in block files; ViewModel calls validators |
| Renderer with if/else for lesson state | Logic that should be in FlowAction | `FlowAction` sealed class drives all conditional progression |
| Progress state embedded in block data | Block data should be immutable | `BlockPhase` state machine in the ViewModel |
| Course module imports from another course module | Courses must be independent | Shared concepts go in `core-common`; courses never import each other |
| Feature flag logic embedded in lesson content | Lesson content should be static | `FeatureRegistry` queried by renderers, not by block data |
| New block type added only to the sealed class | `RenderBlock.kt` will not compile until updated — but that's correct | Add to sealed class, then follow compiler errors to `RenderBlock.kt` |

---

## Dependency Rules

```
core-common ← can be imported by anything
core-navigation ← imports core-common only
core-registry ← imports core-navigation, core-common
core-terminal ← imports core-common
feature-lesson ← imports core-terminal, core-common
feature-XYZ ← imports feature-lesson, core-registry, core-navigation
app ← imports all feature modules
```

No feature module imports another feature module. No core module imports a feature module. The app module is the only module that knows about all feature modules simultaneously.
