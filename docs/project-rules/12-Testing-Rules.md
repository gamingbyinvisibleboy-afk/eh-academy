# Testing Rules

## What Tests Must Cover

| Object | What to Test |
|---|---|
| Block content | ID uniqueness within a lesson, required fields non-empty |
| Lesson structure | At least one block, at least one interactive block if SSH-required |
| Registry | All lessons reachable from their courseId, no duplicate stable IDs |
| Renderer | Build-time exhaustiveness check (sealed class + `when`) |
| Navigation | All registered courses have a route in AppNavGraph |
| Stable IDs | No two entries share the same stable ID |

---

## The Renderer Exhaustiveness Check

This is not a test you write — it is enforced by the Kotlin compiler.

`RenderBlock` uses a `when(block)` expression over a sealed class. If a new `LessonBlock` subtype is added without a matching case in `RenderBlock`, the build fails with a compile error.

**This check is the most important test in the platform.** Never suppress it.

---

## Registry Integrity Tests

Write tests that verify the registry is internally consistent at startup:

```kotlin
@Test
fun allLessonsHaveRegisteredCourses() {
    val courseIds = CourseRegistry.all.map { it.id }.toSet()
    LessonRegistry.all.forEach { lesson ->
        assertThat(lesson.courseId).isIn(courseIds)
    }
}

@Test
fun noStableIdDuplicates() {
    val ids = RegistryHub.all.map { it.id }
    assertThat(ids).containsNoDuplicates()
}

@Test
fun allLessonsHaveBlocks() {
    LessonRegistry.all.forEach { lesson ->
        assertThat(lesson.blocks).isNotEmpty()
    }
}
```

---

## Block Content Tests

Each lesson's blocks must meet minimum quality requirements:

```kotlin
@Test
fun allBlocksHaveNonEmptyContent() {
    LessonRegistry.all.forEach { lesson ->
        lesson.blocks.forEach { block ->
            when (block) {
                is LessonBlock.Why     -> assertThat(block.body).isNotBlank()
                is LessonBlock.Concept -> {
                    assertThat(block.title).isNotBlank()
                    assertThat(block.body).isNotBlank()
                }
                is LessonBlock.CommandInput -> {
                    assertThat(block.prompt).isNotBlank()
                    assertThat(block.command).isNotBlank()
                }
                // ... and so on
            }
        }
    }
}
```

---

## Navigation Tests

Every registered course must have a reachable route:

```kotlin
@Test
fun allCoursesHaveRoutes() {
    val routes = AppNavGraph.Routes.all()
    CourseRegistry.all.forEach { course ->
        assertThat(course.route).isIn(routes)
    }
}
```

---

## What Tests Must NOT Do

- **Do not mock RegistryHub in integration tests.** If a test uses mocked registries, it will not catch registration bugs that only appear with real data. Use the real registries populated with test data.

- **Do not write tests for generated output.** Testing that `generate_docs.sh` produces specific HTML is fragile. Test that the input data is correct; let the generator handle formatting.

- **Do not test that a lesson appears in the UI.** The renderer exhaustiveness check and registry tests cover this. UI tests for specific lesson content are brittle and expensive to maintain.

---

## Test Location

| Test type | Location |
|---|---|
| Registry integrity | `core/core-registry/src/test/` |
| Lesson structure | `feature/feature-lesson/src/test/` |
| Navigation | `app/src/test/` |
| Block content quality | `feature/feature-lesson/src/test/` |

---

## Build-Time Verification

Before shipping any lesson, run:

```bash
./gradlew assembleDebug
```

A build failure means a renderer is missing or a required import is broken.

After adding a new lesson, run:

```bash
./scripts/generate_docs.sh
```

Verify the lesson appears in:
1. `generated-platform-preview/lessons/`
2. `generated-docs/lessons/`
3. Platform Explorer search results
