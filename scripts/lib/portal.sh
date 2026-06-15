#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  lib/portal.sh — generate the Platform Portal from source + checks.
#
#    scan → previews → (PNGs) → overlay real Compose → pages → search index
#    then: ID-contract check, UI capture-coverage report.
#
#  Usage: scripts/lib/portal.sh [--no-screenshots] [--strict-capture]
#  Output: generated-portal/
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
GEN="$ROOT/tools/portal-generator"
OUT="$ROOT/generated-portal"

EXTRA=""; STRICT=""
for arg in "$@"; do
  [ "$arg" = "--no-screenshots" ] && EXTRA="--no-screenshots"
  [ "$arg" = "--strict-capture" ] && STRICT="--strict"
done

command -v python3 >/dev/null || { echo "ERROR: python3 required"; exit 1; }

# scan → previews → PNGs+layout → overlay → pages → search
python3 "$GEN/main.py" "$OUT" $EXTRA

# ID contract: every locked ID must still exist (fails build if not)
python3 "$GEN/book/check_id_contract.py"

# Interaction graph: every opens/navigatesTo edge target must exist (no dead ends)
python3 "$GEN/book/check_edges.py"

# UI capture coverage (report always; --strict-capture fails on any mock)
python3 "$GEN/coverage.py" "$OUT" $STRICT
