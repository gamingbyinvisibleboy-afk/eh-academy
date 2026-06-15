#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  watch_ui_map.sh
#
#  Watches the entire project for changes and auto-regenerates ui_map.html
#  whenever any relevant file is saved.
#
#  Watched file types:
#    *.kt           — any Kotlin change (new button, icon, colour, label, screen)
#    *_course.json  — course content change (new topic/lesson)
#    *Entry.kt      — course accent colour or metadata change
#
#  Does NOT need inotifywait — uses find -newer polling, works on any Linux.
#
#  Usage:
#    ./scripts/watch_ui_map.sh          # poll every 2s (default)
#    ./scripts/watch_ui_map.sh 5        # poll every 5s
#
#  Leave this running in a terminal tab while you code.
#  Refresh browser to see the updated ui_map.html.
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
INTERVAL="${1:-2}"

# Directories to watch
WATCH_DIRS=("$ROOT/feature" "$ROOT/core" "$ROOT/app")

# Stamp file — we compare file mtimes against this
STAMP="$(mktemp)"
trap 'rm -f "$STAMP"' EXIT
touch "$STAMP"

echo ""
echo "  ⟳  Watching for changes — ui_map.html will rebuild on every save"
echo "     Open: file://$ROOT/preview/ui_map.html"
echo "     Press Ctrl+C to stop"
echo ""

# Run once immediately on start
bash "$ROOT/scripts/authoring/generate_ui_map.sh"

while true; do
    sleep "$INTERVAL"

    # Find any watched file newer than our stamp
    changed=""
    for dir in "${WATCH_DIRS[@]}"; do
        [ -d "$dir" ] || continue
        changed=$(find "$dir" \
            \( -name "*.kt" -o -name "*_course.json" \) \
            -newer "$STAMP" 2>/dev/null | head -1)
        [ -n "$changed" ] && break
    done

    if [ -n "$changed" ]; then
        # Update stamp FIRST so we don't re-trigger on the output file
        touch "$STAMP"

        # Show which file changed (make it readable)
        rel="${changed#$ROOT/}"
        echo "  [SAVED] $rel"

        # Rebuild
        bash "$ROOT/scripts/authoring/generate_ui_map.sh"
    fi
done
