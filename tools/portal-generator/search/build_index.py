#!/usr/bin/env python3
"""
build_index.py — flat search index over every entry.

Outputs (both contain the same records):
  search_index.json — { "records": [ {id, name, type, slug, s}, ... ] }
  search_index.js   — window.SEARCH_DATA = {...}; loaded via <script> so
                      search works on file:// where fetch() is blocked.

`s` is the lowercased searchable haystack (id + name + type + tags +
description + content metadata). The portal JS does substring matching on it.
"""

import sys
import json
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
from common import slug

# metadata keys that are machine plumbing, not searchable content
_SKIP_META = {'selector', 'htmlAsset'}


def run(registry, out_dir):
    records = []
    for e in registry['entries']:
        meta = e.get('metadata', {})
        hay = ' '.join([
            e['id'], e['name'], e['type'],
            ' '.join(e.get('tags', [])),
            e.get('description', ''),
            ' '.join(str(v) for k, v in meta.items() if k not in _SKIP_META),
        ]).lower()
        records.append({
            'id': e['id'],
            'name': e['name'],
            'type': e['type'],
            'slug': slug(e['id']),
            's': hay,
        })
    payload = json.dumps({'records': records}, ensure_ascii=False)
    Path(out_dir, 'search_index.json').write_text(payload, encoding='utf-8')
    Path(out_dir, 'search_index.js').write_text(
        'window.SEARCH_DATA=' + payload + ';', encoding='utf-8')
    return len(records)
