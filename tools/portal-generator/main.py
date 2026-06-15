#!/usr/bin/env python3
"""
main.py — portal-generator orchestrator.

Usage:
  python3 tools/portal-generator/main.py [OUT_DIR] [--no-screenshots]

Runs: scan → registry_export.json → previews → PNG+layout rasterize →
pages → search index. Default OUT_DIR is <repo>/generated-portal.

The rasterize step runs under tools/portal-generator/.venv (playwright);
pass --no-screenshots to skip it for a fast text-only rebuild.
"""

import sys
import json
import subprocess
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE / 'scanner'))

from common import ROOT
import merge as merge_mod


def main():
    args = [a for a in sys.argv[1:] if not a.startswith('--')]
    no_shots = '--no-screenshots' in sys.argv
    out_dir = Path(args[0]) if args else (ROOT / 'generated-portal')
    out_dir.mkdir(parents=True, exist_ok=True)

    print('  [1/5] Scanning source → registry_export.json')
    registry = merge_mod.build()
    export_path = out_dir / 'registry_export.json'

    # Snapshot the previous export NOW, before we overwrite it; the diff is
    # computed later (after the compose subtree is injected) so injected
    # sub-elements never look falsely removed.
    import diff_build
    prev_entries = diff_build.read_prev_entries(export_path)

    export_path.write_text(json.dumps(registry, ensure_ascii=False, indent=2), encoding='utf-8')
    s = registry['stats']
    print(f"        courses={s['courses']} (modern {s['coursesModern']} / legacy {s['coursesLegacy']})"
          f"  lessons={s['lessons']}  blocks={s['blocks']}"
          f"  contentPieces={s['contentPieces']}  entries={s['totalEntries']}")

    # Integrity (collisions/orphans) — surfaced loudly. (Build diff prints later.)
    from scanner import integrity
    print(integrity.report_text(registry.get('integrity', {'collisions': [], 'orphans': []})))

    print('  [2/5] Rendering preview fragments')
    from previews import render_all
    n_prev = render_all.run(registry, out_dir)
    print(f'        {n_prev} previews')

    if no_shots:
        print('  [3/5] PNG screenshots skipped (--no-screenshots)')
    else:
        print('  [3/5] Rasterizing PNGs + layout sidecars (headless chromium)')
        venv_py = HERE / '.venv' / 'bin' / 'python'
        py = str(venv_py) if venv_py.exists() else sys.executable
        rc = subprocess.run([py, str(HERE / 'previews' / 'rasterize.py'), str(out_dir)])
        if rc.returncode != 0:
            print('        WARNING: rasterize step failed — pages fall back to HTML previews')

    # Overlay REAL Compose captures + inject the full captured subtree so the
    # portal drills down to the leaves (every sub-element becomes a child page).
    import shutil
    from scanner import scan_compose_layout
    from common import make_entry
    compose = scan_compose_layout.collect()
    if compose:
        prev_dir = out_dir / 'previews'
        prev_dir.mkdir(exist_ok=True)

        # write the real layout sidecar + (tagged) PNG for every captured node
        for sid, cap in compose.items():
            (prev_dir / f'{sid}.layout.json').write_text(
                json.dumps({'id': sid, **cap['layout']}, ensure_ascii=False), encoding='utf-8')
            if cap['png']:
                shutil.copyfile(cap['png'], prev_dir / f'{sid}.png')

        # inject captured nodes that aren't registry entries yet, parented per
        # their captured parentId — but only once their parent is present, so the
        # whole subtree connects to a real registered component (closure).
        ids = {e['id'] for e in registry['entries']}
        n_real = sum(1 for sid in compose if sid in ids)
        pending = {sid: cap for sid, cap in compose.items() if sid not in ids}
        added = True
        while added and pending:
            added = False
            for sid in list(pending):
                lay = pending[sid]['layout']
                parent = lay.get('parentId')
                if parent in ids:
                    registry['entries'].append(make_entry(
                        sid, lay.get('name', sid.rsplit('.', 1)[-1]), 'SUB_COMPONENT',
                        parentId=parent, description='',
                        metadata={'source': 'compose-subtree' if not lay.get('tagged') else 'compose',
                                  'componentType': 'UI_ELEMENT'}))
                    ids.add(sid)
                    del pending[sid]
                    added = True
        injected = sum(1 for e in registry['entries']
                       if e.get('metadata', {}).get('source') in ('compose', 'compose-subtree')
                       and e['type'] == 'SUB_COMPONENT')
        registry['stats']['totalEntries'] = len(registry['entries'])
        registry['stats']['composeNodes'] = len(compose)
        # keep registry_export.json consistent with the injected tree
        (out_dir / 'registry_export.json').write_text(
            json.dumps(registry, ensure_ascii=False, indent=2), encoding='utf-8')
        print(f'        {n_real} tagged elements REAL Compose; '
              f'+{injected} sub-elements injected (drill-down to leaves)')

    # Build diff now — against the FINAL registry (incl. injected sub-elements),
    # so traceability reflects real adds/removes, not injection timing.
    print(diff_build.summarize(prev_entries, registry['entries'], out_dir))

    # UI capture coverage (real Compose vs HTML mock) — written before pages so
    # the portal can show a coverage page. build.sh re-runs it to enforce.
    import coverage as coverage_mod
    cov = coverage_mod.analyze(out_dir)
    (out_dir / 'coverage.json').write_text(
        json.dumps(cov, ensure_ascii=False, indent=2), encoding='utf-8')

    print('  [4/5] Generating drill-down pages')
    from pages import generate_pages
    n_pages = generate_pages.run(registry, out_dir)
    print(f'        {n_pages} pages')

    print('  [5/5] Building search index')
    from search import build_index
    n_idx = build_index.run(registry, out_dir)
    print(f'        {n_idx} indexed records')

    print(f'\n  Portal ready → {out_dir}/index.html')


if __name__ == '__main__':
    main()
