#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  lib/preflight.sh — keep the laptop alive during heavy builds.
#
#  Why: gradle daemons accumulate (IDE imports, other projects, other gradle
#  versions). With 5-7 × multi-GB daemons resident, the 21-module capture run
#  swap-freezes a 15GB machine (seen 2026-06-13). This pre-flight:
#    1. kills gradle daemons of OTHER versions than this project's wrapper
#       (never needed by this build; they respawn on demand elsewhere),
#    2. warns when available memory is still low so the user can close apps.
#
#  Runs automatically from build.sh before the capture step. Safe to re-run.
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"

WRAPPER_VERSION="$(grep -oE 'gradle-[0-9.]+[0-9]' "$ROOT/gradle/wrapper/gradle-wrapper.properties" | head -1 | cut -d- -f2)"

# 1) kill gradle daemons that do NOT match the project's wrapper version
KILLED=0
while read -r pid args; do
  ver="$(grep -oE 'GradleDaemon [0-9.]+' <<<"$args" | awk '{print $2}')"
  [ -z "$ver" ] && continue
  if [ "$ver" != "$WRAPPER_VERSION" ]; then
    kill "$pid" 2>/dev/null && KILLED=$((KILLED+1)) || true
  fi
done < <(pgrep -af 'GradleDaemon' || true)
[ "$KILLED" -gt 0 ] && echo "  [preflight] stopped $KILLED foreign gradle daemon(s) (≠ $WRAPPER_VERSION)"

# 2) low-memory warning (capture + chromium need ~3GB headroom)
AVAIL_MB="$(awk '/MemAvailable/ {print int($2/1024)}' /proc/meminfo)"
if [ "$AVAIL_MB" -lt 3000 ]; then
  echo "  [preflight] ⚠ only ${AVAIL_MB}MB memory available — close browser/IDE"
  echo "              tabs or the build may freeze the machine."
fi

exit 0
