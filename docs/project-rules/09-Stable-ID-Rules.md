# Stable ID Rules

## What a Stable ID Is (Rule 3)

A stable ID is a permanent, hierarchical, human-readable identifier assigned to every significant platform object at creation time and never changed after release.

Stable IDs are the primary key of the platform. User progress, achievements, analytics events, cloud lab sessions, and all automation reference objects by stable ID.

**Changing a released stable ID is a data migration event, not a rename.**

---

## ID Format

```
SEGMENT.SEGMENT.SEGMENT
```

Rules:
- ALL_CAPS
- Dots as separators
- Hierarchical — child IDs contain parent IDs
- Human-readable — a developer reading the ID knows what it refers to
- Position-independent — never contains index numbers or screen coordinates

---

## ID Examples by Type

**Courses:**
```
COURSE.TERMUX_EXPLORER
COURSE.LINUX_FUNDAMENTALS
COURSE.NETWORKING
COURSE.WEB_SECURITY
COURSE.PENETRATION_TESTING
```

**Lessons:**
```
LESSON.TX_WHAT_IS_TERMUX
LESSON.TX_TERMINAL_BASICS
LESSON.TX_FIRST_COMMAND_PWD
LESSON.TX_LISTING_FILES_LS
```

**Blocks:**
```
LESSON.TX_FIRST_COMMAND_PWD.BLOCK.TX03_WHY
LESSON.TX_FIRST_COMMAND_PWD.BLOCK.TX03_CONCEPT
LESSON.TX_FIRST_COMMAND_PWD.BLOCK.TX03_CMD
LESSON.TX_FIRST_COMMAND_PWD.BLOCK.TX03_SUMMARY
```

**UI Components:**
```
HOME.TOPBAR
HOME.TOPBAR.SEARCH
HOME.TOPBAR.XP_COUNTER
HOME.COURSES
HOME.COURSES.TERMUX_EXPLORER
LESSON.ACTION_BAR
LESSON.ACTION_BAR.CHECK_BUTTON
SETTINGS.DEVELOPER_TOOLS
```

**Features:**
```
FEATURE.SSH_TERMINAL
FEATURE.LESSON_ENGINE
FEATURE.PLATFORM_SEARCH_ENGINE
FEATURE.DEVELOPER_TOOLS
```

---

## Naming Rules

**Use domain terms, not implementation terms:**
```
LESSON.TX_FIRST_COMMAND_PWD        ← domain term (the pwd command)
LESSON.LESSON_003_FIRST_COMMAND    ← FORBIDDEN — implementation detail (folder name)
LESSON.ITEM_3                      ← FORBIDDEN — positional
```

**Use the subject, not the format:**
```
COURSE.TERMUX_EXPLORER             ← CORRECT
COURSE.COURSE_ONE                  ← FORBIDDEN — generic
```

**Parent IDs prefix children:**
```
HOME.TOPBAR                        ← parent
HOME.TOPBAR.SEARCH                 ← child of TOPBAR
HOME.TOPBAR.XP_COUNTER             ← sibling of SEARCH
```

---

## The Release Freeze Rule

Before a feature is released to users:
- Stable IDs may be changed freely during development
- Stable IDs should be finalized before the first release

After a feature is released to users:
- Stable IDs are frozen
- Any change requires a data migration plan
- Progress records, achievements, and analytics must be migrated

When in doubt: freeze the ID early. It costs nothing to finalize it during development. It costs a lot to migrate it after release.

---

## Version vs. ID Change

When behavior changes, increment `version`. When an object is fundamentally different, create a new object with a new ID and deprecate the old one.

```kotlin
// Version increment — same lesson, improved content
version = 2   // CORRECT when improving an existing lesson

// New ID — the lesson was replaced by something different
"LESSON.TX_FIRST_COMMAND_PWD_V2"  // use this if the lesson is a replacement
```

---

## ID Assignment Timing

Assign the stable ID when the object is created.

Do not defer ID assignment to "when it's ready for release."

Stable IDs should be in the registry and visible in Platform Search from the first commit.

---

## What Stable IDs Enable

With stable IDs:
- Platform Search finds any object instantly
- Inspector shows the exact stable ID of anything on screen
- Documentation links directly to source
- Analytics are structured and queryable
- Preview system labels every block precisely
- Future cloud labs can reference exact blocks

Without stable IDs, none of this works.
