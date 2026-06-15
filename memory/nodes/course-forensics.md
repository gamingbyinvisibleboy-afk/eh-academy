---
id: MEM.COURSE.FORENSICS
title: Digital Forensics course (authoring state)
type: course
covers: [feature/feature-forensics, feature/feature-forensics/src/main/assets/forensics_course.json]
links: [MEM.SYSTEM.CONTENT, MEM.FEATURE.LESSON, MEM.FEATURE.COURSE_SCREENS]
status: active
updated: 2026-06-14
---

# Digital Forensics course (authoring state)

> Per-course authoring tracker. The render shell is shared (see course-screens); the
> content is authored as DATA via the content factory.

## What it is / where it lives
- Curriculum: `feature/feature-forensics/src/main/assets/forensics_course.json` (the hex-path modules).
- Authored lessons (data): `feature/feature-lesson/src/main/assets/lessons/forensics/*.json` (as they are written).
- Outline/blueprints (when started): `content-source/outlines/forensics.outline.json`, `content-source/blueprints/forensics/`.

## State (update as you author)
- Authoring: NOT STARTED — curriculum stub only; follow [[MEM.COURSE.NETWORK]] as the proven template.

## Rules & gotchas
- Author lessons as JSON (content factory), never per-lesson Kotlin. Don't invent a new path UI — use the shared hex path.

## Related
- [[MEM.SYSTEM.CONTENT]] — the authoring loop. [[MEM.FEATURE.COURSE_SCREENS]] — the shared render shell.
