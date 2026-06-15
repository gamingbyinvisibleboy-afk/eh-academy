#!/usr/bin/env python3
"""
merge.py — run every scanner, flatten results into one PlatformEntry tree.

Output shape (registry_export.json):
{
  "generatedAt": "...",
  "stats": {...},
  "entries": [ PlatformEntry, ... ],   # flat list; tree built via parentId
  "raw": {courses, lessons, ...}       # original scan data, for renderers
}

A PlatformEntry is the canonical node the portal walks. Everything the
page/preview/search layers need lives in entries[]; raw[] is for previews
that need full content params.
"""

import sys
from datetime import datetime
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))  # for `common`
sys.path.insert(0, str(Path(__file__).resolve().parent))         # for sibling scanners

from common import make_entry, stable_segment
import integrity
import scan_courses
import scan_lessons
import scan_legacy_courses
import scan_legacy_content
import scan_block_types
import scan_features
import scan_screens

# Root container IDs — the portal home drills into these.
ROOT_CATALOG = 'CATALOG'
ROOT_SCREENS = 'APP.SCREENS'
ROOT_FEATURES = 'APP.FEATURES'
ROOT_BLOCKTYPES = 'CATALOG.BLOCK_TYPES'
ROOT_COMPONENTS = 'APP.COMPONENTS'


