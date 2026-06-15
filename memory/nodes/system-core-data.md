---
id: MEM.SYSTEM.CORE_DATA
title: Core data layer (database, datastore, remote-config, network)
type: system
covers: [core/core-database, core/core-datastore, core/core-remote-config, core/core-network]
links: [MEM.SYSTEM.CORE_PLATFORM, MEM.FEATURE.GAMIFICATION]
status: active
updated: 2026-06-14
---

# Core data layer (database, datastore, remote-config, network)

> Where state is persisted, configured, and fetched.

## What it is / where it lives
- `core-database` — Room (or equivalent) local DB for durable records.
- `core-datastore` — preferences DataStore: daily-goal, streak-reminder-hour, etc. (drives Home/Profile streak).
- `core-remote-config` — server-tunable values (e.g. `heartRefillMinutes`, feature flags) read by gamification.
- `core-network` — HTTP/API client layer (the seam for future server-driven content).

## Rules & gotchas
- Gamification reads `heartRefillMinutes` etc. from `core-remote-config` — change tuning there, not in feature code.
- Server-driven content is DEFERRED; `core-network` is the intended swap-in point (lessons are app-assets today).
- Daily goal + streak hour live in `core-datastore` — the source of truth for those, not the screens.

## Related
- [[MEM.FEATURE.GAMIFICATION]] — consumes remote-config + datastore.
- [[MEM.SYSTEM.CORE_PLATFORM]] — structural sibling.
