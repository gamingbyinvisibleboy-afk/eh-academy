#!/usr/bin/env python3
"""memory_search.py — "which memory node knows about X?"

Searches the whole memory net (registry + nodes + hub + log) for a term and points
you at the right file. A new chat runs this to jump straight to the relevant node
instead of scanning the §11 MEMORY MAP by hand.

  python3 scripts/authoring/memory_search.py "hearts"
  python3 scripts/authoring/memory_search.py "ssh" --log     # also search session log
"""
import argparse, json, os, re

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
MEM = os.path.join(ROOT, "memory")
REG = os.path.join(MEM, "registry.json")

C_HIT, C_DIM, RST = "\033[32m", "\033[2m", "\033[0m"


def hits_in(path, rx):
    out = []
    try:
        with open(path, errors="ignore") as f:
            for i, line in enumerate(f, 1):
                if rx.search(line):
                    out.append((i, line.strip()))
    except OSError:
        pass
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("term")
    ap.add_argument("--log", action="store_true", help="also search memory/log/")
    args = ap.parse_args()
    rx = re.compile(re.escape(args.term), re.I)

    reg = json.load(open(REG))
    nodes = reg.get("nodes", [])

    # 1) rank nodes: match in id/title/covers (strong) or body (weak)
    print(f"{C_DIM}# nodes matching '{args.term}':{RST}")
    found = False
    for n in sorted(nodes, key=lambda x: x["id"]):
        meta = " ".join([n["id"], n["title"]] + n.get("covers", []) + n.get("links", []))
        strong = bool(rx.search(meta))
        body = hits_in(os.path.join(MEM, n["file"]), rx)
        if strong or body:
            found = True
            tag = "★" if strong else " "
            print(f"  {C_HIT}{tag} {n['id']}{RST}  {n['title']}")
            print(f"      {n['file']}  ({'meta+' if strong else ''}{len(body)} body line(s))")
            for ln, txt in body[:2]:
                print(f"        {C_DIM}{ln}: {txt[:90]}{RST}")
    if not found:
        print("  (no node matched — maybe a new topic? create one with new_memory.py)")

    # 2) optional: session log
    if args.log:
        print(f"\n{C_DIM}# session-log hits:{RST}")
        logdir = os.path.join(MEM, "log")
        for fn in sorted(os.listdir(logdir)) if os.path.isdir(logdir) else []:
            if fn.endswith(".md"):
                h = hits_in(os.path.join(logdir, fn), rx)
                if h:
                    print(f"  log/{fn}: {len(h)} hit(s) (e.g. line {h[0][0]})")


if __name__ == "__main__":
    main()
