---
id: MEM.SYSTEM.IDCONTRACT
title: Stable ID contract (locked permanent IDs)
type: system
covers: [master-book/id_contract.lock.json, tools/portal-generator/book]
links: [MEM.SYSTEM.PORTAL]
status: active
updated: 2026-06-14
---

# Stable ID contract (locked permanent IDs)

> Every hand-authored stable ID is permanent; the build fails if a locked ID disappears.

## What it is / where it lives
- `master-book/id_contract.lock.json` — the locked set (currently 663 STRUCTURAL ids).
- `tools/portal-generator/book/check_id_contract.py` — runs every build, FAILS on a vanished ID.
- `book/lock_ids.py` — extends the contract (append-only; bumps version, never removes).

## Rules & gotchas
- ONLY structural ids are locked: courses, modules, screens, UI components, BLOCKTYPE catalog, lesson/block ids.
- NEVER lock `.CONTENT.*` text-fragment ids (volatile) — locking content breaks the build on any edit. (A past bug locked 3482 content ids; pruned in v10.)
- Auto-derived sub-element ids (`source: compose-subtree`) are volatile, NOT locked.
- After adding new structural ids: run `lock_ids.py` (Playbook D).

## Related
- [[MEM.SYSTEM.PORTAL]] — the portal pages are keyed by these ids.
