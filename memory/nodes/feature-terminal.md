---
id: MEM.FEATURE.TERMINAL
title: Terminal & Termux setup (SSH-backed command practice)
type: feature
covers: [feature/feature-terminal]
links: [MEM.FEATURE.LESSON, MEM.SYSTEM.CAPTURE]
status: active
updated: 2026-06-14
---

# Terminal & Termux setup (SSH-backed command practice)

> The real-command surface: connect over SSH, run commands, and the Termux onboarding lesson.

## What it is / where it lives
- `feature-terminal` — Terminal/Session/Verification screens, `TermuxSetupLesson.kt` (852-line lesson;
  uses a `TermuxSetupActions` holder), SSH connection sheet (`HOME.TOPBAR.SSH_STATUS.SHEET`).
- Commands in lessons run over SSH when connected; the engine grades by string-match when NOT connected (no-SSH practice).

## Rules & gotchas
- "SSH not connected" is expected for `CommandInput` without a connection — safe commands (nslookup/dig/ls) are graded offline by matching the typed command.
- Deferred: a proper no-SSH/local practice mode + teaching SSH itself belongs to the future SSH topic.
- `TermuxSetupLesson.kt` is the largest hand-written Kotlin file — keep further lessons as DATA (assets/lessons JSON), not Kotlin.

## Related
- [[MEM.FEATURE.LESSON]] — the engine that runs terminal commands.
