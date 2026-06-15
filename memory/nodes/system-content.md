---
id: MEM.SYSTEM.CONTENT
title: Content factory (books -> lessons)
type: system
covers: [content-source, scripts/authoring/scaffold_lesson.py, scripts/authoring/storyboard.py]
links: [MEM.SYSTEM.LIBRARY, MEM.FEATURE.LESSON]
status: active
updated: 2026-06-15
---

# Content factory (books -> lessons)

> The scalable pipeline that turns sourced book knowledge into authored lessons.

## 📑 READ THESE BEFORE TOUCHING ANY LESSON (do NOT skip — these are the standard)
1. `content-source/CONTENT_SYSTEM.md` — the full manual (THE ONE RULE + the loop + DoD).
2. `content-source/LESSON_SCHEMA.md` — the lesson JSON contract (fields + block types).
3. `content-source/STRUCTURE.md` — folder/hierarchy layout.
4. `content-source/blueprints/_TEMPLATE.md` — the canonical blueprint to copy.
5. `content-source/storyboard/<course>/index.pdf` — the visual storyboard of pages.

**THE ONE RULE:** lessons are **GENERATED from sourced books via the approval-gated
loop** (research → blueprint `status: approved` → `scaffold_lesson.py` → author → build),
**never freehand-written/edited from memory.** To change an existing lesson, edit its
**blueprint** (cite BOOK.* + pages, keep REAL command output) and re-scaffold/author —
do not hand-hack the JSON in a way that drifts from its blueprint + sources.

## What it is / where it lives
- `content-source/` — `library.json` (BOOK.*), `topics.json` (TOPIC.*), `outlines/<course>.outline.json`,
  `blueprints/<course>/<section>/<topic>/<lesson>.md`, `STRUCTURE.md`, `LESSON_SCHEMA.md`.
- Hierarchy: Course → Section → Topic → Lesson → Page; one lesson = one idea.
- Tools (`scripts/authoring/`): `scaffold_lesson.py` (blueprint → JSON lesson asset),
  `storyboard.py` (visual HTML/PDF of every page), `validate_lessons.py`, `lint_content.py`,
  `citation_integrity.py`, `objective_coverage.py`, `content_status.py`.

## Rules & gotchas
- LOCKED teaching style: Mission → Concept ≤2 lines → Output[real] → CommandInput → Why → MultipleChoice;
  lead with the live phenomenon, name it after, every command produces REAL captured output.
- Lessons are DATA: `scaffold_lesson.py` writes `feature-lesson/src/main/assets/lessons/<course>/<lesson>.json`
  (no Kotlin, no aggregator). Validator gates the build.
- Per-block citations live in the blueprint `citations:` map; uncited blocks inherit `sources[0]`.
- New TOPIC.* ids are NEVER auto-created — `suggest_topics.py` writes candidates for human review only.

## Related
- [[MEM.SYSTEM.LIBRARY]] — where the sourced knowledge comes from.
- [[MEM.FEATURE.LESSON]] — the engine that renders the authored JSON.
