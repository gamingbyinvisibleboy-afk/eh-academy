#!/usr/bin/env bash
# ─────────────────────────────────────────────────────────────────────────────
#  lib/pdf.sh — the ONE PDF engine. Render a Markdown file to a styled PDF.
#  python-markdown (md→html) + headless chromium (html→pdf). No pandoc.
#
#  Usage: scripts/lib/pdf.sh SOURCE.md [OUTPUT.pdf] [TITLE]
# ─────────────────────────────────────────────────────────────────────────────
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
SRC="${1:?usage: pdf.sh SOURCE.md [OUTPUT.pdf] [TITLE]}"
PDF="${2:-${SRC%.md}.pdf}"
TITLE="${3:-}"
HTML="$(mktemp /tmp/md2pdf_XXXX.html)"

CHROME="$(command -v chromium || command -v chromium-browser || command -v google-chrome || echo /usr/bin/chromium)"

python3 - "$SRC" "$HTML" "$TITLE" <<'PYEOF'
import sys, markdown
src, out, title = sys.argv[1], sys.argv[2], sys.argv[3]
body = markdown.markdown(open(src, encoding='utf-8').read(),
                         extensions=['tables', 'fenced_code', 'toc'])
css = """
@page { margin: 18mm 16mm; }
body{font-family:-apple-system,Segoe UI,Roboto,Helvetica,Arial,sans-serif;
  font-size:11pt;line-height:1.55;color:#1a1f29}
h1{color:#0a7;border-bottom:3px solid #0a7;padding-bottom:6px;font-size:21pt;page-break-before:always}
h1:first-of-type{page-break-before:avoid}
h2{color:#06324a;border-bottom:1px solid #cdd;padding-bottom:4px;margin-top:24px;font-size:14.5pt}
h3{color:#0a5a7a;margin-top:16px;font-size:12pt}
code{background:#f2f4f7;padding:1px 5px;border-radius:4px;font-size:9.5pt;
  font-family:SFMono-Regular,Consolas,monospace;color:#b1004e}
pre{background:#0c1322;color:#cfe;padding:12px 14px;border-radius:8px;overflow:auto;
  font-size:9pt;line-height:1.45}
pre code{background:none;color:inherit;padding:0}
table{border-collapse:collapse;width:100%;margin:12px 0;font-size:10pt}
th{background:#06324a;color:#fff;text-align:left;padding:7px 9px}
td{border-bottom:1px solid #dde;padding:6px 9px;vertical-align:top}
tr:nth-child(even) td{background:#f7f9fb}
blockquote{border-left:4px solid #0a7;background:#f0fbf6;margin:12px 0;
  padding:8px 14px;color:#234;border-radius:0 6px 6px 0}
a{color:#0a7;text-decoration:none}
hr{border:0;border-top:1px solid #e0e6ec;margin:22px 0}
"""
head = f"<h1 style='page-break-before:avoid'>{title}</h1>" if title else ""
open(out, 'w', encoding='utf-8').write(
    f"<!DOCTYPE html><html><head><meta charset='utf-8'><style>{css}</style></head>"
    f"<body>{head}{body}</body></html>")
PYEOF

"$CHROME" --headless --no-sandbox --disable-gpu \
  --print-to-pdf="$PDF" --no-pdf-header-footer "file://$HTML" 2>/dev/null
rm -f "$HTML"
echo "  ✓ PDF → $PDF"
