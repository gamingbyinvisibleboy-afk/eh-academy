#!/usr/bin/env python3
"""
library_dashboard.py — a BROWSABLE view of the whole book library.

Open content-source/library/index.html in a browser to:
  • see every REGISTERED book as a card (cover thumbnail, title, author, pages,
    topics, health badge)
  • see PENDING pdfs sitting in pdf/ that aren't registered yet
  • see DUPLICATES
  • type in the search box to check "do I already have this book?" — fuzzy match
    over title + author + filename (e.g. "this is linux" finds your Linux book)

Cover thumbnails are generated once per book (pdftoppm, if available) into
content-source/library/covers/. Regenerated on every build.

Usage: python3 scripts/authoring/library_dashboard.py
"""

import html
import json
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PDF = ROOT / "pdf"
LIB = ROOT / "content-source" / "library.json"
TOC = ROOT / "content-source" / "toc"
OUT = ROOT / "content-source" / "library"
COVERS = OUT / "covers"
KNOWLEDGE = OUT / "knowledge.json"

sys.path.insert(0, str(Path(__file__).resolve().parent))
try:
    from library_doctor import book_health
except Exception:
    def book_health(b):  # fallback
        return []


def esc(s):
    return html.escape(str(s or ""))


def toc_terms(book_id: str) -> str:
    """Chapter/section titles from the cached TOC — lets the dashboard search match
    content INSIDE a book (e.g. 'three-way handshake'), not just the cover title.
    Scales O(books): per-book structure, not per-page full text."""
    f = TOC / f"{book_id}.json"
    if not f.exists():
        return ""
    try:
        entries = json.loads(f.read_text(encoding="utf-8"))
    except Exception:
        return ""
    return " ".join(str(e.get("title", "")) for e in entries if isinstance(e, dict)).lower()


def load_knowledge() -> dict:
    if KNOWLEDGE.exists():
        try:
            return json.loads(KNOWLEDGE.read_text(encoding="utf-8")).get("books", {})
        except Exception:
            pass
    return {}


def load_suggestions() -> dict:
    f = OUT / "topic_suggestions.json"
    if f.exists():
        try:
            return json.loads(f.read_text(encoding="utf-8"))
        except Exception:
            pass
    return {}


def load_json(name: str) -> dict:
    f = OUT / name
    if f.exists():
        try:
            return json.loads(f.read_text(encoding="utf-8"))
        except Exception:
            pass
    return {}


def health_hub() -> str:
    """Top-of-page hub: one health banner over all the library reports + nav."""
    cov = load_json("coverage.json")
    know = load_json("knowledge.json")
    obj = load_json("objectives.json")
    integ = load_json("integrity.json")
    unsourced = len(know.get("unsourced_built_lessons", []))
    gaps = cov.get("gaps", 0)
    orphans = cov.get("orphans", 0)
    broken = len(integ.get("broken", []))
    blocked = obj.get("counts", {}).get("planned_unsourced", 0)
    obj_pct = obj.get("covered_pct", 0)

    def chip(label, value, good, href):
        cls = "ok" if good else "bad"
        return (f'<a class="hc {cls}" href="{href}"><div class="hv">{value}</div>'
                f'<div class="hl">{label}</div></a>')

    chips = "".join([
        chip("topic gaps (no book)", gaps, gaps == 0, "coverage.html"),
        chip("orphan books", orphans, orphans == 0, "coverage.html"),
        chip("unsourced lessons", unsourced, unsourced == 0, "knowledge.html#unsourced"),
        chip("broken citations", broken, broken == 0, "knowledge.html"),
        chip("research-blocked objectives", blocked, blocked == 0, "objectives.html"),
        chip("objectives covered", f"{obj_pct}%", obj_pct >= 100, "objectives.html"),
    ])
    nav = ('<div class="hubnav">'
           '<a href="knowledge.html">🧠 Knowledge graph</a>'
           '<a href="coverage.html">🎯 Topic coverage</a>'
           '<a href="objectives.html">🎓 Objective coverage</a>'
           '<a href="topic_suggestions.md">💡 Topic suggestions</a></div>')
    return f'<div class="hub">{chips}</div>{nav}'


