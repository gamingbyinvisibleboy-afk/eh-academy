#!/usr/bin/env python3
"""
rasterize.py — real PNG + layout sidecar for EVERY registry entry.

Run with the portal venv interpreter (tools/portal-generator/.venv) — the
system playwright package is broken; main.py handles this automatically.

For each entry in registry_export.json:
  previews/{STABLE_ID}.png          — real browser render
  previews/{STABLE_ID}.layout.json  — {id,width,height,padding,margin,
                                       position,children[{id,x,y,w,h}]}

Rendering strategy:
  legacy LESSON          → load its real shipped HTML asset, screenshot
  legacy content piece   → same asset, element spot-lit + scrolled into view
  everything else        → its preview fragment (previews.json) + portal.css

A lesson's asset is loaded once and reused for all its content pieces,
keeping ~4k screenshots in the minutes range.
"""

import sys
import json
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
from common import ROOT
from pages import assets as page_assets

VIEWPORT = {'width': 390, 'height': 844}

DOC = ('<!DOCTYPE html><html><head><meta charset="utf-8"><style>{css}\n'
       'body{{background:#0A0E1A;margin:0;display:flex;justify-content:center;'
       'padding:20px}}</style></head><body>{frag}</body></html>')

FALLBACK_FRAG = ('<div class="phone"><div class="phone-notch"></div>'
                 '<div class="phone-screen"><div class="pv-head">{name}</div>'
                 '<div class="pv-sub">{type}</div>'
                 '<div class="pv-content">{id}</div></div></div>')

# rect + computed padding/margin of `sel`; children = [data-eid] descendants.
LAYOUT_JS = """(sel) => {
  const el = document.querySelector(sel) || document.body;
  const px = v => Math.round(parseFloat(v) || 0);
  const r = el.getBoundingClientRect(), c = getComputedStyle(el);
  return {
    width: Math.round(r.width), height: Math.round(r.height),
    padding: {top:px(c.paddingTop), bottom:px(c.paddingBottom),
              left:px(c.paddingLeft), right:px(c.paddingRight)},
    margin: {top:px(c.marginTop), bottom:px(c.marginBottom)},
    position: {x:Math.round(r.x + scrollX), y:Math.round(r.y + scrollY)},
    children: [...el.querySelectorAll('[data-eid]')].map(k => {
      const kr = k.getBoundingClientRect();
      return {id:k.dataset.eid, x:Math.round(kr.x + scrollX),
              y:Math.round(kr.y + scrollY),
              width:Math.round(kr.width), height:Math.round(kr.height)};
    })
  };
}"""

# layout of the lesson body; children = the lesson's content pieces by selector.
LESSON_LAYOUT_JS = """(kids) => {
  const px = v => Math.round(parseFloat(v) || 0);
  const c = getComputedStyle(document.body);
  return {
    width: Math.round(document.body.scrollWidth),
    height: Math.round(document.body.scrollHeight),
    padding: {top:px(c.paddingTop), bottom:px(c.paddingBottom),
              left:px(c.paddingLeft), right:px(c.paddingRight)},
    margin: {top:px(c.marginTop), bottom:px(c.marginBottom)},
    position: {x:0, y:0},
    children: kids.map(([id, sel]) => {
      const el = document.querySelector(sel);
      if (!el) return {id, x:0, y:0, width:0, height:0};
      const r = el.getBoundingClientRect();
      return {id, x:Math.round(r.x + scrollX), y:Math.round(r.y + scrollY),
              width:Math.round(r.width), height:Math.round(r.height)};
    })
  };
}"""

HILITE_JS = """(sel) => {
  const el = document.querySelector(sel);
  if (!el) return false;
  el.scrollIntoView({block:'center'});
  el.style.outline = '3px solid #00FF88';
  el.style.outlineOffset = '3px';
  el.style.boxShadow = '0 0 0 100vmax rgba(0,0,0,0.55)';
  el.style.position = 'relative';
  el.style.zIndex = '999';
  return true;
}"""

UNHILITE_JS = """(sel) => {
  const el = document.querySelector(sel);
  if (!el) return;
  el.style.outline = el.style.outlineOffset = el.style.boxShadow = '';
  el.style.position = ''; el.style.zIndex = '';
}"""


