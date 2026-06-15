# 📖 Onboarding Book — READ THIS FIRST

Welcome. This is the single map of the project. **Read the chapters in order for
your role.** You will not need to read source code to understand what exists or
how to change it.

> **What this project is, in one line:** an Android (Jetpack Compose) ethical-
> hacking course app **plus** a generated **Platform Portal** that mirrors the
> real app — every screen/component/lesson is a page showing its *real* Compose
> layout (true bounds + screenshot), drillable to its smallest parts.

---

## Pick your track

### 👤 If you are a new developer — read in this order
1. **[START_HERE](START_HERE.md)** — what exists, the folder tree, and how to
   **add / edit / remove** things. *(10 min — the core.)*
2. **[PORTAL_USAGE](PORTAL_USAGE.md)** — every command and flag, in detail.
3. **[Master Book](../master-book/MASTER_BOOK.pdf)** — the formal rules: the
   permanent **ID contract** (Ch.7) and the **UI Capture Contract** (Ch.9) you
   must follow when adding UI.
4. Then **run it**: `./scripts/build.sh` → open `generated-portal/index.html`.

### 🤖 If you are an AI assistant / new chat — read in this order
1. **[FOR_AI_AGENTS](FOR_AI_AGENTS.md)** — your bootstrap: what auto-loads, the
   current state, the exact recipe, and what you must not break. **Start here.**
2. The two memory files it points to (auto-loaded each session).
3. **[START_HERE](START_HERE.md)** + **[PORTAL_USAGE](PORTAL_USAGE.md)** for the
   commands and workflow.

---

## The 30-second mental model

- **The APK is the source of truth.** The portal is *generated* — never hand-
  written. A composable is tagged `Modifier.stableId("ID")`; a Roborazzi test
  renders it; the build captures its real layout + screenshot.
- **One command builds everything:** `./scripts/build.sh` → portal + ID-contract
  check + coverage + master book + PDFs + the `delivery/` hand-off folder.
- **Everything is enforced.** Stable IDs are permanent (locked). UI capture
  coverage is measured; `--strict-capture` fails the build if any UI element is
  not real. (Currently **100%**.)
- **To hand this off:** send the `delivery/` folder (or `ONBOARDING_BOOK.pdf`).
  It is regenerated every build, so it is never stale.

---

## Where everything lives

| Path | What |
|---|---|
| `docs/` | This book (INDEX, START_HERE, PORTAL_USAGE, FOR_AI_AGENTS) + PDFs |
| `master-book/` | The formal rules + ID contract + live stats (MASTER_BOOK.pdf) |
| `scripts/build.sh` | The master build. Run this. |
| `scripts/lib/` | The small steps it runs (capture, portal, pdf, master_book, delivery) |
| `scripts/authoring/` | Content-authoring helpers (add a course, etc.) |
| `tools/portal-generator/` | The portal generator (Python) |
| `generated-portal/` | The browsable portal output |
| `delivery/` | The self-contained hand-off bundle (zip & send) |

---

*Onboarding Book · chapter 0 of 4 · next → [START_HERE](START_HERE.md) or [FOR_AI_AGENTS](FOR_AI_AGENTS.md)*


---

# 🤖 For AI Assistants / New Chats — Bootstrap

You are picking up an existing project. Read this once; then you have full
context and can work without re-deriving anything.

## 1. What auto-loads (you already have this)

This repo has a persistent memory at `…/memory/`. `MEMORY.md` loads each session
and points to:
- **`project_compose_layout_capture.md`** — the "APK is source of truth" capture
  system: `Modifier.stableId` + Roborazzi → real Compose bounds/PNGs → portal.
  **Status: COMPLETE, 100% coverage.** Contains the per-screen recipe.
- **`project_container_portal.md`** — the portal generator, the `scripts/` layout,
  the build, the `delivery/` bundle.

**Read those two files first.** Everything below is a summary of them.

