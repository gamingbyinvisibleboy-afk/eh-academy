---
id: MEM.FEATURE.LESSON
title: Lesson engine & lessons-as-data
type: feature
covers: [feature/feature-lesson, feature/feature-lesson/src/main/assets/lessons]
links: [MEM.SYSTEM.CONTENT, MEM.FEATURE.GAMIFICATION]
status: active
updated: 2026-06-14
---

# Lesson engine & lessons-as-data

> Drop a lesson JSON in assets → it auto-discovers, registers, and is reachable everywhere. Zero hand-wiring.

## What it is / where it lives
- `engine/LessonJson.kt` (gson) maps `{metadata + ordered blocks[]}` → engine model (19 block types).
- `engine/LessonAssetLoader.kt` recursively scans `assets/lessons/**.json` → `LessonRegistry` (Application calls `registerAll`).
- `engine/LessonEngineViewModel.kt` — paged ONE-BLOCK-PER-PAGE flow (`goToBlock`, `BlockPhase` Intro/Reading/Question).
- Generic route `lesson/{courseId}/{lessonId}` → `LessonRegistry.findById` → `LessonEngineScreen`.
- `LessonBlock.Mission` = the "START MISSION" opener; `ui/blocks/` renderers; `LessonStartDialog` (core-ui) = Duolingo node popup.

## Rules & gotchas
- BOTH `courseId` AND `lessonId` are required by the route (ViewModel `checkNotNull` both) — a route missing courseId CRASHES.
- CommandInput grades by matching the TYPED command when no SSH (no-execution); real exec only when SSH connected. nslookup/dig/ls playable offline.
- Adding a lesson = author JSON via the content factory, NOT Kotlin. Don't lock its content ids.
- Debug Lab `NEW_LESSONS` sources dynamically from `LessonRegistry` (termux Kotlin + every data lesson).

## Related
- [[MEM.SYSTEM.CONTENT]] — authors the JSON this renders.
- [[MEM.FEATURE.GAMIFICATION]] — hearts on wrong answers, XP on finish.
