#!/usr/bin/env python3
"""
generate_pages.py — one two-section HTML page per entry, plus the home page.

Layout per page (PART 7 of the plan):
  ┌ breadcrumb · back/home/forward ─────────────────┐
  │  PREVIEW (phone frame)  │  METADATA + children   │
  └─────────────────────────┴────────────────────────┘

All pages live in generated-portal/pages/<slug>.html so relative links
(assets, search, css) share one depth.
"""

import sys
import json
import shutil
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
sys.path.insert(0, str(Path(__file__).resolve().parent))
from common import esc, slug
import assets

# pages live in generated-portal/pages/, so repo root is two levels up.
ASSET_PREFIX = '../../'


def _resolve_assets(html):
    return html.replace('ASSET::', ASSET_PREFIX)


def run(registry, out_dir):
    out_dir = Path(out_dir)
    pages_dir = out_dir / 'pages'
    # Clear stale pages so deleted/renamed objects leave no orphan files.
    if pages_dir.exists():
        shutil.rmtree(pages_dir)
    pages_dir.mkdir(parents=True, exist_ok=True)

    (out_dir / 'portal.css').write_text(assets.CSS, encoding='utf-8')
    (out_dir / 'portal.js').write_text(assets.JS, encoding='utf-8')

    entries = registry['entries']
    by_id = {e['id']: e for e in entries}
    children = {}
    for e in entries:
        children.setdefault(e['parentId'], []).append(e)

    previews = json.loads((out_dir / 'previews.json').read_text(encoding='utf-8'))
    png_dir = out_dir / 'previews'

    # ── interaction graph (Phase 2): forward + reverse edges ─────────────────
    # Sources: registry metadata `opens` / `navigatesTo` (comma-joined) and the
    # capture sidecar's per-node `opens` (Modifier.opensId — covers leaves).
    layouts = {e['id']: _load_layout(png_dir, e['id']) for e in entries}

    # ── measure mode: group every captured node under the PNG it lives in ────
    # rootId + rel give each node's absolute bounds in root pixels; the page
    # inlines its group so portal.js can hover-inspect / drag-measure / click.
    measure = {}
    for e in entries:
        lay = layouts.get(e['id'])
        if not lay or lay.get('source') != 'compose':
            continue
        rid, r = lay.get('rootId'), lay.get('rel')
        if not rid or not r:
            continue
        measure.setdefault(rid, []).append({
            'id': e['id'], 'slug': slug(e['id']), 'name': e['name'],
            'x': r['x'], 'y': r['y'], 'w': r['width'], 'h': r['height'],
        })
    fwd, rev = {}, {}
    for e in entries:
        targets = []
        meta = e.get('metadata', {})
        for key in ('opens', 'navigatesTo'):
            v = meta.get(key, '')
            targets += [t.strip() for t in v.split(',') if t.strip()]
        lay = layouts.get(e['id'])
        if lay and lay.get('opens'):
            targets.append(lay['opens'])
        uniq = list(dict.fromkeys(targets))
        if uniq:
            fwd[e['id']] = uniq
            for t in uniq:
                rev.setdefault(t, []).append(e['id'])

    for e in entries:
        layout = layouts.get(e['id'])
        has_png = (png_dir / f'{e["id"]}.png').exists()
        html = _page(e, by_id, children, previews.get(e['id'], ''), layout, has_png,
                     fwd=fwd, rev=rev, measure=measure)
        (pages_dir / f'{slug(e["id"])}.html').write_text(html, encoding='utf-8')

    cov = None
    cov_f = out_dir / 'coverage.json'
    if cov_f.exists():
        try:
            cov = json.loads(cov_f.read_text(encoding='utf-8'))
            (out_dir / 'coverage.html').write_text(_coverage_page(cov, by_id), encoding='utf-8')
        except (json.JSONDecodeError, OSError):
            cov = None

    (out_dir / 'index.html').write_text(_home(registry, children, cov), encoding='utf-8')
    return len(entries)


