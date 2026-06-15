---
id: MEM.FEATURE.COURSE_SCREENS
title: Per-course screen shells (the 10 identical course paths)
type: feature
covers: [feature/feature-pentest, feature/feature-recon, feature/feature-webapp, feature/feature-wireless, feature/feature-redteam, feature/feature-forensics, feature/feature-malware, feature/feature-crypto, feature/feature-social, feature/feature-network]
links: [MEM.FEATURE.HOME, MEM.FEATURE.LESSON, MEM.SYSTEM.CONTENT]
status: active
updated: 2026-06-14
---

# Per-course screen shells (the 10 identical course paths)

> One shared design for all 10 courses: each `feature-<course>` renders the same hex lesson path.

## What it is / where it lives
- `feature/feature-{pentest,recon,webapp,wireless,redteam,forensics,malware,crypto,social,network}` —
  near-identical screen modules; each loads its `*_course.json` curriculum and renders the shared
  `core-ui` `hexLessonPath(...)` with the course accent.
- Tapping a hex node → `LessonStartDialog` → opens the engine via `lesson/{courseId}/{lessonId}`.

## Rules & gotchas
- These screens are NOT portal-captured individually (coverage unaffected); the path is captured once via the per-course `*PathPortalCaptureTest`.
- One design only — never reintroduce a per-course bespoke lesson list (4 rival designs were deleted; see log 2026-06-13).
- Course content authoring lives in the content factory, not here — these are just the render shells.

## Related
- [[MEM.FEATURE.HOME]] — Home reuses the same hexLessonPath.
- [[MEM.COURSE.NETWORK]] — the first course authored as data (per-course authoring state).
