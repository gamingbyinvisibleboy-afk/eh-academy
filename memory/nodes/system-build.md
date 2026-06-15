---
id: MEM.SYSTEM.BUILD
title: Master build + delivery pipeline
type: system
covers: [scripts/build.sh, scripts/lib, delivery]
links: [MEM.SYSTEM.PORTAL, MEM.SYSTEM.CONTENT, MEM.ENV.LAPTOP]
status: active
updated: 2026-06-15
---

# Master build + delivery pipeline

> One command builds everything: `./scripts/build.sh`.

## What it is / where it lives
- `scripts/build.sh` — THE master script. Order: real Compose capture → portal
  generation → ID-contract check → coverage → content checks → master book → PDFs → `delivery/`.
- `scripts/lib/` — the steps: `capture.sh`, `portal.sh`, `master_book.sh`, `pdf.sh`,
  `delivery.sh`, `preflight.sh`, `update_memory.sh`, `check_done.sh`.
- `scripts/authoring/` — content + (new) memory tools.

## Key flags
- `--no-compose` skip slow Gradle capture; `--no-screenshots` skip chromium PNGs;
  `--strict-capture` CI gate (fails on any HTML-mock UI element).

## Rules & gotchas
- Never hand-edit `generated-portal/` or `delivery/` — build output, regenerated.
- Smoke test: `./scripts/build.sh --no-compose --no-screenshots` should print
  `coverage 97/97 (100%)` + `✓ Build complete`.
- Real Compose capture needs JDK 17 + Gradle + `/usr/bin/chromium`; no device/emulator.

## Related
- [[MEM.ENV.LAPTOP]] — preflight.sh + gradle caps run here to avoid swap-freeze.
- [[MEM.SYSTEM.PORTAL]] / [[MEM.SYSTEM.CONTENT]] — the two big things it builds.
