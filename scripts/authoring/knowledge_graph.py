#!/usr/bin/env python3
"""
knowledge_graph.py — the bidirectional KNOWLEDGE GRAPH: topic ↔ book(+pages) ↔ lesson.

Knowledge researched once is NEVER lost or siloed: a TOPIC (e.g. DNS) is sourced
from book pages once, and EVERY lesson that needs it reuses the same topic. This
report makes that reuse visible and automatic, from every direction:

  • TOPIC  → which books + exact PAGE numbers teach it, and which LESSONS use it
            (and the count — "TOPIC.DNS: 2 books, used by 6 lessons").
  • BOOK   → which topics it feeds, which lessons it sources, which pages are cited.
  • LESSON → which topics it teaches, from which books + page numbers.

It also surfaces the danger cases so nothing is silently lost:
  • UNSOURCED lessons — a built lesson with no book/topic citation (knowledge with
    no traceable source).
  • Reuse-ready topics — already sourced, free for any future lesson to cite.

Sources of truth (all automatic, no hand-maintained graph):
  topics.json (topic → book+pages) · blueprints/*.md frontmatter (lesson → topics +
  sources) · outlines/*.outline.json (lesson → course/section/topic + status) ·
  library.json (book metadata).

Writes content-source/library/knowledge.json (machine) + knowledge.html (browsable,
linked from the library dashboard). Runs in build.sh (informational).

Usage: python3 scripts/authoring/knowledge_graph.py
"""

import html
import json
import re
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parents[2]
LIB = ROOT / "content-source" / "library.json"
TOPICS = ROOT / "content-source" / "topics.json"
OUTLINES = ROOT / "content-source" / "outlines"
BLUEPRINTS = ROOT / "content-source" / "blueprints"
DATA = ROOT / "feature" / "feature-lesson" / "src" / "main" / "assets" / "lessons"
OUT = ROOT / "content-source" / "library"


def esc(s):
    return html.escape(str(s or ""))


def parse_blueprint(path: Path) -> dict:
    raw = path.read_text(encoding="utf-8")
    m = re.search(r"^---\s*\n(.*?)\n---", raw, re.DOTALL)
    try:
        return (yaml.safe_load(m.group(1)) if m else {}) or {}
    except yaml.YAMLError:
        return {}


def find_blueprint(course: str, lid: str) -> Path | None:
    """Blueprints live at blueprints/<course>/**/<lid>.md (flat or nested)."""
    base = BLUEPRINTS / course
    if not base.exists():
        return None
    hits = list(base.rglob(f"{lid}.md"))
    return hits[0] if hits else None


