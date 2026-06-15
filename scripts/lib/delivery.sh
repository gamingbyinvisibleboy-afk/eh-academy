#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  lib/delivery.sh — assemble ONE self-contained handover folder: delivery/
#
#    delivery/
#      START_HERE.(md|pdf)   ← read first
#      portal/               ← the browsable Platform Portal (open index.html)
#      docs/                 ← guides + PDFs
#      master-book/          ← master book + PDF
#
#  Regenerated each build so it is never stale. Zip delivery/ and send it.
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
PDF="$ROOT/scripts/lib/pdf.sh"
OUT="$ROOT/delivery"

echo "  Assembling delivery/ handover bundle…"
rm -rf "$OUT"
mkdir -p "$OUT/docs" "$OUT/master-book"

# 1) the browsable portal
if [ -d "$ROOT/generated-portal" ]; then
  cp -r "$ROOT/generated-portal" "$OUT/portal"
else
  echo "  WARNING: generated-portal/ missing — run ./scripts/build.sh first"
fi

# 2) START_HERE (ensure a fresh PDF exists)
if [ -f "$ROOT/docs/START_HERE.md" ]; then
  "$PDF" "$ROOT/docs/START_HERE.md" "$ROOT/docs/START_HERE.pdf" \
    "START HERE — EH Academy Platform" >/dev/null 2>&1 || true
  cp "$ROOT/docs/START_HERE.md" "$OUT/START_HERE.md"
  [ -f "$ROOT/docs/START_HERE.pdf" ] && cp "$ROOT/docs/START_HERE.pdf" "$OUT/START_HERE.pdf"
fi

# 3) all docs (md + pdf)
cp "$ROOT"/docs/*.md  "$OUT/docs/" 2>/dev/null || true
cp "$ROOT"/docs/*.pdf "$OUT/docs/" 2>/dev/null || true

# 4) master book (md + pdf)
cp "$ROOT"/master-book/MASTER_BOOK.md  "$OUT/master-book/" 2>/dev/null || true
cp "$ROOT"/master-book/MASTER_BOOK.pdf "$OUT/master-book/" 2>/dev/null || true

# 5) surface the living memory + Onboarding Book at the top level + a README pointer
[ -f "$ROOT/memory/PROJECT_MEMORY.md" ] && cp "$ROOT/memory/PROJECT_MEMORY.md" "$OUT/PROJECT_MEMORY.md"
# 5a) the FULL memory net (hub + manual + registry + nodes + log) so the handover is self-contained
if [ -d "$ROOT/memory" ]; then
  mkdir -p "$OUT/memory"
  cp "$ROOT/memory/PROJECT_MEMORY.md" "$ROOT/memory/MEMORY_SYSTEM.md" \
     "$ROOT/memory/registry.json" "$ROOT/memory/registry.lock.json" \
     "$ROOT/memory/memory-map.html" "$OUT/memory/" 2>/dev/null || true
  cp -r "$ROOT/memory/nodes" "$OUT/memory/nodes" 2>/dev/null || true
  cp -r "$ROOT/memory/log"   "$OUT/memory/log"   2>/dev/null || true
fi
[ -f "$ROOT/docs/ONBOARDING_BOOK.pdf" ] && cp "$ROOT/docs/ONBOARDING_BOOK.pdf" "$OUT/ONBOARDING_BOOK.pdf"
[ -f "$ROOT/docs/INDEX.md" ] && cp "$ROOT/docs/INDEX.md" "$OUT/INDEX.md"
cat > "$OUT/README.md" <<'EOF'
# EH Academy — Handover Package

**Read `PROJECT_MEMORY.md` first.** It is the living bible: it tells anyone — a new
developer *or* a new AI chat — exactly what exists, how to build it, how to add
things, what's done, what's next, and what not to touch. Do what it says.

Then, for deeper reference:
- 👤 Developer → `INDEX.md` → `docs/START_HERE.md` → `docs/PORTAL_USAGE.md`
- 🤖 AI chat  → `INDEX.md` → `docs/FOR_AI_AGENTS.md`
- Browse the product: open `portal/index.html` in any browser.
EOF

SIZE="$(du -sh "$OUT" 2>/dev/null | cut -f1)"
echo "  ✓ delivery/ ready ($SIZE) — send this folder. Open: $OUT/START_HERE.md"
