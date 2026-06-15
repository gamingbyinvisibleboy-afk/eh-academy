#!/usr/bin/env python3
"""
common.py — shared helpers for all portal-generator modules.

Every scanner/renderer imports from here. Keep this file small:
only helpers used by 2+ modules belong here.
"""

import re
import html
from pathlib import Path

# Repo root: tools/portal-generator/common.py → repo
ROOT = Path(__file__).resolve().parent.parent.parent


# ── file helpers ──────────────────────────────────────────────────────────────

def readf(p):
    try:
        return Path(p).read_text(encoding='utf-8', errors='ignore')
    except OSError:
        return ''


def rel(p):
    """Path relative to repo root, as string."""
    return str(Path(p).relative_to(ROOT))


# ── Kotlin source extraction ──────────────────────────────────────────────────

def extract_string_const(src, name):
    m = re.search(rf'const val {name}\s*=\s*"([^"]*)"', src)
    return m.group(1) if m else None


def extract_int_const(src, name):
    m = re.search(rf'const val {name}\s*=\s*(\d+)', src)
    return int(m.group(1)) if m else None


def extract_list(src, name):
    m = re.search(rf'val {name}\s*=\s*listOf\(([^)]*)\)', src, re.DOTALL)
    if not m:
        return []
    return re.findall(r'"([^"]*)"', m.group(1))


def extract_difficulty(src):
    m = re.search(r'val DIFFICULTY\s*=\s*Difficulty\.(\w+)', src)
    return m.group(1).lower() if m else 'beginner'


def to_hex(color_val):
    try:
        n = int(color_val, 16) if color_val.lower().startswith('0x') else int(color_val)
        return '#' + format(n & 0xFFFFFF, '06X')
    except (ValueError, AttributeError):
        return '#00FF88'


# ── stable IDs ────────────────────────────────────────────────────────────────

def stable_segment(raw):
    """'what-is termux.v2' → 'WHAT_IS_TERMUX_V2'"""
    return re.sub(r'[^A-Z0-9]+', '_', raw.upper()).strip('_')


def to_stable_lesson_id(lesson_id):
    return 'LESSON.' + stable_segment(lesson_id)


def to_stable_course_id(course_id):
    return 'COURSE.' + stable_segment(course_id)


def slug(stable_id):
    """Stable ID → filesystem/URL-safe page name. Dots are kept (hierarchy stays visible)."""
    return re.sub(r'[^a-z0-9.]+', '-', stable_id.lower()).strip('-')


# ── HTML helpers ──────────────────────────────────────────────────────────────

def esc(s):
    return html.escape(str(s), quote=True)


def make_entry(id, name, type, parentId=None, description='', tags=None,
               metadata=None, sourceFile='', version=1, isDevOnly=False):
    """Canonical PlatformEntry dict — mirrors core-registry PlatformEntry.kt."""
    return {
        'id': id,
        'name': name,
        'type': type,
        'parentId': parentId,
        'description': description,
        'tags': tags or [],
        'metadata': metadata or {},
        'sourceFile': sourceFile,
        'version': version,
        'isDevOnly': isDevOnly,
    }
