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
