#!/usr/bin/env python3
"""
scan_courses.py — modern course catalog (CourseEntry implementations).

Reads AppNavGraph.kt for course order, then each *Entry.kt for metadata.
"""

import re
from common import ROOT, readf, rel, to_stable_course_id, to_hex


def scan():
    courses = []
    nav_src = readf(ROOT / 'app/src/main/kotlin/com/ethicalhacking/app/navigation/AppNavGraph.kt')
    ordered = [c for c in re.findall(r'(\w+Entry)\(\)', nav_src) if c != 'CourseEntry']

    for entry_class in ordered:
        for kt_file in ROOT.rglob(f'{entry_class}.kt'):
            if 'build' in kt_file.parts:
                continue
            esrc = readf(kt_file)
            entry_id = re.search(r'override val id\s*=\s*"([^"]*)"', esrc)
            if not entry_id:
                continue

            def field(name, default=''):
                m = re.search(rf'override val {name}\s*=\s*"([^"]*)"', esrc)
                return m.group(1) if m else default

            color_m = re.search(r'override val color\s*=\s*(0[xX][0-9A-Fa-f]+|[0-9]+)', esrc)
            cid = entry_id.group(1)
            courses.append({
                'id': cid,
                'stableId': to_stable_course_id(cid),
                'title': field('title', entry_class),
                'subtitle': field('subtitle'),
                'icon': field('icon', '📚'),
                'color': to_hex(color_m.group(1)) if color_m else '#00FF88',
                'route': field('route', cid),
                'entryClass': entry_class,
                'sourceFile': rel(kt_file),
                'generation': 'modern',
            })
            break

    return courses
