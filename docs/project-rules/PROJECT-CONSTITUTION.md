# PROJECT CONSTITUTION
## EH Academy — Mandatory Engineering Rules

This document defines the mandatory engineering rules for the platform.

These rules apply to all developers, modules, courses, lessons, features, screens, blocks, registries, generators, previews, and future systems.

**Violation of these rules is considered an architectural defect.**

---

## Rule 1 — Source of Truth

The platform source of truth is:

```
Code
+
Registry
+
Metadata
```

Nothing else.

Generated artifacts are never a source of truth.

The following must be generated, never manually maintained:

- Documentation
- Explorer
- Preview Site
- Search Index
- Reports
- Catalogs

→ See [10-Automation-Rules.md](10-Automation-Rules.md)

---

## Rule 2 — Automation First

If information is manually maintained in more than one place, automation must be preferred.

Before creating a manual document, list, page, or catalog, ask:

> "Can this be generated from Registry + Metadata?"

If yes, generate it.

→ See [10-Automation-Rules.md](10-Automation-Rules.md)

---

## Rule 3 — Stable IDs

Every significant object must have a permanent stable identifier.

```
HOME.TOPBAR
COURSE.TERMUX_EXPLORER
LESSON.COMMAND_INPUT
FEATURE.SSH_TERMINAL
```

Stable IDs must never depend on position, order, or UI layout.

Published IDs must not be renamed.

→ See [09-Stable-ID-Rules.md](09-Stable-ID-Rules.md)

---

## Rule 4 — Registry Visibility

If a system exists, it must be discoverable.

```
CourseRegistry
LessonRegistry
BlockRegistry
FeatureRegistry
UiComponentRegistry
```

Future registries must follow the same pattern.

→ See [07-Registry-Rules.md](07-Registry-Rules.md)

---

## Rule 5 — Metadata Ownership

Every discoverable object must expose metadata.

Metadata exists so systems can generate documentation, search, explorer, preview, and diagnostics without manual maintenance.

→ See [08-Metadata-Rules.md](08-Metadata-Rules.md)

---

## Rule 6 — Lesson Isolation

Each lesson is a self-contained folder.

A lesson owns: Metadata, Blocks, Assets, Tests, Documentation.

Lessons must not depend on other lessons.

→ See [04-Lesson-Authoring-Rules.md](04-Lesson-Authoring-Rules.md)

---

## Rule 7 — Course Isolation

Courses own lesson ordering.

Lessons never know where they appear inside a course.

→ See [05-Course-Rules.md](05-Course-Rules.md)

---

## Rule 8 — Content Modules

Content modules are data providers only.

They provide: `Lesson`, `LessonBlock`, `Metadata`. Nothing else.

Content modules do not own rendering, navigation, registries, or platform services.

→ See [14-Scaling-Rules.md](14-Scaling-Rules.md)

---

## Rule 9 — Renderer Safety

All first-party blocks must be compiler enforced.

`RenderBlock` must remain exhaustive.

Missing renderer coverage must fail compilation.

→ See [06-Block-System-Rules.md](06-Block-System-Rules.md)

---

## Rule 10 — Preview System

Every visual system must eventually be visible inside Platform Preview.

Previews must be generated. Previews must not be maintained manually.

→ See [11-Preview-System-Rules.md](11-Preview-System-Rules.md)

---

## Rule 11 — Searchability

Every discoverable object must be searchable.

If an object cannot be found through platform search, it is incomplete.

→ See [07-Registry-Rules.md](07-Registry-Rules.md)

---

## Rule 12 — Inspectability

Every visual object must expose stable IDs and inspector metadata in developer builds.

Release builds must not expose developer tools.

→ See [03-Development-Rules.md](03-Development-Rules.md)

---

## Rule 13 — PR Completion Checklist

A feature is incomplete unless it has all of the following:

- [ ] Stable ID
- [ ] Registry Entry
- [ ] Metadata (id, name, description, tags, version, sourceFile)
- [ ] Search Visibility
- [ ] Inspector Visibility (if visual)
- [ ] Documentation Metadata
- [ ] Preview Visibility (if visual)
- [ ] Passing Build
- [ ] Passing Tests

→ See [03-Development-Rules.md](03-Development-Rules.md)

---

## Rule 14 — No Manual Lists

The following are forbidden:

- Manual course catalogs
- Manual lesson catalogs
- Manual block catalogs
- Manual feature catalogs
- Manual UI catalogs

These must come from registries.

→ See [10-Automation-Rules.md](10-Automation-Rules.md)

---

## Rule 15 — Scaling Requirement

The platform must support thousands of lessons, hundreds of courses, multiple content modules, and multiple developers without redesigning the architecture.

Content growth must not require engine changes.

→ See [14-Scaling-Rules.md](14-Scaling-Rules.md)

---

## Rule 16 — Anti-Drift Rule

When information appears in multiple places, one place must become the source of truth. Everything else must be generated from it.

→ See [15-Anti-Patterns.md](15-Anti-Patterns.md)

---

## Rule 17 — Architecture Freeze

Architecture changes require evidence from real content.

Do not add new architecture because it seems useful.

Add architecture only when existing content proves a limitation.

→ See [02-Architecture-Principles.md](02-Architecture-Principles.md)

---

## Rule 18 — Platform Principle

The platform must become easier to maintain as it grows.

Every new system should reduce future maintenance effort rather than increase it.

---

## Rule Index

| Rule | Title | Document |
|---|---|---|
| 1 | Source of Truth | [10-Automation-Rules.md](10-Automation-Rules.md) |
| 2 | Automation First | [10-Automation-Rules.md](10-Automation-Rules.md) |
| 3 | Stable IDs | [09-Stable-ID-Rules.md](09-Stable-ID-Rules.md) |
| 4 | Registry Visibility | [07-Registry-Rules.md](07-Registry-Rules.md) |
| 5 | Metadata Ownership | [08-Metadata-Rules.md](08-Metadata-Rules.md) |
| 6 | Lesson Isolation | [04-Lesson-Authoring-Rules.md](04-Lesson-Authoring-Rules.md) |
| 7 | Course Isolation | [05-Course-Rules.md](05-Course-Rules.md) |
| 8 | Content Modules | [14-Scaling-Rules.md](14-Scaling-Rules.md) |
| 9 | Renderer Safety | [06-Block-System-Rules.md](06-Block-System-Rules.md) |
| 10 | Preview System | [11-Preview-System-Rules.md](11-Preview-System-Rules.md) |
| 11 | Searchability | [07-Registry-Rules.md](07-Registry-Rules.md) |
| 12 | Inspectability | [03-Development-Rules.md](03-Development-Rules.md) |
| 13 | PR Checklist | [03-Development-Rules.md](03-Development-Rules.md) |
| 14 | No Manual Lists | [10-Automation-Rules.md](10-Automation-Rules.md) |
| 15 | Scaling Requirement | [14-Scaling-Rules.md](14-Scaling-Rules.md) |
| 16 | Anti-Drift | [15-Anti-Patterns.md](15-Anti-Patterns.md) |
| 17 | Architecture Freeze | [02-Architecture-Principles.md](02-Architecture-Principles.md) |
| 18 | Platform Principle | All documents |
