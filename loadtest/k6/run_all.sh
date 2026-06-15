#!/usr/bin/env bash
# Run all k6 load test scenarios sequentially
# Usage: BASE_URL=https://api.ehacademy.app ./loadtest/k6/run_all.sh
# Requires: k6 installed (https://k6.io/docs/getting-started/installation/)

set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:3000}"
RESULTS_DIR="loadtest/results/$(date +%Y%m%d-%H%M%S)"
mkdir -p "$RESULTS_DIR"

echo "=================================================="
echo "  EH Academy Load Tests"
echo "  BASE_URL: $BASE_URL"
echo "  Results:  $RESULTS_DIR"
echo "=================================================="

run_test() {
  local name=$1
  local script=$2
  echo ""
  echo "--- Running: $name ---"
  k6 run \
    --out json="$RESULTS_DIR/${name}.json" \
    --summary-export="$RESULTS_DIR/${name}-summary.json" \
    -e BASE_URL="$BASE_URL" \
    "$script"
}

run_test "auth"          "loadtest/k6/scenarios/auth.js"
run_test "progress_sync" "loadtest/k6/scenarios/progress_sync.js"
run_test "leaderboard"   "loadtest/k6/scenarios/leaderboard.js"
run_test "config_cdn"    "loadtest/k6/scenarios/config_cdn.js"

echo ""
echo "=================================================="
echo "  All tests complete. Results saved to $RESULTS_DIR"
echo "  For spike/soak tests run manually:"
echo "    k6 run loadtest/k6/scenarios/spike_test.js"
echo "    k6 run loadtest/k6/scenarios/soak_test.js"
echo "=================================================="
