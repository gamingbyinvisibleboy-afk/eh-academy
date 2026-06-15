# Development Rules

## PR Completion Checklist (Rule 13)

A feature PR is not complete until every item is checked.

**For any new platform object (lesson, course, block type, feature, UI component):**

- [ ] Stable ID assigned — follows `09-Stable-ID-Rules.md`
- [ ] Registry entry created — correct registry, correct type
- [ ] Metadata complete — `id`, `name`, `description`, `tags`, `version`, `sourceFile`
- [ ] Search visible — appears in `PlatformSearchEngine.search()`
- [ ] Inspector visible — `Modifier.inspectable()` on all relevant composables
- [ ] Documentation metadata present — `sourceFile` points to defining file
- [ ] Preview visible — appears in `generated-platform-preview/` after generation
- [ ] Build passes — `./gradlew assembleDebug`
- [ ] Tests pass — relevant unit/integration tests green

**If any item is unchecked, the PR is not mergeable.**

---

## Inspectability Rule (Rule 12)

Every composable that represents a registered platform object carries `.inspectable()`:

```kotlin
// CORRECT
LessonCard(
    modifier = Modifier.inspectable("HOME.COURSES.TERMUX_EXPLORER", controller)
)

// FORBIDDEN — composable is invisible to inspector
LessonCard()
```

Release builds exclude the inspector automatically via `debugImplementation`.

---

## What Belongs in `debugImplementation`

The following are debug-only:

- `feature-debug-lab` (entire module)
- `DeveloperToolsScreen`
- `PlatformTreeScreen`
- `PlatformSearchScreen`
- `InspectorPanel`
- `InspectorController`

These must never appear in release APK builds.

---

## Registry Queries from UI

UI screens never import registry classes directly.

```kotlin
// FORBIDDEN in any Screen or ViewModel
import com.ethicalhacking.core.registry.RegistryHub
import com.ethicalhacking.feature.lesson.engine.LessonRegistry
import com.ethicalhacking.feature.lesson.engine.BlockRegistry

// CORRECT — all UI queries go through the isolation boundary
import com.ethicalhacking.core.registry.PlatformSearchEngine
val results = PlatformSearchEngine.search(query)
val stats   = PlatformSearchEngine.stats()
```

---

## Naming Conventions

| Object | Convention | Example |
|---|---|---|
| Lesson folder | `lesson_NNN_slug/` | `lesson_003_first_command/` |
| Lesson ID | `snake_case` | `tx_first_command_pwd` |
| Stable ID | `UPPER.DOT.SEPARATED` | `LESSON.TX_FIRST_COMMAND_PWD` |
| Course ID | `kebab-case` | `termux-explorer` |
| Block file | `{TypeName}Block.kt` | `WhyBlock.kt` |
| Content module | `content-{subject}/` | `content-termux/` |

---

## Commit Discipline

- One logical change per commit
- Commit message describes the *why*, not the *what*
- Never commit generated output (`generated-docs/`, `generated-platform/`, `generated-platform-preview/`)
- Generated directories belong in `.gitignore`

---

## What Is Never Acceptable

- Direct `RegistryHub` access from UI screens
- Manually written catalog pages that duplicate registry data
- Lessons that `import` from other lessons
- Content modules that depend on each other
- Stable ID changes after a feature is released
- Removing `Modifier.inspectable()` from registered composables
- Adding architecture without evidence of need (Rule 17)
