#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  lib/check_done.sh — "are you actually done?" gate.
#
#  Verifies the Definition of Done from PROJECT_MEMORY.md:
#    1. the portal was built (registry_export.json exists & is recent)
#    2. UI capture coverage is 100% / strict gate passes
#    3. the ID contract is intact
#    4. a Session Log entry exists for TODAY
#
#  Prints exactly what's missing and exits non-zero if anything fails.
#  Run this before you call a task finished.
# ─────────────────────────────────────────────────────────────────────────────
set -uo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
GEN="$ROOT/tools/portal-generator"
OUT="$ROOT/generated-portal"
MEM="$ROOT/memory/PROJECT_MEMORY.md"
fail=0
ok()   { echo "  ✅ $1"; }
bad()  { echo "  ❌ $1"; fail=1; }

echo "Definition-of-Done check"
echo "────────────────────────"

# 1. portal built
if [ -f "$OUT/registry_export.json" ]; then ok "portal built (registry_export.json present)"
else bad "portal not built — run ./scripts/build.sh"; fi

# 2 + 3. coverage 100% + contract intact (re-run the real checks)
if python3 "$GEN/coverage.py" "$OUT" --strict >/tmp/cd_cov.txt 2>&1; then
  ok "$(grep -o 'UI capture coverage:.*' /tmp/cd_cov.txt | head -1)"
else
  bad "strict capture FAILED — some UI is on the HTML mock:"; sed 's/^/      /' /tmp/cd_cov.txt
fi
if python3 "$GEN/book/check_id_contract.py" >/tmp/cd_id.txt 2>&1; then
  ok "ID contract intact"
else
  bad "ID contract VIOLATION:"; sed 's/^/      /' /tmp/cd_id.txt
fi

# 3b. memory registry intact (zero missing / orphan / lost / dead-link)
if python3 "$ROOT/scripts/authoring/memory_registry.py" --strict >/tmp/cd_mem.txt 2>&1; then
  ok "memory registry intact (0 missing / 0 orphan / 0 lost / 0 dead links)"
else
  bad "memory registry BROKEN:"; grep FAIL /tmp/cd_mem.txt | sed 's/^/      /'
fi

# 3c. work state valid (paused/in-progress items have a resume point)
if python3 "$ROOT/scripts/authoring/work_state.py" --strict >/tmp/cd_ws.txt 2>&1; then
  ok "$(grep -o 'work state valid — .*' /tmp/cd_ws.txt | head -1)"
else
  bad "work state INVALID (e.g. paused/in-progress without a resume note):"; grep FAIL /tmp/cd_ws.txt | sed 's/^/      /'
fi

# 4. a Session Log entry dated today (now in memory/log/, not §10 of the hub)
TODAY="$(date '+%Y-%m-%d')"
if grep -rqs "### $TODAY" "$ROOT/memory/log/"; then
  ok "Session Log has an entry for today ($TODAY)"
else
  bad "no Session Log entry for today ($TODAY) — append one to memory/log/$(date '+%Y-%m').md"
fi

echo "────────────────────────"
if [ "$fail" -eq 0 ]; then echo "✅ DONE — all checks pass."; else
  echo "❌ NOT done — fix the ❌ items above."; fi
exit "$fail"
