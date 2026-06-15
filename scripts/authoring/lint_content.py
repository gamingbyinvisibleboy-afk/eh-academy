#!/usr/bin/env python3
"""
lint_content.py — keep the content tree honest as it grows.

Checks, per course outline (content-source/outlines/*.outline.json):
  • a lesson marked status:blueprinted HAS a blueprint .md in the mirrored folder
  • a lesson marked status:built HAS a data JSON asset
  • lesson ids are unique within the course
  • order values are unique within each topic (and topics within a section, sections within course)
  • every built data lesson asset is referenced by some outline (no orphans)

Exit 1 on any problem. Wired into build.sh so drift fails the build, not the device.

Usage: python3 scripts/authoring/lint_content.py [course ...]   (default: all outlines)
"""

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUTLINES = ROOT / "content-source" / "outlines"
BLUEPRINTS = ROOT / "content-source" / "blueprints"
DATA = ROOT / "feature" / "feature-lesson" / "src" / "main" / "assets" / "lessons"


def dups(seq):
    seen, out = set(), set()
    for x in seq:
        if x in seen:
            out.add(x)
        seen.add(x)
    return out


def lint_course(path: Path, errs: list):
    o = json.loads(path.read_text(encoding="utf-8"))
    course = o["course"]
    name = path.name
    all_ids, referenced = [], set()

    for so in dups([s.get("order") for s in o["sections"]]):
        errs.append(f"{name}: duplicate section order {so}")
    for sec in o["sections"]:
        for to in dups([t.get("order") for t in sec["topics"]]):
            errs.append(f"{name}: section '{sec['id']}' duplicate topic order {to}")
        for top in sec["topics"]:
            for lo in dups([l.get("order") for l in top["lessons"]]):
                errs.append(f"{name}: topic '{top['id']}' duplicate lesson order {lo}")
            for les in top["lessons"]:
                lid = les["id"]
                all_ids.append(lid)
                referenced.add(lid)
                st = les.get("status", "planned")
                if st == "blueprinted":
                    bp = BLUEPRINTS / course / sec["id"] / top["id"] / f"{lid}.md"
                    if not bp.exists():
                        errs.append(f"{name}: '{lid}' is blueprinted but missing {bp.relative_to(ROOT)}")
                elif st == "built":
                    asset = DATA / course / f"{lid}.json"
                    if not asset.exists():
                        errs.append(f"{name}: '{lid}' is built but missing asset {asset.relative_to(ROOT)}")

    for d in dups(all_ids):
        errs.append(f"{name}: duplicate lesson id '{d}'")

    # orphan assets: a built JSON not referenced by the outline
    adir = DATA / course
    if adir.is_dir():
        for asset in adir.glob("*.json"):
            if asset.stem not in referenced:
                errs.append(f"{name}: asset '{asset.stem}.json' not referenced in the outline (orphan)")


def main() -> int:
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    files = ([OUTLINES / f"{a}.outline.json" for a in args] if args
             else sorted(OUTLINES.glob("*.outline.json")))
    errs: list = []
    n = 0
    for f in files:
        if f.exists():
            n += 1
            lint_course(f, errs)
    if errs:
        print(f"  ✗ content lint FAILED ({len(errs)} issue(s)):")
        for e in errs:
            print(f"      - {e}")
        return 1
    print(f"  ✓ content lint clean ({n} course outline(s))")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
