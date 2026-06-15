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
