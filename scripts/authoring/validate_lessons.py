#!/usr/bin/env python3
"""
validate_lessons.py — schema-check every data lesson BEFORE it ships.

WHAT  : validates lesson JSON files against the lessons-as-data schema (mirrors
        feature-lesson engine/LessonJson.kt) — required fields, known block types,
        per-block required params, unique ids.
WHY   : data lessons lose compile-time checking; this replaces it. Run in the
        build so a malformed lesson fails fast instead of being skipped silently
        on-device.
HOW   : scans the lessons asset dir (default) or any paths/dirs passed as args.

Usage:
  python3 scripts/authoring/validate_lessons.py            # default lessons dir
  python3 scripts/authoring/validate_lessons.py <file|dir> ...
Exit code 1 if any lesson is invalid.
"""

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DEFAULT_DIR = ROOT / "feature/feature-lesson/src/main/assets/lessons"

# block type -> required param keys (id+type are required on every block)
BLOCK_REQUIRED = {
    "Mission":        ["objective"],
    "Why":            ["body"],
    "Concept":        ["title", "body"],
    "Theory":         ["title", "body"],
    "Usage":          ["description", "syntax"],
    "Example":        ["code"],
    "RealWorld":      ["scenario", "relevance"],
    "Warning":        ["text"],
    "Tip":            ["text"],
    "Hint":           ["text"],
    "Output":         ["text"],
    "Solution":       ["command", "explanation"],
    "Summary":        ["points"],
    "CommandInput":   ["prompt", "command"],
    "TextQuestion":   ["question", "correctAnswer"],
    "MultipleChoice": ["question", "options", "correctIndex"],
    "Challenge":      ["description"],
    "Assessment":     ["title", "questions"],
}


def validate_block(b: dict, where: str, errs: list):
    if not isinstance(b, dict):
        errs.append(f"{where}: block is not an object"); return
    bid = b.get("id", "?")
    t = b.get("type")
    if "id" not in b:
        errs.append(f"{where}: block missing 'id'")
    if not t:
        errs.append(f"{where} (id={bid}): block missing 'type'"); return
    if t not in BLOCK_REQUIRED:
        errs.append(f"{where} (id={bid}): unknown block type '{t}'"); return
    for k in BLOCK_REQUIRED[t]:
        if k not in b or b[k] in (None, "", []):
            errs.append(f"{where} (id={bid}, type={t}): missing required '{k}'")
    if t == "MultipleChoice" and isinstance(b.get("options"), list):
        ci = b.get("correctIndex", 0)
        if not isinstance(ci, int) or not (0 <= ci < len(b["options"])):
            errs.append(f"{where} (id={bid}): correctIndex {ci} out of range")
    if t == "Assessment":
        for i, q in enumerate(b.get("questions", []) or []):
            validate_block(q, f"{where}.questions[{i}]", errs)


def validate_lesson(path: Path, seen_ids: dict, errs: list):
    try:
        d = json.loads(path.read_text(encoding="utf-8"))
    except (json.JSONDecodeError, OSError) as e:
        errs.append(f"{path.name}: invalid JSON — {e}"); return
    name = path.name
    for k in ("id", "title", "blocks"):
        if k not in d:
            errs.append(f"{name}: lesson missing '{k}'")
    lid = d.get("id")
    if lid:
        if lid in seen_ids:
            errs.append(f"{name}: duplicate lesson id '{lid}' (also in {seen_ids[lid]})")
        else:
            seen_ids[lid] = name
    blocks = d.get("blocks")
    if not isinstance(blocks, list) or not blocks:
        errs.append(f"{name}: 'blocks' must be a non-empty array")
    else:
        for i, b in enumerate(blocks):
            validate_block(b, f"{name}.blocks[{i}]", errs)


def main() -> int:
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    targets = [Path(a) for a in args] if args else [DEFAULT_DIR]
    files = []
    for t in targets:
        t = t if t.is_absolute() else ROOT / t
        if t.is_dir():
            files += sorted(t.rglob("*.json"))
        elif t.is_file():
            files.append(t)
    errs: list = []
    seen: dict = {}
    for f in files:
        validate_lesson(f, seen, errs)
    if errs:
        print(f"  ✗ lesson validation FAILED ({len(errs)} issue(s)):")
        for e in errs:
            print(f"      - {e}")
        return 1
    print(f"  ✓ lessons valid: {len(files)} file(s), {len(seen)} unique ids")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
