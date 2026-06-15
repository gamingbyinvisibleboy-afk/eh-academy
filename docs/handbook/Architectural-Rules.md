# Architectural Rules

These rules define the boundaries that keep the platform maintainable at scale. Each rule answers a simple question: when this grows by 10×, does this decision still hold?

Rules exist because conventions erode. A codebase that was clean at 50 lessons becomes chaotic at 500 if nobody enforces boundaries. These rules are the boundaries.

---

## Rule 1: Content Ownership

> Every lesson fully owns its content. A developer adding Lesson 250 never edits Lesson 1.

### Boundary

A lesson folder is a closed world. Everything that lesson needs — blocks, metadata, assets, tests — lives inside that folder. A lesson never reaches outside its folder to reuse content from another lesson. A lesson never reaches outside its module to import content from another course.

### Compliance

```
lesson_087_privilege_escalation/
├── Metadata.kt      ← identity and curriculum data
├── Lesson.kt        ← block assembly only
├── sections/        ← all content for this lesson
├── assets/          ← all assets for this lesson
└── tests/           ← all tests for this lesson
```

Adding Lesson 087 requires only creating this folder. Nothing else changes.

### Violation

```kotlin
// WRONG: lesson_087 reaches into lesson_001 for a block
import com.ethicalhacking.feature.debuglab.lessons.lesson_001_pwd.WhyBlock

val WhyBlock2 = WhyBlock.copy(id = "privesc_why")
```

This couples lesson_087 to lesson_001. Now lesson_001 cannot be edited, renamed, or deleted independently.

### Enforcement

`internal` visibility on all block vals. The compiler prevents cross-lesson block access within the same module. Cross-module access is architecturally prohibited by convention and enforced through code review.

---

## Rule 2: Course Ownership

> Every course is an independent module. Adding a new course requires minimal changes outside that course.

### Boundary

A course module owns its own lessons, assets, and course entry. The only files outside the course module that change when a new course is added are:
- `settings.gradle.kts` (one line: module registration)
- `app/build.gradle.kts` (one line: dependency)
- `AppNavGraph.kt` (one line: courseEntries list)

No other file should ever need to know that a new course was added.

### Compliance

```kotlin
// app/navigation/AppNavGraph.kt
val courseEntries: List<CourseEntry> = listOf(
    TermuxExplorerEntry(),
    LinuxFundamentalsEntry(),  // ← one line added. Nothing else.
)
```

### Violation

```kotlin
// WRONG: HomeScreen hardcodes a list of courses
val courses = listOf("termux-explorer", "linux-fundamentals", "networking")
```

The home screen now needs to be edited every time a course is added or removed. It becomes a maintenance liability.

### Enforcement

`CourseRegistry` provides the list of registered courses. The home screen reads from the registry. If the home screen hardcodes a course list, that is an architectural violation regardless of whether it currently works.

---

## Rule 3: ID Stability

> Published IDs are permanent. Course IDs, lesson IDs, and block IDs never change after a lesson ships.

### Boundary

An ID is created once, at authoring time. It is never changed. It is never reused for a different entity. If the title changes, the description changes, or the entire content is rewritten, the ID stays the same.

The ID is a database key stored in the learner's progress record. Changing an ID after the lesson is released:
- Breaks progress tracking for all users who completed that lesson
- Breaks prerequisite chains that reference the old ID
- Breaks analytics that aggregate by lesson ID
- Breaks cloud sync if the platform adds server-side progress storage

### Compliance

```kotlin
// Metadata.kt
const val ID = "eng_pwd"   // ← assigned at creation. Never edited.
```

```kotlin
// CORRECT: update the content, not the ID
const val ID      = "eng_pwd"   // same
const val VERSION = 2           // bumped to signal content change
```

### Violation

```kotlin
// WRONG: renaming the ID because the lesson title changed
const val ID = "eng_print_working_directory"  // was "eng_pwd"
```

### Enforcement

IDs go in `Metadata.kt`. Block IDs go in block files. Any PR that changes an existing ID value must be rejected in review unless it is renaming an ID that has never shipped to production.

---

## Rule 4: Registry Rule

> Registries answer questions about what exists. They contain no business logic.

### Boundary

