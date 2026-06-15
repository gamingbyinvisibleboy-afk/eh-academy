#!/usr/bin/env python3
"""
index_books.py — cache each registered book's TOC + full text so the library
scales to thousands of books without ever re-parsing a raw PDF during authoring.

WHAT  : for every book in content-source/library.json, writes two sidecars:
          content-source/text/<BOOK.ID>.txt   — full extracted text (pdftotext)
          content-source/toc/<BOOK.ID>.json   — bookmarks [{title, page}] (mutool)
        and backfills the book's "pages" count (pdfinfo) if missing.
WHY   : the Topic Index + per-lesson research grep these cheap caches, never the
        25 MB PDFs. Add a book → register a row → run this once → it's queryable.
HOW   : idempotent — skips a book whose sidecars already exist (use --force to
        rebuild). Safe to run on every `add a book`.

Usage:
  python3 scripts/authoring/index_books.py            # index missing sidecars
  python3 scripts/authoring/index_books.py --force     # rebuild all sidecars
  python3 scripts/authoring/index_books.py BOOK.ID …   # only these book ids
"""

import json
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LIB = ROOT / "content-source" / "library.json"
TEXT_DIR = ROOT / "content-source" / "text"
TOC_DIR = ROOT / "content-source" / "toc"


def sh(*args) -> str:
    try:
        return subprocess.run(args, capture_output=True, text=True, timeout=600).stdout
    except (subprocess.SubprocessError, OSError) as exc:
        print(f"    ! command failed: {args[0]} ({exc})")
        return ""


def page_count(pdf: Path) -> int:
    for line in sh("pdfinfo", str(pdf)).splitlines():
        if line.startswith("Pages:"):
            return int(line.split()[1])
    return 0


def extract_toc(pdf: Path) -> list[dict]:
    """Parse mutool's outline dump into [{title, page, depth}]."""
    out = sh("mutool", "show", str(pdf), "outline")
    toc = []
    for line in out.splitlines():
        if "#page=" not in line:
            continue
        depth = len(line) - len(line.lstrip("|\t -"))
        m = re.search(r'"(.*?)".*#page=(\d+)', line)
        if m:
            toc.append({"title": m.group(1).strip(), "page": int(m.group(2)), "depth": depth})
    return toc


def main() -> int:
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    force = "--force" in sys.argv
    only = set(args)

    lib = json.loads(LIB.read_text(encoding="utf-8"))
    TEXT_DIR.mkdir(parents=True, exist_ok=True)
    TOC_DIR.mkdir(parents=True, exist_ok=True)

    changed = False
    for book in lib.get("books", []):
        bid = book["id"]
        if only and bid not in only:
            continue
        pdf = ROOT / book["file"]
        if not pdf.exists():
            print(f"  ✗ {bid}: PDF missing → {book['file']}")
            continue

        txt_path = TEXT_DIR / f"{bid}.txt"
        toc_path = TOC_DIR / f"{bid}.json"
        if txt_path.exists() and toc_path.exists() and not force:
            print(f"  · {bid}: cached (use --force to rebuild)")
            continue

        print(f"  → {bid}: indexing {pdf.name}")
        if not book.get("pages"):
            book["pages"] = page_count(pdf)
            changed = True

        sh("pdftotext", "-layout", str(pdf), str(txt_path))
        toc = extract_toc(pdf)
        toc_path.write_text(json.dumps(toc, indent=2, ensure_ascii=False), encoding="utf-8")
        print(f"    text {txt_path.stat().st_size // 1024} KB · toc {len(toc)} entries")
        book["text"] = str(txt_path.relative_to(ROOT))
        book["toc"] = str(toc_path.relative_to(ROOT))
        changed = True

    if changed:
        LIB.write_text(json.dumps(lib, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
        print("  ✓ library.json updated")
    print("  done.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
