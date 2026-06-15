#!/usr/bin/env python3
"""
library_doctor.py — health check for the book library (quality at scale).

Flags books that are registered but secretly unusable — the #1 silent failure as
the library grows:
  • NO TEXT LAYER  — scanned-image PDF; pdftotext got ~nothing → invisible to search
                     and lessons. Fix with OCR (--ocr <BOOK.ID>) if tesseract is set up.
  • 0 pages / missing text or toc sidecar / missing title or author

Runs in build.sh (informational; never fails the build). Page-by-page everything
else is fine; this just surfaces books that need attention.

Usage:
  python3 scripts/authoring/library_doctor.py            # report health
  python3 scripts/authoring/library_doctor.py --ocr BOOK.ID   # OCR one scanned book
  python3 scripts/authoring/library_doctor.py --auto-ocr      # OCR ALL scanned books (build step)

--auto-ocr runs in build.sh: any book with no text layer is OCR'd automatically
(once — a marker stops re-OCR) so scanned books become searchable instead of
silently dead. No-op if tesseract/poppler aren't installed (just warns).
"""

import json
import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LIB = ROOT / "content-source" / "library.json"
TEXT = ROOT / "content-source" / "text"


def letters(s: str) -> int:
    return sum(c.isalpha() for c in s)


def book_health(b: dict) -> list[str]:
    issues = []
    if not b.get("pages"):
        issues.append("0 pages")
    if not b.get("title"):
        issues.append("missing title")
    if not b.get("author"):
        issues.append("missing author")
    tp = ROOT / b["text"] if b.get("text") else None
    if not tp or not tp.exists():
        issues.append("no text sidecar")
    else:
        txt = tp.read_text(encoding="utf-8", errors="ignore")
        pages = max(b.get("pages", 1), 1)
        # a real text PDF yields hundreds of letters per page; a scan yields ~0
        if letters(txt) < pages * 40:
            issues.append("NO TEXT LAYER (scanned? → --ocr) — unsearchable")
    toc = ROOT / b["toc"] if b.get("toc") else None
    if not toc or not toc.exists() or toc.read_text(encoding="utf-8").strip() in ("", "[]"):
        issues.append("no TOC bookmarks (page-pin is weaker)")
    return issues


def report() -> int:
    books = json.loads(LIB.read_text(encoding="utf-8")).get("books", [])
    bad = {}
    for b in books:
        i = book_health(b)
        if i:
            bad[b["id"]] = i
    healthy = len(books) - len(bad)
    print(f"  library health: {healthy}/{len(books)} OK"
          + (f" · {len(bad)} need attention" if bad else " ✓"))
    for bid, issues in bad.items():
        print(f"    ⚠ {bid}: {'; '.join(issues)}")
    return 0


def has_ocr_tools() -> bool:
    return bool(shutil.which("tesseract") and shutil.which("pdftoppm"))


def is_scanned(b: dict) -> bool:
    return any(i.startswith("NO TEXT LAYER") for i in book_health(b))


def _ocr_book(b: dict) -> int:
    """OCR one book in place → rewrite its text sidecar. Returns letters extracted."""
    pdf = ROOT / b["file"]
    out = TEXT / f"{b['id']}.txt"
    print(f"  OCR {b['id']} … (this can take a while)")
    tmp = ROOT / ".ocr_tmp"
    tmp.mkdir(exist_ok=True)
    subprocess.run(["pdftoppm", "-r", "200", "-png", str(pdf), str(tmp / "p")], capture_output=True)
    chunks = []
    for img in sorted(tmp.glob("p*.png")):
        r = subprocess.run(["tesseract", str(img), "-", "--psm", "1"], capture_output=True, text=True)
        chunks.append(r.stdout)
        img.unlink()
    out.write_text("\f".join(chunks), encoding="utf-8")
    for f in tmp.glob("*"):
        f.unlink()
    tmp.rmdir()
    # marker so a still-blank book isn't re-OCR'd every build
    (TEXT / f"{b['id']}.ocr.done").write_text("ocr\n", encoding="utf-8")
    n = letters(out.read_text(encoding="utf-8", errors="ignore"))
    print(f"  ✓ OCR wrote {out.relative_to(ROOT)} ({n:,} letters).")
    return n


def ocr(book_id: str) -> int:
    if not has_ocr_tools():
        print("  ✗ OCR needs tesseract + poppler-utils. Install: sudo apt install tesseract-ocr poppler-utils")
        return 1
    books = json.loads(LIB.read_text(encoding="utf-8")).get("books", [])
    b = next((x for x in books if x["id"] == book_id), None)
    if not b:
        print(f"  ✗ no such book {book_id}")
        return 1
    _ocr_book(b)
    print("    → re-run build_search_index.py to index the new text.")
    return 0


def auto_ocr() -> int:
    """Build step: OCR every scanned book once (idempotent via .ocr.done marker)."""
    books = json.loads(LIB.read_text(encoding="utf-8")).get("books", [])
    todo = [b for b in books if is_scanned(b) and not (TEXT / f"{b['id']}.ocr.done").exists()]
    if not todo:
        return 0
    if not has_ocr_tools():
        print(f"  ⚠ {len(todo)} scanned book(s) unsearchable; install tesseract + poppler-utils to auto-OCR: "
              + ", ".join(b["id"] for b in todo))
        return 0
    print(f"  auto-OCR: {len(todo)} scanned book(s) → making them searchable…")
    for b in todo:
        _ocr_book(b)
    print("    → done (search index rebuilds next).")
    return 0


def main() -> int:
    if "--auto-ocr" in sys.argv:
        return auto_ocr()
    if "--ocr" in sys.argv:
        i = sys.argv.index("--ocr")
        return ocr(sys.argv[i + 1]) if i + 1 < len(sys.argv) else 1
    return report()


if __name__ == "__main__":
    raise SystemExit(main())
