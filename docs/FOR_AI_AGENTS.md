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
