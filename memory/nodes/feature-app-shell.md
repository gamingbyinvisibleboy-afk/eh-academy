---
id: MEM.FEATURE.APP_SHELL
title: App shell (settings, onboarding, legal/GDPR)
type: feature
covers: [feature/feature-settings, feature/feature-onboarding, feature/feature-legal]
links: [MEM.SYSTEM.BUILD]
status: active
updated: 2026-06-14
---

# App shell (settings, onboarding, legal/GDPR)

> The frame around the product: first-run, preferences, and legal/consent.

## What it is / where it lives
- `feature-settings` — SCREEN.SETTINGS (the proven capture recipe template; clear-progress dialog).
- `feature-onboarding` — first-run flow + goal picker (SCREEN.ONBOARDING.GOAL_PICKER: Casual/Regular/Intense).
- `feature-legal` — SCREEN.GDPR + terms; delete-account / clear-data flows.

## Rules & gotchas
- SCREEN.GDPR + SCREEN.TERMINAL_PROFILE + UnlockDialog are registered + captured but currently DEAD CODE (not wired into AppNavGraph) — noted in their registry descriptions.
- Settings is the canonical "make a screen capturable" example (stateless `SettingsScreenContent` + tagged root) — copy its shape for new screens.

## Related
- [[MEM.SYSTEM.BUILD]] — capture infra pattern these screens follow.
