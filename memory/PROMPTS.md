# PROMPTS — start & end of every chat

Attach (or paste) these two blocks instead of writing them each time. They drive a
new chat through the project's memory protocol. (Inside Claude Code the Stop hook
auto-runs the end checks; the END prompt is the portable fallback for any tool/dev.)

---

## 🟢 START — paste at the beginning of a new chat

```
Read memory/PROJECT_MEMORY.md first (it's the project hub). Then:
- Read §12 WORK STATE BOARD to see what's in progress / paused / planned, and
  follow §11 MEMORY MAP into the node(s) for the area you'll touch.
- Follow the §0 protocol and the ⛔ RULES OF ENGAGEMENT exactly.

My task for this session: <DESCRIBE YOUR TASK HERE>

If my task is "continue", pick up the paused/in-progress board item and do its ↻ resume note.
```

---

## 🔴 END — paste before you close / when work is finished

```
Before you finish, close the loop per PROJECT_MEMORY.md §0:
1. New topic/feature/section? → python3 scripts/authoring/new_memory.py "Title" --type <type> --covers <path>
2. Update the work board → python3 scripts/authoring/work_state.py --set <id> <done|paused|blocked>
   (if you stopped mid-task, use: --set <id> paused --resume "exact next step")
3. Append a dated entry to memory/log/<this-month>.md (what you did / why / verified / next).
4. Run ./scripts/lib/check_done.sh and make every check pass (✅).

Then give me a 3-line summary: what changed, board state, and the resume point for next time.
```

---

## When to use which

| Situation | Send |
|---|---|
| Normal day, Claude Code | **START** only (the Stop hook auto-runs the end checks) |
| Want a clean wrap-up / extra certainty | START, then **END** before closing |
| Different tool / another developer (no hook) | **both** — your portable enforcement |
| Resuming yesterday's work | START with task = `continue` |

**One-line version (covers both):**
```
Read memory/PROJECT_MEMORY.md and do <task>, then run ./scripts/lib/check_done.sh and make it pass.
```
