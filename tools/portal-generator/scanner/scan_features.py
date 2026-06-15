#!/usr/bin/env python3
"""
scan_features.py — FeatureEntry registrations from EthicalHackingApplication.kt.
"""

import re
from common import ROOT, readf

APP_KT = 'app/src/main/kotlin/com/ethicalhacking/app/EthicalHackingApplication.kt'


def scan():
    src = readf(ROOT / APP_KT)
    features = []
    for block in re.findall(r'FeatureEntry\s*\((.*?)\)', src, re.DOTALL):
        fid = re.search(r'id\s*=\s*"([^"]*)"', block)
        if not fid:
            continue
        name = re.search(r'name\s*=\s*"([^"]*)"', block)
        desc = re.search(r'description\s*=\s*"([^"]*)"', block)
        tags = re.search(r'tags\s*=\s*listOf\(([^)]*)\)', block)
        ver = re.search(r'version\s*=\s*(\d+)', block)
        features.append({
            'id': fid.group(1),
            'stableId': fid.group(1),  # already stable format: FEATURE.X
            'name': name.group(1) if name else fid.group(1),
            'description': desc.group(1) if desc else '',
            'isDevOnly': 'isDevOnly = true' in block,
            'version': int(ver.group(1)) if ver else 1,
            'tags': re.findall(r'"([^"]*)"', tags.group(1)) if tags else [],
            'sourceFile': APP_KT,
        })
    return features
