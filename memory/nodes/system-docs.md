---
id: MEM.SYSTEM.DOCS
title: Documentation catalog (every guidance doc, by cluster)
type: system
covers: [docs, UI_MAP.md, STATUS.md, .github/SECRETS_REFERENCE.md, loadtest/README.md]
links: [MEM.SYSTEM.CONTENT, MEM.MEMORY.SYSTEM, MEM.FEATURE.COURSE_SCREENS]
status: active
updated: 2026-06-15
---

# Documentation catalog — DON'T skip these

> The project's guidance lives in many `.md`/`.pdf`/`.html` files outside the code.
> Past work kept skipping them. This node is the index: find the right doc here,
> then read it BEFORE acting in that area. Run `memory_registry.py --docs` to audit.

## docs/ — the human handbook (read these first for any onboarding)
- **Entry points:** `docs/START_HERE.md` → `docs/INDEX.md` → `docs/ONBOARDING_BOOK.md`
  → `docs/PORTAL_USAGE.md`; AI track: `docs/FOR_AI_AGENTS.md`.
- **`docs/project-rules/`** — THE CONSTITUTION: `PROJECT-CONSTITUTION.md` + 15 numbered
  rule files (01-Vision … 15-Anti-Patterns: architecture, lesson-authoring, course,
  block, registry, stable-id, automation, preview, testing, release, scaling). **These
  are binding rules — read the relevant one before changing that area.**
- **`docs/handbook/`** — deep guides: Architecture, Platform/Scalability-Architecture,
  Architectural-Rules, Automation-Rules, Block-System-Guide, Lesson-Structure-Guide,
  Content-Author-Quick-Start, Feature-Development-Guide, Example-Flows.
- **`docs/handbook/onboarding/`** — numbered 01-Platform-Overview … 06-Architecture-Deep-Dive.

## content-source/ — content authoring standard → see [[MEM.SYSTEM.CONTENT]]
`CONTENT_SYSTEM.md`, `LESSON_SCHEMA.md`, `STRUCTURE.md`, `blueprints/_TEMPLATE.md`,
`storyboard/<course>/index.pdf`. **THE ONE RULE lives there.**

## Production status (per area)
- `STATUS.md` (root) + `feature/<course>/STATUS.md` (10 courses) — what's built vs planned.

## Misc / operational
- `UI_MAP.md` — UI element map. `.github/SECRETS_REFERENCE.md` — CI secrets.
- `loadtest/README.md` — load testing. `master-book/` + `delivery/` are GENERATED (don't hand-edit).

## memory/ — this system → see [[MEM.MEMORY.SYSTEM]]
`PROJECT_MEMORY.md` (hub), `MEMORY_SYSTEM.md`, `PROMPTS.md`, `nodes/`, `log/`.

## Rule
New guidance doc added? Point a node at it (or list it here) so `--docs` stays clean.
