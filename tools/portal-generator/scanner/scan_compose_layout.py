#!/usr/bin/env python3
"""
scan_compose_layout.py — ingest REAL Compose captures into the portal.

Each module's layout-capture test writes, under
  <module>/build/portal-capture/previews/<STABLE_ID>.png
  <module>/build/portal-capture/layout/<STABLE_ID>.json

These are the actual Compose-rendered pixels + measured bounds (never
estimated). This module collects them and returns a map keyed by stable ID:

  { "HOME.TOPBAR": {"png": <abs path>, "layout": {...portal schema...}}, ... }

The rasterizer/page generator prefer this over the HTML-mock fallback, so a
tagged element shows the true APK layout. Untagged elements keep the mock.
"""

import json
from common import ROOT


def collect():
    out = {}
    for cap_dir in sorted(ROOT.glob('*/*/build/portal-capture')):
        layout_dir = cap_dir / 'layout'
        png_dir = cap_dir / 'previews'
        if not layout_dir.is_dir():
            continue
        for jf in sorted(layout_dir.glob('*.json')):
            sid = jf.stem
            try:
                layout = json.loads(jf.read_text(encoding='utf-8'))
            except (json.JSONDecodeError, OSError):
                continue
            png = png_dir / f'{sid}.png'
            out[sid] = {
                'png': str(png) if png.exists() else None,
                'layout': layout,
            }
    return out
