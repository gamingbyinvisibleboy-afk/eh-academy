#!/usr/bin/env python3
"""memory_index.py — regenerate the §11 MEMORY MAP block in the hub from registry.json.

The memory equivalent of the <!-- AUTO:STATE --> block updater. It rewrites ONLY the
text between the AUTO:MEMMAP markers, so the rest of the hub is never touched.

  --hub <path>   target hub file (default: memory/PROJECT_MEMORY.md)

The hub must contain, somewhere, the two marker lines:
  <!-- AUTO:MEMMAP:START -->
  <!-- AUTO:MEMMAP:END -->
"""
import argparse, json, os

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
MEM = os.path.join(ROOT, "memory")
REG = os.path.join(MEM, "registry.json")
START = "<!-- AUTO:MEMMAP:START -->"
END = "<!-- AUTO:MEMMAP:END -->"


def build_block():
    reg = json.load(open(REG))
    nodes = sorted(reg.get("nodes", []), key=lambda n: (n["type"], n["id"]))
    lines = [START, f"*Auto-generated from registry.json — {len(nodes)} memory nodes. Do not edit by hand.*", ""]
    lines.append("| MEM ID | Title | File | Covers |")
    lines.append("|---|---|---|---|")
    for n in nodes:
        covers = ", ".join(n.get("covers", [])[:2])
        if len(n.get("covers", [])) > 2:
            covers += ", …"
        lines.append(f"| `{n['id']}` | {n['title']} | [{n['file']}]({n['file']}) | {covers} |")
    lines.append("")
    lines.append(END)
    return "\n".join(lines)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--hub", default=os.path.join(MEM, "PROJECT_MEMORY.md"))
    args = ap.parse_args()

    with open(args.hub) as f:
        text = f.read()

    block = build_block()
    if START in text and END in text:
        pre = text[: text.index(START)]
        post = text[text.index(END) + len(END):]
        text = pre + block + post
    else:
        raise SystemExit(f"hub {args.hub} has no AUTO:MEMMAP markers — add §11 with the two marker lines first")

    with open(args.hub, "w") as f:
        f.write(text)
    print(f"  memory map refreshed in {os.path.relpath(args.hub, ROOT)}")


if __name__ == "__main__":
    main()
