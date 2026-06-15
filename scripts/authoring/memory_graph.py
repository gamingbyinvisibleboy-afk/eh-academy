#!/usr/bin/env python3
"""memory_graph.py — render the memory net as one browsable HTML page.

Reads registry.json and writes memory/memory-map.html: every node as a card grouped
by type, with clickable links to what it connects to (→) and what references it (⟵),
plus the files it covers. The visual companion to the §11 MEMORY MAP table.
"""
import json, os, html

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
MEM = os.path.join(ROOT, "memory")
REG = os.path.join(MEM, "registry.json")
OUT = os.path.join(MEM, "memory-map.html")

TYPE_ORDER = ["system", "feature", "course", "topic", "content", "env", "reference"]
TYPE_COLOR = {"system": "#4FC3F7", "feature": "#81C784", "course": "#FFB74D",
              "topic": "#BA68C8", "content": "#F06292", "env": "#A1887F", "reference": "#90A4AE"}


def anchor(i):
    return "n-" + i.replace(".", "-").lower()


def main():
    reg = json.load(open(REG))
    nodes = reg.get("nodes", [])
    by_id = {n["id"]: n for n in nodes}
    backlinks = {n["id"]: [] for n in nodes}
    for n in nodes:
        for l in n.get("links", []):
            if l in backlinks:
                backlinks[l].append(n["id"])

    def chip(i):
        if i in by_id:
            return f'<a class="chip" href="#{anchor(i)}">{html.escape(by_id[i]["title"][:34])}</a>'
        return f'<span class="chip dead">{html.escape(i)} (missing)</span>'

    cards = []
    for t in TYPE_ORDER:
        group = [n for n in nodes if n.get("type") == t]
        if not group:
            continue
        col = TYPE_COLOR.get(t, "#90A4AE")
        cards.append(f'<h2 style="color:{col}">{t} · {len(group)}</h2><div class="grid">')
        for n in sorted(group, key=lambda x: x["id"]):
            outs = "".join(chip(l) for l in n.get("links", [])) or '<span class="dim">—</span>'
            backs = "".join(chip(b) for b in sorted(backlinks[n["id"]])) or '<span class="dim">—</span>'
            covers = "".join(f'<code>{html.escape(c)}</code>' for c in n.get("covers", [])) or '<span class="dim">—</span>'
            cards.append(f'''<div class="card" id="{anchor(n["id"])}" style="border-left:3px solid {col}">
  <div class="cid">{html.escape(n["id"])}</div>
  <div class="ctitle">{html.escape(n["title"])}</div>
  <a class="file" href="{html.escape(n["file"])}">{html.escape(n["file"])}</a>
  <div class="row"><span class="lbl">covers</span>{covers}</div>
  <div class="row"><span class="lbl">→ links</span>{outs}</div>
  <div class="row"><span class="lbl">⟵ used by</span>{backs}</div>
</div>''')
        cards.append("</div>")

    nlinks = sum(len(n.get("links", [])) for n in nodes)
    page = f'''<!doctype html><meta charset="utf-8"><title>Memory Map — EH Academy</title>
<style>
 body{{background:#0e1116;color:#d6deeb;font:15px/1.5 system-ui,sans-serif;margin:0;padding:28px 36px}}
 h1{{margin:0 0 4px}} .sub{{color:#8b97a7;margin-bottom:22px}}
 h2{{margin:30px 0 10px;border-bottom:1px solid #222a35;padding-bottom:4px;text-transform:capitalize}}
 .grid{{display:grid;grid-template-columns:repeat(auto-fill,minmax(330px,1fr));gap:14px}}
 .card{{background:#151b24;border-radius:10px;padding:12px 14px}}
 .cid{{font:12px ui-monospace,monospace;color:#7e8aa0}} .ctitle{{font-weight:600;margin:2px 0 6px}}
 .file{{font:12px ui-monospace,monospace;color:#4FC3F7;text-decoration:none}} .file:hover{{text-decoration:underline}}
 .row{{margin-top:8px;font-size:13px}} .lbl{{display:inline-block;min-width:74px;color:#8b97a7}}
 code{{background:#0e141b;padding:1px 5px;border-radius:4px;font-size:11px;margin:2px 3px 0 0;display:inline-block;color:#b6c2d6}}
 .chip{{display:inline-block;background:#1d2632;color:#cfe;padding:2px 8px;border-radius:12px;font-size:12px;margin:2px 4px 0 0;text-decoration:none}}
 .chip:hover{{background:#27384a}} .chip.dead{{background:#3a1d1d;color:#f99}} .dim{{color:#56607a}}
</style>
<h1>🧠 Memory Map</h1>
<div class="sub">{len(nodes)} nodes · {nlinks} links · generated from registry.json — the browsable view of the §11 MEMORY MAP. Click a chip to jump.</div>
{''.join(cards)}
'''
    with open(OUT, "w") as f:
        f.write(page)
    print(f"  memory map page → {os.path.relpath(OUT, ROOT)} ({len(nodes)} nodes)")


if __name__ == "__main__":
    main()
