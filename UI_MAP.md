# EH Academy — UI Map

> **Every button, icon, section, and interactive element in the entire project.**
> Use `Ctrl+F` to search by stable ID, label, or screen name.
> IDs are **stable, hierarchical, human-readable, and position-independent** —
> e.g. `HOME.TOPBAR.SEARCH_ICON` is the search icon in the Home top bar.
> Child IDs always contain their parent ID. IDs never contain index numbers
> or screen coordinates, and **never change once released**.

---

## Quick Reference — All Screen IDs

| Stable ID            | Screen              | File |
|----------------------|---------------------|------|
| `SCREEN.HOME`        | Home Dashboard      | `feature/feature-home/…/HomeScreen.kt` |
| `SCREEN.COURSE`      | Course Screen       | `feature/feature-{id}/…/{Name}Screen.kt` (×10) |
| `SCREEN.QUIZ`        | Quiz Screen         | `feature/feature-quiz/…/QuizScreen.kt` |
| `SCREEN.SEARCH`      | Search Screen       | `feature/feature-search/…/SearchScreen.kt` |
| `SCREEN.PROFILE`     | Profile Screen      | `feature/feature-profile/…/ProfileScreen.kt` |
| `SCREEN.LEADERBOARD` | Leaderboard Screen  | `feature/feature-leaderboard/…/LeaderboardScreen.kt` |
| `SCREEN.BOOKMARKS`   | Bookmarks Screen    | `feature/feature-bookmarks/…/BookmarksScreen.kt` |
| `SCREEN.NOTES`       | Notes Screen        | `feature/feature-notes/…/NotesScreen.kt` |
| `SCREEN.ALL_NOTES`   | All Notes Screen    | `feature/feature-notes/…/AllNotesScreen.kt` |
| `SCREEN.SETTINGS`    | Settings Screen     | `feature/feature-settings/…/SettingsScreen.kt` |
| `SCREEN.CERTIFICATE` | Certificate Screen  | `feature/feature-certificates/…/CertificateScreen.kt` |
| `SCREEN.LESSON_WEBVIEW` | Lesson WebView   | `core/core-ui/…/LessonWebView.kt` |
| `COMPONENT.*`        | Shared Components   | `core/core-ui/…/components/` |

> **ID prefix convention.** A screen's own ID is `SCREEN.<NAME>`; the elements
> inside it use the bare screen name as their prefix (e.g. screen `SCREEN.HOME`
> → element `HOME.TOPBAR.SEARCH_ICON`). The Course screen's elements use the
> `COURSE_SCREEN.*` prefix so they never collide with course *content* IDs like
> `COURSE.PENTEST`. Shared, reusable widgets live under `COMPONENT.*`.

---

## Element Legend

| Symbol | Meaning |
|--------|---------|
| `[BTN]` | Button — tappable, has ripple |
| `[ICON]` | Icon-only button (IconButton) |
| `[TEXT]` | Display text — no tap action |
| `[CARD]` | Tappable card container |
| `[ROW]`  | Tappable row |
| `[TOGGLE]` | Switch / toggle |
| `[INPUT]` | Text input field |
| `[OVERLAY]` | Full-screen blocking layer |
| `[DIALOG]` | Modal alert dialog |
| `[SECTION]` | Visual group / label — no tap |
| `[WEB]` | WebView HTML render |

---

---

# SCREEN.HOME — Home Dashboard

**File:** `feature/feature-home/src/main/kotlin/com/ethicalhacking/feature/home/HomeScreen.kt`
**Route:** `home`  **Accent colour:** `#00FF88`

```
┌──────────────────────────────────────┐
│  > EH_ACADEMY          [🔍]  [⚙️]   │  ← HOME.TOPBAR
├──────────────────────────────────────┤
│  👤  Lv.3  Red Teamer                │
│      1240 XP                🔥 7d    │  ← HOME.XP_CARD  (tap → Profile)
├──────────────────────────────────────┤
│  [🏆 Ranks] [🔖 Saves] [📝 Notes] [👤 Profile]  │  ← HOME.QUICK_ACTIONS
├──────────────────────────────────────┤
│  COURSES (10)                        │  ← HOME.COURSES_HEADER
│  ┌────────────────────────────────┐  │
│  │ 🛡️  Penetration Testing  ████░ │  │  ← HOME.COURSE_CARD
│  └────────────────────────────────┘  │
│  … (×10 course cards)               │
└──────────────────────────────────────┘
```

---

## HOME.TOPBAR — Top Bar

| Stable ID                     | Element              | Type   | Colour      | Action                        |
|-------------------------------|----------------------|--------|-------------|-------------------------------|
| `HOME.TOPBAR.LOGO`            | `> EH_ACADEMY` logo  | `[TEXT]` | `#00FF88` | None — branding only          |
| `HOME.TOPBAR.VERSION_SUBTITLE`| Version subtitle     | `[TEXT]` | `#8892B0` | None — `v2.0 · All-in-One…`   |
| `HOME.TOPBAR.SEARCH_ICON`     | 🔍 Search icon       | `[ICON]` | `#00FF88` | Navigate → **SCREEN.SEARCH**  |
| `HOME.TOPBAR.SETTINGS_ICON`   | ⚙️ Settings icon     | `[ICON]` | `#8892B0` | Navigate → **SCREEN.SETTINGS**|

---

## HOME.XP_CARD — XP / Profile Card

Tappable card — background `#111827`, border `#233554`, rounded 16 dp.

| Stable ID                  | Element              | Type   | Colour      | Action                      |
|----------------------------|----------------------|--------|-------------|-----------------------------|
| `HOME.XP_CARD.AVATAR`      | 👤 Avatar circle     | `[TEXT]` | border `#00FF88` | (part of card tap) |
| `HOME.XP_CARD.LEVEL_TITLE` | Level + title text   | `[TEXT]` | `#FFFFFF`   | (part of card tap)          |
| `HOME.XP_CARD.TOTAL_XP`    | Total XP text        | `[TEXT]` | `#FFD700`   | (part of card tap)          |
| `HOME.XP_CARD.STREAK_EMOJI`| 🔥 streak emoji      | `[TEXT]` | —           | (part of card tap)          |
| `HOME.XP_CARD.STREAK_COUNT`| Streak day count     | `[TEXT]` | `#FF9F43`   | (part of card tap)          |

**Card tap action:** Navigate → **SCREEN.PROFILE**

To change the avatar: replace the `"👤"` emoji at `HomeScreen.kt:68`
To change card colours: edit `#1C2537` (bg), `#00FF88` (border) at `HomeScreen.kt:62–66`

---

## HOME.QUICK_ACTIONS — Quick Actions Row

Four equal-width chips in a Row. Background `#111827`, border `#233554`, rounded 12 dp.
**File:** `HomeScreen.kt` — `QuickAction` composable at bottom of file.

| Stable ID                     | Emoji  | Label    | Type   | Action                           |
|-------------------------------|--------|----------|--------|----------------------------------|
| `HOME.QUICK_ACTIONS.RANKS`    | 🏆     | Ranks    | `[BTN]` | Navigate → **SCREEN.LEADERBOARD**|
| `HOME.QUICK_ACTIONS.SAVES`    | 🔖     | Saves    | `[BTN]` | Navigate → **SCREEN.BOOKMARKS**  |
| `HOME.QUICK_ACTIONS.NOTES`    | 📝     | Notes    | `[BTN]` | Navigate → **SCREEN.ALL_NOTES**  |
| `HOME.QUICK_ACTIONS.PROFILE`  | 👤     | Profile  | `[BTN]` | Navigate → **SCREEN.PROFILE**    |

To change emoji or label: edit `HomeScreen.kt` lines with `QuickAction(…)` calls (~line 97–100).
To add a 5th quick action: add `QuickAction(…, Modifier.weight(1f)) { … }` in the same Row.

---

## HOME.COURSES_HEADER — Courses Section Header

| Stable ID                  | Element              | Type     | Colour    | Content                    |
|----------------------------|----------------------|----------|-----------|----------------------------|
| `HOME.COURSES_HEADER.LABEL`| Section label text   | `[SECTION]` | `#8892B0` | `COURSES  (10)` — count auto-updates |

