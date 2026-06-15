# Course Rules

## Course Isolation (Rule 7)

Courses own lesson ordering. Lessons never know where they appear inside a course.

```kotlin
// CORRECT — lesson knows its courseId, nothing else
const val COURSE_ID = "termux-explorer"

// FORBIDDEN — lesson knowing its position in a course
const val LESSON_INDEX = 3
const val NEXT_LESSON = "LESSON.TX_LISTING_FILES"
```

The course determines order. The lesson is unaware of it.

---

## Required Course Entry Fields

Every course must implement `CourseEntry` with all fields populated:

```kotlin
class TermuxExplorerEntry : CourseEntry {
    override val id          = "termux-explorer"
    override val title       = "Termux Explorer"
    override val subtitle    = "Master the Android terminal"
    override val icon        = "💻"
    override val color       = 0xFF00FF88
    override val route       = AppNavGraph.Routes.TERMUX_EXPLORER
    override val stableId    = "COURSE.TERMUX_EXPLORER"
    override val description = "From zero to confident terminal user on Android"
    override val tags        = listOf("termux", "terminal", "linux", "beginner")
    override val version     = 1
    override val sourceFile  = "feature-debug-lab/.../TermuxExplorerEntry.kt"
}
```

A course with missing fields is an authoring defect.

---

## Stage Organization

Every lesson in a course must be assigned to a stage.

Stages define the learning progression within a course:

```kotlin
// Common stage names — use consistently
const val STAGE = "FOUNDATION"    // no prior knowledge needed
const val STAGE = "CORE"          // main skill-building
const val STAGE = "INTERMEDIATE"  // extends core concepts
const val STAGE = "ADVANCED"      // complex application
const val STAGE = "ASSESSMENT"    // mastery verification
```

A course without stages is harder to navigate for students and harder to analyze for authors.

---

## Lesson Ordering

Lessons appear in the course in the order they are registered.

```kotlin
// In AppNavGraph.kt courseEntries list — order is the displayed order
val courseEntries = listOf(
    TermuxExplorerEntry(),
    LinuxFundamentalsEntry(),
    NetworkingEntry(),
)
```

Within a course, lesson order is set by `LessonRegistry.register()` call order in the content module.

---

## Course Registration

Every course must appear in `AppNavGraph.kt`'s `courseEntries` list and in `CourseRegistry`.

A course registered in `CourseRegistry` but missing from `AppNavGraph.kt` is unreachable.

A course in `AppNavGraph.kt` but missing from `CourseRegistry` is invisible to search and tooling.

Both registrations are required.

---

## Difficulty Progression

Courses must define a clear difficulty arc. Students should not encounter advanced content before completing beginner content.

Within a course, difficulty should progress:

```
BEGINNER → BEGINNER → INTERMEDIATE → INTERMEDIATE → ADVANCED
```

Never:
```
BEGINNER → EXPERT → BEGINNER
```

---

## Course-Level XP and Time

XP and time estimates are authored at the lesson level and aggregated automatically.

Never manually write "This course is 520 XP and 45 minutes" — this is generated from lesson metadata.

---

## When to Create a New Course vs. Extend an Existing One

**Create a new course when:**
- The subject requires genuinely different prior knowledge
- The subject has a distinct audience or skill track
- You have at least 8 lessons ready to populate it

**Extend an existing course when:**
- The new lessons build directly on the existing lesson set
- The subject fits within the existing course's stated scope
- The new lessons follow the same difficulty progression

---

## Course Stable IDs

Course stable IDs are permanent after release.

```
COURSE.TERMUX_EXPLORER       ← never rename this
COURSE.LINUX_FUNDAMENTALS
COURSE.NETWORKING
COURSE.WEB_SECURITY
```

User progress, achievements, and analytics are recorded against course stable IDs. Renaming breaks all of these.
