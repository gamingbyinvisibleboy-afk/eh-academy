---
id: MEM.COURSE.NETWORK
title: Network Fundamentals course (authoring state)
type: course
covers: [feature/feature-network, content-source/outlines/network.outline.json, content-source/blueprints/network]
links: [MEM.SYSTEM.CONTENT, MEM.FEATURE.LESSON]
status: active
updated: 2026-06-15
---

# Network Fundamentals course (authoring state)

> The first course being authored as DATA via the content factory loop. The template for all others.

## What it is / where it lives
- Outline `content-source/outlines/network.outline.json` — 7 sections, 17 topics, 42 tiny lessons (status per lesson).
- Blueprints `content-source/blueprints/network/...` ; lesson assets `feature-lesson/src/main/assets/lessons/network/*.json`.
- Curriculum `feature/feature-network/src/main/assets/network_course.json` (the hex-path nodes).

## State (update as you author)
- DNS topic: all 6 lessons authored as data (dns_basics, nslookup, record_types, dig, quiz, boss). ~6/42 built.
- 2026-06-15: DNS topic made more **engaging** — enriched all 6 lessons with the
  previously-unused block types: RealWorld stories (FB 2021 outage, MX→provider
  recon), Tip/Warning (cache, ethics), per-lesson Summary "Key Takeaways", varied
  checks (added TextQuestion). Quiz went 1→5 questions; boss is now a 2-stage fight
  (MX then A) with a Solution reveal. All pass validate_lessons + citation integrity.
- Course hex tap → LessonStartDialog → opens engine via `lesson/{courseId}/{lessonId}` (verified on device).
- TOPIC.DNS sourced from Tanenbaum §7.1 (p611-619) + Stevens Ch.14 (p290-296).

## Rules & gotchas
- Align blueprint module id `network_fundamentals` with the JSON curriculum `net_fundamentals` (known mismatch).
- 36 of 42 objectives are "research-blocked" (planned lessons whose topics have no book yet) — source them via `book_search.py --topics`.

## Related
- [[MEM.SYSTEM.CONTENT]] — the loop that authors these lessons.
- [[MEM.FEATURE.LESSON]] — the engine that runs them.