def make_cover(b: dict) -> str:
    """First-page thumbnail (cached). Returns relative href or ''."""
    if not shutil.which("pdftoppm"):
        return ""
    pdf = ROOT / b["file"]
    if not pdf.exists():
        return ""
    out = COVERS / f"{b['id']}.png"
    if not out.exists():
        COVERS.mkdir(parents=True, exist_ok=True)
        subprocess.run(["pdftoppm", "-png", "-f", "1", "-l", "1", "-scale-to", "300",
                        str(pdf), str(COVERS / b["id"])], capture_output=True)
        # pdftoppm appends -1/-01 etc — normalize to <id>.png
        for cand in sorted(COVERS.glob(f"{b['id']}*.png")):
            if cand.name != f"{b['id']}.png":
                cand.rename(out)
            break
    return f"covers/{out.name}" if out.exists() else ""


def main() -> int:
    lib = json.loads(LIB.read_text(encoding="utf-8"))
    books = lib.get("books", [])
    registered_files = {b["file"] for b in books}
    pending = [p for p in sorted(PDF.rglob("*.pdf")) if str(p.relative_to(ROOT)) not in registered_files]
    # duplicates by hash
    seen, dupes = {}, []
    for b in books:
        h = b.get("hash")
        if h and h in seen:
            dupes.append((b["id"], seen[h]))
        elif h:
            seen[h] = b["id"]

    know = load_knowledge()
    sugg = load_suggestions()
    OUT.mkdir(parents=True, exist_ok=True)
    cards = []
    for b in sorted(books, key=lambda x: (x.get("title") or x["id"]).lower()):
        issues = book_health(b)
        ok = not issues
        badge = ('<span class="b ok">✓ healthy</span>' if ok else
                 '<span class="b warn">⚠ ' + esc(issues[0].split("(")[0].strip()) + "</span>")
        cover = make_cover(b)
        cov = f'<img class="cov" src="{cover}">' if cover else '<div class="cov noc">📕</div>'
        topics = " ".join(f'<span class="t">{esc(t.replace("TOPIC.",""))}</span>' for t in b.get("topics", []))
        # usage line from the knowledge graph: how this book is actually used
        k = know.get(b["id"], {})
        nt, nl = k.get("topic_count", len(b.get("topics", []))), k.get("lesson_count", 0)
        use = (f'<a class="use" href="knowledge.html#b-{esc(b["id"])}">feeds {nt} topic(s) · '
               f'used by {nl} lesson(s) →</a>')
        # orphan book (no topics) → show suggested topics so it never sits unused
        if not b.get("topics"):
            s = sugg.get(b["id"], {})
            picks = ([f'<span class="t">{esc(t.replace("TOPIC.",""))}</span>' for t in s.get("existing_topics", [])]
                     + [f'<span class="t cand">{"🔧" if c.get("practical") else "📖"} {esc(c["name"])}</span>'
                        for c in s.get("new_candidates", [])[:3]])
            if picks:
                use += ('<div class="sg">💡 suggested: ' + " ".join(picks)
                        + ' <a href="topic_suggestions.md">more →</a></div>')
        # deep search blob: title + author + filename + topic names + INSIDE-book TOC headings
        topic_names = " ".join(t.replace("TOPIC.", "").replace("_", " ") for t in b.get("topics", []))
        search = esc((f'{b.get("title","")} {b.get("author","")} {Path(b["file"]).name} {b["id"]} '
                      f'{topic_names} {toc_terms(b["id"])}').lower())
        cards.append(
            f'<div class="book" data-s="{search}">{cov}<div class="bi">'
            f'<div class="bt">{esc(b.get("title") or b["id"])}</div>'
            f'<div class="ba">{esc(b.get("author") or "—")} · {b.get("pages",0)}p</div>'
            f'<div class="bid">{esc(b["id"])}</div>{badge}'
            f'<div class="tt">{topics}</div>{use}</div></div>')

    pend = "".join(f'<li>{esc(p.relative_to(ROOT))}</li>' for p in pending) or "<li class=ok>none — all books registered ✓</li>"
    dup = "".join(f'<li>{esc(a)} duplicates {esc(b)}</li>' for a, b in dupes) or "<li class=ok>none ✓</li>"

    doc = HTML.replace("{{N}}", str(len(books))).replace("{{NP}}", str(len(pending))) \
        .replace("{{ND}}", str(len(dupes))).replace("{{CARDS}}", "".join(cards)) \
        .replace("{{PEND}}", pend).replace("{{DUP}}", dup).replace("{{HUB}}", health_hub())
    (OUT / "index.html").write_text(doc, encoding="utf-8")
    print(f"  ✓ library dashboard → {(OUT/'index.html').relative_to(ROOT)} "
          f"({len(books)} books · {len(pending)} pending · {len(dupes)} dupes)")
    return 0


