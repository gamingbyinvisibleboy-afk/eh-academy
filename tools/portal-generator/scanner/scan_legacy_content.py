#!/usr/bin/env python3
"""
scan_legacy_content.py — extract content pieces from legacy lesson HTML.

One job: open a legacy lesson's shipped HTML asset and give every content
element a stable ID, so each piece becomes a drillable portal object.

ID rules (per content-piece spec):
  h1 h2 h3   → {LESSON}.CONTENT.HEADING_01, HEADING_02 …
  p          → {LESSON}.CONTENT.PARAGRAPH_01 …
  pre / code → {LESSON}.CONTENT.CODE_BLOCK_01 …
  div.lab    → {LESSON}.CONTENT.LAB_01 …
  img        → {LESSON}.CONTENT.IMAGE_01 …
  ul / ol    → {LESSON}.CONTENT.LIST_01 …

Each piece records a CSS selector path into the real HTML file so the
rasterizer can highlight the exact element in the lesson screenshot.
"""

from bs4 import BeautifulSoup, Tag

from common import ROOT, readf

# tag → (ID prefix, human label). Checked in document order, first match wins.
_RULES = [
    (lambda el: el.name in ('h1', 'h2', 'h3'), 'HEADING', 'Heading'),
    (lambda el: el.name == 'p', 'PARAGRAPH', 'Paragraph'),
    (lambda el: el.name in ('pre', 'code'), 'CODE_BLOCK', 'Code block'),
    (lambda el: el.name == 'div' and 'lab' in (el.get('class') or []), 'LAB', 'Lab'),
    (lambda el: el.name == 'img', 'IMAGE', 'Image'),
    (lambda el: el.name in ('ul', 'ol'), 'LIST', 'List'),
]


def _css_path(el):
    """Element → 'body > div:nth-child(4) > p:nth-child(2)' (browser-safe)."""
    steps = []
    while isinstance(el, Tag) and el.name != 'body':
        nth = 1 + sum(1 for s in el.previous_siblings if isinstance(s, Tag))
        steps.append(f'{el.name}:nth-child({nth})')
        el = el.parent
    return 'body > ' + ' > '.join(reversed(steps)) if steps else 'body'


def _match(el):
    for test, prefix, label in _RULES:
        if test(el):
            return prefix, label
    return None, None


def _walk(el, out):
    """Depth-first; emit on first rule match and do not descend into it
    (so code-in-pre / p-in-div.lab are one piece, not two)."""
    for child in el.children:
        if not isinstance(child, Tag):
            continue
        prefix, label = _match(child)
        if prefix:
            out.append((prefix, label, child))
        else:
            _walk(child, out)


def extract(lesson_stable_id, html_asset):
    """Return list of content-piece dicts for one legacy lesson."""
    src = readf(ROOT / html_asset)
    if not src:
        return []
    soup = BeautifulSoup(src, 'html.parser')
    body = soup.body
    if body is None:
        return []

    matched = []
    _walk(body, matched)

    pieces, counters = [], {}
    for prefix, label, el in matched:
        if el.name == 'img':
            text = el.get('alt') or el.get('src') or ''
        else:
            text = ' '.join(el.get_text(' ', strip=True).split())
        if not text and el.name != 'img':
            continue  # empty scaffold/TODO elements are not content
        counters[prefix] = counters.get(prefix, 0) + 1
        n = counters[prefix]
        # Name by the element's REAL text (e.g. the heading itself), not "Heading 01".
        # Fall back to the type label only when there's no text (e.g. a bare image).
        name = text[:70] if text else f'{label} {n:02d}'
        pieces.append({
            'stableId': f'{lesson_stable_id}.CONTENT.{prefix}_{n:02d}',
            'name': name,
            'contentType': prefix,
            'tag': el.name,
            'text': text[:400],
            'selector': _css_path(el),
            'htmlAsset': html_asset,
        })
    return pieces