def _write_layout(png_dir, eid, layout):
    layout = {'id': eid, **layout}
    (png_dir / f'{eid}.layout.json').write_text(
        json.dumps(layout, ensure_ascii=False), encoding='utf-8')


def run(out_dir):
    from playwright.sync_api import sync_playwright

    out_dir = Path(out_dir)
    registry = json.loads((out_dir / 'registry_export.json').read_text(encoding='utf-8'))
    previews = json.loads((out_dir / 'previews.json').read_text(encoding='utf-8'))
    css = page_assets.CSS  # pages step may not have written portal.css yet
    png_dir = out_dir / 'previews'
    png_dir.mkdir(exist_ok=True)

    entries = registry['entries']

    # split: legacy lessons + their selector-bearing pieces vs everything else
    lessons_by_id = {e['id']: e for e in entries
                     if e['type'] == 'LESSON' and e.get('metadata', {}).get('htmlAsset')}
    pieces_by_lesson = {}
    for e in entries:
        m = e.get('metadata', {})
        if m.get('selector') and e['parentId'] in lessons_by_id:
            pieces_by_lesson.setdefault(e['parentId'], []).append(e)

    in_lesson_group = set(lessons_by_id)
    for ps in pieces_by_lesson.values():
        in_lesson_group.update(p['id'] for p in ps)
    fragment_entries = [e for e in entries if e['id'] not in in_lesson_group]

    done = failed = 0

    def tick():
        nonlocal done
        done += 1
        if done % 500 == 0:
            print(f'        … {done}/{len(entries)} PNGs')

    import shutil
    exe = next((shutil.which(c) for c in
                ('chromium', 'chromium-browser', 'google-chrome', 'chrome')
                if shutil.which(c)), None)

    with sync_playwright() as p:
        browser = p.chromium.launch(executable_path=exe,  # None → playwright's bundled browser
                                    args=['--no-sandbox', '--disable-gpu', '--force-device-scale-factor=1'])
        page = browser.new_page(viewport=VIEWPORT)
        page.set_default_timeout(15000)

        # ── fragment-based entries (containers, screens, blocks, modern …) ──
        for e in fragment_entries:
            try:
                frag = previews.get(e['id']) or FALLBACK_FRAG.format(
                    name=e['name'], type=e['type'], id=e['id'])
                frag = frag.replace('ASSET::', f'file://{ROOT}/')
                page.set_content(DOC.format(css=css, frag=frag), wait_until='load')
                page.screenshot(path=str(png_dir / f'{e["id"]}.png'))
                _write_layout(png_dir, e['id'],
                              page.evaluate(LAYOUT_JS, '.phone'))
            except Exception as ex:
                failed += 1
                print(f'        ! {e["id"]}: {str(ex)[:90]}')
            tick()

        # ── legacy lessons + content pieces (one asset load per lesson) ──────
        for lid, lesson in lessons_by_id.items():
            pieces = pieces_by_lesson.get(lid, [])
            try:
                asset = ROOT / lesson['metadata']['htmlAsset']
                page.goto(f'file://{asset}', wait_until='load')
                page.evaluate('() => scrollTo(0, 0)')
                page.screenshot(path=str(png_dir / f'{lid}.png'))
                kid_args = [[p_['id'], p_['metadata']['selector']] for p_ in pieces]
                _write_layout(png_dir, lid,
                              page.evaluate(LESSON_LAYOUT_JS, kid_args))
                tick()
                for piece in pieces:
                    sel = piece['metadata']['selector']
                    try:
                        page.evaluate(HILITE_JS, sel)
                        page.screenshot(path=str(png_dir / f'{piece["id"]}.png'))
                        _write_layout(png_dir, piece['id'],
                                      page.evaluate(LAYOUT_JS, sel))
                        page.evaluate(UNHILITE_JS, sel)
                    except Exception as ex:
                        failed += 1
                        print(f'        ! {piece["id"]}: {str(ex)[:90]}')
                    tick()
            except Exception as ex:
                failed += 1 + len(pieces)
                print(f'        ! {lid} (+{len(pieces)} pieces): {str(ex)[:90]}')
                done += 1 + len(pieces)

        browser.close()

    print(f'        {done - failed}/{len(entries)} PNGs + layout sidecars'
          + (f' ({failed} failed)' if failed else ''))
    return done - failed


if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else str(ROOT / 'generated-portal')
    run(out)
