#!/usr/bin/env python3
"""
integrity.py — registry health checks. Detection only, never mutates.

Two checks that protect traceability as the catalog scales:

  collisions — two DIFFERENT objects that resolve to the SAME stable ID.
               The dedup step silently keeps the first and drops the rest,
               so without this check an object can vanish with no trace.
               (Identical re-registrations of the same object are ignored —
               those are harmless, e.g. a screen registered by two scanners.)

  orphans    — an entry whose parentId points at an ID that doesn't exist
               (and isn't a known root). These render as invisible nodes.

Returns a plain dict; merge.py attaches it to the registry and the build
script prints it. Nothing here raises — seeing the report is the point.
"""

# fields that make two same-ID entries genuinely DIFFERENT objects
_IDENTITY = ('type', 'name', 'sourceFile', 'parentId')


def _fingerprint(e):
    return tuple(e.get(k) for k in _IDENTITY)


def find_collisions(entries):
    """entries = pre-dedup list. Return [{id, variants:[{type,name,sourceFile}]}]."""
    by_id = {}
    for e in entries:
        by_id.setdefault(e['id'], []).append(e)

    collisions = []
    for eid, group in by_id.items():
        distinct = {_fingerprint(e) for e in group}
        if len(distinct) > 1:  # same ID, ≥2 genuinely different objects
            collisions.append({
                'id': eid,
                'count': len(group),
                'variants': [{'type': e['type'], 'name': e['name'],
                              'sourceFile': e.get('sourceFile', '')}
                             for e in group],
            })
    return collisions


def find_orphans(deduped, roots):
    """Entries whose parentId doesn't resolve to a real entry or a root."""
    ids = {e['id'] for e in deduped}
    orphans = []
    for e in deduped:
        pid = e['parentId']
        if pid is None or pid in roots or pid in ids:
            continue
        orphans.append({'id': e['id'], 'missingParent': pid,
                        'sourceFile': e.get('sourceFile', '')})
    return orphans


def analyze(pre_dedup, deduped, roots):
    collisions = find_collisions(pre_dedup)
    orphans = find_orphans(deduped, roots)
    return {
        'collisions': collisions,
        'orphans': orphans,
        'ok': not collisions and not orphans,
    }


def report_text(report):
    """Human-readable summary for the build log."""
    c, o = report['collisions'], report['orphans']
    lines = []
    if not c and not o:
        return '  ✓ integrity: no ID collisions, no orphaned parents'
    if c:
        lines.append(f'  ⚠ integrity: {len(c)} ID COLLISION(S) — '
                     f'distinct objects sharing one ID (one is silently dropped):')
        for item in c[:10]:
            lines.append(f'      {item["id"]}  ×{item["count"]}')
            for v in item['variants'][:3]:
                lines.append(f'        - {v["type"]} "{v["name"]}" ({v["sourceFile"]})')
        if len(c) > 10:
            lines.append(f'      … and {len(c) - 10} more')
    if o:
        lines.append(f'  ⚠ integrity: {len(o)} ORPHAN(S) — parentId points at a '
                     f'non-existent object:')
        for item in o[:10]:
            lines.append(f'      {item["id"]} → missing parent {item["missingParent"]}')
        if len(o) > 10:
            lines.append(f'      … and {len(o) - 10} more')
    return '\n'.join(lines)
