#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  generate_quiz.sh
#  Creates a quiz JSON scaffold from a course's *_course.json.
#  If a quiz file already exists, it adds questions for any NEW topics only.
#
#  Usage:
#    ./scripts/generate_quiz.sh pentest     # scaffold quiz for pentest
#    ./scripts/generate_quiz.sh             # scaffold for ALL courses
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
TARGET="${1:-}"
require_tool() { command -v "$1" &>/dev/null || { echo "ERROR: $1 required"; exit 1; }; }
require_tool python3

python3 - "$ROOT" "$TARGET" <<'PYEOF'
import json, os, sys

root   = sys.argv[1]
target = sys.argv[2]

for fdir in sorted(os.listdir(f"{root}/feature")):
    assets = f"{root}/feature/{fdir}/src/main/assets"
    if not os.path.isdir(assets):
        continue
    for fname in os.listdir(assets):
        if not fname.endswith("_course.json"):
            continue
        cid = fname.replace("_course.json", "")
        if target and cid != target:
            continue

        data = json.load(open(f"{assets}/{fname}"))
        quiz_path = f"{assets}/{cid}_quiz.json"

        # Load existing quiz or start fresh
        if os.path.exists(quiz_path):
            existing = json.load(open(quiz_path))
            existing_ids = {q["id"] for q in existing["questions"]}
            mode = "update"
        else:
            existing = {"courseId": cid, "questions": []}
            existing_ids = set()
            mode = "create"

        added = 0
        for topic in data["topics"]:
            tid = topic["id"]
            # Create 3 scaffold questions per topic
            for i in range(1, 4):
                qid = f"{tid}_q{i}"
                if qid in existing_ids:
                    continue
                existing["questions"].append({
                    "id":           qid,
                    "question":     f"[TODO] Question {i} about: {topic['title']}",
                    "options":      [
                        "[TODO] Option A — correct answer",
                        "[TODO] Option B",
                        "[TODO] Option C",
                        "[TODO] Option D"
                    ],
                    "correctIndex": 0,
                    "explanation":  f"[TODO] Explain why option A is correct for this {topic['title']} question.",
                    "difficulty":   "medium"
                })
                added += 1

        with open(quiz_path, "w") as f:
            json.dump(existing, f, indent=2)

        print(f"  [{mode.upper()}] {cid}_quiz.json — {added} scaffold questions added ({len(existing['questions'])} total)")
PYEOF
echo ""
echo "Quiz scaffolds done. Edit each *_quiz.json to replace [TODO] placeholders with real questions."
echo "Run ./scripts/validate.sh to verify JSON is still valid after editing."
