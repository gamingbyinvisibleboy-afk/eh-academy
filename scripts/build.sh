#!/usr/bin/env bash
# ═════════════════════════════════════════════════════════════════════════════
#  build.sh — THE MASTER SCRIPT. One command builds everything.
#
#  Runs, in order, the small single-purpose steps in scripts/lib/:
#     1. capture.sh       real Compose layout/screenshots (gradlew, auto-found)
#     2. portal.sh        generate the portal + ID-contract + coverage
#     3. master_book.sh   refresh master book stats (+ PDF)
#     4. pdf.sh           regenerate the docs PDFs
#     5. delivery.sh      assemble the single handover folder (delivery/)
#
#  Everything you need is produced from here; the lib/ scripts just attach.
#
#  Usage:
#     ./scripts/build.sh                    full build (real capture + PNGs)
#     ./scripts/build.sh --no-compose       skip Gradle capture (reuse existing)
#     ./scripts/build.sh --no-screenshots   skip chromium PNG rasterization
#     ./scripts/build.sh --strict-capture   FAIL if any UI element is on the mock
#
#  Output: generated-portal/  (browsable)   and   delivery/  (to hand over)
# ═════════════════════════════════════════════════════════════════════════════
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
LIB="$ROOT/lib"
REPO="$(cd "$ROOT/.." && pwd)"

WITH_COMPOSE=true
PORTAL_ARGS=()
for arg in "$@"; do
  case "$arg" in
    --no-compose)     WITH_COMPOSE=false ;;
    --no-screenshots) PORTAL_ARGS+=("--no-screenshots") ;;
    --strict-capture) PORTAL_ARGS+=("--strict-capture") ;;
  esac
done

echo ""
echo "EH Academy — Master Build"
echo "══════════════════════════════════════════════"
echo "  Repo:    $REPO"
echo "  Compose: $($WITH_COMPOSE && echo "real capture" || echo skipped)"
echo "  Args:    ${PORTAL_ARGS[*]:-(full)}"
echo ""

# 0) pre-flight: stop foreign gradle daemons + low-memory warning (laptop guard)
bash "$LIB/preflight.sh"

# 1) real Compose capture (optional)
if $WITH_COMPOSE; then
  bash "$LIB/capture.sh"
  echo ""
fi

# 2) the portal (+ contract + coverage)
bash "$LIB/portal.sh" "${PORTAL_ARGS[@]:-}"

# 2a) auto-register any book dropped into pdf/ (drop → build → registered, never lost),
#     then index search + report library health.
python3 "$REPO/scripts/authoring/add_book.py" 2>/dev/null || echo "  (book auto-register skipped)"
python3 "$REPO/scripts/authoring/library_doctor.py" --auto-ocr 2>/dev/null || true  # scanned books → searchable (before indexing)
python3 "$REPO/scripts/authoring/build_search_index.py" 2>/dev/null || echo "  (search index skipped)"
python3 "$REPO/scripts/authoring/library_doctor.py" 2>/dev/null || true
python3 "$REPO/scripts/authoring/topic_coverage.py" 2>/dev/null || true  # gaps (topics w/ no book) + orphan books
python3 "$REPO/scripts/authoring/knowledge_graph.py" 2>/dev/null || true  # topic↔book↔lesson graph (must precede dashboard — feeds usage counts)
python3 "$REPO/scripts/authoring/suggest_topics.py" 2>/dev/null || true   # orphan books → suggested topics (report-only; --apply tags existing)
python3 "$REPO/scripts/authoring/citation_integrity.py" 2>/dev/null || true  # broken citations (book/page/topic) — report; --strict to gate
python3 "$REPO/scripts/authoring/objective_coverage.py" 2>/dev/null || true  # per-'teaches' objective coverage (needs knowledge.json)
python3 "$REPO/scripts/authoring/library_dashboard.py" 2>/dev/null || true

# 2b) validate data lessons + lint the content tree (outline↔blueprint↔asset) + dashboard
python3 "$REPO/scripts/authoring/validate_lessons.py" || { echo "  ✗ data-lesson validation failed"; exit 1; }
python3 "$REPO/scripts/authoring/lint_content.py" || { echo "  ✗ content lint failed"; exit 1; }
python3 "$REPO/scripts/authoring/content_status.py" 2>/dev/null || echo "  (content status step skipped)"

# 3) master book (stats + PDF)
echo ""
bash "$LIB/master_book.sh" --stats-only || echo "  (master book step skipped)"

# 3b) auto-refresh the living memory metrics (PROJECT_MEMORY.md §7)
bash "$LIB/update_memory.sh" || true

# 3c) memory registry — zero-loss gate: every registered memory file must exist,
#     no orphan/lost/dead-link nodes; then refresh the §11 MEMORY MAP index.
python3 "$REPO/scripts/authoring/memory_registry.py" --strict || { echo "  ✗ memory registry broken — fix before shipping (see above)"; exit 1; }
python3 "$REPO/scripts/authoring/memory_registry.py" --docs 2>/dev/null | tail -1 || true   # guidance-doc coverage (report)
python3 "$REPO/scripts/authoring/memory_index.py" 2>/dev/null || true
python3 "$REPO/scripts/authoring/memory_graph.py" 2>/dev/null || true   # browsable memory-map.html
# 3d) work state: validate (report) + refresh the §12 WORK STATE BOARD + state-board.html
python3 "$REPO/scripts/authoring/work_state.py" --check 2>/dev/null || true
python3 "$REPO/scripts/authoring/work_board.py" 2>/dev/null || true
python3 "$REPO/scripts/authoring/portal_memory_link.py" 2>/dev/null || true  # link map + board into the portal header
# keep the session log bounded: archive past-month logs, keep the current month live
CURLOG="$REPO/memory/log/$(date +%Y-%m).md"
for lf in "$REPO"/memory/log/*.md; do
  [ -e "$lf" ] && [ "$lf" != "$CURLOG" ] || continue
  mkdir -p "$REPO/memory/log/archive" && mv "$lf" "$REPO/memory/log/archive/" 2>/dev/null \
    && echo "  archived old session log $(basename "$lf")"
done

# 4) docs PDFs + the assembled Onboarding Book
if [ -f "$REPO/docs/PORTAL_USAGE.md" ]; then
  bash "$LIB/pdf.sh" "$REPO/docs/PORTAL_USAGE.md" "$REPO/docs/PORTAL_USAGE.pdf" \
    "Platform Portal — Usage Guide" >/dev/null 2>&1 || true
fi
bash "$LIB/onboarding.sh" >/dev/null 2>&1 || echo "  (onboarding book step skipped)"

# 5) the single handover folder
echo ""
bash "$LIB/delivery.sh" || echo "  (delivery step skipped)"

echo ""
echo "══════════════════════════════════════════════"
echo "✓ Build complete"
echo "  Browse:    file://$REPO/generated-portal/index.html"
echo "  Read first: $REPO/docs/INDEX.md  (or ONBOARDING_BOOK.pdf)"
echo "  Hand over:  $REPO/delivery/   (zip & send)"
echo ""
