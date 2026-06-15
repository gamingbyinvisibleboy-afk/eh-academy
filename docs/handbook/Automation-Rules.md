# Automation Rules

This document defines what the system handles automatically and what requires a deliberate developer decision. Read this before making any change that touches registries, metadata, or documentation.

---

## The Rule

> **If it is not in the registry, the system does not know it exists.**  
> **If it is in the registry, the system handles its integration automatically.**

This is not a convention. It is a hard constraint enforced at two levels:

- **Runtime:** `CourseRegistry.all` is the live list. A course not in `courseEntries` does not appear in `HomeScreen`, `PathScreen`, or `SearchIndex`, regardless of what files exist on disk.
- **Compile time:** A `LessonBlock` subtype not handled in `RenderBlock.kt` causes a compilation failure. A block class that compiles but has no renderer is caught at compile time, not at runtime.

---

## What Is Automatic (Do Not Do These Manually)

### When you add a CourseEntry to `courseEntries`:

| What happens | Where it happens |
|---|---|
| Course appears in the home grid | `HomeScreen` reads `CourseRegistry.all` |
| Course appears in the learning path | `PathScreen` reads `CourseRegistry.all` |
| Course becomes searchable by title and subtitle | `SearchIndex` reads `CourseRegistry.all` |
| Course navigation routes are registered | `courseEntries.forEach { course.registerRoutes(...) }` in `AppNavGraph` |
| Course is accessible to progress tracking | `ProgressRepository` uses the course `id` field |

You do not write navigation routes in `AppNavGraph.kt` for a new course. You do not add the course to `HomeScreen`. You do not update the search index. These all read from the registry.

### When you add a LessonBlock subtype:

| What happens | Where it happens |
|---|---|
| Compiler flags `RenderBlock.kt` until a renderer is added | Kotlin `when` exhaustiveness on sealed class |
| Block is available in the `lesson { }` DSL after you add a DSL function | `LessonDsl.kt` |
| Block carries `BlockMetadata` for difficulty, tags, estimatedSeconds | Inherited `open val metadata` in base class |
| Block is passable to any `Lesson` and processed by `LessonEngineViewModel` | No changes to engine required |

### When you register a TerminalConnectionFactory:

| What happens | Where it happens |
|---|---|
| The connection type becomes creatable anywhere in the system | `TerminalConnectionRegistry.create(config)` |
| `TerminalSessionManager` can establish sessions of the new type | No changes to SessionManager required |
| `TerminalConnectionRegistry.supportedTypes()` lists the new type | Automatically |

---

## What Is Manual (Requires a Developer Decision)

These things cannot and should not be automated. They require judgment.

### UI and UX design

A new block type needs a renderer. The renderer's visual design — colors, spacing, what information to show, how to handle long text — requires human design decisions. The system will tell you a renderer is missing (compile error), but it cannot design the renderer for you.

### Learning content quality

The DSL makes lesson authoring mechanical. Whether a lesson teaches the concept well, uses the right sequence, is appropriately challenging, and gives good feedback — these are editorial decisions. The system has no opinion on content quality.

### Validation logic

`CommandInputValidator`, `MultipleChoiceValidator`, and `TextQuestionValidator` define what counts as a correct answer. These contain business logic: prefix matching rules, case sensitivity handling, regex evaluation. These decisions must be made deliberately. The system enforces that a validator is used; it does not decide the rules.

### Architecture decisions

Which layer a new concept belongs to, whether a new registry is needed, whether an existing block type should be split into two — these are architectural decisions that require judgment. Adding code to the wrong layer creates technical debt.

### Access control and billing

Whether a course is locked behind a purchase, which features require a subscription — these decisions live in `core/core-billing/` and require deliberate integration. The registry does not manage access.

---

## Documentation: Current State vs. Target

**Today:** Documentation is written manually. This handbook exists as manually-maintained markdown files in `docs/handbook/`.

**Target:** The Automation Layer (see `Architecture.md`) will generate catalogs from registry data at build time. When that layer is implemented:

- `docs/generated/blocks.md` — generated from `LessonBlock` subtypes + `BlockMetadata`
- `docs/generated/courses.md` — generated from `CourseRegistry.all`
- `docs/generated/validators.md` — generated from validator objects

**Until the automation layer is built:** Do not create manually-maintained lists of blocks, courses, or validators. These lists go stale. The code is the authoritative list.

---

## Anti-Patterns

The following are signs that automation rules are being violated:

| Anti-pattern | Why it's wrong |
|---|---|
| Hardcoding a course list anywhere other than `courseEntries` | Creates a second source of truth that can diverge |
| A block renderer that contains validation logic | Validation belongs in the block's validator object |
| A manually-maintained `README.md` listing all block types | Will be stale within weeks; use the code |
| Navigation routes added to `AppNavGraph.kt` for a new course | Route registration is `CourseEntry.registerRoutes()`'s job |
| Calling `TerminalConnectionRegistry.create()` without registering the factory | Throws at runtime with a helpful error |
| A `when(block)` branch in `LessonEngineViewModel` for a new block type | Correctness evaluation belongs in the block's validator |

---

## Summary

```
To make something exist in the system:        REGISTER IT
To make something work in the system:         IMPLEMENT IT + REGISTER IT
To document something in the system:          [planned] register it with metadata
To manually maintain a list of things:        DO NOT — the registry is the list
```
