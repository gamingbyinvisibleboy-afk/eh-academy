#!/usr/bin/env python3
"""
objective_coverage.py — the deepest "never lost": is every LEARNING OBJECTIVE we
promised to teach actually built AND sourced from a book?

topic_coverage answers "does this topic have a book". This goes one level deeper:
every lesson in the outlines carries a `teaches:` objective. For each one it asks:
  • is the lesson BUILT (a data JSON exists)?
  • is its topic SOURCED (the topic has ≥1 book behind it)?

…and classifies the objective:
  ✅ covered            — built AND sourced (done, traceable)
  ⚠ built-unsourced     — built but its topic has no book (knowledge not traceable)
  📐 planned-sourced     — not built yet, but a book exists → ready to author
  ⛔ planned-unsourced    — not built AND no book → RESEARCH-BLOCKED (the real gap)

Reads outlines/*.outline.json (objectives + status) and library/knowledge.json
(lesson→topics, topic→books). Writes content-source/library/objectives.{html,json}
+ a CLI summary. Runs in build.sh (informational).

Usage: python3 scripts/authoring/objective_coverage.py
"""

import html
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUTLINES = ROOT / "content-source" / "outlines"
KNOW = ROOT / "content-source" / "library" / "knowledge.json"
OUT = ROOT / "content-source" / "library"

CATS = [("covered", "✅ Covered", "ok"),
        ("built_unsourced", "⚠ Built but unsourced", "warn"),
        ("planned_sourced", "📐 Planned · ready to author", "info"),
        ("planned_unsourced", "⛔ Planned · research-blocked (no book)", "gap")]


def esc(s):
    return html.escape(str(s or ""))


def analyze():
    know = json.loads(KNOW.read_text(encoding="utf-8")) if KNOW.exists() else {"lessons": {}, "topics": {}}
    klessons, ktopics = know.get("lessons", {}), know.get("topics", {})

    def sourced(topic_ids):
        return any(ktopics.get(t, {}).get("books") for t in topic_ids)

    rows = {k: [] for k, _, _ in CATS}
    for path in sorted(OUTLINES.glob("*.outline.json")):
        o = json.loads(path.read_text(encoding="utf-8"))
        course = o["course"]
        for sec in o["sections"]:
            for top in sec["topics"]:
                for les in top["lessons"]:
                    lid = les["id"]
                    topics = klessons.get(lid, {}).get("topics", [])
                    built = les.get("status") == "built"
                    is_src = sourced(topics)
                    cat = ("covered" if built and is_src else
                           "built_unsourced" if built else
                           "planned_sourced" if is_src else "planned_unsourced")
                    rows[cat].append({
                        "lesson": lid, "title": les.get("title") or lid,
                        "teaches": les.get("teaches") or "", "course": course,
                        "section": sec["id"], "topic_node": top["id"], "topics": topics,
                    })
    return rows


def main() -> int:
    rows = analyze()
    OUT.mkdir(parents=True, exist_ok=True)
    counts = {k: len(rows[k]) for k, _, _ in CATS}
    total = sum(counts.values()) or 1
    pct = round(100 * counts["covered"] / total, 1)
    (OUT / "objectives.json").write_text(
        json.dumps({"counts": counts, "total": total, "covered_pct": pct, "rows": rows},
                   indent=2, ensure_ascii=False), encoding="utf-8")

    sections = []
    for key, label, cls in CATS:
        items = rows[key]
        cards = "".join(
            f'<div class="card {cls}"><div class="ob">{esc(r["teaches"] or r["title"])}</div>'
            f'<div class="cid">{esc(r["lesson"])} · {esc(r["course"].replace("COURSE.",""))}'
            f' › {esc(r["section"])} › {esc(r["topic_node"])}</div>'
            f'<div class="tps">' + ("".join(f'<span class="t">{esc(t.replace("TOPIC.",""))}</span>'
                                            for t in r["topics"]) or '<span class="none">no topic</span>')
            + '</div></div>' for r in items)
        sections.append(f'<h2 class="{cls}">{label} <span class="count">({len(items)})</span></h2>'
                        f'<div class="grid">{cards or "<div class=empty>none</div>"}</div>')

    doc = (HTML.replace("{{PCT}}", str(pct)).replace("{{TOTAL}}", str(total))
           .replace("{{NC}}", str(counts["covered"])).replace("{{NB}}", str(counts["built_unsourced"]))
           .replace("{{NP}}", str(counts["planned_sourced"])).replace("{{NG}}", str(counts["planned_unsourced"]))
           .replace("{{SECTIONS}}", "".join(sections)))
    (OUT / "objectives.html").write_text(doc, encoding="utf-8")
    print(f"  ✓ objective coverage → {(OUT/'objectives.html').relative_to(ROOT)} "
          f"({counts['covered']}/{total} covered {pct}% · {counts['planned_unsourced']} research-blocked)")
    return 0


HTML = """<!doctype html><html><head><meta charset="utf-8"><title>Objective Coverage</title><style>
 *{margin:0;padding:0;box-sizing:border-box;font-family:-apple-system,Segoe UI,Roboto,Arial,sans-serif}
 body{background:#0a0e16;color:#e8eef3;padding:28px 36px 90px} a{color:#7dd3fc}
 h1{font-size:26px} .sub{color:#8aa0b2;margin:6px 0 18px}
 h2{font-size:17px;margin:26px 0 11px;color:#cdd9e3} h2.ok{color:#34d399} h2.warn{color:#ffd166} h2.info{color:#7dd3fc} h2.gap{color:#f87171}
 .grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(300px,1fr));gap:13px}
 .card{background:#0e1420;border:1px solid #1b2533;border-left:4px solid #34d399;border-radius:11px;padding:12px}
 .card.warn{border-left-color:#ffd166} .card.info{border-left-color:#7dd3fc} .card.gap{border-left-color:#f87171}
 .ob{font-weight:600;font-size:14px;line-height:19px} .cid{color:#5d7184;font-size:11px;font-family:monospace;margin:4px 0 7px}
 .tps{display:flex;flex-wrap:wrap;gap:4px} .t{font-size:10px;background:#16202e;border:1px solid #243140;border-radius:8px;padding:1px 6px;color:#a78bfa}
 .none{font-size:10px;color:#f87171} .empty{color:#5d7184;font-size:13px} .count{color:#8aa0b2;font-weight:400;font-size:14px}
 .bar{height:12px;background:#16202e;border-radius:7px;overflow:hidden;max-width:560px;margin:4px 0 2px}
 .bar>i{display:block;height:100%;background:#34d399}
</style></head><body>
<h1>🎓 Objective Coverage</h1>
<div class="sub">Every <code>teaches:</code> objective — is it built AND sourced? · <a href="index.html">← library</a> · <a href="knowledge.html">knowledge</a> · <a href="coverage.html">topics</a></div>
<div class="bar"><i style="width:{{PCT}}%"></i></div>
<div class="sub"><b>{{NC}}/{{TOTAL}}</b> objectives covered ({{PCT}}%) · {{NB}} built-unsourced · {{NP}} ready-to-author · <b style="color:#f87171">{{NG}} research-blocked</b></div>
{{SECTIONS}}
</body></html>"""


if __name__ == "__main__":
    raise SystemExit(main())
