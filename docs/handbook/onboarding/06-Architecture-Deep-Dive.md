# Architecture Deep Dive

This document is for senior developers and platform architects. It assumes you have read the earlier guides and understand the basics of the registry system, lesson engine, and content module architecture.

---

## System overview

```
┌─────────────────────────────────────────────────────┐
│                    Content Layer                     │
│  content-termux  content-linux  content-networking   │
│  content-security  content-web  content-programming  │
└───────────────────────┬─────────────────────────────┘
                        │  List<Lesson>
                        ▼
┌─────────────────────────────────────────────────────┐
│                   Engine Layer                       │
│  LessonRegistry  BlockRegistry  LessonEngineScreen   │
│  LessonEngineViewModel  RenderBlock  BlockRenderers  │
└───────────────────────┬─────────────────────────────┘
                        │  PlatformEntry contributions
                        ▼
┌─────────────────────────────────────────────────────┐
│                  Registry Layer                      │
│  CourseRegistry  FeatureRegistry  UiComponentRegistry│
│  RegistryHub  PlatformSearchEngine  PlatformEntry    │
└───────────────────────┬─────────────────────────────┘
                        │  queries via PlatformSearchEngine
                        ▼
┌─────────────────────────────────────────────────────┐
│               Developer Tools Layer                  │
│  DeveloperToolsScreen  PlatformTreeScreen            │
│  PlatformSearchScreen  PlatformInspector             │
└─────────────────────────────────────────────────────┘
```

**Layer ownership rules:**
- Content creates data. It does not render or route.
- Engine renders data. It does not know about specific content or courses.
- Registries discover and index. They do not navigate, render, or hold business logic.
- Developer tools inspect. They read-only from registries. They are dev-only.

No layer takes ownership of another layer's responsibility. Violations of this contract create coupling that breaks at scale.

---

## RegistryHub

`RegistryHub` is a flat `mutableListOf<PlatformEntry>`. It is populated once at startup and never mutated again during the app's lifecycle.

The `buildTree()` method constructs the hierarchy dynamically from `parentId` links — it is not stored. Call it lazily and only when the Platform Tree is opened.

`RegistryHub` is allowed to do exactly four things:
- Accept `contribute(entries)` calls at startup
- `findById(id)` — O(n) linear scan
- `findByType(type)` — O(n) linear scan  
- `findChildren(parentId)` — O(n) linear scan
- `search(query)` — O(n) linear scan calling `PlatformEntry.matchesQuery()`

At 10,000 entries, a linear scan on an in-memory list completes in ~1ms. Optimization is not required until Platform Search latency becomes user-perceptible. When it does, the optimization goes inside `PlatformSearchEngine.search()` — `RegistryHub` does not change.

`RegistryHub` must not contain navigation logic, business logic, lesson progression logic, rendering logic, or inspector logic.

---

## Metadata system

Every `PlatformEntry` carries a `metadata: Map<String, String>` field. This is intentionally untyped to allow any future automation system to read arbitrary key-value data without requiring engine changes.

Current metadata conventions by type:

**LESSON entries:**
```
lessonId          → the raw lesson ID (e.g. "tx_first_command_pwd")
courseId          → the course this lesson belongs to
stage             → logical group within the course
difficulty        → BEGINNER / INTERMEDIATE / ADVANCED / EXPERT
xpReward          → XP awarded on completion
estimatedMinutes  → authoring estimate
blockCount        → total blocks in the lesson
interactiveCount  → interactive blocks only
published         → true / false
```

**BLOCK entries:**
```
blockId       → the raw block ID
blockType     → CommandInput / MultipleChoice / Why / etc.
lessonId      → parent lesson
courseId      → parent course
isInteractive → true / false
orderIndex    → position within the lesson (0-based)
```

The metadata map is the integration surface for future automation. A documentation generator, a difficulty analyzer, or a content audit tool can read all metadata without any code changes — just query `RegistryHub.findByType(EntryType.LESSON)` and map over `.metadata`.

---

## PlatformSearchEngine

`PlatformSearchEngine` is the isolation boundary between UI and registries. No UI screen is permitted to call `RegistryHub`, `LessonRegistry`, `BlockRegistry`, `CourseRegistry`, `FeatureRegistry`, or `UiComponentRegistry` directly.

Current surface:
```kotlin
PlatformSearchEngine.search(query: String, filter: EntryType? = null): List<PlatformEntry>
PlatformSearchEngine.stats(): PlatformStats
```

When adding future capabilities (ranking by relevance, indexed search, query caching, type-ahead):
1. The new logic goes inside `PlatformSearchEngine`
2. No screen changes
3. No registry changes

`PlatformStats` is a value object computed from `RegistryHub.all` on every `stats()` call. At current scale this is instantaneous. If it becomes a hotspot (hundreds of stats() calls per second), add a volatile cached snapshot inside `PlatformSearchEngine`.

