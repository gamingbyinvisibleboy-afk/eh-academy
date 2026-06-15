#!/usr/bin/env python3
"""
scan_block_types.py — the block type catalog from LessonBlock.kt.
"""

import re
from common import ROOT, readf

INTERACTIVE_TYPES = {'CommandInput', 'TextQuestion', 'MultipleChoice', 'Challenge', 'Assessment'}

KNOWN_BLOCK_TYPES = [
    'Mission',
    'Why', 'Concept', 'Theory', 'Usage', 'Example', 'RealWorld',
    'Warning', 'Tip', 'Hint', 'Output', 'Solution', 'Summary',
    'CommandInput', 'TextQuestion', 'MultipleChoice', 'Challenge', 'Assessment',
]

LESSON_BLOCK_KT = ('feature/feature-lesson/src/main/kotlin'
                   '/com/ethicalhacking/feature/lesson/engine/LessonBlock.kt')


def scan():
    src = readf(ROOT / LESSON_BLOCK_KT)
    if not src:
        return []

    block_types = []
    for name in KNOWN_BLOCK_TYPES:
        m = re.search(rf'data class {re.escape(name)}\s*\(', src)
        pos = m.start() if m else max(src.find(f'class {name}'), 0)
        doc = re.search(r'/\*\*(.*?)\*/', src[max(0, pos - 500):pos], re.DOTALL)
        desc = re.sub(r'\s*\*+\s*', ' ', doc.group(1)).strip()[:300] if doc else ''
        block_types.append({
            'name': name,
            'stableId': 'BLOCKTYPE.' + name.upper(),
            'isInteractive': name in INTERACTIVE_TYPES,
            'description': desc,
            'sourceFile': LESSON_BLOCK_KT,
        })
    return block_types
