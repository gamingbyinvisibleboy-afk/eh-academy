---
id: MEM.FEATURE.LEARNER
title: Learner surfaces (bookmarks, notes, certificates, path, search, profile)
type: feature
covers: [feature/feature-bookmarks, feature/feature-notes, feature/feature-certificates, feature/feature-path, feature/feature-search, feature/feature-profile]
links: [MEM.FEATURE.HOME, MEM.SYSTEM.PORTAL]
status: active
updated: 2026-06-14
---

# Learner surfaces

> The learner's personal content + navigation screens.

## What it is / where it lives
- `feature-notes` / `feature-bookmarks` — saved notes + bookmarked lessons (SCREEN.NOTES is the guidebook target from the section card).
- `feature-certificates` — completion certificates; `feature-profile` — user profile + streak/XP summary.
- `feature-path` — SCREEN.PATH (still a TODO placeholder; renders no lessons — not a competing design).
- `feature-search` — in-app content search.

## Rules & gotchas
- The home SECTION_CARD guidebook zone `opensId("SCREEN.NOTES")` → feature-notes; keep that edge intact.
- SCREEN.PATH is intentionally an empty placeholder — if implemented, use the shared `hexLessonPath` (don't invent a new design).

## Related
- [[MEM.FEATURE.HOME]] — section card links here (notes).
