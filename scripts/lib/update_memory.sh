#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  lib/update_memory.sh — auto-refresh the metrics block in PROJECT_MEMORY.md §7.
#
#  Reads the freshly built artifacts and rewrites the text between the
#  <!-- AUTO:STATE:START --> / <!-- AUTO:STATE:END --> markers. No one edits
#  these numbers by hand. Called by build.sh after the portal step.
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
MEM="$ROOT/memory/PROJECT_MEMORY.md"
[ -f "$MEM" ] || exit 0

python3 - "$ROOT" "$MEM" <<'PYEOF'
import json, sys, re
from datetime import datetime
from pathlib import Path

root, mem_path = Path(sys.argv[1]), Path(sys.argv[2])

def load(p):
    try:
        return json.loads((root / p).read_text(encoding='utf-8'))
    except Exception:
        return {}

cov  = load('generated-portal/coverage.json')
reg  = load('generated-portal/registry_export.json')
lock = load('master-book/id_contract.lock.json')

total_obj = reg.get('stats', {}).get('totalEntries', '?')
covd, tot, pct = cov.get('covered', '?'), cov.get('total', '?'), cov.get('percent', '?')
unc = cov.get('uncovered', 0)
gate = 'PASS ✅' if unc == 0 else f'FAIL — {unc} on HTML mock ❌'
locked = len(lock.get('ids', [])) if lock else '?'
ver = lock.get('version', '?') if lock else '?'
now = datetime.now().strftime('%Y-%m-%d %H:%M')

block = (
    f"**Auto-updated {now}:**\n"
    f"- Total portal objects: **{total_obj}**\n"
    f"- UI capture coverage: **{covd}/{tot} ({pct}%)** · strict gate: **{gate}**\n"
    f"- Locked stable IDs: **{locked}** (contract v{ver})\n"
)

text = mem_path.read_text(encoding='utf-8')
new = re.sub(
    r'<!-- AUTO:STATE:START -->.*?<!-- AUTO:STATE:END -->',
    '<!-- AUTO:STATE:START -->\n' + block + '<!-- AUTO:STATE:END -->',
    text, flags=re.DOTALL)
if new != text:
    mem_path.write_text(new, encoding='utf-8')
    print(f"  PROJECT_MEMORY.md state refreshed ({covd}/{tot} coverage, {total_obj} objects)")
PYEOF