def _coverage_page(cov, by_id):
    """Standalone page: which registered UI elements are real Compose vs mock."""
    def row(eid, real):
        e = by_id.get(eid, {})
        nm = esc(e.get('name', eid))
        chip = ('<span class="srcchip srcreal">✓ REAL</span>' if real
                else '<span class="srcchip srcapprox">≈ mock</span>')
        return (f'<a href="pages/{slug(eid)}.html"><span class="kt">{chip}</span>'
                f'<span class="kn">{nm}</span><span class="kid-id">{esc(eid)}</span></a>')
    pct = cov['percent']
    bar = (f'<div class="covbar"><div class="covfill" style="width:{pct}%"></div></div>'
           f'<div class="covpct">{cov["covered"]} / {cov["total"]} UI elements show '
           f'REAL Compose layout — {pct}%</div>')
    uncovered = ''.join(row(i, False) for i in cov['uncoveredIds'])
    covered = ''.join(row(i, True) for i in cov['coveredIds'])
    body = f'''
<div class="navbtns"><a href="index.html">⌂ Home</a></div>
<div id="main" style="grid-template-columns:1fr">
  <div class="panel"><h2>UI Capture Coverage</h2>{bar}</div>
  <div class="panel"><h2>Still on HTML mock — needs a capture ({cov['uncovered']})</h2>
    <div class="kids">{uncovered or '<div class="pv-more">none — 100% covered 🎉</div>'}</div></div>
  <div class="panel"><h2>Real Compose layout ({cov['covered']})</h2>
    <div class="kids">{covered}</div></div>
</div>'''
    html = _shell('Capture Coverage', body)
    return (html.replace('href="../portal.css"', 'href="portal.css"')
                .replace('src="../portal.js"', 'src="portal.js"')
                .replace('src="../search_index.js"', 'src="search_index.js"')
                .replace('"../search_index.json"', '"search_index.json"')
                .replace('const SEARCH_URL="search_index.json",PAGES=""',
                         'const SEARCH_URL="search_index.json",PAGES="pages/"'))


def _crumbs(entry, by_id):
    chain, cur = [], entry
    seen = set()
    while cur and cur['id'] not in seen:
        seen.add(cur['id'])
        chain.append(cur)
        cur = by_id.get(cur['parentId'])
    chain.reverse()
    parts = ['<a href="../index.html">Home</a>']
    for c in chain:
        parts.append('<span class="sep">›</span>'
                     f'<a href="{slug(c["id"])}.html">{esc(c["name"])}</a>')
    return ''.join(parts)


def _shell(title, body, search_rel='../search_index.json', pages_rel=''):
    return f'''<!DOCTYPE html><html lang="en"><head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>{esc(title)} — Platform Portal</title>
<link rel="stylesheet" href="../portal.css">
</head><body>
<div id="hdr">
  <span class="logo">⬡ PORTAL</span>
  <div id="search"><input id="q" placeholder="Search any ID, name, tag, content…" autocomplete="off">
  <div id="results"></div></div>
</div>
{body}
<div class="foot">Auto-generated by tools/portal-generator · do not edit by hand · rebuild with ./scripts/build.sh</div>
<script>const SEARCH_URL="{search_rel}",PAGES="{pages_rel}";</script>
<script src="../search_index.js"></script>
<script src="../portal.js"></script>
</body></html>'''


def _load_layout(png_dir, eid):
    f = png_dir / f'{eid}.layout.json'
    if not f.exists():
        return None
    try:
        return json.loads(f.read_text(encoding='utf-8'))
    except (json.JSONDecodeError, OSError):
        return None