def build():
    lib = json.loads(LIB.read_text(encoding="utf-8"))
    books = {b["id"]: b for b in lib.get("books", [])}
    topics_meta = {t["id"]: t for t in json.loads(TOPICS.read_text(encoding="utf-8")).get("topics", [])}

    # ── lessons from outlines, enriched with blueprint topics+sources ──────────
    lessons = {}
    for path in sorted(OUTLINES.glob("*.outline.json")):
        o = json.loads(path.read_text(encoding="utf-8"))
        course = o["course"]
        for sec in o["sections"]:
            for top in sec["topics"]:
                for les in top["lessons"]:
                    lid = les["id"]
                    bp = find_blueprint(course.replace("COURSE.", "").lower(), lid) or find_blueprint(course, lid)
                    data = parse_blueprint(bp) if bp else {}
                    sources = []
                    for s in (data.get("sources") or []):
                        if isinstance(s, dict) and s.get("book"):
                            sources.append({"book": s["book"], "pages": str(s.get("pages", ""))})
                    lessons[lid] = {
                        "id": lid, "title": les.get("title") or lid, "course": course,
                        "section": sec["id"], "topic_node": top["id"], "type": les.get("type", ""),
                        "status": les.get("status", "planned"),
                        "topics": list(data.get("topics") or []),
                        "sources": sources,
                    }

    # ── bidirectional indexes ──────────────────────────────────────────────────
    # topic -> { books: {bid: set(pages)}, lessons: [lid] }
    topic_books, topic_lessons = {}, {}
    book_topics, book_lessons, book_pages = {}, {}, {}

    def add_topic_book(tid, bid, pages):
        topic_books.setdefault(tid, {}).setdefault(bid, set())
        if pages:
            topic_books[tid][bid].add(str(pages))
        book_topics.setdefault(bid, set()).add(tid)
        if pages:
            book_pages.setdefault(bid, set()).add(str(pages))

    # from topics.json (the canonical topic → book+pages)
    for tid, t in topics_meta.items():
        topic_books.setdefault(tid, {})
        topic_lessons.setdefault(tid, [])
        for s in (t.get("sources") or []):
            if s.get("book"):
                add_topic_book(tid, s["book"], s.get("pages", ""))

    # from lessons (lesson → topics, lesson → book+pages)
    for lid, L in lessons.items():
        for tid in L["topics"]:
            topic_lessons.setdefault(tid, [])
            if lid not in topic_lessons[tid]:
                topic_lessons[tid].append(lid)
        for s in L["sources"]:
            bid = s["book"]
            book_lessons.setdefault(bid, set()).add(lid)
            if s["pages"]:
                book_pages.setdefault(bid, set()).add(s["pages"])
            # if the lesson cites a book under a topic it declares, link them
            for tid in L["topics"]:
                add_topic_book(tid, bid, s["pages"])
            book_topics.setdefault(bid, set())

    # ── danger cases ───────────────────────────────────────────────────────────
    built = {lid: L for lid, L in lessons.items() if L["status"] == "built"}
    unsourced = [lid for lid, L in built.items() if not L["sources"] and not L["topics"]]

    graph = {
        "topics": {
            tid: {
                "name": topics_meta.get(tid, {}).get("name", tid),
                "course": topics_meta.get(tid, {}).get("course", ""),
                "books": {bid: sorted(p) for bid, p in topic_books.get(tid, {}).items()},
                "lessons": topic_lessons.get(tid, []),
                "lesson_count": len(topic_lessons.get(tid, [])),
            } for tid in sorted(set(topic_books) | set(topic_lessons) | set(topics_meta))
        },
        "books": {
            bid: {
                "title": books.get(bid, {}).get("title", bid),
                "topics": sorted(book_topics.get(bid, set())),
                "lessons": sorted(book_lessons.get(bid, set())),
                "pages_cited": sorted(book_pages.get(bid, set())),
                "lesson_count": len(book_lessons.get(bid, set())),
                "topic_count": len(book_topics.get(bid, set())),
            } for bid in sorted(books)
        },
        "lessons": lessons,
        "unsourced_built_lessons": unsourced,
    }
    return graph, books, lessons


