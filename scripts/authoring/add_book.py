#!/usr/bin/env python3
"""
add_book.py — register + index EVERY new PDF in pdf/ so a book is never lost.

Drop books (any subject) into pdf/ → run this once → each new book gets a permanent
BOOK.* id, its text + TOC are cached, and duplicates are detected and skipped.
Idempotent: re-run anytime; only genuinely new books are added.

WHAT  : scans pdf/ (recursively), and for each PDF not already registered:
          - reads title/author/pages (pdfinfo)
          - computes a content hash (dedupe: same book, different filename → caught)
          - assigns a unique BOOK.* id, caches text/TOC (pdftotext + mutool)
          - registers it in content-source/library.json with topics: [] (flat library —
            NOT filed by course; the Topic Index says which book covers which topic)
          - suggests candidate topics from its table of contents
WHY   : "I just drop the book in pdf/" must be safe — this guarantees nothing is lost.
HOW   : python3 scripts/authoring/add_book.py            # register all new books
        python3 scripts/authoring/add_book.py --dry-run  # show what WOULD be added
"""

import hashlib
import json
import re
import subprocess
import sys
from datetime import date
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PDF = ROOT / "pdf"
LIB = ROOT / "content-source" / "library.json"
TEXT = ROOT / "content-source" / "text"
TOC = ROOT / "content-source" / "toc"


def sh(*args) -> str:
    try:
        return subprocess.run(args, capture_output=True, text=True, timeout=600).stdout
    except (subprocess.SubprocessError, OSError):
        return ""


def pdf_meta(p: Path) -> dict:
    title = author = ""
    pages = 0
    for line in sh("pdfinfo", str(p)).splitlines():
        if line.startswith("Title:"):
            title = line.split(":", 1)[1].strip()
        elif line.startswith("Author:"):
            author = line.split(":", 1)[1].strip()
        elif line.startswith("Pages:"):
            try:
                pages = int(line.split(":", 1)[1])
            except ValueError:
                pass
    return {"title": title, "author": author, "pages": pages}


def content_hash(p: Path, pages: int) -> str:
    """md5 of the first pages' text + page count — stable across renamed copies."""
    sample = sh("pdftotext", "-f", "1", "-l", "3", str(p), "-")
    return hashlib.md5((str(pages) + sample[:4000]).encode("utf-8", "ignore")).hexdigest()


def slug(text: str) -> str:
    return re.sub(r"[^A-Z0-9]+", "_", text.upper()).strip("_")


def book_id(title: str, file: Path, taken: set) -> str:
    base = slug(title) or slug(file.stem)
    base = "_".join(base.split("_")[:4]) or "BOOK"
    bid = f"BOOK.{base}"
    n = 2
    while bid in taken:
        bid = f"BOOK.{base}_{n}"
        n += 1
    return bid


def extract_toc(p: Path) -> list[dict]:
    toc = []
    for line in sh("mutool", "show", str(p), "outline").splitlines():
        if "#page=" not in line:
            continue
        m = re.search(r'"(.*?)".*#page=(\d+)', line)
        if m:
            toc.append({"title": m.group(1).strip(), "page": int(m.group(2))})
    return toc


def suggest_topics(toc: list[dict], topics: list[dict]) -> list[str]:
    blob = " ".join(e["title"].lower() for e in toc)
    hits = []
    for t in topics:
        kw = t["name"].split("—")[0].strip().lower()
        if kw and (kw in blob or t["id"].split(".")[-1].lower() in blob):
            hits.append(t["id"])
    return hits


def main() -> int:
    dry = "--dry-run" in sys.argv
    lib = json.loads(LIB.read_text(encoding="utf-8"))
    topics = json.loads((ROOT / "content-source" / "topics.json").read_text())["topics"]
    books = lib.setdefault("books", [])
    TEXT.mkdir(parents=True, exist_ok=True)
    TOC.mkdir(parents=True, exist_ok=True)

    # Backfill content hashes for already-registered books so dedupe works against them.
    if not dry:
        for b in books:
            if not b.get("hash"):
                p = ROOT / b["file"]
                if p.exists():
                    b["hash"] = content_hash(p, b.get("pages", 0))

    by_file = {b["file"] for b in books}
    by_hash = {b.get("hash"): b["id"] for b in books if b.get("hash")}
    ids = {b["id"] for b in books}

    added = dupes = 0
    for p in sorted(PDF.rglob("*.pdf")):
        rel = str(p.relative_to(ROOT))
        if rel in by_file:
            continue  # already registered
        meta = pdf_meta(p)
        h = content_hash(p, meta["pages"])
        if h in by_hash:
            print(f"  ⊘ duplicate of {by_hash[h]} → {p.name} (not added)")
            dupes += 1
            continue
        title = meta["title"] or p.stem.replace("_", " ")
        bid = book_id(title, p, ids)
        ids.add(bid)
        by_hash[h] = bid
        if dry:
            print(f"  + would add {bid}  «{title[:50]}»  ({meta['pages']}p)")
            added += 1
            continue
        # cache text + TOC
        sh("pdftotext", "-layout", str(p), str(TEXT / f"{bid}.txt"))
        toc = extract_toc(p)
        (TOC / f"{bid}.json").write_text(json.dumps(toc, indent=2, ensure_ascii=False), encoding="utf-8")
        sug = suggest_topics(toc, topics)
        books.append({
            "id": bid, "title": title, "author": meta["author"], "edition": "",
            "year": None, "file": rel, "pages": meta["pages"],
            "hash": h, "feeds": [], "topics": sug,
            "text": f"content-source/text/{bid}.txt", "toc": f"content-source/toc/{bid}.json",
            "added": date.today().isoformat(),
        })
        print(f"  ✓ {bid}  «{title[:50]}»  ({meta['pages']}p, toc {len(toc)})"
              + (f"  · topics: {', '.join(sug)}" if sug else "  · topics: (none auto-detected — tag during research)"))
        added += 1

    if not dry:
        LIB.write_text(json.dumps(lib, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"  {'(dry-run) ' if dry else ''}done: +{added} new, {dupes} duplicate(s), "
          f"{len(books)} total in library.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