def _layout_rows(layout):
    """Layout sidecar → metadata-panel rows (Dimensions / Padding / children)."""
    if not layout:
        return []
    p, m = layout.get('padding', {}), layout.get('margin', {})
    pos = layout.get('position', {})
    is_compose = layout.get('source') == 'compose'
    src = ('<span class="srcchip srcreal">✓ REAL COMPOSE LAYOUT</span>' if is_compose
           else '<span class="srcchip srcapprox">≈ approximated (HTML mock)</span>')
    rows = [
        f'<div class="kv"><div class="k">Layout source</div><div class="v">{src}</div></div>',
        f'<div class="kv"><div class="k">Dimensions</div>'
        f'<div class="v">{layout.get("width", 0)} × {layout.get("height", 0)}</div></div>',
        f'<div class="kv"><div class="k">Padding</div>'
        f'<div class="v">{p.get("top", 0)} {p.get("right", 0)} {p.get("bottom", 0)} {p.get("left", 0)}</div></div>',
        f'<div class="kv"><div class="k">Margin</div>'
        f'<div class="v">{m.get("top", 0)} {m.get("bottom", 0)}</div></div>',
        f'<div class="kv"><div class="k">Position</div>'
        f'<div class="v">x:{pos.get("x", 0)} y:{pos.get("y", 0)}</div></div>',
    ]
    kids = layout.get('children', [])
    if kids:
        items = ''.join(
            f'<div class="lay-kid"><span class="lay-kid-id">{esc(k["id"])}</span>'
            f'<span class="lay-kid-box">{k["x"]},{k["y"]} · {k["width"]}×{k["height"]}</span></div>'
            for k in kids)
        rows.append(f'<div class="kv"><div class="k">Children positions '
                    f'({len(kids)}) · visible in preview</div>'
                    f'<div class="v lay-kids">{items}</div></div>')
    return rows


def _measure_blob(entry, layout, has_png, measure):
    """Inline JSON for measure/inspect mode — only on real-Compose previews."""
    if not layout or layout.get('source') != 'compose' or not measure:
        return ''
    if has_png:
        mroot, rw, rh = entry['id'], layout.get('width'), layout.get('height')
    elif layout.get('rootId') and layout.get('rel') and layout.get('rootWidth'):
        mroot, rw, rh = layout['rootId'], layout['rootWidth'], layout['rootHeight']
    else:
        return ''
    nodes = measure.get(mroot)
    if not nodes or not rw or not rh:
        return ''
    blob = json.dumps({'rootW': rw, 'rootH': rh, 'self': entry['id'],
                       'nodes': nodes}, separators=(',', ':'))
    return f'<script>window.MEASURE={blob.replace("</", "<\\/")};</script>'