File: `HomeScreen.kt` ~line 108. To rename label: edit the `text =` string there.

---

## HOME.COURSE_CARD — Course Card (repeated × 10)

Component: `CourseCard` — `core/core-ui/…/components/CourseCard.kt` (see **COMPONENT.COURSE_CARD**).
Background `surfaceVariant`, border `accentColor×0.4`, rounded 16 dp. Full card is tappable.

| Stable ID                          | Element             | Type    | Colour        | Notes                                  |
|------------------------------------|---------------------|---------|---------------|----------------------------------------|
| `HOME.COURSE_CARD.ICON`            | Course emoji icon   | `[TEXT]` | —            | 32 sp; set in `*Entry.kt` → `icon`     |
| `HOME.COURSE_CARD.TITLE`           | Course title        | `[TEXT]` | accent colour | Bold; set in `*Entry.kt` → `title`     |
| `HOME.COURSE_CARD.SUBTITLE`        | Course subtitle     | `[TEXT]` | `onSurfaceVariant` | Set in `*Entry.kt` → `subtitle` |
| `HOME.COURSE_CARD.PROGRESS_BAR`    | EHProgressBar       | `[SECTION]` | accent colour | Lesson completion progress          |
| `HOME.COURSE_CARD.LESSON_COUNTER`  | Lesson counter      | `[TEXT]` | `onSurfaceVariant` | `"X / Y lessons"`              |

**Card tap action:** Navigate → **SCREEN.COURSE** for that course.

To change a course's accent colour: edit `color` in `feature/feature-{id}/…/{Name}Entry.kt`.
To change an icon: edit `icon` (emoji string) in `{Name}Entry.kt`.
To change subtitle: edit `subtitle` in `{Name}Entry.kt`.

---

---

# SCREEN.COURSE — Course Screen (shared template × 10 courses)

Each course has its own identically-structured screen.
Files: `feature/feature-{id}/src/main/kotlin/com/ethicalhacking/feature/{id}/{Name}Screen.kt`

Courses and their accent colours:

| Course       | Content ID  | File prefix   | Accent     |
|--------------|-------------|---------------|------------|
| Pentest      | `pentest`   | `Pentest`     | `#00FF88`  |
| Recon        | `recon`     | `Recon`       | `#00B4D8`  |
| Network      | `network`   | `Network`     | `#4D79FF`  |
| Web App      | `webapp`    | `Webapp`      | `#FF9F43`  |
| Wireless     | `wireless`  | `Wireless`    | `#BD93F9`  |
| Red Team     | `redteam`   | `Redteam`     | `#FF4D4D`  |
| Forensics    | `forensics` | `Forensics`   | `#1DE9B6`  |
| Malware      | `malware`   | `Malware`     | `#FF79C6`  |
| Cryptography | `crypto`    | `Crypto`      | `#FFD700`  |
| Social Eng.  | `social`    | `Social`      | `#CCD6F6`  |

```
┌──────────────────────────────────────┐
│  [←]  Penetration Testing            │  ← COURSE_SCREEN.TOPBAR
├──────────────────────────────────────┤
│  Course description text…            │  ← COURSE_SCREEN.DESCRIPTION
│  ████████████░░░░░  (progress bar)   │  ← COURSE_SCREEN.PROGRESS_BAR
│  12/35 lessons · 34% complete        │  ← COURSE_SCREEN.PROGRESS_COUNTER
├──────────────────────────────────────┤
│  ○ Recon Fundamentals        5  [>]  │  ← COURSE_SCREEN.TOPIC_ROW (collapsed)
│  ● Scanning & Enumeration   5/5 [↓]  │  ← COURSE_SCREEN.TOPIC_ROW (complete+expanded)
│     ✓ Nmap Deep Dive  LAB · 30min    │  ← COURSE_SCREEN.LESSON_ITEM (indented 32dp)
│     ✓ Masscan Intro   THEORY · 20min │  ← COURSE_SCREEN.LESSON_ITEM
│     ○ NSE Scripts     LAB · 25min    │  ← COURSE_SCREEN.LESSON_ITEM
└──────────────────────────────────────┘
```

---

## COURSE_SCREEN.TOPBAR — Top App Bar

| Stable ID                    | Element         | Type    | Colour | Action                |
|------------------------------|-----------------|---------|--------|-----------------------|
| `COURSE_SCREEN.TOPBAR.BACK`  | ← Back arrow   | `[ICON]` | accent | `navController.popBackStack()` → returns to **SCREEN.HOME** |
| `COURSE_SCREEN.TOPBAR.TITLE` | Course title    | `[TEXT]` | accent | None                  |

---

## COURSE_SCREEN.DESCRIPTION — Course Description

| Stable ID                         | Element              | Type     | Colour     | Source                            |
|-----------------------------------|----------------------|----------|------------|-----------------------------------|
| `COURSE_SCREEN.DESCRIPTION.TEXT`  | Description text     | `[TEXT]` | `onSurfaceVariant` | `*_course.json` → `"description"` |

---

## COURSE_SCREEN.PROGRESS_BAR — Course Progress Bar

| Stable ID                       | Element       | Type     | Colour | Source                       |
|---------------------------------|---------------|----------|--------|------------------------------|
| `COURSE_SCREEN.PROGRESS_BAR.BAR`| Progress bar  | `[SECTION]` | accent | Calculated from Room DB completed lessons |

Component: `EHProgressBar` — `core/core-ui/…/components/EHProgressBar.kt` (see **COMPONENT.PROGRESS_BAR**).

---

## COURSE_SCREEN.PROGRESS_COUNTER — Progress Counter Text

| Stable ID                            | Element               | Type     | Colour     |
|--------------------------------------|-----------------------|----------|------------|
| `COURSE_SCREEN.PROGRESS_COUNTER.TEXT`| `"X/Y lessons · Z%…"` | `[TEXT]` | `onSurfaceVariant` |

---

## COURSE_SCREEN.TOPIC_ROW — Topic Row

Component: `TopicRow` — `core/core-ui/…/components/TopicRow.kt` (see **COMPONENT.TOPIC_ROW**).
Background `surfaceVariant`, rounded 12 dp. Entire row is tappable → expands/collapses lesson list.

| Stable ID                              | Element             | Type     | Colour (incomplete / complete)   |
|----------------------------------------|---------------------|----------|----------------------------------|
| `COURSE_SCREEN.TOPIC_ROW.STATUS_ICON`  | ○ / ✓ status icon  | `[SECTION]` | `onSurfaceVariant` / accent    |
| `COURSE_SCREEN.TOPIC_ROW.TITLE`        | Topic title         | `[TEXT]`    | `onSurface`                    |
| `COURSE_SCREEN.TOPIC_ROW.LESSON_COUNT` | `"X/Y lessons"`     | `[TEXT]`    | `onSurfaceVariant`             |
| `COURSE_SCREEN.TOPIC_ROW.COUNT_BADGE`  | Lesson count badge  | `[SECTION]` | accent text, `accent×0.15` bg  |

**Row tap action:** Toggle expand/collapse of **COURSE_SCREEN.LESSON_ITEM** rows below it.
Border appears (accent×0.5) when all lessons in topic are complete.

---

## COURSE_SCREEN.LESSON_ITEM — Lesson Item

Component: `LessonItem` — `core/core-ui/…/components/LessonItem.kt` (see **COMPONENT.LESSON_ITEM**).
Indented 32 dp from left edge. Tappable row.

| Stable ID                                | Element              | Type     | Colour (incomplete / complete)     |
|------------------------------------------|----------------------|----------|------------------------------------|
| `COURSE_SCREEN.LESSON_ITEM.STATUS_ICON`  | ▶ / ✓ status icon   | `[SECTION]` | `onSurfaceVariant` / accent     |
| `COURSE_SCREEN.LESSON_ITEM.TITLE`        | Lesson title         | `[TEXT]`    | `onSurface` / `onSurfaceVariant` |
| `COURSE_SCREEN.LESSON_ITEM.TYPE_DURATION`| `"TYPE · Xmin"`      | `[TEXT]`    | `onSurfaceVariant`               |

**Row tap action:** Toggle lesson complete/incomplete (saves to Room DB via ViewModel).
> To wire in WebView navigation instead: replace `onClick = { vm.toggleLesson(lesson.id) }` in `{Name}Screen.kt` with `onClick = { nav.navigate("lesson/${lesson.id}") }`.

