#!/usr/bin/env python3
"""
diff_build.py — what changed between the previous build and this one.

Traceability isn't only "IDs persist" — it's "what moved." Given the old
registry_export.json (if any) and the freshly built registry, report:

  added      — IDs that did not exist before
  removed    — IDs that existed before and are gone now (contract risk!)
  reparented — IDs whose parentId changed
  renamed    — IDs whose display name changed

Writes generated-portal/build_diff.json and returns a one-line summary.
Pure data — decisions (e.g. fail on removed) live in the build script.
"""

import json
from pathlib import Path


def _index(entries):
    return {e['id']: e for e in entries}


def compute(old_entries, new_entries):
    old, new = _index(old_entries), _index(new_entries)
    old_ids, new_ids = set(old), set(new)

    added = sorted(new_ids - old_ids)
    removed = sorted(old_ids - new_ids)
    reparented, renamed = [], []
    for i in old_ids & new_ids:
        if old[i].get('parentId') != new[i].get('parentId'):
            reparented.append({'id': i, 'from': old[i].get('parentId'),
                               'to': new[i].get('parentId')})
        if old[i].get('name') != new[i].get('name'):
            renamed.append({'id': i, 'from': old[i].get('name'),
                            'to': new[i].get('name')})
    return {
        'added': added,
        'removed': removed,
        'reparented': sorted(reparented, key=lambda x: x['id']),
        'renamed': sorted(renamed, key=lambda x: x['id']),
    }


def read_prev_entries(prev_export):
    """Snapshot the previous export's entries BEFORE it is overwritten."""
    prev_export = Path(prev_export)
    if prev_export.exists():
        try:
            return json.loads(prev_export.read_text(encoding='utf-8')).get('entries', [])
        except (json.JSONDecodeError, OSError):
            return []
    return []


def summarize(old_entries, new_entries, out_dir):
    """Diff a captured baseline against the FINAL registry (call after the
    compose subtree has been injected, so nothing looks falsely removed)."""
    out_dir = Path(out_dir)
    diff = compute(old_entries, new_entries)
    diff['first_build'] = not old_entries
    (out_dir / 'build_diff.json').write_text(
        json.dumps(diff, ensure_ascii=False, indent=1), encoding='utf-8')

    if diff['first_build']:
        return f'  build diff: first build — {len(new_entries)} objects, no baseline'
    parts = [f'+{len(diff["added"])} added', f'-{len(diff["removed"])} removed',
             f'~{len(diff["reparented"])} reparented', f'~{len(diff["renamed"])} renamed']
    line = '  build diff: ' + ', '.join(parts)
    if diff['removed']:
        line += '\n    removed (locked-ID risk): ' + ', '.join(diff['removed'][:8])
        if len(diff['removed']) > 8:
            line += f' … +{len(diff["removed"]) - 8}'
    return line
