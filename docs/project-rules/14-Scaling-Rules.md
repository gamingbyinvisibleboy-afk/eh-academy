# Scaling Rules

## The Scaling Requirement (Rule 15)

The platform must support thousands of lessons, hundreds of courses, multiple content modules, and multiple developers without redesigning the architecture.

**Content growth must not require engine changes.**

This is not aspirational. It is a hard constraint that applies to every design decision.

---

## Content Module Architecture

When a course grows beyond 20 lessons, or when a second author begins working, split that course into its own Gradle content module.

```
content-termux/
    build.gradle.kts
    lessons/
        lesson_001_what_is_termux/
        lesson_002_terminal_basics/
        ...
    TermuxContentModule.kt

content-linux/
    build.gradle.kts
    lessons/
        ...
    LinuxContentModule.kt
```

Content modules:
- Depend only on `core-navigation` and `feature-lesson`
- Do not depend on each other
- Are added to `EthicalHackingApplication.onCreate()` as a single line
- Require zero engine, registry, or parser changes to add

---

## How Content Modules Self-Register

```kotlin
// TermuxContentModule.kt
class TermuxContentModule : ContentModule {
    override fun register() {
        LessonRegistry.register(LESSON_WHAT_IS_TERMUX)
        LessonRegistry.register(LESSON_TERMINAL_BASICS)
        LessonRegistry.register(LESSON_FIRST_COMMAND_PWD)
        // ...
    }
}

// EthicalHackingApplication.kt — one line per module
TermuxContentModule().register()
LinuxContentModule().register()   ← add this when content-linux is ready
```

The engine, registries, and developer tools need no changes when a new content module is added.

---

## Build Time Scaling

Gradle only recompiles a content module when that module's files change.

- Editing a lesson in `content-termux` does not trigger recompilation of `content-linux`
- Editing `content-termux` does not trigger recompilation of `feature-lesson` or the engine
- Compilation time scales with the module that changed, not the entire codebase

This is the primary reason for the content module architecture.

---

## Parser Scaling

`parse_registry.py` scans `lesson_*/Metadata.kt` recursively across all source directories. Adding a new content module requires no parser changes.

The parser currently handles 10 lessons in ~0.3 seconds.

At 5,000 lessons, expected parse time: ~15 seconds. This is acceptable for a generator that runs at build time, not in production.

---

## Platform Explorer Scaling

`platform-data.js` is currently 44KB for 10 lessons.

When lessons exceed 200, split into lazy-loaded chunks:

```
generated-platform/
    index.html           ← always ~41KB
    data/
        summary.js       ← stats only (~5KB), loads on dashboard
        courses.js       ← course index (~50KB), loads on Courses tab
        lessons.js       ← lesson index (~200KB), loads on Lessons tab
        lessons/
            LESSON.TX_FIRST_COMMAND_PWD.js  ← detail (~2KB), loads on click
```

The SPA shell (`index.html`) stays small. At 5,000 lessons, performance is identical to today.

**Do not implement this until the lesson count exceeds 200.** Rule 17 applies.

---

## Search Scaling

`PlatformSearchEngine.search()` currently runs an O(n) linear scan over `RegistryHub.all`.

At 10,000 entries, a linear scan on an in-memory list completes in ~1ms.

When search latency becomes user-perceptible (over ~50ms for a keypress), add indexing inside `PlatformSearchEngine`. No screen changes, no registry changes.

**Do not add indexing before search latency becomes a real problem.** Rule 17 applies.

---

## Scale Projection

| Metric | Now | Trigger for Change |
|---|---|---|
| Lessons per module | 10 | Split at 20-30 lessons per module |
| platform-data.js | 44KB | Lazy-load at 200 lessons |
| Parse time | ~0.3s | No action until >30s |
| Search latency | <1ms | No action until >50ms per keypress |
| Generated pages | 65 | No action — static generation scales linearly |

---

## What Never Changes Regardless of Scale

These components must not require modification as content grows:

- `LessonEngineScreen` — renders blocks
- `RenderBlock` — dispatches to renderers (unless new block types are added)
- `RegistryHub` — flat list, queried via PSE
- `PlatformSearchEngine` — public API stays the same
- `parse_registry.py` — scans recursively, no module awareness
- `generate_docs.sh` — single command, no content awareness

The test: add Lesson #5,000 without touching any of these files.
