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
