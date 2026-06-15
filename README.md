# EH Academy — Cybersecurity Education Course App

> An Android (Kotlin + Jetpack Compose) app that teaches **defensive cybersecurity
> fundamentals** through structured, interactive lessons. Educational use only.

EH Academy helps beginners learn core security and networking concepts (how DNS
works, how network protocols behave, reading command output, etc.) by **doing** —
short lessons follow a fixed teaching flow and learners practice benign commands in
a controlled, authorized lab. It is a learning platform, **not** a tool for
attacking real systems.

## Why this project is interesting (engineering)
- **Lessons-as-data.** A lesson is a JSON document (metadata + ordered blocks) loaded
  by one engine + renderer set — thousands of lessons add zero new code.
- **Sourced content factory.** Lessons are *generated from licensed reference books*
  via an approval-gated loop (research → blueprint → scaffold → author → build), with
  per-block citations — never written from memory.
- **Generated "Platform Portal."** A browsable site is generated from the real code
  and the actual rendered Compose UI ("the APK is the source of truth") — every
  screen/lesson/component gets a page with a permanent stable ID and a real screenshot.
- **Build-verified memory system.** A registry of small documentation nodes + a work
  board + guardrails keep the project self-documenting and resumable at scale.

## Scope & ethics
- **Defensive / educational** content only; all hands-on practice targets a controlled,
  **authorized** lab — never third-party or production systems.
- The curriculum references published security textbooks for accuracy. **Those
  copyrighted PDFs and their extracted text are intentionally NOT included** in this
  repository (see `.gitignore`); only original code and lesson scaffolding are here.

## Build
Android app: standard Gradle (JDK 17). Tooling/portal: `./scripts/build.sh`.

## Status
Active personal/educational project. Independent, self-taught developer.

---
*This repository is shared as evidence of a legitimate educational software project.*
