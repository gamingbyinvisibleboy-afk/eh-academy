#!/usr/bin/env python3
"""
scan_lessons.py — lessons from BOTH sources:
  • Kotlin folders   lesson_*/Metadata.kt + Lesson.kt + blocks/  (legacy)
  • Data assets      feature-lesson/src/main/assets/lessons/**/*.json  (lessons-as-data)

Each block yields its type, stable ID, and full content params — the content
params later become CONTENT-piece entries in the portal. Both sources emit the
same lesson shape, so the portal renders data lessons identically.
"""

import json
import re
from common import (ROOT, readf, rel, extract_string_const, extract_int_const,
                    extract_list, extract_difficulty, to_stable_lesson_id)

DATA_LESSONS_DIR = ROOT / 'feature/feature-lesson/src/main/assets/lessons'


def extract_block_content(src, block_type):
    """Extract all named params from a LessonBlock.Type(...) call."""
    m = re.search(rf'LessonBlock\.{re.escape(block_type)}\s*\(', src)
    if not m:
        return {}
    start = m.end()
    depth, i, in_str, e = 1, start, False, False
    while i < len(src) and depth > 0:
        c = src[i]
        if e:
            e = False
        elif c == '\\' and in_str:
            e = True
        elif c == '"':
            in_str = not in_str
        elif not in_str:
            if c == '(':
                depth += 1
            elif c == ')':
                depth -= 1
        i += 1
    body = src[start:i - 1]
    params = {}

    def unescape(v):
        return (v.replace('\\n', '\n').replace('\\"', '"')
                 .replace('\\$', '$').replace('\\\\', '\\'))

    # Triple-quoted (multi-line) strings first — e.g. Output(text = """...""").
    # Must precede the single-quote matcher, which would otherwise see an empty "".
    for km in re.finditer(r'(\w+)\s*=\s*"""(.*?)"""', body, re.DOTALL):
        params.setdefault(km.group(1), km.group(2).strip('\n'))

    for km in re.finditer(r'(\w+)\s*=\s*"((?:[^"\\]|\\.)*)"', body):
        params.setdefault(km.group(1), unescape(km.group(2)))

    for lm in re.finditer(r'(\w+)\s*=\s*listOf\(', body):
        ls, ldepth, j, in_s2, e2 = lm.end(), 1, lm.end(), False, False
        while j < len(body) and ldepth > 0:
            c = body[j]
            if e2:
                e2 = False
            elif c == '\\' and in_s2:
                e2 = True
            elif c == '"':
                in_s2 = not in_s2
            elif not in_s2:
                if c == '(':
                    ldepth += 1
                elif c == ')':
                    ldepth -= 1
            j += 1
        items = [unescape(s) for s in re.findall(r'"((?:[^"\\]|\\.)*)"', body[ls:j - 1])]
        params.setdefault(lm.group(1), items)

    for km in re.finditer(r'(\w+)\s*=\s*(-?\d+)(?!\s*["\.\w])', body):
        params.setdefault(km.group(1), int(km.group(2)))
    for km in re.finditer(r'(\w+)\s*=\s*(true|false)(?!\w)', body):
        params.setdefault(km.group(1), km.group(2) == 'true')
    for km in re.finditer(r'(\w+)\s*=\s*\w+(?:\.\w+)+\.(\w+)', body):
        params.setdefault(km.group(1), km.group(2))

    return params


def parse_section_blocks(src):
    sections = []
    for sm in re.finditer(r'section\s*\(\s*"([^"]+)"\s*\)\s*\{([^}]*)\}', src, re.DOTALL):
        sections.append({
            'name': sm.group(1),
            'blocks': re.findall(r'include\s*\(\s*(\w+)\s*\)', sm.group(2)),
        })
    return sections


def scan():
    lessons = []
    for meta_path in sorted(ROOT.rglob('lesson_*/Metadata.kt')):
        if 'build' in meta_path.parts:
            continue
        src = readf(meta_path)
        lesson_id = extract_string_const(src, 'ID')
        if not lesson_id:
            continue

        lesson = {
            'id': lesson_id,
            'stableId': to_stable_lesson_id(lesson_id),
            'courseId': extract_string_const(src, 'COURSE_ID') or '',
            'title': extract_string_const(src, 'TITLE') or lesson_id,
            'xpReward': extract_int_const(src, 'XP_REWARD') or 10,
            'estimatedMinutes': extract_int_const(src, 'ESTIMATED_MINUTES') or 3,
            'difficulty': extract_difficulty(src),
            'tags': extract_list(src, 'TAGS'),
            'prerequisites': extract_list(src, 'PREREQUISITES'),
            'stage': extract_string_const(src, 'STAGE') or '',
            'sourceDir': rel(meta_path.parent),
            'generation': 'modern',
            'sections': [],
            'blocks': [],
        }

        lesson_kt = meta_path.parent / 'Lesson.kt'
        if lesson_kt.exists():
            lsrc = readf(lesson_kt)
            lesson['sections'] = re.findall(r'section\(\s*"([^"]+)"', lsrc)
            lesson['sectionBlocks'] = parse_section_blocks(lsrc)
            lesson['isPublished'] = 'isPublished = true' in lsrc

        blocks_dir = meta_path.parent / 'blocks'
        if blocks_dir.exists():
            for bf in sorted(blocks_dir.glob('*.kt')):
                bsrc = readf(bf)
                bt = re.search(r'LessonBlock\.(\w+)\s*\(', bsrc)
                if not bt:
                    continue
                btype = bt.group(1)
                bid_m = re.search(r'id\s*=\s*"([^"]*)"', bsrc)
                bid = bid_m.group(1) if bid_m else bf.stem
                lesson['blocks'].append({
                    'file': bf.stem,
                    'type': btype,
                    'id': bid,
                    'stableId': lesson['stableId'] + '.BLOCK.' + bid.upper(),
                    'sourceFile': rel(bf),
                    'content': extract_block_content(bsrc, btype),
                })

        lessons.append(lesson)

    lessons.extend(scan_data_lessons())
    return lessons


def scan_data_lessons():
    """Lessons authored as JSON assets (lessons-as-data). Same shape as Kotlin lessons."""
    out = []
    if not DATA_LESSONS_DIR.is_dir():
        return out
    for jf in sorted(DATA_LESSONS_DIR.rglob('*.json')):
        try:
            d = json.loads(jf.read_text(encoding='utf-8'))
        except (json.JSONDecodeError, OSError):
            continue
        lid = d.get('id')
        if not lid:
            continue
        stable = to_stable_lesson_id(lid)
        blocks = []
        for b in d.get('blocks', []):
            btype, bid = b.get('type'), b.get('id', '')
            if not btype:
                continue
            content = {k: v for k, v in b.items() if k not in ('type', 'id')}
            blocks.append({
                'file': bid,
                'type': btype,
                'id': bid,
                'stableId': f'{stable}.BLOCK.{bid.upper()}',
                'sourceFile': rel(jf),
                'content': content,
            })
        out.append({
            'id': lid,
            'stableId': stable,
            'courseId': d.get('courseId', ''),
            'title': d.get('title', lid),
            'xpReward': d.get('xpReward', 10),
            'estimatedMinutes': d.get('estimatedMinutes', 3),
            'difficulty': str(d.get('difficulty', 'beginner')).upper(),
            'tags': d.get('tags', []),
            'prerequisites': d.get('prerequisites', []),
            'stage': d.get('module', ''),
            'sourceDir': rel(jf.parent),
            'generation': 'data',
            'isPublished': True,
            'sections': [],
            'blocks': blocks,
        })
    return out
