---
id: MEM.COURSE.WIRELESS
title: Wireless Security course (authoring state)
type: course
covers: [feature/feature-wireless, feature/feature-wireless/src/main/assets/wireless_course.json]
links: [MEM.SYSTEM.CONTENT, MEM.FEATURE.LESSON, MEM.FEATURE.COURSE_SCREENS]
status: active
updated: 2026-06-14
---

# Wireless Security course (authoring state)

> Per-course authoring tracker. The render shell is shared (see course-screens); the
> content is authored as DATA via the content factory.

## What it is / where it lives
- Curriculum: `feature/feature-wireless/src/main/assets/wireless_course.json` (the hex-path modules).
- Authored lessons (data): `feature/feature-lesson/src/main/assets/lessons/wireless/*.json` (as they are written).
- Outline/blueprints (when started): `content-source/outlines/wireless.outline.json`, `content-source/blueprints/wireless/`.

## State (update as you author)
- Authoring: NOT STARTED — curriculum stub only; follow [[MEM.COURSE.NETWORK]] as the proven template.

## Rules & gotchas
- Author lessons as JSON (content factory), never per-lesson Kotlin. Don't invent a new path UI — use the shared hex path.

## Related
- [[MEM.SYSTEM.CONTENT]] — the authoring loop. [[MEM.FEATURE.COURSE_SCREENS]] — the shared render shell.
