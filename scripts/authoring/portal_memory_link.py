#!/usr/bin/env python3
"""portal_memory_link.py — surface the memory map inside the generated portal.

Copies memory/memory-map.html into generated-portal/ and injects a "🧠 Memory"
link into the portal header (idempotent — safe to run every build). The portal is
regenerated each build, so this runs as a post-step after both are generated.
"""
import os, shutil

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
SRC = os.path.join(ROOT, "memory", "memory-map.html")
PORTAL = os.path.join(ROOT, "generated-portal")
INDEX = os.path.join(PORTAL, "index.html")
MARK = "<!-- mem-link -->"
LOGO = '<span class="logo">⬡ PORTAL</span>'
LINK = (f'{MARK}<a class="logo" href="memory-map.html" style="margin-left:14px;text-decoration:none" title="The project memory net">🧠 Memory</a>'
        f'<a class="logo" href="state-board.html" style="margin-left:10px;text-decoration:none" title="What is in progress / paused / next">🗂 Board</a>')


def main():
    if not os.path.isdir(PORTAL):
        print("  (portal not built — skipping memory link)")
        return
    if os.path.isfile(SRC):
        shutil.copy(SRC, os.path.join(PORTAL, "memory-map.html"))
    board = os.path.join(ROOT, "memory", "state-board.html")
    if os.path.isfile(board):
        shutil.copy(board, os.path.join(PORTAL, "state-board.html"))
    if os.path.isfile(INDEX):
        html = open(INDEX).read()
        if MARK not in html and LOGO in html:
            html = html.replace(LOGO, LOGO + LINK, 1)
            open(INDEX, "w").write(html)
            print("  ✓ memory map linked into portal header (generated-portal/memory-map.html)")
        else:
            print("  memory map already linked / header not found")


if __name__ == "__main__":
    main()
