---
id: MEM.MEMORY.SYSTEM
title: The memory registry system itself
type: system
covers: [memory/, scripts/authoring/memory_registry.py, scripts/authoring/new_memory.py, scripts/authoring/memory_index.py]
links: []
status: active
updated: 2026-06-15
---

# MEMORY_SYSTEM.md — how project memory works

> The memory equivalent of `content-source/CONTENT_SYSTEM.md`. It explains the
> memory registry the same way that file explains the content factory. Read this
> once; after that the rules run themselves via the build.

## The idea (one line)
Project memory works **exactly like the app registry**: one small file per
topic/feature/system/course, every file registered in `registry.json`, MEM IDs
locked permanent, and the **build verifies nothing is missing or lost**.

## The pieces
```
memory/
├── PROJECT_MEMORY.md     ← THE HUB. Rules (§0–§9) + auto §11 MEMORY MAP (index of all nodes).
│                            Read this FIRST. It is the key to reach every other memory file.
├── registry.json         ← every memory file: id, title, file, type, covers, links, status
├── registry.lock.json    ← permanent MEM.* IDs (build fails if one disappears)
├── MEMORY_SYSTEM.md       ← this file
├── nodes/                ← one small .md per topic (the detail). _TEMPLATE.md is the shape.
└── log/                  ← Session Log, by month (append-only). Never in the hub.
```

## The Core Rule (non-negotiable)
Every new topic / feature / section that enters the project **automatically gets
its own memory file**, registered in `registry.json`, and the build verifies all
registered files exist. **Zero loss. Zero missing. Always.**

```
new topic/feature  →  new_memory.py makes its node  →  registered in registry.json
                   →  build.sh runs memory_registry.py --check  →  0 missing / 0 lost
```

## How to ADD a memory node
```bash
python3 scripts/authoring/new_memory.py "Title of the thing" \
        --type feature --covers feature/feature-x
```
It assigns a permanent `MEM.*` ID, creates `nodes/<slug>.md` from `_TEMPLATE.md`,
registers it in `registry.json`, locks the ID in `registry.lock.json`, and
refreshes the hub's §11 MEMORY MAP. **Never hand-create a node file** — the script
keeps the registry and the index in sync.

## How the build VERIFIES (the guarantee)
`scripts/authoring/memory_registry.py --check` (report) / `--strict` (CI, exits 1):
- **missing file** — registry lists a file not on disk → FAIL (zero-loss broken)
- **orphan file** — a `nodes/*.md` not in the registry → FAIL (could be lost)
- **lost ID** — a locked `MEM.*` vanished → FAIL (permanence)
- **dead link** — `links[]` points to an unknown MEM ID → FAIL
- **un-memoried feature** — a `feature/feature-*` (or course) no node `covers` → WARN
- **oversize node** — a node over the line cap → WARN (keep children small)

## ID scheme
`MEM.<TYPE>.<NAME>` — e.g. `MEM.FEATURE.LESSON`, `MEM.SYSTEM.PORTAL`,
`MEM.COURSE.NETWORK`, `MEM.ENV.LAPTOP`. Permanent once locked.

## What gets a node (granularity)
Systems, features (`feature-*`), courses, big cross-cutting topics, environment.
**Not** per-lesson/per-class detail — that already lives in `content-source/` and
the portal; the node just points there. Keeps the node count in the dozens.

## Work state (pause / resume / every state)
Nodes capture *topics*; the **work-state layer** captures *live progress* so anyone
handed this hub + "do this" can resume exactly where work stopped. It is a second
registry, `memory/state.json`, of **work items** — each references a MEM node and has
a state:

| state | meaning | required |
|---|---|---|
| 📋 `planned` | defined, not started | — |
| ▶ `in_progress` | actively being worked | `resume` |
| ⏸ `paused` | stopped, will resume | `resume` (exact resume point) |
| ⛔ `blocked` | can't proceed | `blocker` (what it waits on) |
| 👀 `review` | done, awaiting verify | — |
| ✅ `done` | complete | — |
| 🗑 `dropped` | won't do | `blocker` (reason) |

Edit with `work_state.py`:
```bash
work_state.py --list                                   # the board
work_state.py --add "Title" --node MEM.X --state planned
work_state.py --set WORK.X paused --resume "do Y next"  # pause with a resume point
work_state.py --set WORK.X done
```
The build runs `work_state.py --check` + `work_board.py` (refreshes **§12 WORK STATE
BOARD** in the hub + `state-board.html`). **To RESUME work: read §12, pick an item,
do its `resume`.**

## Enforcement (automatic — Stop hook)
A **Stop hook** (`scripts/hooks/memory_stop_hook.py`, wired in
`/home/invisibleboy/apk/.claude/settings.json`) runs every time a chat ends — the
harness runs it, the model can't skip it. It **blocks finishing** if the memory
registry or work-state is broken, and (only when the session actually edited files)
if there's no Session Log entry for today. Casual question-chats are never nagged.
This is the hard backstop behind the §0 protocol; it works only in Claude Code, so
the written protocol remains the portable fallback elsewhere.

## Definition of Done (memory)
A memory change is done only when: the node exists + is registered + its ID is
locked + `memory_registry.py --check` is clean + the hub §11 map is refreshed.
