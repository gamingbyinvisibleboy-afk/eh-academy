#!/usr/bin/env python3
"""
citation_integrity.py — make the traceability self-healing: catch rotted source links.

Every citation in the project must point at a real book + a real page. As books are
edited/replaced and lessons are re-authored, a citation can silently rot (book id
gone, page past the end of the book, unknown topic). This validates ALL of them:

  • topics.json  sources[].book / pages
  • blueprints   sources[].{book,pages} + citations.<role>.{book,pages} + topics[]
  • lesson JSON  blocks[].source.{book,pages}

Checks per citation: the BOOK.* exists in library.json; the page range is numeric and
within [1, book.pages]; every referenced TOPIC.* exists in topics.json.

Writes content-source/library/integrity.json + a CLI summary. Report-only by default
(runs in build.sh); pass --strict to EXIT 1 on any broken citation (for CI).

Usage:
  python3 scripts/authoring/citation_integrity.py            # report
  python3 scripts/authoring/citation_integrity.py --strict   # fail on any breakage
"""

import json
import re
import sys
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parents[2]
LIB = ROOT / "content-source" / "library.json"
TOPICS = ROOT / "content-source" / "topics.json"
BLUEPRINTS = ROOT / "content-source" / "blueprints"
DATA = ROOT / "feature" / "feature-lesson" / "src" / "main" / "assets" / "lessons"
OUT = ROOT / "content-source" / "library"


def page_bounds(spec) -> tuple[int, int] | None:
    """'611-619' / '614' → (lo, hi); None if unparseable."""
    if spec in (None, ""):
        return None
    s = str(spec).strip()
    m = re.fullmatch(r"(\d+)\s*-\s*(\d+)", s) or re.fullmatch(r"(\d+)", s)
    if not m:
        return None
    lo = int(m.group(1))
    hi = int(m.group(2)) if m.lastindex == 2 else lo
    return (lo, hi)


def check_citation(book, pages, where, books, broken):
    if book not in books:
        broken.append({"where": where, "msg": f"unknown book {book}"})
        return
    if pages in (None, ""):
        return  # a book ref with no page range is allowed (whole-book source)
    pb = page_bounds(pages)
    total = books[book].get("pages") or 0
    if pb is None:
        broken.append({"where": where, "msg": f"{book}: unparseable page range '{pages}'"})
    elif pb[0] < 1 or (total and pb[1] > total) or pb[0] > pb[1]:
        broken.append({"where": where,
                       "msg": f"{book}: pages {pages} out of range (book has {total} pages)"})


def check_topic(tid, where, topic_ids, broken):
    if tid not in topic_ids:
        broken.append({"where": where, "msg": f"unknown topic {tid}"})


def parse_frontmatter(path: Path) -> dict:
    raw = path.read_text(encoding="utf-8")
    m = re.search(r"^---\s*\n(.*?)\n---", raw, re.DOTALL)
    try:
        return (yaml.safe_load(m.group(1)) if m else {}) or {}
    except yaml.YAMLError:
        return {}


def analyze():
    books = {b["id"]: b for b in json.loads(LIB.read_text(encoding="utf-8")).get("books", [])}
    topic_ids = {t["id"] for t in json.loads(TOPICS.read_text(encoding="utf-8")).get("topics", [])}
    broken, n = [], 0

    # topics.json
    for t in json.loads(TOPICS.read_text(encoding="utf-8")).get("topics", []):
        for s in (t.get("sources") or []):
            if s.get("book"):
                n += 1
                check_citation(s["book"], s.get("pages"), f"topics.json:{t['id']}", books, broken)

    # blueprints
    for bp in sorted(BLUEPRINTS.rglob("*.md")):
        if bp.name == "_TEMPLATE.md":
            continue
        fm = parse_frontmatter(bp)
        rel = str(bp.relative_to(ROOT))
        for tid in (fm.get("topics") or []):
            check_topic(tid, f"{rel}:topics", topic_ids, broken)
        for s in (fm.get("sources") or []):
            if isinstance(s, dict) and s.get("book"):
                n += 1
                check_citation(s["book"], s.get("pages"), f"{rel}:sources", books, broken)
        for role, c in (fm.get("citations") or {}).items():
            if isinstance(c, dict) and c.get("book"):
                n += 1
                check_citation(c["book"], c.get("pages"), f"{rel}:citations.{role}", books, broken)

    # lesson JSON block sources
    if DATA.is_dir():
        for jf in sorted(DATA.rglob("*.json")):
            try:
                d = json.loads(jf.read_text(encoding="utf-8"))
            except (json.JSONDecodeError, OSError):
                continue
            for b in d.get("blocks", []):
                src = b.get("source")
                if isinstance(src, dict) and src.get("book"):
                    n += 1
                    check_citation(src["book"], src.get("pages"),
                                   f"{jf.name}:{b.get('id','?')}", books, broken)

    return n, broken


def main() -> int:
    OUT.mkdir(parents=True, exist_ok=True)
    n, broken = analyze()
    (OUT / "integrity.json").write_text(
        json.dumps({"checked": n, "broken": broken}, indent=2, ensure_ascii=False), encoding="utf-8")
    if broken:
        print(f"  ⚠ citation integrity: {len(broken)} broken / {n} checked")
        for x in broken[:12]:
            print(f"    ✗ {x['where']}: {x['msg']}")
        if len(broken) > 12:
            print(f"    … and {len(broken) - 12} more (see library/integrity.json)")
    else:
        print(f"  ✓ citation integrity: all {n} citations valid (book + pages in range)")
    return 1 if (broken and "--strict" in sys.argv) else 0


if __name__ == "__main__":
    raise SystemExit(main())
