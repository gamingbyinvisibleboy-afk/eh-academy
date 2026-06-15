# Architecture Principles

## The Four Layers

```
┌─────────────────────────────────────────┐
│             Content Layer               │
│  content-termux  content-linux  …       │
│  Provides: Lesson, LessonBlock, Metadata│
└──────────────────┬──────────────────────┘
                   │ registers into
                   ▼
┌─────────────────────────────────────────┐
│              Engine Layer               │
│  LessonRegistry  BlockRegistry          │
│  LessonEngineScreen  RenderBlock        │
└──────────────────┬──────────────────────┘
                   │ contributes to
                   ▼
┌─────────────────────────────────────────┐
│             Registry Layer              │
│  CourseRegistry  FeatureRegistry        │
│  UiComponentRegistry  RegistryHub       │
│  PlatformSearchEngine                   │
└──────────────────┬──────────────────────┘
                   │ read-only via PSE
                   ▼
┌─────────────────────────────────────────┐
│          Developer Tools Layer          │
│  DeveloperToolsScreen  PlatformTree     │
│  PlatformSearch  PlatformInspector      │
└─────────────────────────────────────────┘
```

---

## Layer Ownership Rules

Each layer owns exactly one responsibility. No exceptions.

| Layer | Owns | Does NOT Own |
|---|---|---|
| Content | Lesson data | Rendering, navigation, routing |
| Engine | Rendering, block lifecycle | Specific content, course structure |
| Registry | Discovery, indexing | Navigation, rendering, business logic |
| Developer Tools | Inspection, search | State mutation, lesson execution |

**Violating these boundaries creates coupling that breaks at scale.**

---

## Dependency Direction

Dependencies flow downward only.

```
Content → Engine → Registry → Developer Tools
```

Lower layers never import from upper layers.

`core-registry` has zero upward dependencies. This is enforced by the module structure.

---

## The Search Isolation Boundary

UI screens never query `RegistryHub`, `LessonRegistry`, `BlockRegistry`, or any registry directly.

All registry queries from UI go through `PlatformSearchEngine`:

```kotlin
// CORRECT
PlatformSearchEngine.search(query, filter)
PlatformSearchEngine.stats()

// FORBIDDEN from UI code
RegistryHub.all
LessonRegistry.all
BlockRegistry.findByType(...)
```

This boundary allows future indexing, caching, and query optimization inside `PlatformSearchEngine` without touching any screen.

---

## The Registry Contract

`RegistryHub` is a flat `List<PlatformEntry>`. It is:

- Populated once at startup
- Never mutated after startup
- Queried via `PlatformSearchEngine` from UI
- Queried directly only from developer tools

`RegistryHub` does not contain navigation logic, rendering logic, or business logic.

---

## Architecture Freeze (Rule 17)

Architecture changes require evidence from real content.

**Do not add a new registry, layer, or abstraction because it seems useful.**

The trigger for architecture changes is: existing content causes genuine friction that cannot be resolved within the current structure.

Current planned-but-not-yet-built registries:

| Registry | Trigger |
|---|---|
| `VoiceRegistry` | First voice feature |
| `AnimationRegistry` | First animation feature |
| `AiProviderRegistry` | First AI tutor feature |
| `LabRegistry` | First cloud lab |
| `AchievementRegistry` | Achievement system |

Build them only when the trigger is hit.

---

## Module Dependency Graph

```
app
├── core-navigation
├── core-registry          (no upward deps — pure data)
├── feature-lesson
│   └── core-registry
├── feature-debug-lab      (debugImplementation only)
│   ├── core-registry
│   └── feature-lesson
└── [future] content-termux
    ├── core-navigation
    └── feature-lesson
```

Content modules are leaves — nothing depends on them except `app`.