def _page(entry, by_id, children, preview_html, layout=None, has_png=False,
          fwd=None, rev=None, measure=None):
    kids = children.get(entry['id'], [])
    parent = by_id.get(entry['parentId'])
    outs = (fwd or {}).get(entry['id'], [])
    ins = (rev or {}).get(entry['id'], [])

    # The forward walk continues into what this node OPENS first (a switcher card
    # → its course, a button → its screen), then into its structural children —
    # so drilling never dead-ends at a link boundary. "Continue →" follows that.
    open_targets = [by_id[t] for t in outs if t in by_id]
    forward_first = open_targets[0] if open_targets else (kids[0] if kids else None)

    nav = ['<div class="navbtns">']
    if parent:
        nav.append(f'<a href="{slug(parent["id"])}.html">← Back ({esc(parent["name"])})</a>')
    nav.append('<a href="../index.html">⌂ Home</a>')
    if forward_first:
        nav.append(f'<a href="{slug(forward_first["id"])}.html">Continue →</a>')
    nav.append('</div>')

    meta = entry.get('metadata', {})
    md = [f'<div class="kv"><div class="k">Stable ID</div><div class="v id">{esc(entry["id"])}</div></div>']
    typv = f'<span class="typechip">{esc(entry["type"])}</span>'
    if entry.get('isDevOnly'):
        typv += ' <span class="typechip devchip">DEV ONLY</span>'
    md.append(f'<div class="kv"><div class="k">Type</div><div class="v">{typv}</div></div>')
    if parent:
        md.append(f'<div class="kv"><div class="k">Parent</div>'
                  f'<div class="v"><a href="{slug(parent["id"])}.html">{esc(parent["id"])}</a></div></div>')
    if entry.get('description'):
        md.append(f'<div class="kv"><div class="k">Description</div>'
                  f'<div class="v">{esc(entry["description"])}</div></div>')
    if entry.get('sourceFile'):
        md.append(f'<div class="kv"><div class="k">Source</div>'
                  f'<div class="v">{esc(entry["sourceFile"])}</div></div>')
    if entry.get('tags'):
        tags = ''.join(f'<span class="tag">{esc(t)}</span>' for t in entry['tags'] if t)
        md.append(f'<div class="kv"><div class="k">Tags</div><div class="v tagrow">{tags}</div></div>')
    # Book citation (block 'source' / lesson 'sources') → a distinct, traceable row.
    if meta.get('source'):
        md.append(f'<div class="kv"><div class="k">📖 Source</div>'
                  f'<div class="v cite">{esc(meta["source"])}</div></div>')
    if meta.get('sources'):
        rows = ''.join(f'<div class="cite">📖 {esc(s.strip())}</div>' for s in meta['sources'].split(' ; ') if s.strip())
        md.append(f'<div class="kv"><div class="k">Sources</div><div class="v">{rows}</div></div>')
    for k, v in meta.items():
        if k in ('htmlAsset', 'selector', 'opens', 'navigatesTo', 'source', 'sources'):
            continue  # opens/navigatesTo render as the Interaction-flow panel; source(s) rendered above
        md.append(f'<div class="kv"><div class="k">{esc(k)}</div><div class="v">{esc(v)}</div></div>')
    md.extend(_layout_rows(layout))

    # ── ONE forward walk: "opens" targets FIRST (↪), then structural children.
    # This is the key fix: drilling a switcher card now continues straight into
    # its course → modules → lessons → content, never dead-ending at the card.
    fwd_rows = ''
    for t in outs:
        te = by_id.get(t)
        if te:
            fwd_rows += (f'<a href="{slug(t)}.html"><span class="kt flowchip">↪ opens</span>'
                         f'<span class="kn">{esc(te["name"])}</span>'
                         f'<span class="kid-id">{esc(t)}</span></a>')
        else:
            fwd_rows += (f'<a><span class="kt flowchip flowdead">⚠ missing target</span>'
                         f'<span class="kn">{esc(t)}</span></a>')
    for k in kids:
        fwd_rows += (f'<a href="{slug(k["id"])}.html"><span class="kt">{esc(k["type"])}</span>'
                     f'<span class="kn">{esc(k["name"])}</span>'
                     f'<span class="kid-id">{esc(k["id"])}</span></a>')
    kid_html = ''
    if fwd_rows:
        n = len(open_targets) + len(kids)
        kid_html = (f'<div class="panel" style="margin-top:18px">'
                    f'<h2>Continue → walk the path ({n})</h2>'
                    f'<div class="kids">{fwd_rows}</div></div>')

    # ── Reverse references: the places you can reach this node FROM. ──────────
    flow_html = ''
    if ins:
        rows = ''
        for s in ins:
            se = by_id.get(s)
            if se:
                rows += (f'<a href="{slug(s)}.html"><span class="kt flowchip flowin">⟵ reached from</span>'
                         f'<span class="kn">{esc(se["name"])}</span>'
                         f'<span class="kid-id">{esc(s)}</span></a>')
        if rows:
            flow_html = (f'<div class="panel" style="margin-top:18px"><h2>⟵ Reached from '
                         f'({len(ins)})</h2><div class="kids">{rows}</div></div>')

    # Preview precedence:
    #   1. own PNG (real Compose render or chromium mock)
    #   2. sub-element with no own PNG → its tagged ancestor's PNG, with this
    #      element highlighted at its real bounds (rootId + rel from capture)
    #   3. HTML mock fragment
    rootid = (layout or {}).get('rootId')
    rel = (layout or {}).get('rel')
    if has_png:
        preview = (f'<a href="../previews/{esc(entry["id"])}.png" target="_blank">'
                   f'<img class="shot" src="../previews/{esc(entry["id"])}.png" '
                   f'alt="{esc(entry["id"])}" loading="lazy"></a>')
    elif rootid and rel and layout.get('rootWidth'):
        rw, rh = layout['rootWidth'], layout['rootHeight']
        lx = 100 * rel['x'] / rw if rw else 0
        ly = 100 * rel['y'] / rh if rh else 0
        lw = 100 * rel['width'] / rw if rw else 0
        lh = 100 * rel['height'] / rh if rh else 0
        preview = (
            f'<div class="hl-wrap"><img class="shot" src="../previews/{esc(rootid)}.png" '
            f'alt="{esc(rootid)}" loading="lazy">'
            f'<div class="hl-box" style="left:{lx:.2f}%;top:{ly:.2f}%;'
            f'width:{lw:.2f}%;height:{lh:.2f}%"></div></div>'
            f'<div class="hl-cap">highlighted inside <a href="{slug(rootid)}.html">{esc(rootid)}</a></div>')
    else:
        preview = _resolve_assets(preview_html)

    body = f'''
<div class="crumb">{_crumbs(entry, by_id)}</div>
{''.join(nav)}
<div class="page-head">
  <h1 class="page-title">{esc(entry["name"])}</h1>
  <div class="page-id">{esc(entry["id"])}</div>
</div>
<div id="main">
  <div class="panel"><h2>Preview</h2>
    <div class="preview-wrap">{preview}</div>
  </div>
  <div>
    <div class="panel"><h2>Metadata</h2>{''.join(md)}</div>
    {kid_html}
    {flow_html}
  </div>
</div>
{_measure_blob(entry, layout, has_png, measure)}'''
    return _shell(entry['name'], body)