HTML = """<!doctype html><html><head><meta charset="utf-8"><title>Book Library</title><style>
 *{margin:0;padding:0;box-sizing:border-box;font-family:-apple-system,Segoe UI,Roboto,Arial,sans-serif}
 body{background:#0a0e16;color:#e8eef3;padding:28px 36px 80px}
 h1{font-size:26px} .sub{color:#8aa0b2;margin:6px 0 18px}
 #q{width:100%;max-width:560px;padding:13px 16px;border-radius:12px;border:1px solid #243140;background:#0e1420;color:#e8eef3;font-size:16px;margin-bottom:8px}
 .hint{color:#6f8196;font-size:13px;margin-bottom:22px}
 .grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(230px,1fr));gap:16px}
 .book{display:flex;gap:12px;background:#0e1420;border:1px solid #1b2533;border-radius:12px;padding:12px}
 .cov{width:64px;height:88px;object-fit:cover;border-radius:6px;background:#05080b;flex:0 0 auto}
 .cov.noc{display:flex;align-items:center;justify-content:center;font-size:30px}
 .bi{min-width:0} .bt{font-weight:700;font-size:14px;line-height:18px} .ba{color:#9fb3c8;font-size:12px;margin:3px 0}
 .bid{color:#5d7184;font-size:11px;font-family:monospace;margin-bottom:6px}
 .b{font-size:11px;padding:2px 8px;border-radius:10px} .b.ok{background:#0e2a18;color:#34d399} .b.warn{background:#2a210e;color:#ffd166}
 .tt{margin-top:6px} .t{display:inline-block;font-size:10px;background:#16202e;border:1px solid #243140;border-radius:8px;padding:1px 6px;margin:2px 2px 0 0;color:#7dd3fc}
 .use{display:block;margin-top:6px;font-size:11px;color:#a78bfa} a{text-decoration:none} code{background:#16202e;border:1px solid #243140;border-radius:5px;padding:1px 5px;font-size:12px;color:#ffd166}
 .sg{margin-top:5px;font-size:10px;color:#8aa0b2} .t.cand{color:#ffd166;border-color:#3a3110}
 .hub{display:grid;grid-template-columns:repeat(auto-fit,minmax(150px,1fr));gap:10px;margin:14px 0 12px}
 .hc{display:block;background:#0e1420;border:1px solid #1b2533;border-left:4px solid #34d399;border-radius:11px;padding:12px 14px}
 .hc.bad{border-left-color:#f87171} .hv{font-size:24px;font-weight:800;color:#34d399} .hc.bad .hv{color:#f87171}
 .hl{font-size:11px;color:#9fb3c8;margin-top:2px;text-transform:uppercase;letter-spacing:.5px}
 .hubnav{display:flex;flex-wrap:wrap;gap:14px;margin:0 0 22px;font-size:14px;font-weight:600} .hubnav a{color:#7dd3fc}
 h2{font-size:16px;margin:30px 0 10px;color:#cdd9e3} ul{margin-left:18px} li{font-size:13px;color:#cd99a0;line-height:20px} li.ok{color:#34d399}
 .count{color:#8aa0b2;font-weight:400;font-size:14px}
</style></head><body>
<h1>📚 Library Hub</h1>
<div class="sub">{{N}} registered · {{NP}} pending · {{ND}} duplicate(s)</div>
{{HUB}}
<input id="q" placeholder="Deep search — title, author, topics, AND chapter/section names inside the books (e.g. 'three-way handshake')" oninput="f()">
<div class="hint">Searches inside each book's table of contents + topics, not just the cover title — so a content term finds the books that cover it. For <b>page-precise full-text</b> across all books run <code>search_library.py "your query"</code> (FTS5). Drop new books into <b>pdf/</b> — they auto-register on the next build.</div>
<h2>Registered <span class="count">({{N}})</span></h2>
<div class="grid" id="g">{{CARDS}}</div>
<h2>⏳ Pending — in pdf/ but not registered <span class="count">({{NP}})</span></h2><ul>{{PEND}}</ul>
<h2>⊘ Duplicates <span class="count">({{ND}})</span></h2><ul>{{DUP}}</ul>
<script>
function f(){var v=document.getElementById('q').value.toLowerCase().split(/\\s+/).filter(Boolean);
 document.querySelectorAll('#g .book').forEach(function(b){var s=b.getAttribute('data-s');
  b.style.display=v.every(function(w){return s.indexOf(w)>-1})?'':'none';});}
</script></body></html>"""


if __name__ == "__main__":
    raise SystemExit(main())
