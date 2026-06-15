#!/usr/bin/env python3
"""
scaffold_lesson.py — turn an APPROVED blueprint into a DATA lesson (JSON).

WHAT  : reads content-source/blueprints/<course>/<module>/<lesson>.md and writes
          feature/feature-lesson/src/main/assets/lessons/<course>/<lesson>.json
        following the lessons-as-data schema (content-source/LESSON_SCHEMA.md).
WHY   : lessons are DATA, not code. One JSON file per lesson, auto-discovered and
        auto-registered at runtime (LessonAssetLoader). No Kotlin, no aggregator,
        no Application edit, no per-course wiring — drop a blueprint, get a lesson.
        Fully course-agnostic: the course folder is derived from the blueprint.
HOW   : block sequence is the locked teaching rule —
          Mission → Concept → Output → CommandInput → Why → MultipleChoice.
        Refuses to overwrite an existing lesson unless --force. Validates output.

Usage:
  python3 scripts/authoring/scaffold_lesson.py content-source/blueprints/network/network_fundamentals/dns_basics.md
  python3 scripts/authoring/scaffold_lesson.py <blueprint> --force
"""

import json
import re
import subprocess
import sys
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parents[2]
LESSONS_DIR = ROOT / "feature/feature-lesson/src/main/assets/lessons"


def slug(text: str) -> str:
    return re.sub(r"[^a-z0-9]+", "_", str(text).lower()).strip("_")


def parse_blueprint(path: Path) -> dict:
    raw = path.read_text(encoding="utf-8")
    m = re.search(r"^---\s*\n(.*?)\n---\s*\n?(.*)$", raw, re.DOTALL)
    if not m:
        sys.exit(f"  ✗ blueprint has no --- frontmatter --- block: {path}")
    data = yaml.safe_load(m.group(1)) or {}
    data["_notes"] = m.group(2).strip()
    return data


def _fallback_source(bp: dict) -> dict | None:
    """The lesson-level first source — so every block is traceable even without a
    per-block citation."""
    for s in (bp.get("sources") or []):
        if isinstance(s, dict) and s.get("book"):
            return {"book": s["book"], "pages": str(s.get("pages", ""))}
    return None


def _citation(bp: dict, role: str, fallback: dict | None) -> dict | None:
    """Per-block citation: blueprint `citations:` map keyed by block role
    (concept/output/command/why/check/mission) → {book, pages}; else the
    lesson-level fallback so NO block is ever unsourced."""
    c = (bp.get("citations") or {}).get(role)
    if isinstance(c, dict) and c.get("book"):
        return {"book": c["book"], "pages": str(c.get("pages", ""))}
    return fallback


def build_blocks(bp: dict, prefix: str) -> list[dict]:
    """The teaching-rule block sequence, each emitted only when it has content.
    Every block carries a `source` {book, pages} for full traceability."""
    blocks: list[dict] = []
    fb = _fallback_source(bp)

    def add(block: dict, role: str):
        src = _citation(bp, role, fb)
        if src:
            block["source"] = src
        blocks.append(block)

    add({
        "type": "Mission", "id": f"{prefix}_mission",
        "missionNumber": int(bp.get("missionNumber", 1)),
        "objective": bp["objective"],
        "target": bp.get("target", ""), "tool": bp.get("tool", ""),
        "durationMin": int(bp.get("estimatedMinutes", 0)),
        "xpReward": int(bp.get("xpReward", 0)),
        "briefing": bp.get("briefing") or bp["objective"],
    }, "mission")

    if bp.get("concept"):
        add({"type": "Concept", "id": f"{prefix}_concept",
             "title": bp["objective"], "body": bp["concept"]}, "concept")

    if bp.get("expectedOutput"):
        add({"type": "Output", "id": f"{prefix}_output",
             "label": f"$ {bp.get('demoCommand', '')}".strip(),
             "format": "TERMINAL", "text": bp["expectedOutput"].rstrip("\n")}, "output")

    if bp.get("yourTurnCommand") or bp.get("demoCommand"):
        add({"type": "CommandInput", "id": f"{prefix}_cmd",
             "prompt": bp.get("yourTurnPrompt", "Your turn — run it."),
             "command": bp.get("yourTurnCommand", bp.get("demoCommand", "")),
             "hint": bp.get("hint", "Type the command exactly, then press Enter.")}, "command")

    if bp.get("why"):
        add({"type": "Why", "id": f"{prefix}_why", "body": bp["why"]}, "why")

    chk = bp.get("check") or {}
    if chk.get("question") and chk.get("options"):
        add({"type": "MultipleChoice", "id": f"{prefix}_check",
             "question": chk["question"], "options": list(chk["options"]),
             "correctIndex": int(chk.get("correct", 0)),
             "explanation": chk.get("explanation", "")}, "check")
    return blocks


def main() -> int:
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    force = "--force" in sys.argv
    if not args:
        sys.exit("usage: scaffold_lesson.py <blueprint.md> [--force]")

    bp_path = Path(args[0])
    if not bp_path.is_absolute():
        bp_path = ROOT / bp_path
    bp = parse_blueprint(bp_path)

    if bp.get("status") not in ("approved", "authored", "built") and not force:
        sys.exit(f"  ✗ blueprint status is '{bp.get('status')}', not 'approved'. "
                 f"Approve it (or pass --force) before scaffolding.")

    course = slug(str(bp["course"]).replace("COURSE.", ""))   # COURSE.NETWORK -> network
    lesson_id = slug(bp["id"].split(".")[-1])                  # …LESSON.DNS_BASICS -> dns_basics
    out_dir = LESSONS_DIR / course
    out_path = out_dir / f"{lesson_id}.json"
    if out_path.exists() and not force:
        sys.exit(f"  ✗ lesson exists: {out_path.relative_to(ROOT)} (use --force to overwrite)")

    lesson = {
        "id": lesson_id,
        "courseId": course,
        "module": bp.get("module", ""),
        "order": int(bp.get("order", bp.get("missionNumber", 1))),
        "title": bp.get("title", bp["objective"]),
        "xpReward": int(bp.get("xpReward", 15)),
        "estimatedMinutes": int(bp.get("estimatedMinutes", 4)),
        "difficulty": str(bp.get("difficulty", "beginner")),
        "tags": [slug(t.replace("TOPIC.", "")) for t in (bp.get("topics") or [])] or [course],
        "prerequisites": list(bp.get("prerequisites") or []),
        "blocks": build_blocks(bp, lesson_id),
    }

    out_dir.mkdir(parents=True, exist_ok=True)
    out_path.write_text(json.dumps(lesson, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"  ✓ wrote data lesson → {out_path.relative_to(ROOT)} ({len(lesson['blocks'])} blocks)")

    # validate immediately
    rc = subprocess.run([sys.executable, str(ROOT / "scripts/authoring/validate_lessons.py"),
                         str(out_path)], capture_output=True, text=True)
    print("   " + rc.stdout.strip())
    if rc.returncode != 0:
        print(rc.stdout); return rc.returncode
    print("  done. It auto-loads at app startup (no registration needed) and opens via lesson/<id>.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