---

## COURSE_SCREEN.LOCK_OVERLAY — Lock Overlay (locked courses only)

Component: `LockOverlay` — `core/core-billing/src/main/kotlin/com/ethicalhacking/core/billing/ui/LockOverlay.kt` (see **COMPONENT.LOCK_OVERLAY**).
Full-screen semi-transparent overlay (`#CC0A0E1A`). Only shown when `CourseAccess == LOCKED`.

```
┌──────────────────────────────────────┐
│░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░│
│░░░  ┌─────────────────────────┐  ░░│
│░░░  │  🔒                     │  ░░│
│░░░  │  Unlock Web App Hacking │  ░░│
│░░░  │  Get full access…       │  ░░│
│░░░  │  [Unlock for $4.99]     │  ░░│  ← COURSE_SCREEN.LOCK_OVERLAY.UNLOCK_BUTTON
│░░░  └─────────────────────────┘  ░░│
│░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░│
└──────────────────────────────────────┘
```

| Stable ID                                  | Element                     | Type       | Colour    |
|--------------------------------------------|-----------------------------|------------|-----------|
| `COURSE_SCREEN.LOCK_OVERLAY.ICON`          | 🔒 Lock icon                | `[SECTION]` | `#FF9F43` |
| `COURSE_SCREEN.LOCK_OVERLAY.TITLE`         | "Unlock [Course]" title     | `[TEXT]`    | `#FFFFFF`  |
| `COURSE_SCREEN.LOCK_OVERLAY.SUBTITLE`      | "Get full access…" subtitle | `[TEXT]`    | `#8892B0`  |
| `COURSE_SCREEN.LOCK_OVERLAY.UNLOCK_BUTTON` | "Unlock for $X.XX" button   | `[BTN]`     | bg `#FF9F43`, text black |

**UNLOCK_BUTTON tap action** → opens **COURSE_SCREEN.UNLOCK_DIALOG**

### COURSE_SCREEN.UNLOCK_DIALOG — Unlock Dialog

Component: `UnlockDialog` — `core/core-billing/…/UnlockDialog.kt` (see **COMPONENT.UNLOCK_DIALOG**).
Modal AlertDialog, background `#111827`.

| Stable ID                                | Element                             | Type       | Colour    | Action                          |
|------------------------------------------|-------------------------------------|------------|-----------|----------------------------------|
| `COURSE_SCREEN.UNLOCK_DIALOG.TITLE`      | "Unlock [Course]" title             | `[TEXT]`    | `#FFFFFF` | —                               |
| `COURSE_SCREEN.UNLOCK_DIALOG.BODY`       | "Get lifetime access…" body         | `[TEXT]`    | `#8892B0` | —                               |
| `COURSE_SCREEN.UNLOCK_DIALOG.CONFIRM_BUTTON` | "Buy $X.XX" confirm button      | `[BTN]`     | bg `#FF9F43`, text black | Calls `BillingRepository.unlockCourse()`, dismisses dialog, removes overlay |
| `COURSE_SCREEN.UNLOCK_DIALOG.CANCEL_BUTTON`  | "Cancel" text button            | `[BTN]`     | default   | Dismisses dialog only           |

To change the price: edit `BillingRepository.kt` → `priceFor(courseId)`.
To make a course free by default: add its ID to the `freeCourseIds` set in `BillingRepository.kt`.

---

---

# SCREEN.QUIZ — Quiz Screen

**File:** `feature/feature-quiz/src/main/kotlin/com/ethicalhacking/feature/quiz/QuizScreen.kt`
**Route:** `quiz/{courseId}/{topicId}`

The screen has **4 states** that animate between each other.

---

## QUIZ.TOPBAR — Top App Bar

| Stable ID            | Element       | Type    | Colour | Action              |
|----------------------|---------------|---------|--------|---------------------|
| `QUIZ.TOPBAR.BACK`   | ← Back arrow | `[ICON]` | accent | `navController.popBackStack()` |
| `QUIZ.TOPBAR.TITLE`  | "Quiz" title | `[TEXT]` | accent | —                   |

---

## QUIZ.LOADING_STATE — Loading State

| Stable ID                   | Element              | Type     | Colour | Notes                  |
|-----------------------------|----------------------|----------|--------|------------------------|
| `QUIZ.LOADING_STATE.SPINNER`| CircularProgressIndicator | `[SECTION]` | accent | Shown while quiz JSON loads |

---

## QUIZ.ERROR_STATE — Error State

| Stable ID                       | Element         | Type    | Colour    | Action           |
|---------------------------------|-----------------|---------|-----------|-----------------|
| `QUIZ.ERROR_STATE.MESSAGE`      | Error message   | `[TEXT]` | `#8892B0` | —              |
| `QUIZ.ERROR_STATE.BACK_BUTTON`  | "Go Back" button | `[BTN]` | bg accent | Calls `onBack()` |

---

## QUIZ.QUESTION_CARD — Question Card (active quiz)

```
┌──────────────────────────────────────┐
│  ████████████░░░░░░░░  3 / 10        │  ← QUIZ.QUESTION_CARD.PROGRESS_BAR / .COUNTER
│                                      │
│  What does SYN stand for?            │  ← QUIZ.QUESTION_CARD.QUESTION_TEXT
│                                      │
│  ┌──────────────────────────────┐    │
│  │  A) Synchronize               │    │  ← QUIZ.QUESTION_CARD.ANSWER_OPTION
│  └──────────────────────────────┘    │
│  ┌──────────────────────────────┐    │
│  │  B) Send Your Network         │    │  ← QUIZ.QUESTION_CARD.ANSWER_OPTION
│  └──────────────────────────────┘    │
│  …                                   │
│  ┌──────────────────────────────┐    │
│  │  Explanation text (after ans) │    │  ← QUIZ.QUESTION_CARD.EXPLANATION
│  └──────────────────────────────┘    │
│  [          Next          ]          │  ← QUIZ.QUESTION_CARD.NEXT_BUTTON
└──────────────────────────────────────┘
```

| Stable ID                            | Element                     | Type      | Colour                      | Action              |
|--------------------------------------|-----------------------------|-----------|-----------------------------|---------------------|
| `QUIZ.QUESTION_CARD.PROGRESS_BAR`    | Progress bar                | `[SECTION]`  | accent                   | —                   |
| `QUIZ.QUESTION_CARD.COUNTER`         | `"X / Y"` counter           | `[TEXT]`    | `#8892B0`                 | —                   |
| `QUIZ.QUESTION_CARD.QUESTION_TEXT`   | Question text               | `[TEXT]`    | `#FFFFFF` bold            | —                   |
| `QUIZ.QUESTION_CARD.ANSWER_OPTION`   | Answer option box (×4)      | `[BTN]`     | see colour table below    | Select this answer  |
| `QUIZ.QUESTION_CARD.EXPLANATION`     | Explanation card            | `[SECTION]`  | bg `#111827`             | Visible after answering |
| `QUIZ.QUESTION_CARD.NEXT_BUTTON`     | "Next" / "See Results" btn  | `[BTN]`     | bg accent, text black     | Advance to next question or result |

**Answer option colour states:**

| State                        | Background  | Border      |
|------------------------------|-------------|-------------|
| Unselected, not answered     | `#1C2537`   | `#233554`   |
| Selected (before answering)  | `#1C2537`   | accent      |
| Correct answer (after)       | `#003319`   | `#00FF88`   |
| Wrong selection (after)      | `#2D0000`   | `#FF4444`   |
| Other option (after)         | `#1C2537`   | `#233554`   |

To edit questions: `feature/feature-{id}/src/main/assets/{id}_quiz.json`
To add questions: append to the `"questions"` array in that JSON. Run `./scripts/validate.sh` after.

---

## QUIZ.RESULT_CARD — Result Card