def render(graph, books, lessons) -> str:
    def tchip(tid):
        return f'<a class="chip tp" href="#t-{esc(tid)}">{esc(graph["topics"].get(tid,{}).get("name",tid))}</a>'

    def bchip(bid, pages=None):
        p = f' <span class="pg">p.{esc(", ".join(pages))}</span>' if pages else ""
        return f'<a class="chip bk" href="#b-{esc(bid)}">{esc(books.get(bid,{}).get("title",bid))}{p}</a>'

    def lchip(lid):
        L = lessons.get(lid, {})
        st = L.get("status", "")
        cls = "ls built" if st == "built" else "ls"
        return f'<a class="chip {cls}" href="#l-{esc(lid)}">{esc(L.get("title",lid))}</a>'

    # TOPICS
    tcards = []
    for tid, T in sorted(graph["topics"].items(), key=lambda kv: -kv[1]["lesson_count"]):
        bks = "".join(bchip(b, p) for b, p in T["books"].items()) or '<span class="none">no book — GAP</span>'
        les = "".join(lchip(l) for l in T["lessons"]) or '<span class="none">not used by any lesson yet</span>'
        cls = "card gap" if not T["books"] else "card"
        tcards.append(
            f'<div id="t-{esc(tid)}" class="{cls}"><div class="ch">{esc(T["name"])}</div>'
            f'<div class="cid">{esc(tid)} · {esc(T["course"].replace("COURSE.",""))} · '
            f'<b>used by {T["lesson_count"]} lesson(s)</b></div>'
            f'<div class="row"><span class="k">📚 sourced from</span>{bks}</div>'
            f'<div class="row"><span class="k">🎓 used in</span>{les}</div></div>')

    # BOOKS
    bcards = []
    for bid, B in sorted(graph["books"].items(), key=lambda kv: (-kv[1]["lesson_count"], -kv[1]["topic_count"])):
        tps = "".join(tchip(t) for t in B["topics"]) or '<span class="none">tagged to no topic — orphan</span>'
        les = "".join(lchip(l) for l in B["lessons"]) or '<span class="none">not yet sourced by a lesson</span>'
        pgs = (', '.join(B["pages_cited"])) if B["pages_cited"] else "—"
        bcards.append(
            f'<div id="b-{esc(bid)}" class="card"><div class="ch">{esc(B["title"])}</div>'
            f'<div class="cid">{esc(bid)} · <b>feeds {B["topic_count"]} topic(s) · used by {B["lesson_count"]} lesson(s)</b></div>'
            f'<div class="row"><span class="k">🎯 topics</span>{tps}</div>'
            f'<div class="row"><span class="k">🎓 lessons</span>{les}</div>'
            f'<div class="row"><span class="k">📄 pages cited</span><span class="pg">{esc(pgs)}</span></div></div>')

    # LESSONS
    lcards = []
    for lid, L in sorted(lessons.items(), key=lambda kv: (kv[1]["course"], kv[1]["status"] != "built")):
        tps = "".join(tchip(t) for t in L["topics"]) or '<span class="none">no topic</span>'
        bks = "".join(bchip(s["book"], [s["pages"]] if s["pages"] else None) for s in L["sources"]) \
            or '<span class="none">no book source ⚠</span>'
        badge = '<span class="b built">built</span>' if L["status"] == "built" else f'<span class="b">{esc(L["status"])}</span>'
        lcards.append(
            f'<div id="l-{esc(lid)}" class="card"><div class="ch">{esc(L["title"])} {badge}</div>'
            f'<div class="cid">{esc(lid)} · {esc(L["course"].replace("COURSE.",""))}</div>'
            f'<div class="row"><span class="k">🎯 topics</span>{tps}</div>'
            f'<div class="row"><span class="k">📚 from books</span>{bks}</div></div>')

    unsourced = graph["unsourced_built_lessons"]
    un_html = "".join(f'<li><a href="#l-{esc(l)}">{esc(lessons[l]["title"])}</a> <span class=m>({esc(l)})</span></li>'
                      for l in unsourced) or "<li class=ok>none — every built lesson cites a topic/book ✓</li>"

    return (HTML
            .replace("{{NT}}", str(len(graph["topics"]))).replace("{{NB}}", str(len(graph["books"])))
            .replace("{{NL}}", str(len(lessons))).replace("{{NU}}", str(len(unsourced)))
            .replace("{{UNSRC}}", un_html)
            .replace("{{TOPICS}}", "".join(tcards))
            .replace("{{BOOKS}}", "".join(bcards))
            .replace("{{LESSONS}}", "".join(lcards)))


def main() -> int:
    graph, books, lessons = build()
    OUT.mkdir(parents=True, exist_ok=True)
    (OUT / "knowledge.json").write_text(json.dumps(graph, indent=2), encoding="utf-8")
    (OUT / "knowledge.html").write_text(render(graph, books, lessons), encoding="utf-8")
    nt, nb, nl = len(graph["topics"]), len(graph["books"]), len(lessons)
    nu = len(graph["unsourced_built_lessons"])
    print(f"  ✓ knowledge graph → {(OUT/'knowledge.html').relative_to(ROOT)} "
          f"({nt} topics ↔ {nb} books ↔ {nl} lessons · {nu} unsourced built lesson(s))")
    if nu:
        print("    ⚠ unsourced built lessons: " + ", ".join(graph["unsourced_built_lessons"][:8]))
    return 0


