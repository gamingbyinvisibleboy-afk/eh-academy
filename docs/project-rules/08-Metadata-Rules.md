# Metadata Rules

## Why Metadata Exists (Rule 5)

Metadata is the machine-readable description of every platform object.

Every automated system — documentation, search, explorer, preview, diagnostics — reads metadata. Without metadata, automation cannot work.

Writing metadata is not optional. It is how the platform self-documents.

---

## Required Fields for Every Entry

Regardless of type, every `PlatformEntry` must have:

| Field | Type | Rule |
|---|---|---|
| `id` | `String` | Stable ID, follows `09-Stable-ID-Rules.md` |
| `displayName` | `String` | Human-readable, title case |
| `description` | `String` | One sentence minimum, what this object does |
| `tags` | `List<String>` | At least 2 tags, lowercase |
| `version` | `Int` | Starts at 1, increments on breaking changes |
| `sourceFile` | `String` | Relative path from repo root to defining file |

An entry missing any of these fields is incomplete.

---

## Metadata by Entry Type

### LESSON entries

```kotlin
metadata = mapOf(
    "lessonId"        to "tx_first_command_pwd",
    "courseId"        to "termux-explorer",
    "stage"           to "FOUNDATION",
    "difficulty"      to "BEGINNER",
    "xpReward"        to "50",
    "estimatedMinutes" to "5",
    "blockCount"      to "6",
    "interactiveCount" to "1",
    "published"       to "true",
)
```

### BLOCK entries

```kotlin
metadata = mapOf(
    "blockId"       to "tx03_cmd",
    "blockType"     to "CommandInput",
    "lessonId"      to "tx_first_command_pwd",
    "courseId"      to "termux-explorer",
    "isInteractive" to "true",
    "orderIndex"    to "3",
)
```

### FEATURE entries

```kotlin
metadata = mapOf(
    "isDevOnly"  to "false",
    "version"    to "1",
    "sourceFile" to "core-registry/.../PlatformSearchEngine.kt",
)
```

### UI_COMPONENT entries

```kotlin
metadata = mapOf(
    "componentType" to "SCREEN",
    "parentId"      to "ROOT",
    "sourceFile"    to "feature-home/.../HomeScreen.kt",
    "isDevOnly"     to "false",
)
```

---

## Description Quality Rules

A description must answer: **"What does this do?"**

**Too vague — forbidden:**
```
description = "A lesson about commands"
description = "Some screen"
description = "Block"
```

**Correct:**
```
description = "Teaches the pwd command for finding the current working directory in Termux"
description = "Home screen showing active course cards and quick action buttons"
description = "Interactive block requiring the student to type a terminal command via SSH"
```

---

## Tag Rules

Tags are used for search and filtering. Follow these rules:

- Lowercase only (`"terminal"`, not `"Terminal"`)
- No spaces — use hyphens for multi-word tags (`"ssh-connection"`)
- At least 2 tags per entry
- Tags must describe the domain, not the type:

```kotlin
// FORBIDDEN — type redundancy
tags = listOf("lesson", "block")

// CORRECT — domain descriptors
tags = listOf("terminal", "pwd", "filesystem", "navigation")
```

---

## Version Rules

`version` starts at 1. Increment when:

- The stable ID changes (breaking — see `09-Stable-ID-Rules.md`)
- The entry's behavior changes in a way that affects existing user data
- The metadata structure changes

Do not increment version for:
- Bug fixes that do not affect user data
- Description or tag improvements
- New blocks added to an existing lesson (increment lesson version)

---

## The Metadata Map

`PlatformEntry.metadata: Map<String, String>` is intentionally untyped.

This allows future systems to read arbitrary key-value data without engine changes.

A documentation generator, difficulty analyzer, or content audit tool can read all metadata by calling `RegistryHub.findByType(EntryType.LESSON)` and reading `.metadata` — with zero code changes to the engine or registries.

When adding new metadata keys, use lowercase snake_case:
```kotlin
"xpReward" to "50"           // CORRECT
"XpReward" to "50"           // FORBIDDEN
"xp_reward" to "50"          // acceptable but inconsistent — prefer camelCase
```