```
┌──────────────────────────────────────┐
│                                      │
│              🎉                      │  ← QUIZ.RESULT_CARD.EMOJI (🎉 if ≥70%, 📚 if <70%)
│              84%                     │  ← QUIZ.RESULT_CARD.PERCENTAGE
│         9 / 10 correct               │  ← QUIZ.RESULT_CARD.CORRECT_COUNT
│           +50 XP                     │  ← QUIZ.RESULT_CARD.XP_EARNED
│                                      │
│  [          Continue          ]      │  ← QUIZ.RESULT_CARD.CONTINUE_BUTTON
└──────────────────────────────────────┘
```

| Stable ID                            | Element             | Type    | Colour      | Action               |
|--------------------------------------|---------------------|---------|-------------|----------------------|
| `QUIZ.RESULT_CARD.EMOJI`             | Result emoji        | `[TEXT]` | —          | —                    |
| `QUIZ.RESULT_CARD.PERCENTAGE`        | Percentage score    | `[TEXT]` | accent     | —                    |
| `QUIZ.RESULT_CARD.CORRECT_COUNT`     | `"X / Y correct"`   | `[TEXT]` | `#8892B0`  | —                    |
| `QUIZ.RESULT_CARD.XP_EARNED`         | `"+N XP"` earned    | `[TEXT]` | `#FFD700`  | —                    |
| `QUIZ.RESULT_CARD.CONTINUE_BUTTON`   | "Continue" button   | `[BTN]`  | bg accent  | Calls `onFinish()` → returns to course |

Pass threshold (70%) is at `QuizScreen.kt` — `ResultCard` composable: `state.percentage >= 70`.
XP awarded: `QUIZ_PASS = 25 XP`, `QUIZ_PERFECT = 50 XP` — defined in `core/core-gamification/…/XpEvent.kt`.

---

---

# SCREEN.SEARCH — Search Screen

**File:** `feature/feature-search/src/main/kotlin/com/ethicalhacking/feature/search/SearchScreen.kt`
**Route:** `search`  **Accent colour:** `#00B4D8` (cyan)

```
┌──────────────────────────────────────┐
│  [←]  Search                         │  ← SEARCH.TOPBAR
├──────────────────────────────────────┤
│  [🔍  Search lessons, topics…    ✕]  │  ← SEARCH.INPUT_FIELD
├──────────────────────────────────────┤
│  42 results                          │  ← SEARCH.RESULTS_COUNTER
│  ┌──────────────────────────────┐    │
│  │  Nmap Deep Dive         LAB  │    │  ← SEARCH.RESULT_ITEM
│  │  Pentest Testing · Scanning  │    │
│  └──────────────────────────────┘    │
│  … (more results)                    │
└──────────────────────────────────────┘
```

---

## SEARCH.TOPBAR — Top App Bar

| Stable ID             | Element        | Type    | Colour    | Action                  |
|-----------------------|----------------|---------|-----------|-------------------------|
| `SEARCH.TOPBAR.BACK`  | ← Back arrow  | `[ICON]` | `#00B4D8` | `navController.popBackStack()` |
| `SEARCH.TOPBAR.TITLE` | "Search" title | `[TEXT]` | `#00B4D8` | —                       |

---

## SEARCH.INPUT_FIELD — Search Input Field

`OutlinedTextField` — full width, single line.

| Stable ID                        | Element                 | Type      | Colour         | Action              |
|----------------------------------|-------------------------|-----------|----------------|---------------------|
| `SEARCH.INPUT_FIELD.LEADING_ICON`| 🔍 leading icon         | `[SECTION]` | `#00B4D8`    | —                   |
| `SEARCH.INPUT_FIELD.PLACEHOLDER` | Placeholder text        | `[TEXT]`    | `#8892B0`    | —                   |
| `SEARCH.INPUT_FIELD.TEXT_AREA`   | Text input area         | `[INPUT]`   | white text, cyan focus border | Debounced search via `SearchViewModel` |
| `SEARCH.INPUT_FIELD.CLEAR_BUTTON`| ✕ Clear icon button     | `[ICON]`    | `#8892B0`    | Clears query → `vm.onQueryChange("")` (only visible when text is entered) |

Minimum 2 characters to trigger search — `SearchViewModel.kt`.

---

## SEARCH.RESULTS_COUNTER — Results Counter

| Stable ID                    | Element          | Type    | Colour    |
|------------------------------|------------------|---------|-----------|
| `SEARCH.RESULTS_COUNTER.TEXT`| `"N results"` text | `[TEXT]` | `#8892B0` |

---

## SEARCH.EMPTY_STATE — Empty State

| Stable ID                | Element                       | Type    | Colour    |
|--------------------------|-------------------------------|---------|-----------|
| `SEARCH.EMPTY_STATE.TEXT`| `"No lessons found for…"` text | `[TEXT]` | `#8892B0` |

Shown when `query.length >= 2` and results list is empty.

---

## SEARCH.RESULT_ITEM — Search Result Item

Background `#111827`, border `#233554`, rounded 10 dp. Full row is tappable.

| Stable ID                      | Element              | Type     | Colour    | Action                              |
|--------------------------------|----------------------|----------|-----------|-------------------------------------|
| `SEARCH.RESULT_ITEM.TITLE`     | Lesson title         | `[TEXT]`  | `#FFFFFF` | —                                   |
| `SEARCH.RESULT_ITEM.SUBTITLE`  | `"Course · Topic"` subtitle | `[TEXT]` | `#8892B0` | —                         |
| `SEARCH.RESULT_ITEM.TYPE_BADGE`| Lesson type badge    | `[TEXT]`  | `#00B4D8` | —                                   |

**Row tap action:** Navigate to lesson — calls `onNavigateToLesson(courseId, topicId, lessonId)`.

---

---

# SCREEN.PROFILE — Profile Screen

**File:** `feature/feature-profile/src/main/kotlin/com/ethicalhacking/feature/profile/ProfileScreen.kt`
**Route:** `profile`  **Accent colour:** `#00FF88`

```
┌──────────────────────────────────────┐
│  [←]  Profile                        │  ← PROFILE.TOPBAR
├──────────────────────────────────────┤
│            👤  (96dp circle)         │  ← PROFILE.AVATAR
│          Hacker Name                 │  ← PROFILE.USERNAME
│       Red Teamer · Level 3           │  ← PROFILE.LEVEL_INFO
├──────────────────────────────────────┤
│  1240 XP              Next: 1500 XP  │
│  ████████████░░░░░░                  │  ← PROFILE.XP_CARD
│  82% to Level 4                      │
├──────────────────────────────────────┤
│  🔥  7                               │  ← PROFILE.STREAK_CARD
│      Day Streak                      │
├──────────────────────────────────────┤
│  Badges Earned                       │  ← PROFILE.BADGES_GRID
│  [🎓][⚡][🔬][🏆]                   │
└──────────────────────────────────────┘
```

---

## PROFILE.TOPBAR — Top App Bar

| Stable ID              | Element          | Type    | Colour    | Action                  |
|------------------------|------------------|---------|-----------|-------------------------|
| `PROFILE.TOPBAR.BACK`  | ← Back arrow    | `[ICON]` | `#00FF88` | `navController.popBackStack()` |
| `PROFILE.TOPBAR.TITLE` | "Profile" title  | `[TEXT]` | `#00FF88` | —                       |

---

## PROFILE.AVATAR — Avatar Circle

| Stable ID              | Element           | Type     | Colour        | Notes                            |
|------------------------|-------------------|----------|---------------|----------------------------------|
| `PROFILE.AVATAR.EMOJI` | 👤 avatar emoji   | `[SECTION]` | 48 sp      | 96 dp circle, border 2dp `#00FF88` |

To add a real avatar: replace the `Text("👤")` inside the `Box` with an `Image` composable + Coil.
File: `ProfileScreen.kt` — the `Box(size=96.dp)` block.

---

## PROFILE.USERNAME — Username

| Stable ID                | Element       | Type     | Colour    | Source                     |
|--------------------------|---------------|----------|-----------|----------------------------|
| `PROFILE.USERNAME.TEXT`  | Username text | `[TEXT]` | `#FFFFFF` | `ProfileState.userName` from DataStore |

---

## PROFILE.LEVEL_INFO — Level Info

| Stable ID                 | Element               | Type     | Colour    |
|---------------------------|-----------------------|----------|-----------|
| `PROFILE.LEVEL_INFO.TEXT` | `"Title · Level N"` text | `[TEXT]` | `#00FF88` |

