#!/usr/bin/env python3
"""
build_search_index.py — fast full-text search across the whole library (scales to thousands).

Builds content-source/library.db (SQLite FTS5), one row per BOOK PAGE, from the
cached text sidecars. Grepping every .txt is fine for ~100 books; an FTS index makes
search across thousands instant and page-precise. Rebuilds from scratch each run.

Runs in build.sh after add_book. search_library.py uses this DB when present.

Usage: python3 scripts/authoring/build_search_index.py
"""

import json
import sqlite3
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LIB = ROOT / "content-source" / "library.json"
DB = ROOT / "content-source" / "library.db"


def main() -> int:
    books = json.loads(LIB.read_text(encoding="utf-8")).get("books", [])
    if DB.exists():
        DB.unlink()
    con = sqlite3.connect(DB)
    try:
        con.execute("CREATE VIRTUAL TABLE pages USING fts5(book_id, title, page UNINDEXED, text)")
    except sqlite3.OperationalError:
        print("  ✗ this SQLite has no FTS5; search falls back to grep.")
        con.close()
        DB.unlink()
        return 0

    n_books = n_pages = 0
    for b in books:
        tp = ROOT / b["text"] if b.get("text") else None
        if not tp or not tp.exists():
            continue
        n_books += 1
        text = tp.read_text(encoding="utf-8", errors="ignore")
        # pdftotext separates pages with form-feed (\x0c)
        for i, page in enumerate(text.split("\x0c"), start=1):
            if page.strip():
                con.execute("INSERT INTO pages(book_id, title, page, text) VALUES (?,?,?,?)",
                            (b["id"], b.get("title", ""), i, page))
                n_pages += 1
    con.commit()
    con.close()
    print(f"  ✓ search index → {DB.relative_to(ROOT)} ({n_books} books, {n_pages:,} pages, FTS5)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
