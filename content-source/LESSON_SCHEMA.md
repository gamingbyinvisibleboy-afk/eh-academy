# LESSON_SCHEMA.md — the data-lesson contract

> A lesson is a JSON document: **metadata + an ordered list of blocks**. The app
> loads it as data (no Kotlin, no recompile) into the same engine + renderers as
> hand-written lessons. Parser: `feature-lesson/engine/LessonJson.kt`.
> Validator: `scripts/authoring/validate_lessons.py` (runs in the build).

## Lesson object
| field | req | default | notes |
|---|---|---|---|
| `id` | ✅ | — | permanent stable id, unique across all lessons |
| `title` | ✅ | — | shown in the top bar |
| `courseId` | ✅* | "" | which course it belongs to (placement) |
| `module` | ✅* | "" | module/stage id within the course (placement) |
| `order` | ✅* | — | position within the module (used to order the path) |
| `blocks` | ✅ | — | non-empty ordered array (see below) |
| `xpReward` | | 10 | |
| `estimatedMinutes` | | 3 | |
| `difficulty` | | BEGINNER | BEGINNER \| INTERMEDIATE \| ADVANCED |
| `prerequisites` | | [] | lesson ids that must be done first |
| `tags` | | [] | |

`*` placement fields aren't required by the parser, but are required for the
lesson to appear in its course path (Chunk 4).

## Block objects (every block has `id` + `type`)
Lead with the **Mission** opener and follow the teaching rule
(Mission → Concept → Output → CommandInput → Why → MultipleChoice).

| type | required params | optional |
|---|---|---|
| `Mission` | `objective` | `missionNumber`, `target`, `tool`, `durationMin`, `xpReward`, `briefing` |
| `Why` | `body` | `heading` |
| `Concept` | `title`, `body` | |
| `Theory` | `title`, `body` | |
| `Usage` | `description`, `syntax` | |
| `Example` | `code` | `label`, `output` |
| `RealWorld` | `scenario`, `relevance` | |
| `Warning` | `text` | |
| `Tip` | `text` | |
| `Hint` | `text` | |
| `Output` | `text` | `label`, `format` (TERMINAL\|TREE\|TABLE\|CODE\|NETWORK) |
| `Solution` | `command`, `explanation` | |
| `Summary` | `points` (array) | `heading` |
| `CommandInput` | `prompt`, `command` | `hint`, `expectedOutputContains`, `alternateCommands`, `mode`, `matchStrategy`, `expectedLines`, `isRequired` |
| `TextQuestion` | `question`, `correctAnswer` | `caseSensitive`, `hint`, `isRequired` |
| `MultipleChoice` | `question`, `options` (array), `correctIndex` | `explanation`, `isRequired` |
| `Challenge` | `description` | `acceptedCommands`, `hint`, `isRequired` |
| `Assessment` | `title`, `questions` (array of blocks) | `passMark`, `scope` |

Unknown `type` or a missing required field → the loader logs + skips that lesson;
the build validator fails first so it never ships.

## Example
See `content-source/examples/dns_basics.lesson.json` (the DNS lesson as data).