Level titles defined in `core/core-gamification/…/LevelSystem.kt`.

---

## PROFILE.XP_CARD — XP Card

Background `#111827`, border `#233554`.

| Stable ID                       | Element                    | Type     | Colour    |
|---------------------------------|----------------------------|----------|-----------|
| `PROFILE.XP_CARD.TOTAL_XP`      | Total XP value             | `[TEXT]`  | `#FFD700` |
| `PROFILE.XP_CARD.NEXT_TARGET`   | `"Next: N XP"` target      | `[TEXT]`  | `#8892B0` |
| `PROFILE.XP_CARD.PROGRESS_BAR`  | XP progress bar            | `[SECTION]` | `#FFD700` |
| `PROFILE.XP_CARD.PERCENT_TEXT`  | `"N% to Level X+1"` text   | `[TEXT]`  | `#8892B0` |

---

## PROFILE.STREAK_CARD — Streak Card

Background `#111827`, border `#233554`.

| Stable ID                      | Element         | Type     | Colour    |
|--------------------------------|-----------------|----------|-----------|
| `PROFILE.STREAK_CARD.EMOJI`    | 🔥 emoji        | `[TEXT]` | — (40 sp) |
| `PROFILE.STREAK_CARD.DAY_COUNT`| Day count       | `[TEXT]` | `#FF9F43` |
| `PROFILE.STREAK_CARD.LABEL`    | "Day Streak"    | `[TEXT]` | `#8892B0` |

---

## PROFILE.BADGES_GRID — Badges Grid

Only visible when `state.earnedBadges.isNotEmpty()`. 4-column grid.
Badge data defined in `core/core-gamification/…/Badges.kt` (22 badge definitions).

| Stable ID                        | Element         | Type     | Colour    | Notes              |
|----------------------------------|-----------------|----------|-----------|--------------------|
| `PROFILE.BADGES_GRID.BADGE_ICON` | Badge icon emoji | `[TEXT]` | — (28 sp) | Tapping not wired yet |
| `PROFILE.BADGES_GRID.BADGE_NAME` | Badge name      | `[TEXT]` | `#8892B0` | max 2 lines        |

To add badges: edit `Badges.kt`. To award a badge: call `XpEngine.award(BadgeId.YOUR_BADGE)`.

---

---

# SCREEN.LEADERBOARD — Leaderboard Screen

**File:** `feature/feature-leaderboard/src/main/kotlin/com/ethicalhacking/feature/leaderboard/LeaderboardScreen.kt`
**Route:** `leaderboard`  **Accent colour:** `#FFD700` (gold)

---

## LEADERBOARD.TOPBAR — Top App Bar

| Stable ID                  | Element              | Type    | Colour    | Action              |
|----------------------------|----------------------|---------|-----------|---------------------|
| `LEADERBOARD.TOPBAR.BACK`  | ← Back arrow        | `[ICON]` | `#FFD700` | `navController.popBackStack()` |
| `LEADERBOARD.TOPBAR.TITLE` | "Leaderboard" title  | `[TEXT]` | `#FFD700` | —                   |

---

## LEADERBOARD.SECTION_LABEL — Section Label

| Stable ID                       | Element          | Type       | Colour |
|---------------------------------|------------------|------------|--------|
| `LEADERBOARD.SECTION_LABEL.TEXT`| "Top Hackers" text | `[SECTION]` | `#FFFFFF` |

---

## LEADERBOARD.ENTRY_ROW — Leaderboard Entry Row (repeated)

Background `#111827` (others) or `#1C2537` (current user).
Border `#233554` (others) or `#00FF88` (current user).

| Stable ID                          | Element             | Type     | Colour                            |
|------------------------------------|---------------------|----------|-----------------------------------|
| `LEADERBOARD.ENTRY_ROW.RANK`       | `#N` rank number    | `[TEXT]`  | 🥇 `#FFD700` / 🥈 `#CCCCCC` / 🥉 `#CD7F32` / others `#8892B0` |
| `LEADERBOARD.ENTRY_ROW.LEVEL_BADGE`| Level badge emoji   | `[TEXT]`  | — (22 sp)                        |
| `LEADERBOARD.ENTRY_ROW.PLAYER_NAME`| Player name         | `[TEXT]`  | current user `#00FF88`, others `#FFFFFF` |
| `LEADERBOARD.ENTRY_ROW.LEVEL_LABEL`| `"Level N"` label   | `[TEXT]`  | `#8892B0`                        |
| `LEADERBOARD.ENTRY_ROW.XP_VALUE`   | XP value            | `[TEXT]`  | `#FFD700` bold                   |

Rows have no tap action currently.
Data source: `LeaderboardViewModel` — currently mock data. To wire real data: use Room `StudySessionEntity` totals per user.

---

---

# SCREEN.BOOKMARKS — Bookmarks Screen

**File:** `feature/feature-bookmarks/src/main/kotlin/com/ethicalhacking/feature/bookmarks/BookmarksScreen.kt`
**Route:** `bookmarks`  **Accent colour:** `#FFD700`

---

## BOOKMARKS.TOPBAR — Top App Bar

| Stable ID                | Element             | Type    | Colour    | Action              |
|--------------------------|---------------------|---------|-----------|---------------------|
| `BOOKMARKS.TOPBAR.BACK`  | ← Back arrow       | `[ICON]` | `#FFD700` | `navController.popBackStack()` |
| `BOOKMARKS.TOPBAR.TITLE` | "Bookmarks" title   | `[TEXT]` | `#FFD700` | —                   |

---

## BOOKMARKS.EMPTY_STATE — Empty State

Shown when no bookmarks exist.

| Stable ID                    | Element                          | Type     | Colour    |
|------------------------------|----------------------------------|----------|-----------|
| `BOOKMARKS.EMPTY_STATE.EMOJI`| 🔖 emoji                         | `[TEXT]`  | —         |
| `BOOKMARKS.EMPTY_STATE.TITLE`| "No bookmarks yet." text         | `[TEXT]`  | `#8892B0` |
| `BOOKMARKS.EMPTY_STATE.HINT` | "Tap the bookmark icon…" hint    | `[TEXT]`  | `#8892B0` |

---

## BOOKMARKS.COUNT — Bookmark Count

| Stable ID              | Element            | Type     | Colour    |
|------------------------|--------------------|----------|-----------|
| `BOOKMARKS.COUNT.TEXT` | `"N bookmarked"` text | `[TEXT]` | `#8892B0` |

---

## BOOKMARKS.ITEM_ROW — Bookmark Item Row

Background `#111827`, border `#233554`, rounded 12 dp. Full row (except remove button) is tappable.

| Stable ID                          | Element                   | Type    | Colour    | Action                              |
|------------------------------------|---------------------------|---------|-----------|-------------------------------------|
| `BOOKMARKS.ITEM_ROW.ICON`          | 🔖 Bookmark icon          | `[SECTION]` | `#FFD700` | —                              |
| `BOOKMARKS.ITEM_ROW.LESSON_TITLE`  | Lesson title              | `[TEXT]`    | `#FFFFFF` | —                              |
| `BOOKMARKS.ITEM_ROW.COURSE_TITLE`  | Course title              | `[TEXT]`    | `#8892B0` | —                              |
| `BOOKMARKS.ITEM_ROW.REMOVE_BUTTON` | BookmarkRemove icon       | `[ICON]`    | `#8892B0` | `vm.removeBookmark(bm)` — removes from Room DB |

**Row tap action (excluding remove button):** Navigate to lesson — `onNavigateToLesson(courseId, lessonId)`.

---

---

# SCREEN.NOTES — Notes Screen (per lesson)

**File:** `feature/feature-notes/src/main/kotlin/com/ethicalhacking/feature/notes/NotesScreen.kt`
**Route:** `notes/{courseId}/{lessonId}`  **Accent:** `#00FF88`

---

## NOTES.TOPBAR — Top App Bar

| Stable ID            | Element        | Type    | Colour    | Action              |
|----------------------|----------------|---------|-----------|---------------------|
| `NOTES.TOPBAR.BACK`  | ← Back arrow  | `[ICON]` | `#00FF88` | `navController.popBackStack()` |
| `NOTES.TOPBAR.TITLE` | "Notes" title  | `[TEXT]` | `#00FF88` | —                   |

