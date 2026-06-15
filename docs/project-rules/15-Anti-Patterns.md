# Anti-Patterns

This document lists the most common violations of the Project Constitution, with diagnosis and correction for each.

---

## AP-1 — Direct Registry Access from UI

**Symptom:**
```kotlin
// In a Screen or ViewModel
import com.ethicalhacking.core.registry.RegistryHub
import com.ethicalhacking.feature.lesson.engine.LessonRegistry

val lessons = LessonRegistry.all
val stats   = RegistryHub.all.groupBy { it.type }
```

**Why it's wrong:** Every future search optimization, caching strategy, or indexing change must now be replicated in every screen that does this. One screen breaks the isolation boundary; ten screens shatter it.

**Correct:**
```kotlin
import com.ethicalhacking.core.registry.PlatformSearchEngine

val lessons = PlatformSearchEngine.search(query, EntryType.LESSON)
val stats   = PlatformSearchEngine.stats()
```

**Rule violated:** Rule 4, Rule 11, `02-Architecture-Principles.md`

---

## AP-2 — Manually Written Catalogs

**Symptom:** A developer creates `docs/courses.md` with a manually maintained list of all courses, or a screen hardcodes a list of course names.

**Why it's wrong:** The registry and the manual list immediately diverge. Adding a course updates the registry but not the list. Removing a course leaves a ghost entry in the list. No automated check can catch the drift.

**Correct:** Query `CourseRegistry` or `PlatformSearchEngine`. Generate any document that lists courses via `generate_docs.py`.

**Rule violated:** Rule 1, Rule 14, `10-Automation-Rules.md`

---

## AP-3 — Missing Stable IDs

**Symptom:** A new lesson is added with `id = "lesson_011"` or `id = ""`. A new feature is registered with a placeholder ID like `"FEATURE.TODO"`.

**Why it's wrong:** Placeholder IDs reach production. User progress is recorded against them. They can never be renamed without a migration.

**Correct:** Assign a proper stable ID at creation time. It costs nothing to finalize the ID early. It costs a great deal to migrate it later.

**Rule violated:** Rule 3, `09-Stable-ID-Rules.md`

---

## AP-4 — Lessons Importing from Lessons

**Symptom:**
```kotlin
// In lesson_004's WhyBlock.kt
import com.ethicalhacking...lesson_003.ConceptBlock

// Reusing another lesson's block
include(lesson_003.ConceptBlock)
```

**Why it's wrong:** Lessons become coupled. Editing `lesson_003`'s block now affects `lesson_004`. The isolation rule breaks. Moving lessons to a different content module becomes impossible.

**Correct:** Write the concept independently in `lesson_004`. Content duplication between lessons is intentional — it is what isolation requires.

**Rule violated:** Rule 6, `04-Lesson-Authoring-Rules.md`

---

## AP-5 — Adding Architecture Without Evidence

**Symptom:** A developer proposes adding `SearchIndexRegistry`, `ContentMetadataCache`, `LessonDependencyGraph`, or another abstraction "because we'll need it at scale."

**Why it's wrong:** Premature abstraction creates maintenance burden before the problem it solves exists. The platform must add architecture only when existing content proves a limitation.

**Correct:** Wait for the friction. When 500 real lessons make the current search noticeably slow, add indexing to `PlatformSearchEngine`. When content growth genuinely creates coupling, redesign. Not before.

**Rule violated:** Rule 17, `02-Architecture-Principles.md`

---

## AP-6 — Debug Code in Release Builds

**Symptom:**
```kotlin
// In a production composable
import com.ethicalhacking.feature.debuglab.PlatformInspector

// In build.gradle
implementation(project(":feature-debug-lab"))  // should be debugImplementation
```

**Why it's wrong:** Developer tools expose registry internals to production users. APK size increases. Stable IDs are visible to users in ways that were not intended.

**Correct:**
```kotlin
debugImplementation(project(":feature-debug-lab"))
```

**Rule violated:** Rule 12, `03-Development-Rules.md`

---

## AP-7 — Changing Released Stable IDs

**Symptom:**
```kotlin
// Before (released)
const val ID = "tx_first_command"

// After (attempt to rename)
const val ID = "tx_first_command_pwd"  // BREAKING CHANGE
```

**Why it's wrong:** Every user who completed `tx_first_command` has progress recorded against that ID. The rename makes their completion invisible. Achievements, streaks, and analytics all break silently.

**Correct:** Leave the ID as `tx_first_command`. Increment `version` if behavior changed. If the lesson was replaced by a fundamentally different lesson, create a new ID and mark the old entry deprecated.

**Rule violated:** Rule 3, `09-Stable-ID-Rules.md`, `13-Release-Rules.md`

---

## AP-8 — Missing Metadata Fields

**Symptom:**
```kotlin
FeatureEntry(
    id   = "FEATURE.VOICE_NARRATION",
    name = "Voice Narration",
    // description missing
    // tags missing
    // version missing
    // sourceFile missing
)
```

**Why it's wrong:** The entry is unsearchable (no tags), undocumented (no description), untraceable (no sourceFile), and unversioned. Documentation generation produces empty cards. Platform Search returns the entry but provides no useful information.

**Correct:** Fill in all required fields. `description` and `tags` are not optional.

**Rule violated:** Rule 5, `08-Metadata-Rules.md`

---

## AP-9 — Editing Generated Output

**Symptom:** A developer edits `generated-docs/lessons/tx-first-command-pwd.html` directly to fix a formatting issue.

**Why it's wrong:** The edit is overwritten the next time `./scripts/generate_docs.sh` runs. The actual bug (in the generator or the source data) is not fixed. The team is confused when the "fix" disappears.

**Correct:** Fix the generator or the source data. Never edit generated files.

**Rule violated:** Rule 1, Rule 2, `10-Automation-Rules.md`

---

## AP-10 — Content Modules That Know About Each Other

**Symptom:**
```kotlin
// In content-linux/build.gradle.kts
implementation(project(":content-termux"))

// Or in a linux lesson
import com.ethicalhacking...termux.lessons.lesson_003.ConceptBlock
```

**Why it's wrong:** Content modules must be independently buildable and independently deployable. Cross-module dependencies prevent both.

**Correct:** If two content modules share concepts, the shared concept belongs in the lesson block of whichever lesson needs it — written independently. If the coupling is genuine and unavoidable, the content belongs in a single module.

**Rule violated:** Rule 8, `14-Scaling-Rules.md`
