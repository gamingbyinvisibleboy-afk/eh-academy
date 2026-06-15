---
id: MEM.SYSTEM.CORE_PLATFORM
title: Core platform plumbing (registry, navigation, common)
type: system
covers: [core/core-registry, core/core-navigation, core/core-common]
links: [MEM.SYSTEM.PORTAL, MEM.SYSTEM.IDCONTRACT]
status: active
updated: 2026-06-14
---

# Core platform plumbing (registry, navigation, common)

> The structural backbone every feature depends on: the in-app registry, navigation, and shared utilities.

## What it is / where it lives
- `core-registry` — `ScreenRegistry.kt` (ScreenEntry), the in-app catalog of screens/components that the
  portal scanner reads; stable-ID home. Closely tied to the portal + ID contract.
- `core-navigation` — `Routes` + shared nav helpers (e.g. `Routes.lesson(courseId, lessonId)`).
- `core-common` — cross-module utilities/extensions with no UI.

## Rules & gotchas
- `core-registry` is where ScreenEntry stable IDs live — those IDs are LOCKED (see id-contract). Don't rename.
- Generic lesson route lives here: `lesson/{courseId}/{lessonId}` — both args required (see feature-lesson gotcha).
- Keep `core-common` dependency-light (no Android UI) so every module can use it.

## Related
- [[MEM.SYSTEM.PORTAL]] — scans core-registry into the portal.
- [[MEM.SYSTEM.IDCONTRACT]] — locks the registry's stable IDs.