---

## NOTES.LESSON_CONTEXT — Lesson Context Text

| Stable ID                   | Element          | Type     | Colour    | Content                  |
|-----------------------------|------------------|----------|-----------|--------------------------|
| `NOTES.LESSON_CONTEXT.TEXT` | Lesson title text | `[TEXT]` | `#8892B0` | Passed as `lessonTitle` param |

---

## NOTES.DRAFT_INPUT — Draft Input Field

`OutlinedTextField`, multiline, min 80 dp tall, max 6 lines.

| Stable ID                        | Element                 | Type      | Colour           | Action                 |
|----------------------------------|-------------------------|-----------|------------------|------------------------|
| `NOTES.DRAFT_INPUT.PLACEHOLDER`  | Placeholder text        | `[TEXT]`    | `#8892B0`      | —                      |
| `NOTES.DRAFT_INPUT.TEXT_AREA`    | Text input area         | `[INPUT]`   | white, green border on focus | Types note content |

---

## NOTES.ACTION_ROW — Action Row (below input)

| Stable ID                       | Element                      | Type       | Colour    | Action                                  |
|---------------------------------|------------------------------|------------|-----------|-----------------------------------------|
| `NOTES.ACTION_ROW.CANCEL_BUTTON`| "Cancel" text button         | `[BTN]`     | `#8892B0` | `vm.startNew()` — clears edit state (only shown in edit mode) |
| `NOTES.ACTION_ROW.SAVE_BUTTON`  | "Save Note" / "Update" button | `[BTN]`   | bg `#00FF88`, text black | `vm.saveNote()` — writes to Room DB |

---

## NOTES.EMPTY_STATE — Empty State

| Stable ID                | Element                          | Type     | Colour    |
|--------------------------|----------------------------------|----------|-----------|
| `NOTES.EMPTY_STATE.TEXT` | "No notes yet. Write your first…" | `[TEXT]` | `#8892B0` |

---

## NOTES.NOTE_CARD — Note Card

Background `#111827`, border `#233554`, rounded 12 dp.

| Stable ID                      | Element           | Type    | Colour    | Action                               |
|--------------------------------|-------------------|---------|-----------|--------------------------------------|
| `NOTES.NOTE_CARD.CONTENT`      | Note content text | `[TEXT]` | `#FFFFFF` | —                                   |
| `NOTES.NOTE_CARD.TIMESTAMP`    | Timestamp text    | `[TEXT]` | `#8892B0` | —                                   |
| `NOTES.NOTE_CARD.EDIT_BUTTON`  | ✏️ Edit icon     | `[ICON]` | `#00FF88` | `vm.startEdit(note)` — loads note into draft |
| `NOTES.NOTE_CARD.DELETE_BUTTON`| 🗑️ Delete icon   | `[ICON]` | `#FF4444` | `vm.deleteNote(note)` — removes from Room DB |

---

---

# SCREEN.ALL_NOTES — All Notes Screen (global)

**File:** `feature/feature-notes/src/main/kotlin/com/ethicalhacking/feature/notes/AllNotesScreen.kt`
**Route:** `notes/all`  **Accent:** `#00FF88`

Read-only view of all notes across all courses. No editing.

---

## ALL_NOTES.TOPBAR — Top App Bar

| Stable ID                | Element           | Type    | Colour    | Action              |
|--------------------------|-------------------|---------|-----------|---------------------|
| `ALL_NOTES.TOPBAR.BACK`  | ← Back arrow     | `[ICON]` | `#00FF88` | `navController.popBackStack()` |
| `ALL_NOTES.TOPBAR.TITLE` | "All Notes" title | `[TEXT]` | `#00FF88` | —                   |

---

## ALL_NOTES.EMPTY_STATE — Empty State

| Stable ID                    | Element              | Type     | Colour    |
|------------------------------|----------------------|----------|-----------|
| `ALL_NOTES.EMPTY_STATE.TEXT` | "No notes yet." text | `[TEXT]` | `#8892B0` |

---

## ALL_NOTES.NOTE_CARD — Note Card (read-only)

Background `#111827`, border `#233554`.

| Stable ID                          | Element                     | Type     | Colour    |
|------------------------------------|-----------------------------|----------|-----------|
| `ALL_NOTES.NOTE_CARD.CONTEXT_LABEL`| `"courseId · lessonId"` label | `[TEXT]` | `#00FF88` |
| `ALL_NOTES.NOTE_CARD.CONTENT`      | Note content text           | `[TEXT]` | `#FFFFFF` |

> To add delete/edit here: use same `NoteCard` composable from `NotesScreen.kt`.

---

---

# SCREEN.SETTINGS — Settings Screen

**File:** `feature/feature-settings/src/main/kotlin/com/ethicalhacking/feature/settings/SettingsScreen.kt`
**Route:** `settings`  **Accent:** `#00FF88`

```
┌──────────────────────────────────────┐
│  [←]  Settings                       │  ← SETTINGS.TOPBAR
├──────────────────────────────────────┤
│  LEARNING                            │  ← SETTINGS.LEARNING_SECTION
│  [📊] Show Progress on Home  [●]     │  ← SETTINGS.LEARNING_SECTION.SHOW_PROGRESS_TOGGLE
│  [✓]  Auto-Mark Lesson Complete [○]  │  ← SETTINGS.LEARNING_SECTION.AUTO_COMPLETE_TOGGLE
├──────────────────────────────────────┤
│  NOTIFICATIONS                       │  ← SETTINGS.NOTIFICATIONS_SECTION
│  [🔔] Daily Reminders        [●]     │  ← SETTINGS.NOTIFICATIONS_SECTION.DAILY_REMINDERS_TOGGLE
├──────────────────────────────────────┤
│  DISPLAY                             │  ← SETTINGS.DISPLAY_SECTION
│  [🌙] Force Dark Mode        [●]     │  ← SETTINGS.DISPLAY_SECTION.DARK_MODE_TOGGLE
├──────────────────────────────────────┤
│  ACCOUNT                             │  ← SETTINGS.ACCOUNT_SECTION
│  [👤] View Profile           [>]     │  ← SETTINGS.ACCOUNT_SECTION.VIEW_PROFILE_ROW
├──────────────────────────────────────┤
│  DANGER ZONE                         │  ← SETTINGS.DANGER_ZONE
│  [🗑️] Clear All Progress     [>]    │  ← SETTINGS.DANGER_ZONE.CLEAR_PROGRESS_ROW
├──────────────────────────────────────┤
│  EH Academy v1.0.0                   │  ← SETTINGS.VERSION_FOOTER
└──────────────────────────────────────┘
```

---

## SETTINGS.TOPBAR — Top App Bar

| Stable ID               | Element           | Type    | Colour    | Action              |
|-------------------------|-------------------|---------|-----------|---------------------|
| `SETTINGS.TOPBAR.BACK`  | ← Back arrow     | `[ICON]` | `#00FF88` | `navController.popBackStack()` |
| `SETTINGS.TOPBAR.TITLE` | "Settings" title  | `[TEXT]` | `#00FF88` | —                   |

---

## SETTINGS.LEARNING_SECTION — Learning Section

| Stable ID                                        | Element                        | Type       | Colour    | Action                       |
|--------------------------------------------------|--------------------------------|------------|-----------|------------------------------|
| `SETTINGS.LEARNING_SECTION.LABEL`                | "Learning" section label       | `[SECTION]` | `#8892B0` | —                           |
| `SETTINGS.LEARNING_SECTION.SHOW_PROGRESS_TOGGLE` | 📊 Show Progress on Home toggle | `[TOGGLE]` | thumb `#00FF88` | `vm.setShowProgress(bool)` → DataStore |
| `SETTINGS.LEARNING_SECTION.AUTO_COMPLETE_TOGGLE` | ✓ Auto-Mark Lesson Complete toggle | `[TOGGLE]` | thumb `#00FF88` | `vm.setAutoComplete(bool)` → DataStore |

---

## SETTINGS.NOTIFICATIONS_SECTION — Notifications Section

