#!/usr/bin/env python3
"""
scan_screens.py — ScreenRegistry entries + registered UI components.

UI components carry their own parentId (e.g. HOME.TOPBAR → SCREEN.HOME),
so the screen subtree assembles itself in merge.py.

Both also carry the interaction graph: ScreenEntry.navigatesTo and
UiComponentEntry.opens — lists of stable IDs reachable by tapping/navigation.
"""

import re
from common import ROOT, readf

SCREEN_REGISTRY_KT = ('core/core-registry/src/main/kotlin'
                      '/com/ethicalhacking/core/registry/ScreenRegistry.kt')
APP_KT = 'app/src/main/kotlin/com/ethicalhacking/app/EthicalHackingApplication.kt'


def _entry_blocks(src, name):
    """Extract each `Name( … )` constructor block with BALANCED parens,
    skipping parens inside string literals (descriptions often contain
    "(…)" — the old first-`)` regex silently truncated those blocks and
    lost parentId/sourceFile)."""
    blocks = []
    for m in re.finditer(rf'{name}\s*\(', src):
        i, depth, in_str, esc = m.end(), 1, False, False
        while i < len(src) and depth:
            c = src[i]
            if in_str:
                if esc:
                    esc = False
                elif c == '\\':
                    esc = True
                elif c == '"':
                    in_str = False
            elif c == '"':
                in_str = True
            elif c == '(':
                depth += 1
            elif c == ')':
                depth -= 1
            i += 1
        blocks.append(src[m.end():i - 1])
    return blocks


def _str_field(block, name, default=''):
    """Read a string field, honouring escaped quotes inside the value."""
    m = re.search(rf'(?<!\w){name}\s*=\s*"((?:[^"\\]|\\.)*)"', block)
    return m.group(1).replace('\\"', '"') if m else default


def _list_field(block, name):
    m = re.search(rf'(?<!\w){name}\s*=\s*listOf\(([^)]*)\)', block)
    return re.findall(r'"([^"]*)"', m.group(1)) if m else []


def scan_screens():
    src = readf(ROOT / SCREEN_REGISTRY_KT)
    screens = []
    for block in _entry_blocks(src, 'ScreenEntry'):
        sid = re.search(r'(?<!\w)id\s*=\s*"([^"]*)"', block)
        if not sid:
            continue
        ver = re.search(r'version\s*=\s*(\d+)', block)
        screens.append({
            'id': sid.group(1),
            'stableId': sid.group(1),
            'route': _str_field(block, 'route'),
            'title': _str_field(block, 'title', sid.group(1)),
            'description': _str_field(block, 'description'),
            'icon': _str_field(block, 'icon', '📱'),
            'sourceFile': _str_field(block, 'sourceFile'),
            'isDevOnly': 'isDevOnly = true' in block,
            'requiresAuth': 'requiresAuth = true' in block,
            'version': int(ver.group(1)) if ver else 1,
            'tags': _list_field(block, 'tags'),
            'components': _list_field(block, 'components'),
            'navigatesTo': _list_field(block, 'navigatesTo'),
        })
    return screens


def scan_ui_components():
    src = readf(ROOT / APP_KT)
    components = []
    for block in _entry_blocks(src, 'UiComponentEntry'):
        cid = re.search(r'(?<!\w)id\s*=\s*"([^"]*)"', block)
        if not cid:
            continue
        ctype = re.search(r'componentType\s*=\s*UiComponentType\.(\w+)', block)
        parent = re.search(r'parentId\s*=\s*"([^"]*)"', block)
        components.append({
            'id': cid.group(1),
            'stableId': cid.group(1),
            'name': _str_field(block, 'name', cid.group(1)),
            'description': _str_field(block, 'description'),
            'componentType': ctype.group(1) if ctype else 'COMPONENT',
            'parentId': parent.group(1) if parent else None,
            'sourceFile': _str_field(block, 'sourceFile'),
            'isDevOnly': 'isDevOnly = true' in block,
            'opens': _list_field(block, 'opens'),
        })
    return components


def scan():
    return {'screens': scan_screens(), 'uiComponents': scan_ui_components()}