HTML = """<!doctype html><html><head><meta charset="utf-8"><title>Knowledge Graph</title><style>
 *{margin:0;padding:0;box-sizing:border-box;font-family:-apple-system,Segoe UI,Roboto,Arial,sans-serif}
 body{background:#0a0e16;color:#e8eef3;padding:28px 36px 90px} a{color:#7dd3fc;text-decoration:none}
 h1{font-size:26px} .sub{color:#8aa0b2;margin:6px 0 16px}
 .nav{position:sticky;top:0;background:#0a0e16;padding:10px 0 14px;border-bottom:1px solid #1b2533;margin-bottom:18px;z-index:5}
 .nav a{margin-right:16px;font-weight:600}
 h2{font-size:18px;margin:26px 0 12px;color:#cdd9e3;scroll-margin-top:60px}
 .grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(320px,1fr));gap:14px}
 .card{background:#0e1420;border:1px solid #1b2533;border-radius:12px;padding:13px;scroll-margin-top:64px}
 .card.gap{border-left:4px solid #f87171}
 .ch{font-weight:700;font-size:15px} .cid{color:#5d7184;font-size:11px;font-family:monospace;margin:3px 0 9px} .cid b{color:#9fb3c8}
 .row{display:flex;flex-wrap:wrap;gap:5px;align-items:baseline;margin:5px 0}
 .k{font-size:11px;color:#6f8196;min-width:96px;flex:0 0 auto}
 .chip{display:inline-block;font-size:11px;border-radius:8px;padding:2px 7px;border:1px solid #243140;background:#16202e}
 .chip.tp{color:#a78bfa} .chip.bk{color:#7dd3fc} .chip.ls{color:#cdd9e3} .chip.ls.built{color:#34d399;border-color:#1d4d33}
 .pg{font-family:monospace;font-size:10px;color:#ffd166} .none{font-size:11px;color:#f87171}
 .b{font-size:10px;padding:1px 6px;border-radius:8px;background:#243140;color:#9fb3c8} .b.built{background:#0e2a18;color:#34d399}
 ul{margin-left:18px} li{font-size:13px;color:#cd99a0;line-height:21px} li.ok{color:#34d399} .m{color:#5d7184;font-family:monospace;font-size:11px}
 .count{color:#8aa0b2;font-weight:400;font-size:14px}
</style></head><body>
<h1>🧠 Knowledge Graph</h1>
<div class="sub">Every topic, book and lesson — fully cross-linked, both directions, automatic. Click any chip to jump.</div>
<div class="nav"><a href="#topics">🎯 Topics ({{NT}})</a><a href="#books">📚 Books ({{NB}})</a><a href="#lessons">🎓 Lessons ({{NL}})</a><a href="index.html">← library</a><a href="coverage.html">coverage →</a></div>
<h2 id="unsourced">⚠ Unsourced built lessons <span class="count">({{NU}})</span> — knowledge with no traceable source</h2><ul>{{UNSRC}}</ul>
<h2 id="topics">🎯 Topics — sourced once, reused everywhere <span class="count">({{NT}})</span></h2>
<div class="grid">{{TOPICS}}</div>
<h2 id="books">📚 Books — what each one feeds <span class="count">({{NB}})</span></h2>
<div class="grid">{{BOOKS}}</div>
<h2 id="lessons">🎓 Lessons — what each one is built from <span class="count">({{NL}})</span></h2>
<div class="grid">{{LESSONS}}</div>
</body></html>"""


if __name__ == "__main__":
    raise SystemExit(main())