A registry holds a collection of registered items and exposes queries: find by ID, find by tag, filter by attribute. It does not decide what to show the user. It does not apply business rules. It does not compute derived state.

Business logic belongs in ViewModels and feature modules. The registry is infrastructure.

### Compliance

```kotlin
// Registry: answers "what exists"
fun findByCourse(courseId: String): List<Lesson> =
    _lessons.values.filter { it.metadata.courseId == courseId }

// ViewModel: applies business logic
val unlockedLessons = LessonRegistry
    .findByCourse("termux-explorer")
    .filter { LessonRegistry.isUnlocked(it.id, completedIds) }
    .filter { it.metadata.isPublished }
```

### Violation

```kotlin
// WRONG: registry contains display logic
fun getVisibleLessonsForUser(userId: String, subscription: SubscriptionTier): List<Lesson> {
    return if (subscription == FREE) {
        _lessons.values.filter { it.metadata.tags.contains("free") }
    } else {
        _lessons.values.toList()
    }
}
```

Subscription logic does not belong in the registry. The registry does not know about users or subscriptions.

### Enforcement

Registry methods take only primitive filters (IDs, strings, enums). No registry method accepts a user object, a session object, or a business rule parameter. Code review enforces this.

---

## Rule 5: Metadata Rule

> If a future feature needs to discover, filter, or reason about lessons or courses, the answer is metadata — not a new hardcoded list.

### Boundary

Before adding any new discovery mechanism, ask: "Can this be solved by adding a field to an existing metadata class?"

If the answer is yes, add the metadata field. The metadata field goes in `LessonMetadata`, `CourseMetadata`, or `BlockMetadata`. The feature queries the metadata through the registry.

If a field is missing from metadata and someone adds code that hardcodes the same information elsewhere, the information is now maintained in two places. One of them will go stale.

### Compliance

```kotlin
// New feature: skill trees — which lessons teach a specific skill?
// Solution: add a "skills" field to LessonMetadata
data class LessonMetadata(
    // ... existing fields ...
    val skills: List<String> = emptyList(),   // ← metadata
)

// Query through registry
LessonRegistry.findBySkill("privilege-escalation")
```

### Violation

```kotlin
// WRONG: hardcoded map of lessons to skills, maintained manually
val PRIVILEGE_ESCALATION_LESSONS = setOf("eng_suid", "eng_sudo_abuse", "eng_kernel_exploit")
```

When lesson 500 is added, someone has to remember to add it here. They won't.

### Enforcement

Any time a developer adds a `listOf(lessonId1, lessonId2, ...)` somewhere outside a lesson folder, ask: "Should this be a metadata field queried from the registry?"

---

## Rule 6: Renderer Rule

> Adding a new block type requires: (1) block definition, (2) renderer, (3) registration. The engine requires no other modification.

### Boundary

The lesson engine (`LessonEngineViewModel`) has no knowledge of specific block types. It receives a `List<LessonBlock>` and emits UI state. The renderer (`RenderBlock.kt`) dispatches to a per-block renderer via a single `when(block)` expression.

Adding a new block type means:
1. Add a data class to `sealed class LessonBlock`
2. Add a renderer file to `ui/blocks/`
3. Add one `when` branch to `RenderBlock.kt`

Nothing in the ViewModel changes. Nothing in the screen changes. Nothing in the DSL changes unless the new block type needs inline authoring support.

### Compliance

```kotlin
// 1. Block definition (LessonBlock.kt)
data class VideoBlock(
    override val id: String,
    val url: String,
    val caption: String = "",
) : LessonBlock()

// 2. Renderer (ui/blocks/read/VideoBlockRenderer.kt)
@Composable
internal fun VideoBlockRenderer(block: LessonBlock.VideoBlock) {
    // render video player
}

// 3. Registration (RenderBlock.kt)
is LessonBlock.VideoBlock -> VideoBlockRenderer(block)
```

The compiler flags step 3 as missing — the `when` expression becomes non-exhaustive. The compiler is the registration reminder.

### Violation

```kotlin
// WRONG: ViewModel inspects block type directly
if (block is LessonBlock.VideoBlock) {
    videoPlayer.play(block.url)
}
```