def build():
    courses = scan_courses.scan()
    lessons = scan_lessons.scan()
    legacy = scan_legacy_courses.scan()
    block_types = scan_block_types.scan()
    features = scan_features.scan()
    screen_data = scan_screens.scan()
    screens = screen_data['screens']
    ui_components = screen_data['uiComponents']

    entries = []

    # ── root containers ───────────────────────────────────────────────────────
    entries.append(make_entry(ROOT_CATALOG, 'Course Catalog', 'SECTION',
                              description='All courses on the platform.'))
    entries.append(make_entry(ROOT_SCREENS, 'App Screens', 'SECTION',
                              description='Every registered screen and its UI components.'))
    entries.append(make_entry(ROOT_FEATURES, 'Platform Features', 'SECTION',
                              description='Engine-level capabilities and registries.'))
    entries.append(make_entry(ROOT_BLOCKTYPES, 'Block Type Catalog', 'SECTION',
                              description='The reusable lesson block types.'))
    entries.append(make_entry(ROOT_COMPONENTS, 'Shared UI Components', 'SECTION',
                              description='Reusable design-system components (real Compose layout).'))

    # ── modern courses → lessons → blocks → content pieces ────────────────────
    lessons_by_course = {}
    for l in lessons:
        lessons_by_course.setdefault(l['courseId'], []).append(l)

    registered_course_ids = {c['id'] for c in courses}

    # Synthesize course nodes for modern lessons whose course has no CourseEntry
    # (e.g. termux-explorer, defined implicitly by its lessons' COURSE_ID).
    for cid in lessons_by_course:
        if cid in registered_course_ids:
            continue
        first = lessons_by_course[cid][0]
        courses.append({
            'id': cid,
            'stableId': 'COURSE.' + stable_segment(cid),
            'title': cid.replace('-', ' ').replace('_', ' ').title(),
            'subtitle': '', 'icon': '📦', 'color': '#00FF88',
            'route': cid, 'entryClass': '',
            'sourceFile': first['sourceDir'],
            'generation': 'modern', 'synthesized': True,
        })

    # A main course is defined in BOTH its feature *Entry.kt (nav metadata, here in
    # `courses`) AND its *_course.json (curriculum, in `legacy`). They share one
    # COURSE.X stable ID. Emit a SINGLE merged node — Entry.kt metadata + the JSON's
    # real lessonCount/description + the JSON's modules/lessons as children — so the
    # tree is one straight line with no duplicate node and the right lesson count.
    legacy_by_id = {c['stableId']: c for c in legacy}

    for c in courses:
        clessons = lessons_by_course.get(c['id'], [])
        lc = legacy_by_id.get(c['stableId'])  # same course's curriculum, if any
        lesson_count = lc['lessonCount'] if lc else len(clessons)
        entries.append(make_entry(
            c['stableId'], c['title'], 'COURSE', parentId=ROOT_CATALOG,
            description=(lc['description'] if lc else c.get('subtitle', '')) or c.get('subtitle', ''),
            sourceFile=c['sourceFile'],
            metadata={'icon': c.get('icon', '📦'), 'color': c.get('color', '#00FF88'),
                      'route': c.get('route', c['id']), 'generation': 'modern',
                      'lessonCount': str(lesson_count)}))
        _emit_modern_lessons(entries, c, clessons)

    # ── legacy/curriculum courses → modules → lessons → content pieces ────────
    # If the COURSE node was already emitted above (a main course with an Entry.kt),
    # we skip re-emitting it and just hang its modules/lessons off the same ID.
    emitted_course_ids = {c['stableId'] for c in courses}
    legacy_pieces = 0
    for c in legacy:
        if c['stableId'] not in emitted_course_ids:
            entries.append(make_entry(
                c['stableId'], c['title'], 'COURSE', parentId=ROOT_CATALOG,
                description=c['description'], tags=[c.get('difficulty', '')],
                sourceFile=c['sourceFile'],
                metadata={'generation': 'legacy', 'lessonCount': str(c['lessonCount']),
                          'difficulty': c.get('difficulty', '')}))
        for m in c['modules']:
            entries.append(make_entry(
                m['stableId'], m['title'], 'CURRICULUM_MODULE', parentId=c['stableId'],
                description=m['description'], sourceFile=c['sourceFile']))
            for l in m['lessons']:
                pieces = (scan_legacy_content.extract(l['stableId'], l['htmlAsset'])
                          if l['htmlAsset'] else [])
                l['contentPieces'] = pieces
                legacy_pieces += len(pieces)
                entries.append(make_entry(
                    l['stableId'], l['title'], 'LESSON', parentId=m['stableId'],
                    description='', tags=l['tags'], sourceFile=l['htmlAsset'],
                    metadata={'generation': 'legacy', 'type': l['type'],
                              'difficulty': l['difficulty'],
                              'durationMin': str(l['durationMin']),
                              'contentPieceCount': str(len(pieces)),
                              'htmlAsset': l['htmlAsset']}))
                for p in pieces:
                    entries.append(make_entry(
                        p['stableId'], p['name'], 'SUB_COMPONENT',
                        parentId=l['stableId'], description=p['text'],
                        sourceFile=l['htmlAsset'],
                        tags=[p['contentType'].lower()],
                        metadata={'contentType': p['contentType'],
                                  'tag': p['tag'], 'selector': p['selector'],
                                  'htmlAsset': p['htmlAsset']}))

    # ── features ──────────────────────────────────────────────────────────────
    for f in features:
        entries.append(make_entry(
            f['stableId'], f['name'], 'FEATURE', parentId=ROOT_FEATURES,
            description=f['description'], tags=f['tags'], sourceFile=f['sourceFile'],
            version=f['version'], isDevOnly=f['isDevOnly']))

    # ── block types ───────────────────────────────────────────────────────────
    for bt in block_types:
        entries.append(make_entry(
            bt['stableId'], bt['name'], 'COMPONENT', parentId=ROOT_BLOCKTYPES,
            description=bt['description'], sourceFile=bt['sourceFile'],
            tags=['interactive'] if bt['isInteractive'] else ['static'],
            metadata={'isInteractive': str(bt['isInteractive'])}))

    # ── screens + UI components ───────────────────────────────────────────────
    for s in screens:
        meta = {'icon': s['icon'], 'route': s['route']}
        if s.get('navigatesTo'):
            meta['navigatesTo'] = ','.join(s['navigatesTo'])
        entries.append(make_entry(
            s['stableId'], s['title'], 'SCREEN', parentId=ROOT_SCREENS,
            description=s['description'], tags=s['tags'], sourceFile=s['sourceFile'],
            version=s['version'], isDevOnly=s['isDevOnly'],
            metadata=meta))
    for uc in ui_components:
        etype = 'SECTION' if uc['componentType'] in ('SECTION',) else 'COMPONENT'
        meta = {'componentType': uc['componentType']}
        if uc.get('opens'):
            meta['opens'] = ','.join(uc['opens'])
        entries.append(make_entry(
            uc['stableId'], uc['name'], etype, parentId=uc['parentId'],
            description=uc['description'], sourceFile=uc['sourceFile'],
            isDevOnly=uc['isDevOnly'],
            metadata=meta))

    # ── collision detection BEFORE dedup (dedup hides dropped objects) ────────
    collisions = integrity.find_collisions(entries)

    # ── de-dupe by id (keep first) ────────────────────────────────────────────
    seen, deduped = set(), []
    for e in entries:
        if e['id'] in seen:
            continue
        seen.add(e['id'])
        deduped.append(e)

    # ── reparent orphans using the stable-ID hierarchy ────────────────────────
    # An entry with no parent but a dotted ID (e.g. LESSON.ACTION_BAR.CHECK_BUTTON)
    # belongs under the ID formed by dropping its last segment. SCREEN.* with no
    # resolvable parent falls back to the App Screens container.
    ROOTS = {ROOT_CATALOG, ROOT_SCREENS, ROOT_FEATURES, ROOT_BLOCKTYPES, ROOT_COMPONENTS}
    ids = {e['id'] for e in deduped}
    for e in deduped:
        if e['parentId'] or e['id'] in ROOTS:
            continue
        parent_guess = e['id'].rsplit('.', 1)[0] if '.' in e['id'] else None
        if parent_guess and parent_guess in ids:
            e['parentId'] = parent_guess
        elif e['id'].startswith('SCREEN.'):
            e['parentId'] = ROOT_SCREENS
        elif e['id'].startswith('FEATURE.'):
            e['parentId'] = ROOT_FEATURES

    # ── orphan detection AFTER reparenting ────────────────────────────────────
    orphans = integrity.find_orphans(deduped, ROOTS)
    report = {'collisions': collisions, 'orphans': orphans,
              'ok': not collisions and not orphans}

    stats = {
        'courses': len(courses) + len(legacy),
        'coursesModern': len(courses),
        'coursesLegacy': len(legacy),
        'lessons': len(lessons) + sum(c['lessonCount'] for c in legacy),
        'lessonsModern': len(lessons),
        'lessonsLegacy': sum(c['lessonCount'] for c in legacy),
        'blocks': sum(len(l['blocks']) for l in lessons),
        'contentPieces': legacy_pieces,
        'blockTypes': len(block_types),
        'features': len(features),
        'screens': len(screens),
        'uiComponents': len(ui_components),
        'totalEntries': len(deduped),
    }

    return {
        'generatedAt': datetime.now().isoformat(timespec='seconds'),
        'stats': stats,
        'integrity': report,
        'entries': deduped,
        'raw': {
            'courses': courses,
            'lessons': lessons,
            'legacyCourses': legacy,
            'blockTypes': block_types,
            'features': features,
            'screens': screens,
            'uiComponents': ui_components,
        },
    }