## 2. Current state (as of the last session)

- Real-Compose **UI capture coverage = 100% (47/47)**. Every screen/component/
  block shows true Compose layout, drillable to leaf sub-elements.
- **ID contract locked at 3,995 IDs** (`master-book/id_contract.lock.json`).
- `./scripts/build.sh --strict-capture` **passes**.
- Scripts are clean: `build.sh` (master) + `lib/` (steps) + `authoring/`.
- Legacy generators are deleted. Don't look for `generate_docs.sh`, `build_portal.sh`,
  `tools/generator/`, or `generated-platform*` — they're gone.

## 3. The one build command

```bash
./scripts/build.sh                                 # full pipeline + delivery/
./scripts/build.sh --no-compose --no-screenshots   # fast (reuse captures, skip chromium)
./scripts/build.sh --strict-capture                # CI gate: fail if any UI is a mock
```
Output: `generated-portal/index.html` (browse) and `delivery/` (hand off).
Requirements: Python 3, the venv at `tools/portal-generator/.venv`; for real
capture also JDK + Gradle + chromium (no device/emulator).

## 4. The recipe — make a new UI element show real layout (3 steps)

This is the whole job for any new screen/component (master-book Chapter 9):

1. **Register** the stable ID as a `UiComponentEntry` in
   `app/src/main/kotlin/com/ethicalhacking/app/EthicalHackingApplication.kt`.
2. **Tag** the composable: `Modifier.stableId("SCREEN.X")` at its root. Tagging
   the root captures the *whole subtree* automatically. (Helper is in
   `:core:core-ui` → `com.ethicalhacking.core.ui.semantics.stableId`.)
3. **Capture test** — add a `*PortalCaptureTest` in that module rendering a
   stateless `XScreenContent(state, …callbacks)` with sample state, calling
   `LayoutCapture.capture(rule)` (from `:core:core-capture`). The build
   auto-discovers it. Add the module's test infra if missing (roborazzi plugin +
   `testOptions` + the capture deps + `debugImplementation(libs.compose.ui.test.manifest)`
   + the `portal.capture.dir` task block — copy any existing capture-enabled
   module, e.g. `feature/feature-settings`).

Then `./scripts/build.sh` → the element's page turns ✓ REAL.

**Pattern for VM-backed screens:** extract a stateless `XScreenContent` from
`XScreen()` (which keeps the `vm`), tag its root, render `XScreenContent` with a
default/sample state in the test. (See HomeScreen, SettingsScreen, LessonEngineScreen.)

## 5. What you must NOT break

- **Never rename or delete a locked stable ID** — `check_id_contract.py` fails
  the build. Adding new IDs is fine (append-only; run `lock_ids.py` to lock them).
- **Never hand-edit** `generated-portal/`, `delivery/`, or the auto-generated
  master-book chapters (`07_id_contract.md`, `08_statistics.md`) — rerun the build.
- **Don't reintroduce HTML-mock approximations** for registered UI — Chapter 9
  forbids it; `--strict-capture` enforces it.

## 6. Gotchas (learned the hard way)

- State class names vary — check the real one (e.g. `SettingsState`, not `…UiState`).
- `LaunchedEffect { focusRequester.requestFocus() }` crashes the windowless test
  — wrap in `runCatching {}`.
- Sealed `BlockPhase.Correct` is a data class — `BlockPhase.Correct(input="a")`.
- Transient Kotlin daemon "Failed to exec spawn helper" under memory pressure:
  `./gradlew --stop; pkill -9 -f 'GradleDaemon|KotlinCompileDaemon'; sleep 3`, retry.

## 7. How to verify your work

```bash
./scripts/build.sh --no-compose --no-screenshots   # rebuild from existing captures
python3 tools/portal-generator/coverage.py generated-portal --strict   # must exit 0
```
Open `generated-portal/coverage.html` to see ✓ REAL vs ≈ mock per element.