Block-type-specific logic in the ViewModel couples the ViewModel to every block type that ever exists. The ViewModel becomes unmaintainable at 100 block types.

### Enforcement

The `when(block)` expression in `RenderBlock.kt` must be exhaustive. The Kotlin compiler enforces this. Any block-type-specific logic outside of its renderer file is a violation.

---

## Rule 7: Extension Layer Rule

> Future systems (themes, voice, animations, AI tutors, achievements) integrate through interfaces and registries. The engine never depends on a concrete implementation.

### Boundary

If a new system is optional — the platform functions correctly without it — it is an extension layer. Extension layers follow this pattern:

```
Interface → Registry → Renderer queries registry → Optional behavior
```

The lesson engine calls the interface. It never calls a specific implementation. If the registry returns null (no implementation registered), the engine renders the default behavior. Nothing breaks.

### Compliance

```kotlin
// Interface (core-common or feature-lesson)
interface VoiceProvider {
    fun getNarration(blockId: String, lessonId: String): NarrationClip?
}

// Registry
VoiceRegistry.register("default", DefaultVoiceProvider())

// Renderer queries (not calls a specific provider)
val narration = VoiceRegistry.active()?.getNarration(block.id, lessonId)
if (narration != null) { play(narration) }
// No narration registered → nothing plays → lesson works normally
```

### Violation

```kotlin
// WRONG: engine imports a specific AI provider
import com.ethicalhacking.feature.ai.OpenAITutorImpl

class LessonEngineViewModel : ViewModel() {
    private val tutor = OpenAITutorImpl()   // concrete, not an interface
}
```

Now the engine depends on OpenAI. Switching providers or running without AI support requires editing the engine.

### Enforcement

No `feature-lesson` code may import from any other feature module. The engine may import from `core-*` modules only. Any import that crosses this boundary is rejected in review.

---

## Rule 8: Documentation Rule

> The handbook explains architecture. Code, registries, and metadata are the source of truth for features.

### Boundary

The handbook describes how the system works and why it is designed that way. It does not contain feature lists, lesson catalogs, or block type inventories that must be manually maintained.

If a developer has to update a list in a handbook document every time they add a lesson, the architecture has a problem — specifically, that information belongs in metadata or a registry, not in documentation.

### Compliance

```markdown
<!-- Correct: explains a pattern -->
## How to add a new block type

1. Add a data class to LessonBlock.kt
2. Add a renderer to ui/blocks/
3. Add a when branch to RenderBlock.kt

The compiler enforces step 3.
```

```markdown
<!-- WRONG: manually maintained list -->
## All current block types

- WhyBlock (added 2026-01)
- ConceptBlock (added 2026-01)
- VideoBlock (added 2026-04)
<!-- this list will go stale -->
```

### Enforcement

Documentation does not contain feature inventories. The complete list of block types is the sealed class in `LessonBlock.kt`. The complete list of lessons is the course index file (`TermuxExplorerLessons.kt`) and `LessonRegistry.all`. Documentation that duplicates this information will diverge and mislead.

---

## Summary

| Rule | What it protects | Enforcement |
|---|---|---|
| Content Ownership | Lesson isolation | `internal` visibility + code review |
| Course Ownership | Course independence | Registry + 3-file change rule |
| ID Stability | Learner progress data | Code review — reject ID changes to shipped lessons |
| Registry Rule | Registry simplicity | No user/business objects in registry methods |
| Metadata Rule | Single source of truth | Ask "can metadata solve this?" before hardcoding |
| Renderer Rule | Engine simplicity | Compiler: exhaustive `when` in `RenderBlock.kt` |
| Extension Layer Rule | Engine decoupling | No feature imports in `feature-lesson` |
| Documentation Rule | Documentation accuracy | No manually maintained feature lists in docs |

---

## The Success Test

A developer new to the project should be able to, after reading this handbook:

1. Add a new lesson → touch only the lesson folder
2. Add a new course → touch only the course module + 3 registration lines
3. Add a new block type → create block + renderer + register
4. Add voice narration → create VoiceProvider + register
5. Add cloud labs → create LabProvider + register
6. Add AI tutor → create TutorProvider + register

without understanding the full application, and without receiving guidance beyond "read the handbook."

If they cannot, the architecture has failed — not the developer.
