#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  lib/onboarding.sh — assemble the single Onboarding Book (md + pdf).
#
#  Concatenates the docs/ chapters in reading order into one document a new
#  developer or AI chat can read top-to-bottom. Called by build.sh.
#
#    docs/ONBOARDING_BOOK.md   (combined)
#    docs/ONBOARDING_BOOK.pdf  (via lib/pdf.sh — chromium, no pandoc)
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
DOCS="$ROOT/docs"
PDF="$ROOT/scripts/lib/pdf.sh"
OUT="$DOCS/ONBOARDING_BOOK.md"

# reading order: map → AI bootstrap → dev overview → command reference
CHAPTERS=(INDEX.md FOR_AI_AGENTS.md START_HERE.md PORTAL_USAGE.md)

: > "$OUT"
for c in "${CHAPTERS[@]}"; do
  if [ -f "$DOCS/$c" ]; then
    cat "$DOCS/$c" >> "$OUT"
    printf '\n\n---\n\n' >> "$OUT"
  fi
done
echo "  onboarding book → $OUT"

[ -x "$PDF" ] && "$PDF" "$OUT" "$DOCS/ONBOARDING_BOOK.pdf" "EH Academy — Onboarding Book" \
  || echo "  (PDF step skipped)"