---

*Onboarding Book · AI track · see also → [START_HERE](START_HERE.md) · [PORTAL_USAGE](PORTAL_USAGE.md) · [↑ INDEX](INDEX.md)*


---

# START HERE — EH Academy Platform

**New here? Read this one file. You will not need to read the app's source code
to understand what exists, how it's organized, or how to change it.**

This platform is an Android (Jetpack Compose) ethical-hacking course app **plus**
a generated **Platform Portal** — a browsable website that mirrors the real app:
every screen, component, course, lesson, block, and UI element is a page with a
stable ID, a real screenshot, true layout, and links to drill down to its parts.

> **To just look around:** open `portal/index.html` in any browser. Search any
> ID at the top; click any tile to drill in.

---

## 1. The folder tree (what lives where)

```
delivery/                  ← THE folder you were sent (self-contained)
├── START_HERE.(md|pdf)    ← this file
├── portal/                ← the browsable Platform Portal — open index.html
│   ├── index.html         ← home: stats, coverage, top-level containers
│   ├── coverage.html      ← UI capture coverage dashboard
│   ├── pages/             ← one page per object (4000+)
│   └── previews/          ← real screenshots + layout JSON per object
├── docs/                  ← all human docs + PDFs
│   ├── START_HERE.pdf
│   ├── PORTAL_USAGE.pdf   ← every command, explained
│   └── *.md
└── master-book/           ← the master book (rules, ID contract, stats)
    └── MASTER_BOOK.pdf
```

In the **source repository** (where the build runs), the important folders are:

```
ethical-hacking-course/
├── app/  core/  feature/   ← the real Android app (Kotlin + Compose)
├── scripts/
│   ├── build.sh            ← THE master script — run this (see §3)
│   ├── lib/                ← the small steps it runs (capture, portal,
│   │                          master_book, delivery, pdf)
│   └── authoring/          ← content-authoring helpers (add_course, …)
├── tools/portal-generator/ ← the portal generator (Python, small files)
├── docs/                   ← guides + PDFs (this file lives here)
├── master-book/            ← master book chapters (Markdown) + PDF
└── generated-portal/       ← the portal output (copied into delivery/portal/)
```

---

## 2. The core idea: the APK is the source of truth

The portal is **generated**, never hand-written. Two kinds of preview:

- **✓ REAL COMPOSE LAYOUT** — rendered from the actual Compose UI (real bounds,
  real screenshot). This is the goal for every UI element.
- **≈ approximated (HTML mock)** — a temporary fallback until an element is
  wired for real capture.

The **Capture Coverage** page (`portal/coverage.html`) shows the exact percentage
and lists what's still on the mock. The rule (master book Chapter 9) is **100%**.

---

## 3. The commands (everything is one script)

**You normally run just one command** — the master script `./scripts/build.sh`.
It runs the small steps in `scripts/lib/` for you. You never call those directly
unless debugging.

| Command | What it does |
|---|---|
| `./scripts/build.sh` | **The master build.** Real Compose capture → portal → ID contract → coverage → master book → PDFs → `delivery/`. Everything. |
| `./scripts/build.sh --no-compose` | Faster: skip the Gradle capture, reuse existing captures. |
| `./scripts/build.sh --no-screenshots` | Skip chromium PNG rasterization. |
| `./scripts/build.sh --strict-capture` | CI gate: **fails** if any registered UI element lacks real capture. |
| `./scripts/authoring/add_course.sh` | Scaffold a new course (content authoring). |

The steps the master runs (in `scripts/lib/`): `capture.sh` (gradlew), `portal.sh`
(generate + contract + coverage), `master_book.sh`, `pdf.sh` (the one PDF engine),
`delivery.sh` (the handover bundle).

Requirements: Python 3, the Playwright venv at `tools/portal-generator/.venv`,
and (for real capture only) JDK 17 + Gradle + chromium. No device/emulator.

---

