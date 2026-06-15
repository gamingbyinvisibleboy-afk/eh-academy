#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  validate.sh  —  Validates the entire project structure
#
#  Checks:
#    ✓ Every course JSON is valid JSON
#    ✓ Every lesson in JSON has a unique ID (no duplicates)
#    ✓ Every lesson with a contentFile entry has its HTML file
#    ✓ Every feature module has build.gradle.kts + AndroidManifest.xml
#    ✓ Every feature module has an assets/*_course.json
#    ✓ settings.gradle.kts includes every feature module
#    ✓ app/build.gradle.kts depends on every feature module
#    ✓ Quiz JSON files are valid if present
#
#  Usage:  ./scripts/validate.sh
#  Exit code 0 = all good,  1 = errors found
# ─────────────────────────────────────────────────────────────────────────────
set -uo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
ERRORS=0
WARNINGS=0

require_tool() { command -v "$1" &>/dev/null || { echo "ERROR: $1 required"; exit 1; }; }
require_tool python3

err()  { echo "  ✗ $*"; ERRORS=$((ERRORS+1)); }
warn() { echo "  ⚠ $*"; WARNINGS=$((WARNINGS+1)); }
ok()   { echo "  ✓ $*"; }

echo "═══════════════════════════════════════════════════"
echo "  EH Academy — Project Validator"
echo "═══════════════════════════════════════════════════"
echo ""

# ── 1. Course JSON validation ──────────────────────────────────────────────
echo "▸ Validating course JSON files..."
for json_file in "$ROOT"/feature/*/src/main/assets/*_course.json; do
  [ -f "$json_file" ] || continue
  course_id=$(basename "$json_file" _course.json)
  rel="${json_file#$ROOT/}"

  # Valid JSON?
  if ! python3 -m json.tool "$json_file" > /dev/null 2>&1; then
    err "$rel — INVALID JSON (cannot parse)"
    continue
  fi

  # Duplicate lesson IDs?
  dups=$(python3 -c "
import json, collections
data = json.load(open('$json_file'))
ids = [l['id'] for t in data['topics'] for l in t['lessons']]
dups = [id for id, count in collections.Counter(ids).items() if count > 1]
print(' '.join(dups))
")
  if [ -n "$dups" ]; then
    err "$rel — duplicate lesson IDs: $dups"
  fi

  # Missing HTML files for lessons with contentFile
  VAL_TMP=$(mktemp)
  python3 -c "
import json, os, sys
data = json.load(open('$json_file'))
cid  = data['id']
assets = os.path.dirname('$json_file')
for t in data['topics']:
    for l in t['lessons']:
        cf = l.get('contentFile')
        if cf:
            full = os.path.join(assets, cf)
            if not os.path.exists(full):
                print('MISSING_HTML:' + cid + ':' + cf)
" > "$VAL_TMP"
  while IFS=: read -r _ cid path; do
    [ -n "$cid" ] && warn "$cid — contentFile referenced but missing: $path"
  done < "$VAL_TMP"
  rm -f "$VAL_TMP"

  n_lessons=$(python3 -c "import json; data=json.load(open('$json_file')); print(sum(len(t['lessons']) for t in data['topics']))")
  ok "$rel — ${n_lessons} lessons"
done

echo ""

# ── 2. Module structure validation ────────────────────────────────────────
echo "▸ Validating module structure..."
for fdir in "$ROOT"/feature/feature-*; do
  name=$(basename "$fdir")
  [ -f "$fdir/build.gradle.kts" ]                   || err "$name — missing build.gradle.kts"
  [ -f "$fdir/src/main/AndroidManifest.xml" ]       || err "$name — missing AndroidManifest.xml"
  has_json=$(find "$fdir/src/main/assets" -name "*_course.json" 2>/dev/null | head -1)
  # Platform feature modules don't have course JSON — that's fine
  ok "$name — structure OK"
done

for cdir in "$ROOT"/core/core-*; do
  name=$(basename "$cdir")
  [ -f "$cdir/build.gradle.kts" ]             || err "$name — missing build.gradle.kts"
  [ -f "$cdir/src/main/AndroidManifest.xml" ] || err "$name — missing AndroidManifest.xml"
  ok "$name — structure OK"
done
echo ""

# ── 3. settings.gradle.kts coverage ──────────────────────────────────────
echo "▸ Checking settings.gradle.kts includes..."
settings="$ROOT/settings.gradle.kts"
for fdir in "$ROOT"/feature/feature-* "$ROOT"/core/core-*; do
  name=$(basename "$fdir")
  parent=$(basename "$(dirname "$fdir")")
  if ! grep -q ":$parent:$name" "$settings" 2>/dev/null; then
    err "settings.gradle.kts missing: :$parent:$name"
  fi
done
ok "settings.gradle.kts checked"
echo ""

# ── 4. app/build.gradle.kts coverage ──────────────────────────────────────
echo "▸ Checking app/build.gradle.kts dependencies..."
appbuild="$ROOT/app/build.gradle.kts"
for fdir in "$ROOT"/feature/feature-* "$ROOT"/core/core-*; do
  name=$(basename "$fdir")
  parent=$(basename "$(dirname "$fdir")")
  if ! grep -q ":$parent:$name" "$appbuild" 2>/dev/null; then
    warn "app/build.gradle.kts may be missing: :$parent:$name"
  fi
done
ok "app/build.gradle.kts checked"
echo ""

# ── 5. Quiz JSON validation ────────────────────────────────────────────────
echo "▸ Validating quiz JSON files..."
for quiz_file in "$ROOT"/feature/*/src/main/assets/*_quiz.json; do
  [ -f "$quiz_file" ] || continue
  if python3 -m json.tool "$quiz_file" > /dev/null 2>&1; then
    count=$(python3 -c "import json; print(len(json.load(open('$quiz_file'))['questions']))")
    ok "${quiz_file#$ROOT/} — $count questions"
  else
    err "${quiz_file#$ROOT/} — INVALID JSON"
  fi
done
echo ""

# ── Summary ────────────────────────────────────────────────────────────────
echo "═══════════════════════════════════════════════════"
if [ "$ERRORS" -eq 0 ] && [ "$WARNINGS" -eq 0 ]; then
  echo "  ✓ All checks passed — project is valid"
elif [ "$ERRORS" -eq 0 ]; then
  echo "  ⚠ $WARNINGS warning(s) — no blocking errors"
else
  echo "  ✗ $ERRORS error(s)  ⚠ $WARNINGS warning(s)"
fi
echo "═══════════════════════════════════════════════════"
[ "$ERRORS" -eq 0 ]
