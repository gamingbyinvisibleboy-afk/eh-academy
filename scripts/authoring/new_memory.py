#!/usr/bin/env python3
"""new_memory.py — scaffold a new memory node, register it, lock its ID.

The memory equivalent of add_course.sh / scaffold_lesson.py. One command makes a
topic "automatically get its own memory file" and keeps the registry honest.

  python3 scripts/authoring/new_memory.py "Title of the thing" \
          --type feature --covers feature/feature-x core/core-y --links MEM.SYSTEM.PORTAL

Steps: derive MEM ID + slug -> create nodes/<slug>.md from _TEMPLATE.md ->
add to registry.json -> append ID to registry.lock.json -> refresh hub §11 map.
"""
import argparse, json, os, re, datetime

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
MEM = os.path.join(ROOT, "memory")
REG = os.path.join(MEM, "registry.json")
LOCK = os.path.join(MEM, "registry.lock.json")
NODES = os.path.join(MEM, "nodes")
TEMPLATE = os.path.join(NODES, "_TEMPLATE.md")


def slugify(s):
    return re.sub(r"[^a-z0-9]+", "-", s.lower()).strip("-")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("title")
    ap.add_argument("--type", required=True,
                    choices=["system", "feature", "course", "topic", "content", "env", "reference"])
    ap.add_argument("--covers", nargs="*", default=[])
    ap.add_argument("--links", nargs="*", default=[])
    ap.add_argument("--name", help="override the NAME part of the MEM ID (default: from title)")
    ap.add_argument("--if-missing", action="store_true",
                    help="no-op (exit 0) if the node already exists — for build/scaffold hooks")
    args = ap.parse_args()

    name = (args.name or re.sub(r"[^A-Z0-9]+", "_", args.title.upper())).strip("_")
    mem_id = f"MEM.{args.type.upper()}.{name}"
    slug = f"{args.type}-{slugify(args.name or args.title)}"
    rel_file = f"nodes/{slug}.md"
    abs_file = os.path.join(MEM, rel_file)

    reg = json.load(open(REG))
    exists = any(n["id"] == mem_id for n in reg["nodes"]) or os.path.exists(abs_file)
    if exists:
        if args.if_missing:
            print(f"{mem_id} already exists — skipping (--if-missing)")
            return
        raise SystemExit(f"{mem_id} already registered / file exists — pick a different --name")

    # validate links exist
    ids = {n["id"] for n in reg["nodes"]}
    for l in args.links:
        if l not in ids:
            raise SystemExit(f"--links {l} is not a registered node")

    # create node file from template
    tpl = open(TEMPLATE).read()
    today = datetime.date.today().isoformat()
    body = (tpl
            .replace("MEM.TYPE.NAME", mem_id)
            .replace("One-line title of this topic", args.title)
            .replace("# <title>", f"# {args.title}")
            .replace("type: system            #", f"type: {args.type}  #")
            .replace("covers: []", "covers: [" + ", ".join(args.covers) + "]")
            .replace("links: []", "links: [" + ", ".join(args.links) + "]")
            .replace("YYYY-MM-DD", today))
    with open(abs_file, "w") as f:
        f.write(body)

    # register
    reg["nodes"].append({
        "id": mem_id, "title": args.title, "file": rel_file, "type": args.type,
        "covers": args.covers, "links": args.links, "status": "active",
    })
    json.dump(reg, open(REG, "w"), indent=2)
    open(REG, "a").write("\n")

    # lock the ID (append-only)
    lock = json.load(open(LOCK))
    if mem_id not in lock["locked"]:
        lock["locked"].append(mem_id)
        lock["version"] += 1
        json.dump(lock, open(LOCK, "w"), indent=2)
        open(LOCK, "a").write("\n")

    print(f"created {rel_file}  ({mem_id})  — registered + locked")
    print(f"  edit it, then run:  python3 scripts/authoring/memory_index.py")
    print(f"  verify with:        python3 scripts/authoring/memory_registry.py --check")


if __name__ == "__main__":
    main()
