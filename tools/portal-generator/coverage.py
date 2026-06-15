#!/usr/bin/env python3
"""
coverage.py — how much of the UI shows REAL Compose layout vs an HTML mock.

A "UI element" here is any registered (hand-authored) UI object: screens,
sections, components, actions, and block types — i.e. registry entries that are
NOT content (course/lesson/block/content-piece) and NOT auto-derived
sub-elements. For each, we check whether its layout sidecar came from a real
Compose capture (`source == "compose"`).

Outputs:
  generated-portal/coverage.json   — machine report
  prints a human summary
  exit 1 only in --strict mode when any registered UI element is uncovered

Usage:
  python3 tools/portal-generator/coverage.py [OUT_DIR] [--strict]
"""

import sys
import json
from pathlib import Path

# registry entry types that represent hand-authored UI requiring real capture
UI_TYPES = {'SCREEN', 'SECTION', 'COMPONENT', 'ACTION', 'UI_COMPONENT'}
# structural roots / content sections that aren't a concrete UI element to render
SKIP_IDS = {'CATALOG', 'APP.SCREENS', 'APP.FEATURES', 'CATALOG.BLOCK_TYPES',
            'APP.COMPONENTS'}

# Locked registry duplicates: same composable, two IDs. The alias is "covered"
# when its target is. (SCREEN.DEVELOPER == the dev-tools hub = SCREEN.DEVELOPER_TOOLS;
# its registry sourceFile points at a renamed/removed DeveloperScreen.kt.)
ALIASES = {'SCREEN.DEVELOPER': 'SCREEN.DEVELOPER_TOOLS'}


def _is_ui_element(e):
    if e['id'] in SKIP_IDS:
        return False
    if e.get('metadata', {}).get('source') == 'compose-subtree':
        return False  # auto-derived, not hand-authored
    # content lives under CATALOG (courses/lessons/blocks/pieces) — skip those
    if e['type'] not in UI_TYPES:
        return False
    return True


def analyze(out_dir):
    out_dir = Path(out_dir)
    registry = json.loads((out_dir / 'registry_export.json').read_text(encoding='utf-8'))
    prev = out_dir / 'previews'

    def _real(eid):
        lay = prev / f'{eid}.layout.json'
        if not lay.exists():
            return False
        try:
            return json.loads(lay.read_text(encoding='utf-8')).get('source') == 'compose'
        except (json.JSONDecodeError, OSError):
            return False

    covered, uncovered = [], []
    for e in registry['entries']:
        if not _is_ui_element(e):
            continue
        eid = e['id']
        is_real = _real(eid) or (eid in ALIASES and _real(ALIASES[eid]))
        (covered if is_real else uncovered).append(eid)

    total = len(covered) + len(uncovered)
    pct = round(100 * len(covered) / total, 1) if total else 100.0
    return {
        'total': total,
        'covered': len(covered),
        'uncovered': len(uncovered),
        'percent': pct,
        'coveredIds': sorted(covered),
        'uncoveredIds': sorted(uncovered),
    }


def run(out_dir, strict=False):
    report = analyze(out_dir)
    Path(out_dir, 'coverage.json').write_text(
        json.dumps(report, ensure_ascii=False, indent=2), encoding='utf-8')

    bar_n = round(report['percent'] / 5)
    bar = '█' * bar_n + '░' * (20 - bar_n)
    print(f'  UI capture coverage: {report["covered"]}/{report["total"]} '
          f'({report["percent"]}%)  [{bar}]')
    if report['uncovered']:
        sample = report['uncoveredIds'][:8]
        print(f'        {report["uncovered"]} still on HTML mock, e.g. '
              + ', '.join(sample) + ('…' if report['uncovered'] > 8 else ''))

    if strict and report['uncovered']:
        print(f'  ✗ STRICT CAPTURE: {report["uncovered"]} registered UI elements '
              f'lack a real Compose capture (see master-book rule 9).')
        sys.exit(1)
    return report


if __name__ == '__main__':
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    out = args[0] if args else 'generated-portal'
    run(out, strict='--strict' in sys.argv)
