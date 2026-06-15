#!/usr/bin/env python3
"""
semantic_index.py — OPTIONAL local neural semantic index for the book library.

Lets book_search.py --semantic find pages by MEANING (not just shared words), e.g.
"how does a name become an address" → DNS pages even when they don't use those words.

DESIGN — memory-safe & opt-in (this machine swap-freezes under load, see PROJECT_MEMORY §9):
  • Uses fastembed (light CPU/ONNX embeddings — NOT torch). ~130 MB model, no GPU.
  • A RAM preflight REFUSES to build when free memory is low, so it never freezes.
  • Never auto-installs heavy deps: if fastembed is missing it prints the install line
    and exits. You opt in explicitly.
  • Vectors live in a SEPARATE db (content-source/semantic.db). library.db is wiped &
    rebuilt every run by build_search_index.py — vectors must not live there.

Usage:
  python3 scripts/authoring/semantic_index.py --status     # is it built? how big?
  python3 scripts/authoring/semantic_index.py --build      # build (RAM-gated; idempotent)
  python3 scripts/authoring/semantic_index.py --build --rebuild   # force a fresh build

NOTE: --build is the only heavy step. Run it when the machine has RAM headroom.
"""

import sqlite3
import struct
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LIB_DB = ROOT / "content-source" / "library.db"      # FTS pages (source of text)
VEC_DB = ROOT / "content-source" / "semantic.db"     # our vectors (separate, persistent)

MODEL = "BAAI/bge-small-en-v1.5"   # 384-dim, CPU/ONNX, small + fast
DIM = 384
MIN_FREE_MB = 3000                 # refuse to build below this (no-freeze rule)
BATCH = 64                         # small batches cap peak RAM


def free_mb() -> int:
    """Available RAM in MB from /proc/meminfo (Linux). -1 if unknown."""
    try:
        for line in Path("/proc/meminfo").read_text().splitlines():
            if line.startswith("MemAvailable:"):
                return int(line.split()[1]) // 1024
    except Exception:
        pass
    return -1


def pack(vec) -> bytes:
    return struct.pack(f"{len(vec)}f", *vec)


def unpack(blob: bytes):
    return struct.unpack(f"{len(blob)//4}f", blob)


# ---- status ---------------------------------------------------------------------

def cmd_status() -> int:
    if not VEC_DB.exists():
        print("  semantic index: NOT built (run --build when RAM is free).")
        print(f"    would embed from {LIB_DB.relative_to(ROOT)} → {VEC_DB.relative_to(ROOT)}")
        return 0
    con = sqlite3.connect(VEC_DB)
    try:
        n = con.execute("SELECT COUNT(*) FROM vectors").fetchone()[0]
        meta = dict(con.execute("SELECT k, v FROM meta").fetchall())
    except sqlite3.OperationalError:
        con.close()
        print("  semantic index: present but unreadable — rebuild with --build --rebuild.")
        return 0
    con.close()
    print(f"  semantic index: BUILT — {n:,} page vectors")
    print(f"    model {meta.get('model', '?')} · dim {meta.get('dim', '?')}")
    return 0


# ---- build ----------------------------------------------------------------------

def cmd_build(rebuild: bool) -> int:
    if not LIB_DB.exists():
        print("  ✗ no library.db — run build_search_index.py first.")
        return 1
    if VEC_DB.exists() and not rebuild:
        print("  semantic index already built (use --rebuild to force). Nothing to do.")
        return 0

    # 1) RAM preflight — never freeze the laptop.
    fm = free_mb()
    if fm != -1 and fm < MIN_FREE_MB:
        print(f"  ✗ RAM preflight: only {fm} MB free (need ≥ {MIN_FREE_MB} MB).")
        print("    Refusing to build — this honors the no-freeze rule (PROJECT_MEMORY §9).")
        print("    Close other apps / stop gradle daemons, then retry --build.")
        return 1

    # 2) fastembed must be installed explicitly (no silent heavy install).
    try:
        from fastembed import TextEmbedding  # type: ignore
    except Exception:
        print("  ✗ fastembed not installed (it's the light CPU/ONNX embedder, not torch).")
        print("    Install it in a dedicated venv, then re-run --build:")
        print("      python3 -m venv content-source/.semantic-venv")
        print("      content-source/.semantic-venv/bin/pip install fastembed")
        print("      content-source/.semantic-venv/bin/python "
              "scripts/authoring/semantic_index.py --build")
        return 1

    # 3) embed pages in small batches → separate vectors db.
    src = sqlite3.connect(LIB_DB)
    rows = src.execute("SELECT book_id, page, text FROM pages").fetchall()
    src.close()
    print(f"  embedding {len(rows):,} page(s) with {MODEL} (batches of {BATCH})…")

    if VEC_DB.exists():
        VEC_DB.unlink()
    out = sqlite3.connect(VEC_DB)
    out.execute("CREATE TABLE meta(k TEXT PRIMARY KEY, v TEXT)")
    out.execute("CREATE TABLE vectors(book_id TEXT, page INTEGER, vec BLOB)")
    out.executemany("INSERT INTO meta(k, v) VALUES (?, ?)",
                    [("model", MODEL), ("dim", str(DIM))])

    model = TextEmbedding(model_name=MODEL)
    done = 0
    for i in range(0, len(rows), BATCH):
        batch = rows[i:i + BATCH]
        texts = [r[2][:2000] for r in batch]   # cap chars/page to bound memory
        vecs = list(model.embed(texts))
        out.executemany(
            "INSERT INTO vectors(book_id, page, vec) VALUES (?,?,?)",
            [(b[0], b[1], pack(v)) for b, v in zip(batch, vecs)],
        )
        done += len(batch)
        if i % (BATCH * 10) == 0:
            out.commit()
            print(f"    … {done:,}/{len(rows):,}")
    out.commit()
    out.close()
    print(f"  ✓ semantic index → {VEC_DB.relative_to(ROOT)} ({done:,} vectors, {MODEL})")
    return 0


def main() -> int:
    args = sys.argv[1:]
    if "--build" in args:
        return cmd_build("--rebuild" in args)
    # default + --status
    return cmd_status()


if __name__ == "__main__":
    raise SystemExit(main())
