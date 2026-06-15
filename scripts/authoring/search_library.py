#!/usr/bin/env python3
"""
search_library.py — see what's in the book library and find things across all books.

  --list            every registered book (id · title · pages · #topics)
  --new             PDFs sitting in pdf/ that are NOT registered yet (run add_book.py!)
  --dupes           registered books that share a content hash (true duplicates)
  <query>           full-text search across EVERY book's cached text → book + page hits

WHY: at thousands of books you never browse the folder — you query the registry +
cached text. This is how you know what exists and where any topic is covered.

Usage:
  python3 scripts/authoring/search_library.py --list
  python3 scripts/authoring/search_library.py --new
  python3 scripts/authoring/search_library.py "arp spoofing"
"""

import json
import re
import sqlite3
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PDF = ROOT / "pdf"
LIB = ROOT / "content-source" / "library.json"
TOC = ROOT / "content-source" / "toc"
DB = ROOT / "content-source" / "library.db"


def books():
    return json.loads(LIB.read_text(encoding="utf-8")).get("books", [])


def cmd_list():
    bs = books()
    print(f"  {len(bs)} book(s) in the library:")
    for b in sorted(bs, key=lambda x: x["id"]):
        print(f"    {b['id']:<28} {(b.get('title') or '')[:46]:<46} {b.get('pages',0):>5}p · {len(b.get('topics',[]))} topic(s)")


def cmd_new():
    registered = {b["file"] for b in books()}
    new = [p for p in sorted(PDF.rglob("*.pdf")) if str(p.relative_to(ROOT)) not in registered]
    if not new:
        print("  ✓ no unregistered PDFs — every book in pdf/ is in the library.")
        return
    print(f"  ⚠ {len(new)} unregistered PDF(s) — run: python3 scripts/authoring/add_book.py")
    for p in new:
        print(f"    • {p.relative_to(ROOT)}")


def cmd_dupes():
    seen, found = {}, False
    for b in books():
        h = b.get("hash")
        if not h:
            continue
        if h in seen:
            found = True
            print(f"  ⊘ {b['id']} duplicates {seen[h]} (same content)")
        else:
            seen[h] = b["id"]
    if not found:
        print("  ✓ no duplicate books detected.")


def cmd_search_fts(query: str) -> bool:
    """Fast path: SQLite FTS5 index → exact page hits across all books. Returns True if used."""
    if not DB.exists():
        return False
    con = sqlite3.connect(DB)
    try:
        rows = con.execute(
            "SELECT book_id, title, page FROM pages WHERE pages MATCH ? ORDER BY rank LIMIT 40",
            (query,),
        ).fetchall()
    except sqlite3.OperationalError:
        con.close()
        return False
    con.close()
    print(f'  search "{query}" (FTS index):')
    if not rows:
        print("    (no matches)")
        return True
    by_book: dict = {}
    for bid, title, page in rows:
        by_book.setdefault((bid, title), []).append(page)
    for (bid, title), pages in by_book.items():
        ps = ", ".join(f"p{p}" for p in sorted(pages)[:6])
        print(f"    {bid:<26} «{(title or '')[:40]}»  → {ps}")
    return True


def cmd_search(query: str):
    if cmd_search_fts(query):
        return
    q = query.lower()
    print(f'  searching {len(books())} book(s) for "{query}" (grep fallback):')
    any_hit = False
    for b in books():
        txt_path = ROOT / b.get("text", "") if b.get("text") else None
        if not txt_path or not txt_path.exists():
            continue
        text = txt_path.read_text(encoding="utf-8", errors="ignore").lower()
        if q not in text:
            continue
        any_hit = True
        # locate via TOC: which chapters are near the topic
        toc_path = ROOT / b.get("toc", "") if b.get("toc") else None
        chapters = []
        if toc_path and toc_path.exists():
            toc = json.loads(toc_path.read_text(encoding="utf-8"))
            chapters = [e for e in toc if q in e["title"].lower()][:4]
        count = text.count(q)
        print(f"    {b['id']:<26} {count:>4} mention(s)  «{(b.get('title') or '')[:40]}»")
        for c in chapters:
            print(f"        p{c['page']:>4}  {c['title'][:60]}")
    if not any_hit:
        print("    (no matches — try add_book.py if new books aren't indexed)")


def cmd_book(query: str):
    """Fuzzy 'do I have this book?' — match all words against title+author+filename."""
    words = [w for w in query.lower().split() if w]
    print(f'  do we already have "{query}"?')
    hits = []
    for b in books():
        hay = f"{b.get('title','')} {b.get('author','')} {Path(b['file']).name} {b['id']}".lower()
        if all(w in hay for w in words):
            hits.append(b)
    if hits:
        for b in hits:
            print(f"    ✓ YES — {b['id']}  «{(b.get('title') or '')[:50]}»  ({b.get('pages',0)}p)")
    else:
        print("    ✗ not in the library — safe to add (drop it in pdf/).")


def main() -> int:
    args = sys.argv[1:]
    rest = " ".join(a for a in args if not a.startswith("--"))
    if "--book" in args:
        cmd_book(rest)
    elif not args or "--list" in args:
        cmd_list()
    elif "--new" in args:
        cmd_new()
    elif "--dupes" in args:
        cmd_dupes()
    else:
        cmd_search(rest)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
