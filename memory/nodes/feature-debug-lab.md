---
id: MEM.FEATURE.DEBUG_LAB
title: Debug Lab (the lesson-validation & dev-tools hub)
type: feature
covers: [feature/feature-debug-lab]
links: [MEM.FEATURE.LESSON, MEM.SYSTEM.PORTAL]
status: active
updated: 2026-06-14
---

# Debug Lab (the lesson-validation & dev-tools hub)

> The project's lesson-validation surface and developer hub — how you test a new lesson on-device.

## What it is / where it lives
- `feature-debug-lab` — `DebugLabScreen`, `developer/` (DeveloperTools, PlatformTree, PlatformSearch),
  Engine-Preview list, and the working engine route `debug_lab/new_lesson/{course}/{lessonId}`.
- `NEW_LESSONS` sources dynamically from `LessonRegistry` (termux Kotlin + every data lesson auto-appear — no hardcoded list).

## Rules & gotchas
- This is the reliable way to open a lesson for testing before the course path wiring is done.
- `SCREEN.DEVELOPER` is a registry alias of this hub (stale `DeveloperScreen.kt` ref) — coverage counts it via `coverage.py` ALIASES.
- Uses the SAME shared `hexLessonPath` as courses (its private hex code was removed — don't reintroduce it).

## Related
- [[MEM.FEATURE.LESSON]] — Debug Lab opens engine lessons from the registry.