| Stable ID                                            | Element                 | Type       | Colour    | Action                     |
|------------------------------------------------------|-------------------------|------------|-----------|----------------------------|
| `SETTINGS.NOTIFICATIONS_SECTION.LABEL`               | "Notifications" label   | `[SECTION]` | `#8892B0` | —                         |
| `SETTINGS.NOTIFICATIONS_SECTION.DAILY_REMINDERS_TOGGLE` | 🔔 Daily Reminders toggle | `[TOGGLE]` | thumb `#00FF88` | `vm.setNotifications(bool)` |

---

## SETTINGS.DISPLAY_SECTION — Display Section

| Stable ID                                | Element               | Type       | Colour    | Action                 |
|------------------------------------------|-----------------------|------------|-----------|------------------------|
| `SETTINGS.DISPLAY_SECTION.LABEL`         | "Display" label       | `[SECTION]` | `#8892B0` | —                     |
| `SETTINGS.DISPLAY_SECTION.DARK_MODE_TOGGLE` | 🌙 Force Dark Mode toggle | `[TOGGLE]` | thumb `#00FF88` | `vm.setDarkMode(bool)` |

---

## SETTINGS.ACCOUNT_SECTION — Account Section

| Stable ID                                  | Element              | Type    | Colour    | Action                 |
|--------------------------------------------|----------------------|---------|-----------|------------------------|
| `SETTINGS.ACCOUNT_SECTION.LABEL`           | "Account" label      | `[SECTION]` | `#8892B0` | —                  |
| `SETTINGS.ACCOUNT_SECTION.VIEW_PROFILE_ROW`| 👤 View Profile row  | `[ROW]`  | `#00FF88` | Navigate → **SCREEN.PROFILE** |

---

## SETTINGS.DANGER_ZONE — Danger Zone Section

| Stable ID                              | Element                    | Type    | Colour    | Action                                |
|----------------------------------------|----------------------------|---------|-----------|---------------------------------------|
| `SETTINGS.DANGER_ZONE.LABEL`           | "Danger Zone" label        | `[SECTION]` | `#8892B0` | —                                |
| `SETTINGS.DANGER_ZONE.CLEAR_PROGRESS_ROW` | 🗑️ Clear All Progress row  | `[ROW]`  | `#FF4444` | Sets `showClearDialog = true`         |

**CLEAR_PROGRESS_ROW tap action** → shows **SETTINGS.CLEAR_DIALOG**

### SETTINGS.CLEAR_DIALOG — Clear Progress Dialog

| Stable ID                            | Element                  | Type    | Colour    | Action                              |
|--------------------------------------|--------------------------|---------|-----------|-------------------------------------|
| `SETTINGS.CLEAR_DIALOG.TITLE`        | "Clear Progress" title   | `[TEXT]` | —        | —                                   |
| `SETTINGS.CLEAR_DIALOG.BODY`         | Warning message body     | `[TEXT]` | —        | —                                   |
| `SETTINGS.CLEAR_DIALOG.CLEAR_BUTTON` | "Clear All" button       | `[BTN]`  | bg `#FF4444` | `vm.clearAllProgress()` — wipes all DataStore progress, then dismisses |
| `SETTINGS.CLEAR_DIALOG.CANCEL_BUTTON`| "Cancel" text button     | `[BTN]`  | default  | `showClearDialog = false` — dismisses only |

---

## SETTINGS.VERSION_FOOTER — Version Footer

| Stable ID                      | Element                     | Type     | Colour    |
|--------------------------------|-----------------------------|----------|-----------|
| `SETTINGS.VERSION_FOOTER.TEXT` | "EH Academy v1.0.0" text    | `[TEXT]` | `#8892B0` |

To update version string: edit `SettingsScreen.kt` — search `v1.0.0`.

---

---

# SCREEN.CERTIFICATE — Certificate Screen

**File:** `feature/feature-certificates/src/main/kotlin/com/ethicalhacking/feature/certificates/CertificateScreen.kt`
**Route:** `certificate/{courseId}/{courseTitle}`  **Accent:** `#FFD700`

---

## CERTIFICATE.TOPBAR — Top App Bar

| Stable ID                     | Element              | Type    | Colour    | Action                              |
|-------------------------------|----------------------|---------|-----------|-------------------------------------|
| `CERTIFICATE.TOPBAR.BACK`     | ← Back arrow        | `[ICON]` | `#FFD700` | `navController.popBackStack()`      |
| `CERTIFICATE.TOPBAR.TITLE`    | "Certificate" title  | `[TEXT]` | `#FFD700` | —                                   |
| `CERTIFICATE.TOPBAR.SHARE_BUTTON` | 🔗 Share icon    | `[ICON]` | `#FFD700` | **TODO — not yet implemented** (placeholder `/* TODO: share as image */`) |

---

## CERTIFICATE.CARD — Certificate Card

Border 2 dp `#FFD700`, rounded 20 dp, background `#111827`. No tap action.

| Stable ID                         | Element                          | Type     | Colour    |
|-----------------------------------|----------------------------------|----------|-----------|
| `CERTIFICATE.CARD.TROPHY`         | 🏆 trophy emoji                  | `[TEXT]`  | — (64 sp) |
| `CERTIFICATE.CARD.HEADING`        | "CERTIFICATE OF COMPLETION"      | `[TEXT]`  | `#FFD700` |
| `CERTIFICATE.CARD.CERTIFIES_TEXT` | "This certifies that" text       | `[TEXT]`  | `#8892B0` |
| `CERTIFICATE.CARD.USERNAME`       | Username                         | `[TEXT]`  | `#FFFFFF` bold 26 sp |
| `CERTIFICATE.CARD.COMPLETED_TEXT` | "has successfully completed"     | `[TEXT]`  | `#8892B0` |
| `CERTIFICATE.CARD.COURSE_TITLE`   | Course title                     | `[TEXT]`  | `#FFD700` bold 20 sp |
| `CERTIFICATE.CARD.STATS_ROW`      | Stats row (Lessons / Hours / Academy) | `[SECTION]` | accent labels |
| `CERTIFICATE.CARD.DATE`           | Completion date text             | `[TEXT]`  | `#8892B0` |

To implement Share: add `ShareCompat` / screenshot-to-bitmap logic in `CertificateScreen.kt` `CERTIFICATE.TOPBAR.SHARE_BUTTON` `onClick`.

---

---

# SCREEN.LESSON_WEBVIEW — Lesson WebView

**File:** `core/core-ui/src/main/kotlin/com/ethicalhacking/core/ui/webview/LessonWebView.kt`

Not a standalone screen — embedded inside course screens when a lesson is opened.

| Stable ID                  | Element           | Type    | Notes                                         |
|----------------------------|-------------------|---------|-----------------------------------------------|
| `LESSON_WEBVIEW.CONTENT`   | WebView content   | `[WEB]`  | Loads `file:///android_asset/lessons/{id}.html` |

HTML files location: `feature/feature-{id}/src/main/assets/lessons/{lesson_id}.html`
Background locked to `#0A0E1A`. JavaScript is **disabled** (`javaScriptEnabled = false`).

To enable JS (e.g., interactive quizzes in HTML): set `javaScriptEnabled = true` in `LessonWebView.kt`.

---

---

# COMPONENT.* — Shared UI Components

These components are reused across multiple screens. Edit them in one place and every screen that uses them updates automatically. Their stable IDs live under the `COMPONENT.*` namespace and are independent of where they are mounted.

---

## COMPONENT.COURSE_CARD — CourseCard

**File:** `core/core-ui/src/main/kotlin/com/ethicalhacking/core/ui/components/CourseCard.kt`
**Used in:** `SCREEN.HOME` (course list — see `HOME.COURSE_CARD`)

| Stable ID                          | Element             | Type     | Colour                  |
|------------------------------------|---------------------|----------|-------------------------|
| `COMPONENT.COURSE_CARD.ICON`       | Emoji icon          | `[TEXT]`  | — (32 sp)              |
| `COMPONENT.COURSE_CARD.TITLE`      | Course title        | `[TEXT]`  | `accentColor` bold     |
| `COMPONENT.COURSE_CARD.SUBTITLE`   | Subtitle            | `[TEXT]`  | `onSurfaceVariant`     |
| `COMPONENT.COURSE_CARD.PROGRESS_BAR` | EHProgressBar     | `[SECTION]` | `accentColor`        |
| `COMPONENT.COURSE_CARD.LESSON_COUNT` | `"X / Y lessons"` text | `[TEXT]` | `onSurfaceVariant`  |

