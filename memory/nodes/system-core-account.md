---
id: MEM.SYSTEM.CORE_ACCOUNT
title: Core account services (auth, billing, analytics)
type: system
covers: [core/core-auth, core/core-billing, core/core-analytics]
links: [MEM.SYSTEM.CORE_DATA]
status: active
updated: 2026-06-14
---

# Core account services (auth, billing, analytics)

> Account identity, monetization, and telemetry — the commercial/account plumbing.

## What it is / where it lives
- `core-auth` — user identity / sign-in.
- `core-billing` — purchases (gems/Pro); the gem economy that the shop + hearts refill could spend.
- `core-analytics` — usage/telemetry events.

## Rules & gotchas
- Our app is `com.ethicalhacking.app.debug` and opens with NO paywall — billing is present infra, not a gate on the EH_ACADEMY flow. Do not introduce a paywall on the learning path.
- Keep analytics privacy-aware; GDPR/delete-account flows live in feature-legal (see app-shell node).

## Related
- [[MEM.SYSTEM.CORE_DATA]] — account state persists through the data layer.
- [[MEM.FEATURE.GAMIFICATION]] — gems/billing could back heart refills (future).
