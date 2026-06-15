#!/usr/bin/env python3
"""work_state.py — the live WORK STATE registry (pause / resume / every state).

The resumable companion to memory_registry.py: tracks what is in progress, paused
(with a resume point), blocked (with a blocker), planned, done. Mirrors the registry
pattern — data in memory/state.json, references real MEM.* nodes, build-verified.

  work_state.py                      # the board (grouped by state)
  work_state.py --add "Title" --node MEM.X --state planned
  work_state.py --set WORK.X paused --resume "do Y next"
  work_state.py --set WORK.X done
  work_state.py --check [--strict]   # validate (exit 1 on --strict if invalid)
"""
import argparse, json, os, re, sys, datetime

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
MEM = os.path.join(ROOT, "memory")
STATE = os.path.join(MEM, "state.json")
REG = os.path.join(MEM, "registry.json")

STATES = ["planned", "in_progress", "paused", "blocked", "review", "done", "dropped"]
ICON = {"planned": "📋", "in_progress": "▶", "paused": "⏸", "blocked": "⛔",
        "review": "👀", "done": "✅", "dropped": "🗑"}
NEED_RESUME = {"in_progress", "paused"}
NEED_BLOCKER = {"blocked", "dropped"}
RED, GRN, YEL, DIM, RST = "\033[31m", "\033[32m", "\033[33m", "\033[2m", "\033[0m"


def load(p):
    return json.load(open(p))


def save(data):
    json.dump(data, open(STATE, "w"), indent=2)
    open(STATE, "a").write("\n")


def node_ids():
    return {n["id"] for n in load(REG).get("nodes", [])}


def validate(data):
    fails = []
    ids = node_ids()
    seen = set()
    for it in data.get("items", []):
        wid = it.get("id", "?")
        if wid in seen:
            fails.append(f"duplicate work id: {wid}")
        seen.add(wid)
        if it.get("state") not in STATES:
            fails.append(f"{wid}: invalid state '{it.get('state')}' (one of {STATES})")
        if it.get("node") not in ids:
            fails.append(f"{wid}: node '{it.get('node')}' is not a registered MEM id")
        if it.get("state") in NEED_RESUME and not it.get("resume", "").strip():
            fails.append(f"{wid}: state '{it['state']}' requires a 'resume' note")
        if it.get("state") in NEED_BLOCKER and not it.get("blocker", "").strip():
            fails.append(f"{wid}: state '{it['state']}' requires a 'blocker'")
    return fails


def board(data, node=None):
    items = data.get("items", [])
    if node:
        items = [it for it in items if it.get("node") == node]
        print(f"{DIM}WORK for {node} — {len(items)} item(s){RST}")
        if not items:
            print("  (no work items reference this node yet)")
            return
    else:
        print(f"{DIM}WORK STATE BOARD — {len(items)} item(s){RST}")
    for st in STATES:
        group = [it for it in items if it.get("state") == st]
        if not group:
            continue
        print(f"\n{ICON[st]} {st.upper()} ({len(group)})")
        for it in group:
            print(f"  {it['id']}  {it['title']}  {DIM}[{it['node']}]{RST}")
            if it.get("resume", "").strip():
                print(f"      ↻ resume: {it['resume']}")
            if it.get("blocker", "").strip():
                print(f"      ⛔ blocker: {it['blocker']}")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--list", action="store_true", help="print the board (default)")
    ap.add_argument("--check", action="store_true", help="validate the registry")
    ap.add_argument("--strict", action="store_true", help="exit 1 on any invalid item")
    ap.add_argument("--add", metavar="TITLE", help="add a new work item")
    ap.add_argument("--set", nargs=2, metavar=("WORK_ID", "STATE"), help="change an item's state")
    ap.add_argument("--node", help="MEM.* node (for --add)")
    ap.add_argument("--state", default="planned", help="initial state (for --add)")
    ap.add_argument("--resume", help="resume note (for --add/--set)")
    ap.add_argument("--blocker", help="blocker text (for --add/--set)")
    ap.add_argument("--title", help="new title (for --set)")
    args = ap.parse_args()
    data = load(STATE)
    today = datetime.date.today().isoformat()

    if args.add:
        if not args.node:
            sys.exit("--add requires --node MEM.X")
        if args.node not in node_ids():
            sys.exit(f"--node {args.node} is not a registered MEM id")
        name = re.sub(r"[^A-Z0-9]+", "_", args.add.upper()).strip("_")
        wid = f"WORK.{name}"
        if any(i["id"] == wid for i in data["items"]):
            sys.exit(f"{wid} already exists")
        data["items"].append({"id": wid, "title": args.add, "node": args.node,
                              "state": args.state, "resume": args.resume or "",
                              "blocker": args.blocker or "", "updated": today})
        save(data)
        print(f"added {wid} ({args.state})")
        return

    if args.set:
        wid, st = args.set
        if st not in STATES:
            sys.exit(f"invalid state '{st}' (one of {STATES})")
        it = next((i for i in data["items"] if i["id"] == wid), None)
        if not it:
            sys.exit(f"no such work item: {wid}")
        it["state"] = st
        if args.resume is not None:
            it["resume"] = args.resume
        if args.blocker is not None:
            it["blocker"] = args.blocker
        if args.title:
            it["title"] = args.title
        it["updated"] = today
        save(data)
        miss = ""
        if st in NEED_RESUME and not it.get("resume", "").strip():
            miss = "  (⚠ add --resume)"
        if st in NEED_BLOCKER and not it.get("blocker", "").strip():
            miss = "  (⚠ add --blocker)"
        print(f"{wid} → {st}{miss}")
        return

    if args.check or args.strict:
        fails = validate(data)
        if not fails:
            print(f"  {GRN}OK{RST} work state valid — {len(data['items'])} item(s)")
        else:
            for e in fails:
                print(f"  {RED}FAIL{RST} {e}")
            if args.strict:
                sys.exit(1)
        return

    board(data, args.node)


if __name__ == "__main__":
    main()