Full card is tappable via `onClick` parameter.

---

## COMPONENT.TOPIC_ROW — TopicRow

**File:** `core/core-ui/src/main/kotlin/com/ethicalhacking/core/ui/components/TopicRow.kt`
**Used in:** All `SCREEN.COURSE` screens (see `COURSE_SCREEN.TOPIC_ROW`)

See **COURSE_SCREEN.TOPIC_ROW** for full element breakdown. Tap toggles lesson list visibility.

---

## COMPONENT.LESSON_ITEM — LessonItem

**File:** `core/core-ui/src/main/kotlin/com/ethicalhacking/core/ui/components/LessonItem.kt`
**Used in:** All `SCREEN.COURSE` screens (see `COURSE_SCREEN.LESSON_ITEM`)

See **COURSE_SCREEN.LESSON_ITEM** for full element breakdown. Tap toggles lesson complete/incomplete.

---

## COMPONENT.PROGRESS_BAR — EHProgressBar

**File:** `core/core-ui/src/main/kotlin/com/ethicalhacking/core/ui/components/EHProgressBar.kt`
**Used in:** `HOME.COURSE_CARD.PROGRESS_BAR`, `COURSE_SCREEN.PROGRESS_BAR.BAR`, `QUIZ.QUESTION_CARD.PROGRESS_BAR`, `PROFILE.XP_CARD.PROGRESS_BAR`

| Stable ID                       | Element       | Type       | Notes                                 |
|---------------------------------|---------------|------------|---------------------------------------|
| `COMPONENT.PROGRESS_BAR.FILL`   | Progress fill | `[SECTION]` | Colour passed as `color` param       |
| `COMPONENT.PROGRESS_BAR.TRACK`  | Track         | `[SECTION]` | Background always `#233554`          |

---

## COMPONENT.LOCK_OVERLAY — LockOverlay

**File:** `core/core-billing/src/main/kotlin/com/ethicalhacking/core/billing/ui/LockOverlay.kt`
**Used in:** Any locked course screen (see `COURSE_SCREEN.LOCK_OVERLAY`)

See **COURSE_SCREEN.LOCK_OVERLAY** for full element breakdown.

---

## COMPONENT.UNLOCK_DIALOG — UnlockDialog

**File:** `core/core-billing/src/main/kotlin/com/ethicalhacking/core/billing/ui/UnlockDialog.kt`

See **COURSE_SCREEN.UNLOCK_DIALOG** for full element breakdown.

---

---

# App-Wide Colour Palette

| Token           | Hex       | Used for                                        |
|-----------------|-----------|-------------------------------------------------|
| Background      | `#0A0E1A` | All screen backgrounds                         |
| Surface         | `#111827` | Cards, dialogs, input backgrounds               |
| Surface Variant | `#1C2537` | Selected states, secondary cards               |
| Border          | `#233554` | Borders, dividers                              |
| Text Primary    | `#CCD6F6` | Main body text                                 |
| Text Secondary  | `#8892B0` | Subtitles, labels, hints                       |
| Text Muted      | `#4a5568` | Timestamps, type badges                        |
| Accent Green    | `#00FF88` | Default/Pentest accent, app brand              |
| Accent Cyan     | `#00B4D8` | Recon, Search screen                          |
| Accent Blue     | `#4D79FF` | Network                                        |
| Accent Orange   | `#FF9F43` | Web App, streak, lock overlay                  |
| Accent Purple   | `#BD93F9` | Wireless                                       |
| Accent Red      | `#FF4D4D` | Red Team, errors, danger zone                  |
| Accent Teal     | `#1DE9B6` | Forensics                                      |
| Accent Pink     | `#FF79C6` | Malware                                        |
| Accent Gold     | `#FFD700` | Cryptography, XP, Leaderboard, Certificates    |
| Accent Silver   | `#CCD6F6` | Social Engineering                             |
| Danger Red      | `#FF4444` | Delete buttons, wrong answers                  |

Per-course accent colours are the single-source-of-truth in `*Entry.kt` → `override val color`.
Changing `color` in an Entry automatically updates the Course Card, Course Screen, progress bars,
topic rows, lesson items, and quiz screen for that course.

---

---

# Navigation Map

```
SCREEN.HOME
 ├── [HOME.TOPBAR.SEARCH_ICON]        → SCREEN.SEARCH
 ├── [HOME.TOPBAR.SETTINGS_ICON]      → SCREEN.SETTINGS
 ├── [HOME.XP_CARD tap]               → SCREEN.PROFILE
 ├── [HOME.QUICK_ACTIONS.RANKS]       → SCREEN.LEADERBOARD
 ├── [HOME.QUICK_ACTIONS.SAVES]       → SCREEN.BOOKMARKS
 ├── [HOME.QUICK_ACTIONS.NOTES]       → SCREEN.ALL_NOTES
 ├── [HOME.QUICK_ACTIONS.PROFILE]     → SCREEN.PROFILE
 └── [HOME.COURSE_CARD tap]           → SCREEN.COURSE
                                        ├── [COURSE_SCREEN.LESSON_ITEM]  → toggle complete (or SCREEN.LESSON_WEBVIEW)
                                        └── [COURSE_SCREEN.LOCK_OVERLAY] → COURSE_SCREEN.UNLOCK_DIALOG

SCREEN.SETTINGS
 └── [SETTINGS.ACCOUNT_SECTION.VIEW_PROFILE_ROW] → SCREEN.PROFILE

SCREEN.SEARCH
 └── [SEARCH.RESULT_ITEM tap]         → SCREEN.LESSON_WEBVIEW inside course

SCREEN.BOOKMARKS
 └── [BOOKMARKS.ITEM_ROW tap]         → SCREEN.LESSON_WEBVIEW inside course

SCREEN.CERTIFICATE
 └── Reached from SCREEN.COURSE after 100% completion (route: certificate/{id}/{title})

SCREEN.QUIZ
 └── Reached from SCREEN.COURSE topic row (route: quiz/{courseId}/{topicId})
```

**File:** `app/src/main/kotlin/com/ethicalhacking/app/navigation/AppNavGraph.kt`
All routes are defined in the `Routes` object at the top of that file.

---

---

# How to Use This File

### Find any element by stable ID
`Ctrl+F` → type `QUIZ.QUESTION_CARD.ANSWER_OPTION` → jump to the answer options in the quiz.

### Change a colour
1. Find the element by stable ID in this file.
2. The colour hex is shown in the table.
3. Go to the file path shown. Search for that hex.
4. Change it. All uses of that component update automatically.

### Change a button label
Find the element. The label is quoted in the table (e.g., `"Buy $X.XX"`).
Grep the label in the file path shown, then edit.

### Add a new element to a screen
1. Find the screen section (e.g., `SCREEN.SETTINGS`).
2. Identify which composable function to edit (`SettingsScreen.kt`).
3. Add your element (ToggleRow / ActionRow / Button).
4. Add a new entry to this file under the correct section, giving it a **new
   stable ID** that extends its parent's ID (e.g. `SETTINGS.DISPLAY_SECTION.FONT_SIZE_TOGGLE`).
   Never reuse or renumber an existing released ID.

### Add a new screen
1. Run `./scripts/add_course.sh <id> "<Title>" "<emoji>" "<#colour>"` for courses, or create manually for platform screens.
2. Add the screen's section to this file as `SCREEN.<NAME>`.
3. Wire the route in `AppNavGraph.kt`.

### Change the lock price
`core/core-billing/src/main/kotlin/com/ethicalhacking/core/billing/BillingRepository.kt`
Edit the `priceFor(courseId)` function.

### Regenerate all content after edits
```bash
./build_all.sh              # full rebuild
./build_all.sh fast         # skip validation
./scripts/build_portal.sh   # rebuild the container portal (generated-portal/)
```

---

> **ID immutability.** Every stable ID in this file is a permanent contract.
> Once released, an ID is never renamed or renumbered — changing it is a data
> migration event, not an edit. New elements get new IDs that extend their
> parent. See `docs/project-rules/09-Stable-ID-Rules.md`.
