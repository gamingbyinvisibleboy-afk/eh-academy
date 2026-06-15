---
id: MEM.SYSTEM.PORTAL
title: Platform Portal generator
type: system
covers: [tools/portal-generator, generated-portal]
links: [MEM.SYSTEM.CAPTURE, MEM.SYSTEM.IDCONTRACT]
status: active
updated: 2026-06-14
---

# Platform Portal generator

> The generated website that mirrors the real app — one drill-down page per node.

## What it is / where it lives
- `tools/portal-generator/main.py` — orchestrator: scan → previews → PNGs → overlay → pages → search.
- `scanner/` (merge.py is core) → flat `generated-portal/registry_export.json` of PlatformEntry nodes.
- `previews/` HTML mock + real-PNG (playwright/chromium); `pages/` page gen; `search/` index; `book/` ID lock+check.
- `coverage.py` — real-vs-mock %; `.venv/` drives `/usr/bin/chromium` (system playwright is broken).

## Rules & gotchas
- "The APK is the source of truth" — pages are generated from real code + real captured UI, never hand-drawn.
- A registered UI element on the HTML mock is a defect; `--strict-capture` enforces it.
- `scan_lessons.py` reads BOTH Kotlin lesson folders AND `assets/lessons/**.json` (data lessons).
- New object KIND → add a `scan_<type>.py` and wire into `merge.py` (Playbook F).

## Related
- [[MEM.SYSTEM.CAPTURE]] — supplies the real screenshots + bounds the portal overlays.
- [[MEM.SYSTEM.IDCONTRACT]] — the locked IDs the portal pages are keyed by.
