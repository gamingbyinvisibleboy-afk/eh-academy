# How Registries Work

Registries are how the platform discovers and indexes everything at runtime. This page explains the concept — not the implementation.

---

## The problem registries solve

Without a registry system, every feature that needs to know about lessons must be hardcoded with the lesson list:

```
// Without registries — every system is tightly coupled
SearchScreen   → knows about all lessons (hardcoded)
InspectorTool  → knows about all lessons (hardcoded)
ProgressSystem → knows about all lessons (hardcoded)
Analytics      → knows about all lessons (hardcoded)
```

When you add a new lesson, you update four places. When you add 500 lessons, the system breaks.

With registries:

```
// With registries — content registers itself, everything else reads the registry
New Lesson → LessonRegistry.register()
SearchScreen   → reads RegistryHub (no change needed)
InspectorTool  → reads RegistryHub (no change needed)
ProgressSystem → reads RegistryHub (no change needed)
Analytics      → reads RegistryHub (no change needed)
```

When you add a new lesson, you add it to the course index. Nothing else changes.

---

## The registration flow

```
App startup
    │
    ├── CourseRegistry.register(courseEntries)
    │
    ├── LessonRegistry.register(TERMUX_EXPLORER_LESSONS)
    │       │
    │       └── BlockRegistry.registerFromLesson(lesson)  ← called automatically
    │               for every lesson in the list
    │
    ├── FeatureRegistry.register(...)
    │
    ├── UiComponentRegistry.register(...)
    │
    └── RegistryHub.contribute(all registries)
                │
                └── RegistryHub is now the single source of truth
```

Every call to `LessonRegistry.register()` automatically feeds `BlockRegistry`. You never call `BlockRegistry` directly.

After startup, `RegistryHub` holds every object in the platform.

---

## What each registry owns

| Registry | Domain | Who populates it |
|---|---|---|
| `CourseRegistry` | Courses | `EthicalHackingApplication` at startup |
| `LessonRegistry` | Lessons | `EthicalHackingApplication` at startup |
| `BlockRegistry` | Blocks | `LessonRegistry` automatically, on every `register()` call |
| `FeatureRegistry` | Platform capabilities | `EthicalHackingApplication` at startup |
| `UiComponentRegistry` | Screens and UI components | `EthicalHackingApplication` at startup |
| `RegistryHub` | Everything | Contributed to by all registries at startup |

Each registry owns its domain exclusively. No registry manages another registry's data.

---

## Stable IDs

Every registered object receives a stable ID. IDs are hierarchical and human-readable:

```
COURSE.TERMUX_EXPLORER                          ← course
LESSON.TX_FIRST_COMMAND_PWD                     ← lesson, child of course
LESSON.TX_FIRST_COMMAND_PWD.BLOCK.TX03_CMD      ← block, child of lesson
LESSON.TX_FIRST_COMMAND_PWD.BLOCK.TX03_WHY      ← another block
FEATURE.LESSON_ENGINE                           ← platform feature
SCREEN.HOME                                     ← UI screen
HOME.TOPBAR.SSH_STATUS                          ← component inside a section
```

The ID encodes the hierarchy. Parent IDs link objects into a tree that the developer tools can display.

---

## RegistryHub

`RegistryHub` is not a registry — it is an aggregator. It holds `PlatformEntry` objects contributed by every registry. A `PlatformEntry` is a universal descriptor:

```
PlatformEntry
├── id           — stable ID
├── displayName  — human-readable name
├── type         — COURSE / LESSON / BLOCK / FEATURE / UI_COMPONENT / ...
├── parentId     — links this entry to its parent in the hierarchy
├── description  — what this object is
├── tags         — for search
├── metadata     — key/value pairs (lessonId, courseId, difficulty, etc.)
├── sourceFile   — where this object is defined in the codebase
└── version      — incremented when behaviour changes (ID never changes)
```

`RegistryHub` supports four operations:
- `findById(id)` — look up one object by its stable ID
- `findByType(type)` — list all objects of a given type
- `findChildren(parentId)` — list all children of a parent
- `search(query)` — text search across id, name, description, tags, metadata

---

## PlatformSearchEngine

UI screens never query `RegistryHub` directly. All queries go through `PlatformSearchEngine`:

```kotlin
PlatformSearchEngine.search("pwd")                    // returns matching PlatformEntry list
PlatformSearchEngine.search("pwd", filter = LESSON)   // filter by type
PlatformSearchEngine.stats()                          // returns counts for all types
```

This means search logic can change (indexing, ranking, caching) without any screen changing.

---

## What the developer tools read

The Platform Tree, Platform Search, and Platform Inspector all read from `RegistryHub` via `PlatformSearchEngine`. They have no knowledge of `CourseRegistry`, `LessonRegistry`, or `BlockRegistry` directly.

```
Platform Tree    → PlatformSearchEngine.stats() + RegistryHub.buildTree()
Platform Search  → PlatformSearchEngine.search(query, filter)
Platform Inspector → RegistryHub.findById(platformId) when a component is tapped
```

---

## Adding a new registry

When a future system requires its own registry (voice providers, animations, achievements), the process is:

1. Create a registry object with a `toPlatformEntries()` method
2. Register entries in `EthicalHackingApplication`
3. Contribute to `RegistryHub` in `contributeToRegistryHub()`

The developer tools, search, and inspector automatically support the new registry. No UI changes required.

---

## The rule

> Every platform object must have a stable ID and a registry entry.

If an object is not in a registry, it cannot be searched, browsed, inspected, or linked to from other systems. If it is not in the registry, it does not officially exist from the platform's perspective.
