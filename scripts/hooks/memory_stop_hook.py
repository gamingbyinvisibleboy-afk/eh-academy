#!/usr/bin/env python3
"""Stop hook — enforce the memory protocol when a WORK session ends.

Runs automatically (by the Claude Code harness, not the model) every time a chat
stops. Design = strict where it matters, silent otherwise:

  * ALWAYS block if the memory registry or work-state is actually BROKEN
    (a lost/orphaned node, an invalid work item) — real damage, force a fix.
  * Require a Session Log entry for TODAY *only if this session edited files*
    (a real work session — detected from the transcript). Pure question-chats
    are never nagged.

Fails OPEN on any unexpected error (never bricks a chat). Honors stop_hook_active
to avoid infinite loops (one strong nudge, then the build gate is the backstop).
"""
import sys, json, os, subprocess, datetime

ROOT = "/home/invisibleboy/apk/ethical-hacking-course"


def allow():
    sys.exit(0)


def block(msg):
    print(json.dumps({"decision": "block", "reason": msg}))
    sys.exit(0)


def main():
    try:
        data = json.load(sys.stdin)
    except Exception:
        allow()

    # already in a stop-hook continuation → don't block again (loop guard)
    if data.get("stop_hook_active"):
        allow()

    def run(*args):
        try:
            return subprocess.run(["python3", *args], cwd=ROOT,
                                  capture_output=True, text=True, timeout=30)
        except Exception:
            return None

    # 1) HARD: registry + work-state must be valid (fail open if the tool itself errors)
    problems = []
    reg = run("scripts/authoring/memory_registry.py", "--strict")
    if reg and reg.returncode != 0 and "FAIL" in reg.stdout:
        problems.append("Memory registry is BROKEN:\n  " +
                        "\n  ".join(l.strip() for l in reg.stdout.splitlines() if "FAIL" in l))
    ws = run("scripts/authoring/work_state.py", "--strict")
    if ws and ws.returncode != 0 and "FAIL" in ws.stdout:
        problems.append("Work state is INVALID:\n  " +
                        "\n  ".join(l.strip() for l in ws.stdout.splitlines() if "FAIL" in l))
    if problems:
        block("Don't finish yet — the memory system is broken:\n\n" + "\n\n".join(problems) +
              "\n\nFix it (new_memory.py / work_state.py / restore the node), then stop.")

    # 2) WORK-AWARE: only require a log entry if this session edited files
    tp = data.get("transcript_path", "")
    edited = False
    if tp and os.path.exists(tp):
        try:
            txt = open(tp, errors="ignore").read()
            edited = ('"name": "Edit"' in txt or '"name":"Edit"' in txt or
                      '"name": "Write"' in txt or '"name":"Write"' in txt or
                      '"name": "NotebookEdit"' in txt)
        except Exception:
            edited = False

    if edited:
        today = datetime.date.today().isoformat()
        logdir = os.path.join(ROOT, "memory", "log")
        has_today = False
        if os.path.isdir(logdir):
            for fn in os.listdir(logdir):
                if fn.endswith(".md"):
                    try:
                        if f"### {today}" in open(os.path.join(logdir, fn), errors="ignore").read():
                            has_today = True
                            break
                    except Exception:
                        pass
        if not has_today:
            block(f"This session changed files but memory/log/{today[:7]}.md has no entry for "
                  f"today ({today}). Append a dated Session Log entry (what you did / why / "
                  f"verified / next), then stop. (Run ./scripts/lib/check_done.sh to confirm.)")

    allow()


if __name__ == "__main__":
    main()
