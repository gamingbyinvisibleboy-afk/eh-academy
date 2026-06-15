# Platform Overview

**Read time: ~8 minutes.**
After this page you will understand what this platform is and how its parts fit together. You do not need to understand implementation details yet.

---

## What is this project?

EH Academy is an interactive cybersecurity education course app for Android (defensive security training). Students learn by doing — they type real commands over SSH, answer questions, and complete structured lessons inside the app.

The platform is designed to support thousands of lessons across dozens of topic areas (Linux, networking, web security, forensics, etc.) without the engine or developer tools ever needing to change when new content is added.

---

## The four layers

```
Content         — lessons, courses, blocks (data only)
Engine          — renders lessons, executes commands, tracks progress
Registries      — discover and index everything at startup
Developer Tools — inspect, search, and browse all registered objects
```

Each layer knows only about the layer directly below it. Content knows nothing about rendering. The engine knows nothing about specific courses. This separation is what makes the platform scale.

---

## What is the lesson engine?

The lesson engine (`feature-lesson`) is the single renderer for all lessons across all courses.

A lesson is an ordered list of **blocks**. The engine renders each block in sequence. When a block requires student input (typing a command, answering a question), the engine waits for a correct answer before advancing.

The engine does not know which course a lesson belongs to. It does not know what topic the lesson covers. It only knows how to render blocks and track progress through them.

---

## What are blocks?

A block is one unit of content in a lesson. Every lesson is built from blocks.

**Read-only blocks** — the student reads, then the lesson continues automatically:
- `Why` — explains why this topic matters
- `Concept` — introduces a concept
- `Theory` — detailed technical explanation
- `Example` — shows code or a command with optional output
- `Tip`, `Warning`, `Hint`, `Summary` — supporting content

**Interactive blocks** — the student must respond correctly to advance:
- `CommandInput` — student types a command executed over SSH
- `TextQuestion` — student types a short text answer
- `MultipleChoice` — student selects from options
- `Challenge` — open-ended task, any accepted command passes
- `Assessment` — mini-test that can unlock skipping

A lesson author assembles blocks in any order. There is no required structure — a lesson can be pure theory with multiple choice, or a hands-on command sequence, or a challenge-only format.

---

## What are content modules?

A content module is a Gradle library that produces lessons. It contains only data — no rendering, no routing, no UI.

Currently all lessons live inside `feature-debug-lab` (the development course). The production architecture separates them into dedicated modules:

```
content-termux/      ← Termux Explorer lessons
content-linux/       ← Linux Fundamentals lessons
content-networking/  ← Networking lessons
content-security/    ← Security concepts lessons
```

Each module calls `LessonRegistry.register(MY_LESSONS)` once at app startup. After that, the engine, search, inspector, and developer tools all pick up the new lessons automatically.

---

## What are registries?

Registries are runtime indexes. At startup, every lesson, block, course, and feature registers itself. After that, anything in the platform can be found by ID, searched by keyword, or browsed in the developer tools.

The registries are:

| Registry | What it holds |
|---|---|
| `CourseRegistry` | All courses |
| `LessonRegistry` | All lessons |
| `BlockRegistry` | Every block from every lesson |
| `FeatureRegistry` | Platform capabilities |
| `UiComponentRegistry` | All screens and UI components |
| `RegistryHub` | Everything, aggregated |

You never query individual registries from UI code. All queries go through `PlatformSearchEngine`.

---

## What is a stable ID?

Every object in the platform has a permanent, human-readable ID:

```
COURSE.TERMUX_EXPLORER
LESSON.TX_FIRST_COMMAND_PWD
LESSON.TX_FIRST_COMMAND_PWD.BLOCK.TX03_CMD
FEATURE.LESSON_ENGINE
SCREEN.HOME
```

IDs are permanent. Once a lesson ships to users, its ID never changes. Progress tracking, achievements, and cloud sync all depend on ID stability. If you change a shipped ID, you break every user who has progress on that lesson.

---

## What is the source of truth?

`RegistryHub` is the single source of truth at runtime. Every registry contributes its entries to `RegistryHub` at startup. Platform search, the tree browser, and the inspector all read from `RegistryHub`.

`EthicalHackingApplication.kt` is the wiring point — it calls all registrations in the correct order and contributes them to `RegistryHub`.

---

## What are the developer tools?

The developer tools are a set of screens accessible from the Terminal Debug Lab course:

- **Developer Tools Hub** — entry point, registry health, ID convention reference
- **Platform Tree** — browse the full hierarchy of all registered objects
- **Platform Search** — search all registries by ID, name, tag, or metadata
- **Platform Inspector** — tap any composable in dev builds to see its stable ID

These tools are dev-only. They are never visible in production builds.

---

## Where to go next

| You want to... | Read next |
|---|---|
| Add a lesson to an existing course | `02-Add-Your-First-Lesson.md` |
| Create a new course | `03-Add-Your-First-Course.md` |
| Understand how discovery works | `04-How-Registries-Work.md` |
| Understand how lessons render | `05-How-The-Engine-Works.md` |
| Understand the full architecture | `06-Architecture-Deep-Dive.md` |