---

## Platform Inspector

The Inspector is a dev-only overlay system composed of three parts:

**`InspectorController`** — holds `isEnabled` and `inspectedEntry` state. Created with `remember { InspectorController() }` at the root `NavHost`. Passed down through composables.

**`LocalInspectorEnabled`** — a `CompositionLocal<Boolean>` that propagates inspector mode to all descendants. When false, `Modifier.inspectable()` is a no-op with zero overhead.

**`Modifier.inspectable(platformId, controller)`** — annotates any composable with its stable ID. When inspector mode is on, adds a cyan border and makes the composable tappable to open `InspectorPanel`. When off, returns `this` unchanged.

Inspector visibility is one of the six requirements in the Platform Definition of Done. Any composable that represents a registered platform object should carry `.inspectable()` with its stable ID.

---

## Content module architecture

The production content module architecture:

```
content/
├── content-termux/             build.gradle.kts + Lesson data
├── content-linux/              build.gradle.kts + Lesson data
├── content-networking/         build.gradle.kts + Lesson data
├── content-security/           build.gradle.kts + Lesson data
├── content-web/                build.gradle.kts + Lesson data
└── content-programming/        build.gradle.kts + Lesson data
```

Each module's `build.gradle.kts` depends only on:
- `core:core-navigation` (for `CourseEntry`)
- `feature:feature-lesson` (for `Lesson`, `LessonBlock`, `LessonRegistry`)

The `app` module depends on all content modules and wires them at startup. Content modules do not depend on each other.

**Why this matters for build times:** Gradle only recompiles a content module when that module's files change. Changing a lesson in `content-termux` does not trigger recompilation of `content-linux` or any engine code.

**Why this matters for parallel development:** Different authors can work on different content modules simultaneously. Their changes are isolated at the Gradle module boundary.

---

## Platform Definition of Done

A platform feature is incomplete unless it has all six:

1. **Stable ID** — hierarchical, dot-separated, permanent after release
2. **Registry Entry** — in the appropriate registry, contributed to `RegistryHub`
3. **Metadata** — `description`, `tags`, `sourceFile`, `version` at minimum
4. **Search Visibility** — appears in Platform Search results
5. **Inspector Visibility** — composables carry `Modifier.inspectable()` with the stable ID
6. **Documentation Metadata** — `sourceFile` points to the defining file

Changing a released stable ID is a breaking change. Users who have progress, achievements, or cloud sync data tied to an ID will lose that data if the ID changes. Increment `version` in the metadata when behaviour changes; never change the ID itself.

---

## Future registries

The following registries are architecturally planned but not yet built. Build them only when the system requires them — not before.

| Registry | Domain | Trigger |
|---|---|---|
| `VoiceRegistry` | Voice narration providers | First voice feature |
| `AnimationRegistry` | Animation providers | First animation feature |
| `AiProviderRegistry` | AI tutoring providers | First AI feature |
| `LabRegistry` | Cloud lab environments | First cloud lab |
| `AchievementRegistry` | Achievements and badges | Achievement system |
| `AssessmentRegistry` | Standalone assessments | Assessment system |
| `CertificationRegistry` | Course certificates | Certificate system |
| `ThemeRegistry` | UI theme providers | Theming system |
| `SettingsRegistry` | App settings | Settings feature |

Each future registry follows the same contract: own your domain, expose `toPlatformEntries()`, contribute to `RegistryHub` at startup.

---

## Scaling strategy

The architecture is designed to support:
- Thousands of lessons across dozens of courses
- Multiple content module authors working in parallel
- Multiple voice, animation, and AI providers
- Future automation (documentation generators, difficulty auditors, content gap analyzers)

The test is not "can the architecture support this in theory." The test is:

> Can we add 500 lessons and 5 content modules without modifying the engine, registries, search, inspector, or developer tools?

If the answer stays yes, the architecture is doing its job. If it becomes no, the friction point reveals what needs to change.

Observe the friction that real content growth creates. Refine the architecture only when real content exposes a genuine limitation — not in anticipation of hypothetical future problems.

---

## Module dependency graph

```
app
├── core-navigation
├── core-registry
│   └── (no feature dependencies — pure data)
├── feature-lesson
│   └── core-registry (for BlockRegistry)
├── feature-debug-lab
│   ├── core-registry
│   ├── feature-lesson
│   └── (contains courses during development)
├── feature-home
│   ├── core-navigation
│   └── feature-terminal
└── [future] content-termux
    ├── core-navigation
    └── feature-lesson
```

`core-registry` has no upward dependencies. It is the foundation that everything else can depend on without creating cycles.

Content modules are leaves — they depend on `core-navigation` and `feature-lesson`, and nothing depends on them except `app`. This is intentional: it keeps content isolated, independently buildable, and independently testable.