def _home(registry, children, cov=None):
    s = registry['stats']
    roots = [e for e in registry['entries'] if e['parentId'] is None]
    stat_cards = ''.join(
        f'<div class="stat"><div class="n">{s.get(k, 0)}</div><div class="l">{lbl}</div></div>'
        for k, lbl in [('courses', 'Courses'), ('lessons', 'Lessons'), ('blocks', 'Blocks'),
                       ('blockTypes', 'Block Types'), ('features', 'Features'),
                       ('screens', 'Screens'), ('uiComponents', 'UI Components'),
                       ('totalEntries', 'Total Objects')])
    root_rows = ''.join(
        f'<a href="pages/{slug(r["id"])}.html"><span class="kt">{esc(r["type"])}</span>'
        f'<span class="kn">{esc(r["name"])}</span>'
        f'<span class="kid-id">{len(children.get(r["id"], []))} children</span></a>'
        for r in roots)
    cov_panel = ''
    if cov:
        cov_panel = (
            f'<div class="panel"><h2>UI Capture Coverage</h2>'
            f'<div class="covbar"><div class="covfill" style="width:{cov["percent"]}%"></div></div>'
            f'<div class="covpct">{cov["covered"]} / {cov["total"]} UI elements show '
            f'REAL Compose layout — {cov["percent"]}% '
            f'· <a href="coverage.html">view coverage report →</a></div></div>')
    body = f'''
<div class="navbtns"><span style="color:#8892B0;font-size:12px;padding:5px 0">
Drill into any container below, or search above. Generated {esc(registry["generatedAt"])}.</span></div>
<div id="main" style="grid-template-columns:1fr">
  <div class="panel"><h2>Platform at a glance</h2><div class="stats">{stat_cards}</div></div>
  {cov_panel}
  <div class="panel"><h2>Top-level containers</h2><div class="kids">{root_rows}</div></div>
</div>'''
    # home sits at portal root, so its asset/search paths differ by one level
    html = _shell('Platform Portal', body)
    return (html.replace('href="../portal.css"', 'href="portal.css"')
                .replace('src="../portal.js"', 'src="portal.js"')
                .replace('src="../search_index.js"', 'src="search_index.js"')
                .replace('"../search_index.json"', '"search_index.json"')
                .replace('const SEARCH_URL="search_index.json",PAGES=""',
                         'const SEARCH_URL="search_index.json",PAGES="pages/"'))