## 4. The workflow — how to ADD, EDIT, REMOVE

### Add a course / lesson / block (content)
Add it in the normal place (a course JSON or a lesson folder), then run
`./scripts/build.sh`. The scanner finds it automatically — **no portal
file is edited by hand.** It appears with its own page, drillable to its blocks
and content pieces.

### Add a UI element with REAL layout (the 3-step contract)
See master book **Chapter 9**. In short:

1. **Register** its stable ID as a `UiComponentEntry` in
   `app/.../EthicalHackingApplication.kt`.
2. **Tag** the composable: `Modifier.stableId("SCREEN.X.MY_BUTTON")`. Tagging a
   screen's **root** captures its whole element tree automatically.
3. **Capture test**: add/extend a `*PortalCaptureTest` that renders it and calls
   `LayoutCapture.capture(rule)`. The build auto-discovers it.

Run `./scripts/build.sh` — the element's page turns **✓ REAL** and drills
down to its real sub-elements.

### Edit
Just change the UI/content and rebuild. Capture re-renders the current app every
build, so the portal always matches the real app.

### Remove
Delete the screen/component/content. The scanner drops it, stale pages are
cleared, and the **ID-contract check fails the build** if a *locked* permanent ID
disappeared (so nothing vanishes silently).

---

## 5. The guarantees (so nothing drifts)

- **Stable IDs are permanent** — locked in `master-book/id_contract.lock.json`.
  Renaming/deleting a locked ID fails the build. (Master book Chapter 7.)
- **Coverage is enforced** — `--strict-capture` fails on any mock. (Chapter 9.)
- **Everything regenerates from source** — never edit `portal/` or `generated-*`
  by hand; rerun the build.

---

## 6. Where to go next

- Browse the product: `portal/index.html`
- Check UI accuracy progress: `portal/coverage.html`
- Every command in detail: `docs/PORTAL_USAGE.pdf`
- The rules & contract: `master-book/MASTER_BOOK.pdf`

---

*Onboarding Book · chapter 1 · [↑ INDEX](INDEX.md) · next → [PORTAL_USAGE](PORTAL_USAGE.md)*


---

# Platform Portal — Usage Guide

How to build, view, and extend the Platform Portal and its **real Compose layout
capture** ("the APK is the source of truth").

This is the single reference for *which command does what*. Print/share the PDF
(`docs/PORTAL_USAGE.pdf`) — regenerate it with `./scripts/lib/pdf.sh`.

---

## 1. What this system is

The **Platform Portal** (`generated-portal/`) is a static, drill-down website
generated from your source tree. Every object on the platform — course, lesson,
block, screen, UI component, content piece — becomes one page with a stable ID,
a preview image, real layout metadata, and links to its parent and children.

Two kinds of preview exist:

| Preview kind | Where it comes from | Accuracy |
|---|---|---|
| **Real Compose layout** | Rendered from the actual Jetpack Compose UI via Roborazzi (real bounds + screenshot) | ✓ true APK |
| HTML mock (fallback) | A generated HTML approximation | ≈ approximate |

A page is badged **✓ REAL COMPOSE LAYOUT** (green) when it has a real capture,
or **≈ approximated** (orange) when it is still on the HTML fallback. The goal is
to grow real-capture coverage until every UI element is green.

---

## 2. Requirements

- **Python 3** — the portal generator (no extra packages needed for the core build).
- **Playwright venv** at `tools/portal-generator/.venv` — for chromium PNG
  rasterization of the HTML mocks and for the PDF. Already set up.
