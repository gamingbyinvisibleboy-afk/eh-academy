---
id: MEM.SYSTEM.CORE_LAB
title: Core lab/terminal/test infra (lab, terminal, testing)
type: system
covers: [core/core-lab, core/core-terminal, core/core-testing]
links: [MEM.FEATURE.TERMINAL, MEM.SYSTEM.CAPTURE]
status: active
updated: 2026-06-14
---

# Core lab/terminal/test infra (lab, terminal, testing)

> The shared machinery behind hands-on practice and the test/capture pipeline.

## What it is / where it lives
- `core-terminal` — the SSH/terminal engine that runs real commands (used by feature-terminal + lesson CommandInput).
- `core-lab` — shared lab/practice infrastructure (scenarios, environments).
- `core-testing` — shared test utilities. NOTE: capture's `LayoutCapture` is its OWN module `:core:core-capture`
  (NOT testFixtures) because Android's Kotlin plugin won't compile Kotlin in testFixtures.

## Rules & gotchas
- Real commands run over SSH via `core-terminal`; with no SSH the engine grades by string-match (no-SSH practice).
- `core-capture` is separate from `core-testing` on purpose (see capture node) — don't merge them.
- A no-SSH/local practice mode for safe commands is a deferred enhancement (lands with the SSH topic).

## Related
- [[MEM.FEATURE.TERMINAL]] — the user-facing terminal/Termux surface.
- [[MEM.SYSTEM.CAPTURE]] — `:core:core-capture` is the dedicated capture module.
