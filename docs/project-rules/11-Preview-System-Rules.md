# Preview System Rules

## Purpose (Rule 10)

The Preview System answers the question the Platform Explorer does not:

**"What does the user actually see?"**

The Explorer answers: what exists.
The Preview answers: what it looks like.

Content authors, reviewers, QA, and developers should be able to review any lesson or screen without building the APK.

---

## What Gets Previewed

Every visual object must eventually appear in the Preview System:

| Object | Preview Location | Auto-Updated |
|---|---|---|
| Lessons | `generated-platform-preview/lessons/` | Yes |
| Courses | `generated-platform-preview/courses/` | Yes |
| Block types | `generated-platform-preview/blocks/` | Yes |
| Screens | `generated-platform-preview/screens/` | Yes (wireframes) |
| UI Components | `generated-platform-preview/components/` | Yes |

---

## Generation Rule (Rule 10)

Previews must be generated. Previews must never be maintained manually.

```
Code + Registry + Metadata
         ↓
parse_registry.py
         ↓
registry.json (with block content + section order)
         ↓
generate_preview.py
         ↓
generated-platform-preview/
```

If a preview is out of date, run `./scripts/generate_docs.sh`. Never edit preview HTML directly.

---

## Lesson Preview Fidelity

A lesson preview must show blocks in the same order they appear in the APK.

Block order is determined by `section() { include() }` in `Lesson.kt`, not by file sort order.

```kotlin
// Lesson.kt section order determines preview order
section("Why This Matters") {
    include(WhyBlock)   ← rendered first
    include(ConceptBlock)
}
section("Try It") {
    include(CommandBlock) ← rendered after concept
}
```

The parser extracts this ordering via `parse_section_blocks()` and the preview generator renders it in this exact sequence.

---

## Theme Synchronization Rule

The preview site must not invent its own design language.

Colors in `generate_preview.py` mirror the Kotlin source exactly:

| Kotlin source | CSS equivalent |
|---|---|
| `LessonColors.kt` → `BgDark = Color(0xFF0A0E1A)` | `BG_DARK = '#0A0E1A'` |
| `LessonColors.kt` → `Accent = Color(0xFF00FF88)` | `ACCENT = '#00FF88'` |
| `Color.kt` → `EHSurface = Color(0xFF111827)` | `BG_CARD = '#111827'` |

When `LessonColors.kt` or `Color.kt` changes:
1. Update the corresponding constant in `generate_preview.py`
2. Run `./scripts/generate_docs.sh`
3. Previews and APK are now synchronized

---

## What Previews Show

**Lesson previews show:**
- Phone frame with TopBar (lesson title, SSH chip, XP chip, progress bar)
- All blocks rendered in section order with actual content
- Stable ID of every block in small monospace below the card
- Metadata panel: stable ID, difficulty, XP, minutes, tags, prerequisites, full block list

**Block type previews show:**
- Real example instances from actual lessons (up to 2)
- Usage count across all lessons
- Interactive vs read-only badge
- Kotlin type signature

**Screen previews show:**
- Phone frame wireframe matching the screen layout
- Stable IDs of registered components
- Notes on what the screen contains

**Course previews show:**
- Lesson list grouped by stage
- Per-lesson: difficulty, XP, interactive count, stable ID
- Links to individual lesson previews

---

## Stable IDs in Developer Mode

Every block in every lesson preview shows its stable ID:

```
LESSON.TX_FIRST_COMMAND_PWD.BLOCK.TX03_CMD
```

This enables precise communication between developers, QA, and content authors:

> "The `LESSON.TX_FIRST_COMMAND_PWD.BLOCK.TX03_CMD` block shows the wrong hint text"

is better than:

> "The third block in the pwd lesson has a bug"

---

## Updating When Adding New Block Types

When a new `LessonBlock` subtype is added:

1. Add the Kotlin data class to `LessonBlock.kt`
2. Add a renderer composable (for the APK)
3. Add `render_block()` case in `generate_preview.py`
4. Add `_synthetic_content()` entry in `generate_preview.py`
5. Add the type name to `KNOWN_BLOCK_TYPES` in `parse_registry.py`
6. Run `./scripts/generate_docs.sh`

The block type preview page appears automatically.
