#!/usr/bin/env python3
"""
topic_coverage.py — the "never lose a topic" report.

Answers, for the WHOLE library at once:
  • for every TOPIC.* — how many BOOKS and how many cited PAGES back it
  • which topics have NO book at all  → GAPS to fill (under-sourced learning)
  • which registered books are tagged to NO topic → ORPHAN books (sitting unused)
  • drift between the two cross-references (a book lists a topic but the topic's
    sources don't list the book, or vice versa) → so the index stays honest

A topic is "covered" by a book in either direction:
  - topics.json   topic.sources[].book   (the page-pinned citation), or
  - library.json  book.topics[]          (the book's own tag)
Both are unioned, and mismatches are surfaced.

Writes a browsable page (content-source/library/coverage.html, linked from the
library dashboard) and prints a CLI summary. Runs in build.sh (informational).

Usage: python3 scripts/authoring/topic_coverage.py
"""

import html
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LIB = ROOT / "content-source" / "library.json"
TOPICS = ROOT / "content-source" / "topics.json"
OUT = ROOT / "content-source" / "library"


def esc(s):
    return html.escape(str(s or ""))


def pages_in(spec: str) -> int:
    """Count pages in a 'start-end' (or single 'n') range string."""
    if not spec:
        return 0
    spec = str(spec).strip()
    if "-" in spec:
        a, _, b = spec.partition("-")
        try:
            return max(int(b) - int(a) + 1, 1)
        except ValueError:
            return 0
    try:
        int(spec)
        return 1
    except ValueError:
        return 0


def analyze():
    lib = json.loads(LIB.read_text(encoding="utf-8"))
    tj = json.loads(TOPICS.read_text(encoding="utf-8"))
    books = lib.get("books", [])
    topics = tj.get("topics", [])

    title_of = {b["id"]: (b.get("title") or b["id"]) for b in books}
    book_ids = set(title_of)
    # book.id -> set(TOPIC.*) it claims
    book_claims = {b["id"]: set(b.get("topics", []) or []) for b in books}

    rows = []          # per-topic coverage
    gap_topics = []    # topics with 0 backing books
    drift = []         # (topic, msg) cross-reference mismatches

    for t in topics:
        tid = t["id"]
        src = t.get("sources", []) or []
        src_books = {s.get("book") for s in src if s.get("book")}
        # books that tag this topic from the library side
        tagged_books = {bid for bid, claims in book_claims.items() if tid in claims}
        backing = (src_books | tagged_books) & book_ids
        pages = sum(pages_in(s.get("pages")) for s in src)

        # drift: cited book that doesn't claim the topic, or claim w/o citation
        for bid in src_books:
            if bid not in book_ids:
                drift.append((tid, f"sources cite unknown book {bid}"))
            elif tid not in book_claims.get(bid, set()):
                drift.append((tid, f"cited by {bid} but {bid}.topics doesn't list it"))
        for bid in tagged_books - src_books:
            drift.append((tid, f"{bid} tags it but no page-pinned source in topics.json"))

        rows.append({
            "id": tid, "name": t.get("name") or tid, "course": t.get("course") or "",
            "books": sorted(backing), "nbooks": len(backing), "pages": pages,
        })
        if not backing:
            gap_topics.append(rows[-1])

    covered_topic_ids = {bid for t in topics for s in (t.get("sources") or []) if (bid := s.get("book"))}
    covered_topic_ids |= {bid for bid, claims in book_claims.items() if claims}
    orphan_books = [b for b in books if not (book_claims[b["id"]])
                    and b["id"] not in {s.get("book") for t in topics for s in (t.get("sources") or [])}]

    rows.sort(key=lambda r: (r["nbooks"], r["pages"]))  # weakest first
    return rows, gap_topics, orphan_books, drift, title_of


