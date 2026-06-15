#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  lib/master_book.sh
#  Assembles master-book/*.md into one document, injecting live platform
#  statistics from generated-portal/registry_export.json. Called by build.sh.
#
#  Modes:
#    scripts/lib/master_book.sh              # full: stats + combined book + PDF
#    scripts/lib/master_book.sh --stats-only # only regenerate stats chapter
#
#  Outputs:
#    master-book/08_statistics.md       (auto-generated, do not edit)
#    master-book/MASTER_BOOK.md         (combined, full mode)
#    master-book/MASTER_BOOK.pdf        (chromium route via lib/pdf.sh, full mode)
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
BOOK="$ROOT/master-book"
EXPORT="$ROOT/generated-portal/registry_export.json"
STATS_ONLY=false

for arg in "$@"; do
  [ "$arg" = "--stats-only" ] && STATS_ONLY=true
done

# ── regenerate the statistics chapter from the registry export ───────────────
if [ -f "$EXPORT" ]; then
  python3 - "$EXPORT" "$BOOK/08_statistics.md" <<'PYEOF'
import json, sys
from datetime import datetime
reg = json.load(open(sys.argv[1]))
s = reg['stats']
rows = [
    ("Courses (total)",      s.get('courses', 0)),
    ("  · modern",           s.get('coursesModern', 0)),
    ("  · legacy",           s.get('coursesLegacy', 0)),
    ("Lessons (total)",      s.get('lessons', 0)),
    ("  · modern",           s.get('lessonsModern', 0)),
    ("  · legacy",           s.get('lessonsLegacy', 0)),
    ("Blocks",               s.get('blocks', 0)),
    ("Block types",          s.get('blockTypes', 0)),
    ("Features",             s.get('features', 0)),
    ("Screens",              s.get('screens', 0)),
    ("UI components",        s.get('uiComponents', 0)),
    ("Total portal objects", s.get('totalEntries', 0)),
]
table = "\n".join(f"| {k} | {v} |" for k, v in rows)
out = f"""# Chapter 8 — Live Platform Statistics

> **Auto-generated — do not edit.** Regenerated on every
> `./scripts/build.sh` from `generated-portal/registry_export.json`.

Generated: {reg.get('generatedAt', '')}

| Metric | Count |
|---|---|
{table}

Every one of these objects has a stable ID and its own portal page. Browse
them from `generated-portal/index.html`.
"""
open(sys.argv[2], 'w', encoding='utf-8').write(out)
print(f"  master book stats updated ({s.get('totalEntries', 0)} objects)")
PYEOF
else
  echo "  (no registry_export.json yet — run ./scripts/build.sh first)"
fi

$STATS_ONLY && exit 0

# ── full mode: concatenate chapters in order ─────────────────────────────────
COMBINED="$BOOK/MASTER_BOOK.md"
: > "$COMBINED"
for f in $(ls "$BOOK"/*.md | grep -v 'MASTER_BOOK.md' | sort); do
  cat "$f" >> "$COMBINED"
  printf '\n\n---\n\n' >> "$COMBINED"
done
echo "  combined book → $COMBINED"

# ── PDF (chromium route via md_to_pdf.sh — no pandoc needed) ─────────────────
if [ -x "$ROOT/scripts/lib/pdf.sh" ]; then
  "$ROOT/scripts/lib/pdf.sh" "$COMBINED" "$BOOK/MASTER_BOOK.pdf" "EH Academy — Master Book" \
    || echo "  (PDF step failed — MASTER_BOOK.md is ready)"
else
  echo "  (md_to_pdf.sh missing — skipping PDF; MASTER_BOOK.md is ready)"
fi
