#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  lib/capture.sh — capture REAL Compose layout/screenshots (JDK+Gradle).
#
#  Auto-discovers EVERY module with a *PortalCaptureTest and runs its Roborazzi
#  record task. Output → <module>/build/portal-capture/. No device/emulator.
#  Add a capture test to any module and it is picked up automatically.
#
#  Usage: scripts/lib/capture.sh        (skips itself if ./gradlew is absent)
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"

[ -x "$ROOT/gradlew" ] || { echo "  [capture] ./gradlew not found — skipping"; exit 0; }

mapfile -t TASKS < <(
  find "$ROOT" -path '*/src/test/*PortalCaptureTest.kt' 2>/dev/null \
    | sed -E "s|^$ROOT/||; s|/src/test/.*||; s|/|:|g; s|^|:|; s|$|:recordRoborazziDebug|" \
    | sort -u
)
if [ "${#TASKS[@]}" -eq 0 ]; then
  echo "  [capture] no *PortalCaptureTest found — skipping"
  exit 0
fi

echo "  [capture] real Compose layout (Roborazzi, ${#TASKS[@]} modules)…"
printf '            %s\n' "${TASKS[@]}"
# --max-workers=1 serializes the capture so only ONE module renders at a time.
# Deep-course paths produce large bitmaps (full hex snake); two big renders in
# parallel exhaust the 15GB laptop (OOM/freeze, see PROJECT_MEMORY §9). Slower,
# but safe — "one gradle run at a time".
( cd "$ROOT" && ./gradlew "${TASKS[@]}" -q --max-workers=1 ) \
  && echo "  [capture] ✓ complete" \
  || echo "  [capture] WARNING: failed — tagged elements fall back to HTML mock"
