#!/usr/bin/env python3
"""
render.py — produce the in-app-style preview fragment for one entry.

Previews are HTML fragments embedded directly into each portal page inside
a phone frame. This is the Approach-B "mock renderer" with the rasterization
step skipped by default: embedding HTML scales to tens of thousands of
entries with zero per-image cost. The optional PNG path (rasterize.py)
screenshots these same fragments when static image files are wanted.

Each renderer reflects the *real* appearance: legacy lessons embed their
actual shipped HTML asset; blocks render with their real content params.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
from common import esc, ROOT

# Block type → accent colour (matches the app's block palette).
BLOCK_COLORS = {
    'Why': '#8892B0', 'Concept': '#00BFFF', 'Theory': '#BD93F9', 'Usage': '#4ECDC4',
    'Example': '#FFD700', 'RealWorld': '#FF9F43', 'Warning': '#FF4444', 'Tip': '#00FF88',
    'Hint': '#FF6B35', 'Output': '#00BFFF', 'Solution': '#00FF88', 'Summary': '#FFD700',
    'CommandInput': '#FF6B6B', 'TextQuestion': '#FF9F43', 'MultipleChoice': '#BD93F9',
    'Challenge': '#FF4444', 'Assessment': '#FF6B6B',
}


def _phone(inner, title=''):
    return f'''<div class="phone">
  <div class="phone-notch"></div>
  <div class="phone-screen">{inner}</div>
</div>'''


def _kids(entry, registry):
    """Children of `entry`. Uses the precomputed map render_all attaches
    (O(1) lookup); falls back to a scan if called standalone (O(n))."""
    cmap = registry.get('_childrenById')
    if cmap is not None:
        return cmap.get(entry['id'], [])
    return [e for e in registry['entries'] if e['parentId'] == entry['id']]


def _children_list(entry, registry, label):
    kids = _kids(entry, registry)
    rows = ''.join(
        f'<div class="pv-row" data-eid="{esc(k["id"])}">'
        f'<span class="pv-dot" style="background:{_color(k)}"></span>'
        f'<span class="pv-row-t">{esc(k["name"])}</span></div>'
        for k in kids[:12])
    more = f'<div class="pv-more">+{len(kids) - 12} more</div>' if len(kids) > 12 else ''
    head = f'<div class="pv-head">{esc(entry["name"])}</div><div class="pv-sub">{esc(label)}</div>'
    return _phone(f'{head}<div class="pv-list">{rows}{more}</div>')


def _color(entry):
    return BLOCK_COLORS.get(entry.get('metadata', {}).get('blockType', ''), '#233554')


def render(entry, registry):
    t = entry['type']
    meta = entry.get('metadata', {})

    if t in ('SECTION', 'APP', 'MODULE') and entry['parentId'] is None:
        return _children_list(entry, registry, 'Container')

    if t == 'COURSE':
        gen = meta.get('generation', '')
        icon = meta.get('icon', '📦')
        head = (f'<div class="pv-course-icon">{esc(icon)}</div>'
                f'<div class="pv-head">{esc(entry["name"])}</div>'
                f'<div class="pv-sub">{esc(meta.get("lessonCount", "0"))} lessons · {esc(gen)}</div>')
        kids = _kids(entry, registry)[:8]
        rows = ''.join(f'<div class="pv-card" data-eid="{esc(k["id"])}">{esc(k["name"])}</div>'
                       for k in kids)
        return _phone(f'{head}<div class="pv-cards">{rows}</div>')

    if t == 'LESSON':
        if meta.get('generation') == 'legacy' and meta.get('htmlAsset'):
            asset = ROOT / meta['htmlAsset']
            if asset.exists():
                # Real shipped lesson HTML, scaled into the phone frame.
                rel_src = '../' * 0  # iframe uses absolute file path at view time
                return (f'<div class="phone"><div class="phone-notch"></div>'
                        f'<iframe class="phone-screen" loading="lazy" '
                        f'src="ASSET::{esc(meta["htmlAsset"])}"></iframe></div>')
        return _children_list(entry, registry, 'Lesson · blocks')

    if t == 'BLOCK':
        return _render_block(entry, registry)

    if t == 'SUB_COMPONENT':
        field = meta.get('field', 'content')
        return _phone(
            f'<div class="pv-head">{esc(field)}</div>'
            f'<div class="pv-content">{esc(entry.get("description", ""))}</div>',
        )

    if t == 'SCREEN':
        return _children_list(entry, registry, 'Screen · components')

    if t == 'FEATURE':
        return _phone(
            f'<div class="pv-head">⚙ {esc(entry["name"])}</div>'
            f'<div class="pv-content">{esc(entry.get("description", ""))}</div>')

    if t == 'COMPONENT':
        bt = meta.get('blockType') or meta.get('componentType', '')
        return _phone(
            f'<div class="pv-head">{esc(entry["name"])}</div>'
            f'<div class="pv-sub">{esc(bt)}</div>'
            f'<div class="pv-content">{esc(entry.get("description", ""))}</div>')

    return _children_list(entry, registry, t.title())


def _render_block(entry, registry):
    bt = entry.get('metadata', {}).get('blockType', '')
    accent = BLOCK_COLORS.get(bt, '#00FF88')
    pieces = _kids(entry, registry)
    body = ''
    for p in pieces[:6]:
        field = p.get('metadata', {}).get('field', '')
        body += (f'<div class="pv-field" data-eid="{esc(p["id"])}">'
                 f'<span class="pv-field-k">{esc(field)}</span>'
                 f'<span class="pv-field-v">{esc(p.get("description", "")[:160])}</span></div>')
    return _phone(
        f'<div class="pv-block-tag" style="background:{accent}1A;color:{accent};'
        f'border-color:{accent}">{esc(bt)}</div>'
        f'<div class="pv-head">{esc(entry["name"])}</div>'
        f'<div class="pv-block-body">{body}</div>')
