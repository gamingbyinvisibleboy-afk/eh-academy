---
id: MEM.FEATURE.HOME
title: Home screen, hex lesson path & section card
type: feature
covers: [feature/feature-home, core/core-ui/src/main/kotlin/com/ethicalhacking/core/ui/components/HexLessonPath.kt, core/core-ui/src/main/kotlin/com/ethicalhacking/core/ui/components/SectionCard.kt]
links: [MEM.FEATURE.LESSON]
status: active
updated: 2026-06-14
---

# Home screen, hex lesson path & section card

> Home IS the active course's lesson path; the switcher swaps it in place.

## What it is / where it lives
- `core-ui/components/HexLessonPath.kt` — the ONE shared Duolingo hex "snake" used by Home + all 10 course screens + Debug Lab.
  `LazyListScope.hexLessonPath(modules, completedLessons, currentLessonId, accent, onLessonClick, idPrefix)`.
- `core-ui/components/SectionCard.kt` — the single course-adaptive HOME.SECTION_CARD (JUMP zone + GUIDEBOOK zone).
- `feature-home/HomeScreen.kt` — pinned top bar + section card OUTSIDE the LazyColumn; card title follows the scrolled-to module (derivedStateOf).

## Rules & gotchas
- Exactly ONE `HOME.SECTION_CARD` (on SCREEN.HOME). Course-path TopicRows delegate to SectionCard UNTAGGED (no dup ids).
- `idPrefix` makes hex nodes tag as real LESSON/MODULE ids (not NODE_xx); Home capture uses SAMPLE lesson ids (deterministic test render, not a live mirror).
- Switcher `onSelect` = `vm.setActiveCourse(id)` + dismiss only — updates Home in place, does NOT navigate.
- Course paths (only) capture at `hdpi` → measure-mode dp readout is off 1.5× on COURSE pages (cosmetic). Never bump to xxhdpi (OOM).

## Related
- [[MEM.FEATURE.LESSON]] — tapping a hex node opens the engine via LessonStartDialog.
