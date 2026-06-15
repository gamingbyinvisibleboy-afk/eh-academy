#!/usr/bin/env python3
"""work_board.py — render the WORK STATE BOARD from state.json.

Mirrors memory_index.py + memory_graph.py: rewrites the §12 AUTO:STATEBOARD block in
the hub and emits memory/state-board.html. Resume/blocker notes are shown first so a
new chat reads exactly where to continue.
"""
import json, os, html

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
MEM = os.path.join(ROOT, "memory")
STATE = os.path.join(MEM, "state.json")
HUB = os.path.join(MEM, "PROJECT_MEMORY.md")
OUT_HTML = os.path.join(MEM, "state-board.html")
START, END = "<!-- AUTO:STATEBOARD:START -->", "<!-- AUTO:STATEBOARD:END -->"

ORDER = ["in_progress", "paused", "blocked", "planned", "review", "done", "dropped"]
ICON = {"planned": "📋", "in_progress": "▶", "paused": "⏸", "blocked": "⛔",
        "review": "👀", "done": "✅", "dropped": "🗑"}
COLOR = {"in_progress": "#4FC3F7", "paused": "#FFB74D", "blocked": "#E57373",
         "planned": "#BA68C8", "review": "#9CCC65", "done": "#66BB6A", "dropped": "#90A4AE"}


def groups(items):
    return [(st, [i for i in items if i.get("state") == st]) for st in ORDER
            if any(i.get("state") == st for i in items)]


def md_block(items):
    lines = [START, f"*Auto-generated from state.json — {len(items)} work item(s). Do not edit by hand.*", ""]
    for st, group in groups(items):
        lines.append(f"### {ICON[st]} {st.replace('_',' ').title()} ({len(group)})")
        for it in group:
            lines.append(f"- **{it['title']}** · `{it['id']}` → [{it['node']}](#) ")
            if it.get("resume", "").strip():
                lines.append(f"  - ↻ **resume:** {it['resume']}")
            if it.get("blocker", "").strip():
                lines.append(f"  - ⛔ **blocker:** {it['blocker']}")
        lines.append("")
    lines.append(END)
    return "\n".join(lines)


def html_page(items):
    cards = []
    for st, group in groups(items):
        col = COLOR.get(st, "#90A4AE")
        cards.append(f'<h2 style="color:{col}">{ICON[st]} {st.replace("_"," ").title()} · {len(group)}</h2><div class="grid">')
        for it in group:
            note = ""
            if it.get("resume", "").strip():
                note += f'<div class="note">↻ resume: {html.escape(it["resume"])}</div>'
            if it.get("blocker", "").strip():
                note += f'<div class="note blk">⛔ blocker: {html.escape(it["blocker"])}</div>'
            cards.append(f'''<div class="card" style="border-left:3px solid {col}">
  <div class="ct">{html.escape(it["title"])}</div>
  <div class="cid">{html.escape(it["id"])} · {html.escape(it["node"])}</div>{note}
</div>''')
        cards.append("</div>")
    return f'''<!doctype html><meta charset="utf-8"><title>Work State Board — EH Academy</title>
<style>
 body{{background:#0e1116;color:#d6deeb;font:15px/1.5 system-ui,sans-serif;margin:0;padding:28px 36px}}
 h1{{margin:0 0 4px}} .sub{{color:#8b97a7;margin-bottom:20px}}
 h2{{margin:26px 0 10px;border-bottom:1px solid #222a35;padding-bottom:4px}}
 .grid{{display:grid;grid-template-columns:repeat(auto-fill,minmax(330px,1fr));gap:14px}}
 .card{{background:#151b24;border-radius:10px;padding:12px 14px}}
 .ct{{font-weight:600}} .cid{{font:11px ui-monospace,monospace;color:#7e8aa0;margin-top:2px}}
 .note{{margin-top:8px;font-size:13px;color:#bcd;background:#0e141b;padding:6px 9px;border-radius:6px}}
 .note.blk{{color:#f3b0b0}}
</style>
<h1>🗂 Work State Board</h1>
<div class="sub">{len(items)} item(s) — to resume, read the ↻ note. Generated from state.json.</div>
{''.join(cards)}
'''


def main():
    items = json.load(open(STATE)).get("items", [])
    # hub §12
    text = open(HUB).read()
    if START in text and END in text:
        text = text[:text.index(START)] + md_block(items) + text[text.index(END) + len(END):]
        open(HUB, "w").write(text)
        print("  work state board refreshed in PROJECT_MEMORY.md §12")
    else:
        print("  (hub has no AUTO:STATEBOARD markers — skipped)")
    open(OUT_HTML, "w").write(html_page(items))
    print(f"  work board page → {os.path.relpath(OUT_HTML, ROOT)} ({len(items)} items)")


if __name__ == "__main__":
    main()