def _emit_modern_lessons(entries, course, clessons):
    for l in clessons:
        # distinct book+page citations across this lesson's blocks (traceability)
        lesson_sources, seen_src = [], set()
        for b in l['blocks']:
            cite = _format_source(b.get('content', {}).get('source'))
            if cite and cite not in seen_src:
                seen_src.add(cite)
                lesson_sources.append(cite)
        lmeta = {'generation': 'modern', 'difficulty': l['difficulty'],
                 'xpReward': str(l['xpReward']),
                 'estimatedMinutes': str(l['estimatedMinutes']),
                 'blockCount': str(len(l['blocks']))}
        if lesson_sources:
            lmeta['sources'] = ' ; '.join(lesson_sources)
        entries.append(make_entry(
            l['stableId'], l['title'], 'LESSON', parentId=course['stableId'],
            description='', tags=l['tags'], sourceFile=l['sourceDir'], metadata=lmeta))
        for b in l['blocks']:
            bmeta = {'blockType': b['type']}
            cite = _format_source(b.get('content', {}).get('source'))
            if cite:
                bmeta['source'] = cite
            entries.append(make_entry(
                b['stableId'], _block_title(b), 'BLOCK', parentId=l['stableId'],
                description=b['type'], sourceFile=b['sourceFile'],
                tags=[b['type']], metadata=bmeta))
            _emit_content_pieces(entries, b)


def _block_title(block):
    """Prefer a human title from the block content; fall back to type + id."""
    c = block.get('content', {})
    for key in ('title', 'heading', 'question', 'command', 'text'):
        v = c.get(key)
        if isinstance(v, str) and v.strip():
            return v.strip()[:80]
    return f"{block['type']} · {block['id']}"


_BOOK_TITLES = None


def _book_label(book_id):
    """Resolve BOOK.* → its human title (for citations); falls back to the id."""
    global _BOOK_TITLES
    if _BOOK_TITLES is None:
        _BOOK_TITLES = {}
        try:
            import json
            lib = json.loads((Path(__file__).resolve().parents[3]
                              / 'content-source' / 'library.json').read_text(encoding='utf-8'))
            _BOOK_TITLES = {b['id']: (b.get('title') or b['id']) for b in lib.get('books', [])}
        except Exception:
            pass
    return _BOOK_TITLES.get(book_id, book_id)


def _format_source(src):
    """A block 'source' {book, pages} → a clean citation string, or '' if none."""
    if not isinstance(src, dict) or not src.get('book'):
        return ''
    label = _book_label(src['book'])
    pages = str(src.get('pages', '')).strip()
    return f"{label} · p.{pages}" if pages else label


def _emit_content_pieces(entries, block):
    """Each string/list param of a block becomes a CONTENT-piece entry."""
    STRUCTURAL = {'id', 'source'}  # not user-facing content (source → block citation metadata)
    for key, val in block['content'].items():
        if key in STRUCTURAL or isinstance(val, bool) or isinstance(val, int):
            continue
        if isinstance(val, list):
            text = ' | '.join(str(x) for x in val)
        else:
            text = str(val)
        if not text.strip():
            continue
        piece_id = f"{block['stableId']}.CONTENT.{stable_segment(key)}"
        # Name the piece by its REAL content (the text), not the field key — so the
        # node reads "Introduction to Pentesting", never "heading"/"title"/"body".
        name = ' '.join(text.split())[:70] or key
        entries.append(make_entry(
            piece_id, name, 'SUB_COMPONENT', parentId=block['stableId'],
            description=text[:400], sourceFile=block['sourceFile'],
            metadata={'field': key}))