def main() -> int:
    rows, gaps, orphans, drift, title_of = analyze()
    OUT.mkdir(parents=True, exist_ok=True)
    # machine summary for the dashboard hub
    (OUT / "coverage.json").write_text(json.dumps({
        "topics": len(rows), "gaps": len(gaps), "orphans": len(orphans), "drift": len(drift),
        "gap_ids": [r["id"] for r in gaps],
        "orphan_books": [b["id"] for b in orphans],
    }, indent=2, ensure_ascii=False), encoding="utf-8")

    def topic_card(r):
        cls = "gap" if r["nbooks"] == 0 else ("thin" if r["nbooks"] == 1 else "ok")
        blist = " ".join(f'<span class="bk">{esc(title_of.get(b, b))}</span>' for b in r["books"]) or \
            '<span class="none">no book — GAP</span>'
        return (f'<div class="tc {cls}"><div class="th">{esc(r["name"])}</div>'
                f'<div class="tid">{esc(r["id"])} · {esc(r["course"].replace("COURSE.",""))}</div>'
                f'<div class="tm"><b>{r["nbooks"]}</b> book(s) · <b>{r["pages"]}</b> cited pages</div>'
                f'<div class="bks">{blist}</div></div>')

    cards = "".join(topic_card(r) for r in rows)
    gap_html = "".join(f'<li>{esc(r["name"])} <span class=m>({esc(r["id"])})</span></li>' for r in gaps) \
        or "<li class=ok>none — every topic has at least one book ✓</li>"
    orph_html = "".join(f'<li>{esc(b.get("title") or b["id"])} <span class=m>({esc(b["id"])})</span></li>'
                        for b in orphans) or "<li class=ok>none — every book is tagged to a topic ✓</li>"
    drift_html = "".join(f'<li>{esc(t)}: {esc(m)}</li>' for t, m in drift) \
        or "<li class=ok>none — topics.json and library.json agree ✓</li>"

    doc = (HTML.replace("{{NT}}", str(len(rows))).replace("{{NG}}", str(len(gaps)))
           .replace("{{NO}}", str(len(orphans))).replace("{{ND}}", str(len(drift)))
           .replace("{{CARDS}}", cards).replace("{{GAPS}}", gap_html)
           .replace("{{ORPH}}", orph_html).replace("{{DRIFT}}", drift_html))
    (OUT / "coverage.html").write_text(doc, encoding="utf-8")

    print(f"  ✓ topic coverage → {(OUT/'coverage.html').relative_to(ROOT)} "
          f"({len(rows)} topics · {len(gaps)} gap · {len(orphans)} orphan book(s) · {len(drift)} drift)")
    if gaps:
        print("    gaps (no book): " + ", ".join(r["id"] for r in gaps[:8]) + ("…" if len(gaps) > 8 else ""))
    return 0


HTML = """<!doctype html><html><head><meta charset="utf-8"><title>Topic Coverage</title><style>
 *{margin:0;padding:0;box-sizing:border-box;font-family:-apple-system,Segoe UI,Roboto,Arial,sans-serif}
 body{background:#0a0e16;color:#e8eef3;padding:28px 36px 80px}
 a{color:#7dd3fc} h1{font-size:26px} .sub{color:#8aa0b2;margin:6px 0 18px}
 .grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(260px,1fr));gap:14px}
 .tc{background:#0e1420;border:1px solid #1b2533;border-left:4px solid #34d399;border-radius:12px;padding:13px}
 .tc.thin{border-left-color:#ffd166} .tc.gap{border-left-color:#f87171}
 .th{font-weight:700;font-size:14px;line-height:18px} .tid{color:#5d7184;font-size:11px;font-family:monospace;margin:3px 0 7px}
 .tm{font-size:13px;color:#9fb3c8;margin-bottom:7px} .tm b{color:#e8eef3}
 .bks{display:flex;flex-wrap:wrap;gap:4px} .bk{font-size:10px;background:#16202e;border:1px solid #243140;border-radius:8px;padding:1px 6px;color:#7dd3fc}
 .none{font-size:11px;color:#f87171} h2{font-size:16px;margin:30px 0 10px;color:#cdd9e3}
 ul{margin-left:18px} li{font-size:13px;color:#cd99a0;line-height:21px} li.ok{color:#34d399} .m{color:#5d7184;font-family:monospace;font-size:11px}
 .count{color:#8aa0b2;font-weight:400;font-size:14px}
</style></head><body>
<h1>🎯 Topic Coverage</h1>
<div class="sub">{{NT}} topics · {{NG}} gap(s) · {{NO}} orphan book(s) · {{ND}} drift · <a href="index.html">← book library</a></div>
<h2>⚠ Gaps — topics with NO book <span class="count">({{NG}})</span></h2><ul>{{GAPS}}</ul>
<h2>📕 Orphan books — registered but tagged to no topic <span class="count">({{NO}})</span></h2><ul>{{ORPH}}</ul>
<h2>🔀 Drift — topics.json ↔ library.json disagree <span class="count">({{ND}})</span></h2><ul>{{DRIFT}}</ul>
<h2>All topics — weakest first <span class="count">({{NT}})</span></h2>
<div class="grid">{{CARDS}}</div>
</body></html>"""


if __name__ == "__main__":
    raise SystemExit(main())
