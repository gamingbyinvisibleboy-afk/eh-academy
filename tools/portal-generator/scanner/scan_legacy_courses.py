#!/usr/bin/env python3
"""
scan_legacy_courses.py — asset-based course content (first generation).

Reads feature/feature-*/src/main/assets/*_course.json:
  course → topics[] (curriculum modules) → lessons[]
Each lesson's HTML file (assets/lessons/<id>.html) is recorded so the
portal can use the real rendered page as the preview.
"""

import json
from common import ROOT, rel, stable_segment


def scan():
    courses = []
    for cj in sorted(ROOT.glob('feature/feature-*/src/main/assets/*_course.json')):
        try:
            data = json.loads(cj.read_text(encoding='utf-8'))
        except (json.JSONDecodeError, OSError):
            continue
        cid = data.get('id')
        if not cid:
            continue

        stable_course = 'COURSE.' + stable_segment(cid)
        lessons_dir = cj.parent / 'lessons'
        course = {
            'id': cid,
            'stableId': stable_course,
            'title': data.get('title', cid),
            'description': data.get('description', ''),
            'difficulty': data.get('difficulty', ''),
            'prerequisites': data.get('prerequisites', []),
            'version': data.get('version', ''),
            'sourceFile': rel(cj),
            'generation': 'legacy',
            'modules': [],
        }

        for topic in data.get('topics', []):
            tid = topic.get('id', '')
            stable_module = f'{stable_course}.MODULE.{stable_segment(tid)}'
            module = {
                'id': tid,
                'stableId': stable_module,
                'title': topic.get('title', tid),
                'description': topic.get('description', ''),
                'lessons': [],
            }
            for lesson in topic.get('lessons', []):
                lid = lesson.get('id', '')
                html_file = lessons_dir / f'{lid}.html'
                module['lessons'].append({
                    'id': lid,
                    'stableId': f'{stable_course}.LESSON.{stable_segment(lid)}',
                    'title': lesson.get('title', lid),
                    'type': lesson.get('type', 'theory'),
                    'durationMin': lesson.get('durationMin', 0),
                    'difficulty': lesson.get('difficulty', ''),
                    'tags': lesson.get('tags', []),
                    'htmlAsset': rel(html_file) if html_file.exists() else '',
                })
            course['modules'].append(module)

        course['lessonCount'] = sum(len(m['lessons']) for m in course['modules'])
        courses.append(course)

    return courses
