# Registry Rules

## The Registry Contract (Rule 4)

If a system exists, it must be registered. Unregistered objects do not exist to the platform.

Every registry follows the same contract:
- Own your domain
- Expose `toPlatformEntries()`
- Contribute to `RegistryHub` at startup
- Never mutate entries after startup

---

## Registry Ownership

| Registry | Owns | Location |
|---|---|---|
| `CourseRegistry` | Course catalog and metadata | `core-registry` |
| `LessonRegistry` | Lesson catalog and block lists | `feature-lesson` |
| `BlockRegistry` | Block type catalog | `feature-lesson` |
| `FeatureRegistry` | Platform feature flags | `core-registry` |
| `UiComponentRegistry` | Screen/component hierarchy | `core-registry` |

Each registry owns exactly one domain. Nothing else.

---

## RegistryHub

`RegistryHub` is the runtime union of all registries. It is a flat `List<PlatformEntry>`.

Allowed operations on `RegistryHub`:
- `contribute(entries)` — at startup only
- `findById(id)` — O(n), acceptable at current scale
- `findByType(type)` — O(n)
- `findChildren(parentId)` — O(n)
- `search(query)` — O(n) via `PlatformEntry.matchesQuery()`

`RegistryHub` must not contain: navigation logic, business logic, rendering logic, lesson progression, or inspector logic.

---

## Startup Registration Order

Registrations happen in `EthicalHackingApplication.onCreate()` in this order:

1. `CourseRegistry` — courses first
2. `LessonRegistry` — lessons (depend on courseIds existing)
3. `BlockRegistry` — block types (depend on lessons existing)
4. `FeatureRegistry` — platform features
5. `UiComponentRegistry` — UI components with parentId links

Order matters because `parentId` links in `UiComponentRegistry` reference entries that must already exist.

---

## Searchability Rule (Rule 11)

Every registered object must be findable via `PlatformSearchEngine.search()`.

An object that cannot be found through search is considered incomplete.

`PlatformEntry.matchesQuery()` checks against `id`, `displayName`, `description`, and `tags`. Make these fields informative.

---

## The Search Isolation Boundary

UI screens never import registry types directly.

```kotlin
// FORBIDDEN in any Screen or ViewModel
RegistryHub.all
LessonRegistry.all
BlockRegistry.findByType(EntryType.BLOCK)

// CORRECT — all UI queries through the isolation boundary
PlatformSearchEngine.search(query, filter)
PlatformSearchEngine.stats()
```

Future search optimizations (indexing, caching, ranking) go inside `PlatformSearchEngine`. No screen changes required.

---

## Future Registries

When a new domain is introduced, introduce its registry at the same time.

Build the registry only when the trigger is hit (Rule 17):

| Registry | Build When |
|---|---|
| `VoiceRegistry` | First voice narration feature |
| `AnimationRegistry` | First animation system |
| `AiProviderRegistry` | First AI tutor integration |
| `LabRegistry` | First cloud lab environment |
| `AchievementRegistry` | Achievement system launch |
| `AssessmentRegistry` | Standalone assessment feature |
| `CertificationRegistry` | Certificate generation |
| `ThemeRegistry` | Multi-theme support |

---

## What Makes a Registry Entry Complete

A `PlatformEntry` is complete when it has:

```kotlin
PlatformEntry(
    id          = "LESSON.TX_FIRST_COMMAND_PWD",   // stable ID
    type        = EntryType.LESSON,
    displayName = "Your First Command",
    description = "Learn pwd to find your location in the filesystem",
    tags        = listOf("terminal", "pwd", "navigation"),
    metadata    = mapOf(
        "courseId"    to "termux-explorer",
        "stage"       to "FOUNDATION",
        "difficulty"  to "BEGINNER",
        "xpReward"    to "50",
        "sourceFile"  to "feature-debug-lab/.../Lesson.kt",
        "version"     to "1",
    ),
)
```

Missing `description`, `tags`, or `sourceFile` makes the entry nearly unsearchable and prevents documentation generation.
