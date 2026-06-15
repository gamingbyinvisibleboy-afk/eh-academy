#!/usr/bin/env python3
"""
check_edges.py — enforce the interaction graph on every build: NO DEAD ENDS.

One job: every edge target in the graph must exist as a registry entry.
Edges come from three sources:
  1. entry metadata `opens`        (UiComponentEntry.opens)
  2. entry metadata `navigatesTo`  (ScreenEntry.navigatesTo)
  3. capture sidecar `opens`       (Modifier.opensId on any captured node)

A target that doesn't exist means the portal would show "tap X → opens ???" —
a dead end. That breaks the "every node wired start to end" guarantee → exit 1.

Usage:
  python3 tools/portal-generator/book/check_edges.py
"""

import sys
import json
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
from common import ROOT

OUT = ROOT / 'generated-portal'
EXPORT = OUT / 'registry_export.json'


def main():
    entries = json.loads(EXPORT.read_text(encoding='utf-8'))['entries']
    ids = {e['id'] for e in entries}

    edges = []  # (source, target, via)
    for e in entries:
        meta = e.get('metadata', {})
        for key in ('opens', 'navigatesTo'):
            for t in meta.get(key, '').split(','):
                t = t.strip()
                if t:
                    edges.append((e['id'], t, key))

    prev_dir = OUT / 'previews'
    if prev_dir.is_dir():
        for f in prev_dir.glob('*.layout.json'):
            try:
                lay = json.loads(f.read_text(encoding='utf-8'))
            except (json.JSONDecodeError, OSError):
                continue
            t = lay.get('opens')
            if t:
                edges.append((lay.get('id', f.stem), t, 'opensId'))

    dead = [(s, t, via) for s, t, via in edges if t not in ids]
    if dead:
        print(f'  ✗ INTERACTION GRAPH BROKEN — {len(dead)} edges point at '
              f'missing targets (dead ends):')
        for s, t, via in dead[:20]:
            print(f'      {s} --{via}--> {t}  (target not in registry)')
        if len(dead) > 20:
            print(f'      … and {len(dead) - 20} more')
        print('  Register the target (or fix the ID). Every node must be '
              'walkable start to end.')
        sys.exit(1)

    n_src = len({s for s, _, _ in edges})
    print(f'  ✓ Interaction graph intact — {len(edges)} edges from {n_src} '
          f'nodes, no dead ends')


if __name__ == '__main__':
    main()