- **JDK 17 + Gradle** (the repo's `./gradlew`) — only for the real Compose
  capture step. No device or emulator is needed; capture runs on the JVM
  (Robolectric) and is deterministic.
- **chromium** at `/usr/bin/chromium` — headless rendering for PNGs and PDF.

If the Android toolchain is missing, the portal still builds — tagged elements
just fall back to the HTML mock.

---

## 3. The one command you run most

```bash
./scripts/build.sh
```

This does everything, in order:

0. **Compose capture** — runs the Roborazzi capture tests for every module that
   has one, writing real PNGs + bounds to `<module>/build/portal-capture/`.
1. **Scan** source → `generated-portal/registry_export.json` (all objects).
2. **Render** HTML mock preview fragments.
3. **Rasterize** the mocks to PNG + layout sidecars (headless chromium).
4. **Overlay** the real Compose captures on top of the mocks for tagged elements.
5. **Pages** — one drill-down HTML page per object.
6. **Search index** + **ID-contract check** + **master book** stats.

Open the result:

```bash
xdg-open generated-portal/index.html
```

### Flags

| Command | Effect | When to use |
|---|---|---|
| `./scripts/build.sh` | Full build incl. Compose capture + PNGs | Normal / before sharing |
| `./scripts/build.sh --no-compose` | Skip the slow Gradle capture; still overlays **existing** captures on disk | Fast rebuild after a Python/portal change |
| `./scripts/build.sh --no-screenshots` | Skip chromium PNG rasterization | Fast text-only check |
| `--no-compose --no-screenshots` | Fastest; structure/search/pages only | Quick iteration |

> The portal is a **pure function of the source tree** — never hand-edit
> anything under `generated-portal/`. Re-run the script instead.

---

## 4. Capturing real Compose layout (the APK-accurate part)

The capture pipeline turns a real composable into `{stable ID → PNG + bounds}`.

### Run capture for one module

```bash
./gradlew :feature:feature-home:recordRoborazziDebug
./gradlew :feature:feature-lesson:recordRoborazziDebug
```

Output lands in `<module>/build/portal-capture/{previews,layout}/`.
`build.sh` Step 0 runs all of these for you.

### How an element becomes "real" — the 3-step contract

To make any UI element show its true APK layout in the portal:

**1. Tag the composable** with its stable registry ID using `Modifier.stableId`
(from `core-ui`, semantics-only, ships harmlessly in the app):

```kotlin
import com.ethicalhacking.core.ui.semantics.stableId

IconButton(onClick = …, modifier = Modifier.stableId("HOME.TOPBAR.SEARCH")) { … }
```

**2. Register the ID** as a `UiComponentEntry` in
`app/src/main/kotlin/.../EthicalHackingApplication.kt` (this is what makes it a
portal object). Use the existing entries as a template — `id`, `name`,
`parentId`, `sourceFile`.

**3. Render it in a capture test** (`*PortalCaptureTest`) and call
`LayoutCapture.capture(rule)`:

```kotlin
@Test fun search() = capture("HOME.TOPBAR") {
    HomeTopBar(/* sample args */)
}
```

Then `./scripts/build.sh` and the element's page turns green.

> The shared `LayoutCapture` lives in **`:core:core-capture`**. Any module's
> test gets it via `testImplementation(project(":core:core-capture"))` plus the
> Roborazzi test deps and `debugImplementation(libs.compose.ui.test.manifest)`.

### What "padding / margin" mean here

Compose has no queryable padding or margin. The capture derives them from real
geometry: **padding** = the inset from an element's bounds to the bounding box
of its tagged children; **margin** = the gap to adjacent tagged siblings. These
are the *real on-screen* spacings, measured from the rendered layout.

---

## 4b. Drill-down goes all the way down

Capture records the **entire** rendered Compose tree under each tagged element,
not just the elements you tagged by hand. So every component drills down to its
real leaves — `HOME.TOPBAR` → `COURSE_SWITCHER` → the course emoji; a Summary
block → its heading and each bullet line.

- **Tagged** elements (you wrote `Modifier.stableId`) keep their permanent ID and
  get their own screenshot.
- **Untagged** sub-elements get an automatic, volatile ID like
  `…COURSE_SWITCHER.TEXT_01`. Their preview is the parent screenshot with the
  sub-element **highlighted** at its real bounds. These auto IDs are **not**
  locked into the contract (they can shift when the UI changes).

You don't do anything extra for this — it happens on every capture.

## 4c. Coverage — applying capture to the whole project

The system is universal and self-tracking:

- **Auto-discovery** — `build.sh` runs the capture for **every** module
  that has a `*PortalCaptureTest`. Add a test to any module and it's included
  automatically; you never edit the script.
- **Coverage report** — every build prints `UI capture coverage: X/Y (Z%)`,
  writes `generated-portal/coverage.json`, and generates a **Capture Coverage**
  page (linked from the portal home) listing every registered UI element as
  ✓ REAL or ≈ mock.
- **Enforcement** — run the strict gate (used in CI):

  ```bash
  ./scripts/build.sh --strict-capture   # fails if any UI element is on the mock
  ```

The standard (master book **Chapter 9**) is **100% real coverage**. A mock
preview on a registered element is a defect to be fixed by doing §4's three
steps for that element.

## 5. The stable-ID contract

Every object's ID is **permanent**. The contract lives in
`master-book/id_contract.lock.json` and is enforced on every build.

```bash
# extend the contract after adding new IDs (append-only; never removes)
python3 tools/portal-generator/book/lock_ids.py

# verify nothing locked went missing (also runs inside build.sh)
python3 tools/portal-generator/book/check_id_contract.py
```

- Adding new IDs → build passes with "N new unlocked IDs"; run `lock_ids.py` to
  lock them (version bumps).
- Renaming/deleting a locked ID → **the build fails** and names the missing IDs.

---

## 6. The master book

```bash
./scripts/lib/master_book.sh              # full: stats + combined MASTER_BOOK.md
./scripts/lib/master_book.sh --stats-only # just refresh the live stats chapter
```

Outputs `master-book/MASTER_BOOK.md` (and a PDF if pandoc is installed). The
ID-contract chapter (`07_id_contract.md`) and stats chapter (`08_statistics.md`)
are auto-generated — do not edit them by hand.

---

## 7. Adding content (recap)

- **New course / lesson / block** — add it in the normal Kotlin/asset location,
  then run `./scripts/build.sh`. The scanner picks it up automatically;
  no portal file needs hand-editing.
- **New shared UI component** — register it under `APP.COMPONENTS` (see the
  Course Card entries) and capture it as in §4.

---

## 8. Output locations

| Path | What |
|---|---|
| `generated-portal/index.html` | The portal — open this |
| `generated-portal/registry_export.json` | Every object as JSON |
| `generated-portal/previews/<ID>.png` | Preview image (real Compose or mock) |
| `generated-portal/previews/<ID>.layout.json` | Layout bounds for that element |
| `<module>/build/portal-capture/` | Raw Compose captures (PNG + bounds) |
| `master-book/MASTER_BOOK.md` | Assembled master book |
| `docs/PORTAL_USAGE.pdf` | This guide as a PDF |

---

## 9. Quick troubleshooting

| Symptom | Fix |
|---|---|
| Element shows "≈ approximated" | It isn't captured yet — do the §4 three steps |
| Search returns nothing on a double-clicked file | Already fixed (index is inlined as `search_index.js`); rebuild if stale |
| "ID CONTRACT VIOLATION" on build | A locked ID was renamed/removed — restore it, or it was intentional → it can't be (IDs are permanent) |
| Capture test fails "Unable to resolve activity" | The module needs `debugImplementation(libs.compose.ui.test.manifest)` |
| Compose capture skipped | JDK/Gradle missing, or `--no-compose` passed — existing captures still overlay |

---

*Onboarding Book · chapter 2 · [↑ INDEX](INDEX.md) · next → Master Book (`master-book/MASTER_BOOK.pdf`) · AI? → [FOR_AI_AGENTS](FOR_AI_AGENTS.md)*


---

