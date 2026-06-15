#!/usr/bin/env python3
"""
render_all.py — produce a preview fragment for every entry.

Writes generated-portal/previews.json: { entryId: previewHtmlFragment }.
The page generator embeds these directly. Returns the count.

Inline HTML is the default (instant, scales to 10k+ entries). The optional
PNG path lives in rasterize.py and is invoked only when --screenshots is set.
"""

import sys
import json
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
sys.path.insert(0, str(Path(__file__).resolve().parent))
import render as render_mod


def run(registry, out_dir):
    # Precompute parentId → [children] ONCE so render() does O(1) child
    # lookups instead of scanning all entries per entry (was O(n²)).
    cmap = {}
    for e in registry['entries']:
        cmap.setdefault(e['parentId'], []).append(e)
    registry['_childrenById'] = cmap

    previews = {}
    for entry in registry['entries']:
        try:
            previews[entry['id']] = render_mod.render(entry, registry)
        except Exception as exc:  # one bad entry must not break the build
            previews[entry['id']] = f'<div class="pv-err">preview error: {exc}</div>'
    Path(out_dir, 'previews.json').write_text(
        json.dumps(previews, ensure_ascii=False), encoding='utf-8')
    return len(previews)
