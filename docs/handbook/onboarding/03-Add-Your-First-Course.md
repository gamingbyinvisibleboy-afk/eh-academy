# Add Your First Course

This guide walks you through creating a complete new course — its module, its `CourseEntry`, its lessons, and its registration in the app.

After this guide, your course will appear in the course switcher, have its own lesson list, and be discoverable in Platform Search.

---

## Prerequisites

- You have completed `02-Add-Your-First-Lesson.md` or understand lesson structure
- You know what topic your course covers

---

## The two ways to add a course

**Option A — Inside `feature-debug-lab`** (faster, for development and prototyping):
Add your course folder alongside `termuxexplorer/`. Suitable when the course is in development and not yet ready for its own Gradle module.

**Option B — New Gradle content module** (production, for complete courses):
Create a `content-yourmodule/` Gradle library. This is the production architecture for shipped courses.

This guide covers **Option A** first, then explains Option B.

---

## Option A — Course inside feature-debug-lab

### Step 1 — Create the course folder

```
feature/feature-debug-lab/src/main/kotlin/com/ethicalhacking/feature/debuglab/
└── courses/
    ├── termuxexplorer/          ← existing example
    └── linuxbasics/             ← your new course
        └── lessons/
```

### Step 2 — Create your CourseEntry

Create a file `LinuxBasicsCourse.kt` anywhere inside `feature/feature-debug-lab/src/`:

```kotlin
package com.ethicalhacking.feature.debuglab.courses.linuxbasics

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ethicalhacking.core.navigation.CourseEntry
import com.ethicalhacking.feature.lesson.engine.LessonRegistry
import com.ethicalhacking.feature.lesson.ui.LessonEngineScreen
import com.ethicalhacking.feature.debuglab.courses.linuxbasics.lessons.LINUX_BASICS_LESSONS

class LinuxBasicsEntry : CourseEntry {
    override val id       = "linux-basics"
    override val title    = "Linux Basics"
    override val subtitle = "Core Linux commands every hacker needs"
    override val icon     = "🐧"
    override val route    = "linux_basics"
    override val color    = 0xFF00BFFF

    override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {
        builder.composable(route) {
            // Your course overview screen goes here
            // Or launch directly into the lesson list
        }
        // Register a route for each lesson
        LINUX_BASICS_LESSONS.forEach { lesson ->
            builder.composable("linux_basics/lesson/${lesson.id}") {
                LessonEngineScreen(
                    lessonId = lesson.id,
                    onBack   = { nav.popBackStack() },
                )
            }
        }
    }
}
```

**Field rules:**
- `id` — unique across all courses, kebab-case, permanent after release
- `icon` — emoji shown in the course switcher
- `color` — accent color for this course (hex ARGB)
- `route` — navigation route string, unique across the app

### Step 3 — Create your lessons

Follow `02-Add-Your-First-Lesson.md` for each lesson. Create them under:

```
courses/linuxbasics/lessons/
├── lesson_001_file_system/
├── lesson_002_permissions/
└── LinuxBasicsLessons.kt       ← course index
```

### Step 4 — Create the course index

Create `LinuxBasicsLessons.kt`:

```kotlin
package com.ethicalhacking.feature.debuglab.courses.linuxbasics.lessons

import com.ethicalhacking.feature.lesson.engine.Lesson

val LINUX_BASICS_LESSONS: List<Lesson> = listOf(
    LESSON_FILE_SYSTEM,
    LESSON_PERMISSIONS,
    // add lessons here in student-facing order
)
```

### Step 5 — Register the lessons at startup

Open `app/src/main/kotlin/com/ethicalhacking/app/EthicalHackingApplication.kt` and add one line:

```kotlin
CourseRegistry.register(*courseEntries.toTypedArray())
LessonRegistry.register(TERMUX_EXPLORER_LESSONS)
LessonRegistry.register(LINUX_BASICS_LESSONS)    // ← add this
```

### Step 6 — Add the CourseEntry to the app's course list

Open `app/src/main/kotlin/com/ethicalhacking/app/navigation/AppNavGraph.kt` and add your entry:

```kotlin
val courseEntries: List<CourseEntry> = listOf(
    DebugLabEntry(),
    LinuxBasicsEntry(),    // ← add here
    PentestEntry(),
    // ...
)
```

This is the only place in the app that knows which courses exist.

---

## Option B — New Gradle content module (production architecture)

When a course is complete and ready for production, it gets its own Gradle module. This keeps content fully separated from the engine and allows parallel development.

### Module structure

```
content/
└── content-linux-basics/
    ├── build.gradle.kts
    └── src/main/kotlin/com/ethicalhacking/content/linuxbasics/
        ├── LinuxBasicsEntry.kt
        └── lessons/
            ├── lesson_001_file_system/
            └── LinuxBasicsLessons.kt
```

### build.gradle.kts

```kotlin
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.ethicalhacking.content.linuxbasics"
    // ... standard config
}

dependencies {
    implementation(project(":core:core-navigation"))
    implementation(project(":feature:feature-lesson"))
}
```

The content module depends only on `core-navigation` (for `CourseEntry`) and `feature-lesson` (for `Lesson`, `LessonBlock`, `LessonRegistry`). It has zero knowledge of the app, other content modules, or platform tools.

### Registration

In `app/build.gradle.kts`, add:
```kotlin
implementation(project(":content:content-linux-basics"))
```

In `EthicalHackingApplication.kt`:
```kotlin
LessonRegistry.register(LINUX_BASICS_LESSONS)
```

In `AppNavGraph.kt`:
```kotlin
LinuxBasicsEntry(),
```

That's the complete integration. The engine, registries, and developer tools need no changes.

---

## What happens automatically

After registration:

- The course appears in `CourseRegistry` and `RegistryHub`
- Every lesson is indexed in `LessonRegistry`
- Every block gets a stable ID in `BlockRegistry`
- The course and all its content appear in Platform Search
- The course tree is visible in Platform Tree
- The course appears in the home screen course switcher

---

## Files you changed (Option A summary)

| File | What you did |
|---|---|
| `courses/linuxbasics/LinuxBasicsEntry.kt` | Created — course identity and navigation routes |
| `courses/linuxbasics/lessons/lesson_XXX_*/` | Created — lesson folders (see guide 02) |
| `courses/linuxbasics/lessons/LinuxBasicsLessons.kt` | Created — ordered lesson list |
| `EthicalHackingApplication.kt` | Modified — added `LessonRegistry.register()` call |
| `AppNavGraph.kt` | Modified — added `LinuxBasicsEntry()` to course list |
