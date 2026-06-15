#!/usr/bin/env python3
"""
book_search.py — deep, ranked search across the whole book library to find what to
teach and where it's covered. No ML required (a local neural layer is optional, see
semantic_index.py). Built on the existing FTS5 index (library.db).

What it does beyond search_library.py's flat hits:
  • BM25 ranking + highlighted snippets — top pages with the matched terms in
    [context], so you see WHY a page matched, not just that it did.
  • Query expansion via the editable ontology (content-source/search_synonyms.json) —
    so "sniff traffic" also finds tcpdump / wireshark / pcap pages. The pragmatic
    semantic layer that works today.
  • Practicality boost — pages that name real tools (nslookup, nmap, tcpdump…) and
    action verbs (scan/capture/resolve…) rank above pure theory, so you get
    hands-on content to teach from.
  • --topics — from the top pages, proposes TOPIC.* candidates with book+page
    evidence (practical-first), feeding the research/blueprint step directly.

Usage:
  python3 scripts/authoring/book_search.py "arp spoofing"
  python3 scripts/authoring/book_search.py "sniff traffic" --limit 15
  python3 scripts/authoring/book_search.py "name resolution" --topics
  python3 scripts/authoring/book_search.py "tcp handshake" --no-expand   # literal only
"""

import json
import re
import sqlite3
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DB = ROOT / "content-source" / "library.db"
VEC_DB = ROOT / "content-source" / "semantic.db"   # optional neural index (semantic_index.py)
ONTOLOGY = ROOT / "content-source" / "search_synonyms.json"
TOPICS = ROOT / "content-source" / "topics.json"

WORD = re.compile(r"[a-z0-9][a-z0-9.+_-]*")


# ---- ontology / query expansion -------------------------------------------------

def load_ontology() -> dict:
    if ONTOLOGY.exists():
        return json.loads(ONTOLOGY.read_text(encoding="utf-8"))
    return {"concepts": {}, "practical_signals": {"tools": [], "verbs": []}}


def expand_terms(query: str, onto: dict, expand: bool) -> list[str]:
    """The literal query phrase plus, if expand, every term of any concept it mentions."""
    q = query.lower().strip()
    terms = [q]
    if not expand:
        return terms
    seen = {q}
    for concept, words in onto.get("concepts", {}).items():
        hay = concept + " " + " ".join(words)
        # the concept fires if the query mentions the concept name or any of its terms
        if concept in q or any(w in q for w in words) or any(w in hay for w in [q]):
            for w in [concept, *words]:
                if w not in seen:
                    seen.add(w)
                    terms.append(w)
    return terms


def fts_query(terms: list[str]) -> str:
    """OR every term for the FTS5 MATCH expression. Each term is split into bare
    alphanumeric words and ALWAYS phrase-quoted, so hyphens/punctuation (e.g.
    'Pseudo-code', 'If-Then-Else') can't be misread as FTS operators or column filters."""
    parts = []
    for t in terms:
        toks = re.findall(r"[a-z0-9]+", t.lower())
        if not toks:
            continue
        parts.append('"' + " ".join(toks) + '"')   # always quote → no operator ambiguity
    # dedupe, keep order
    out, s = [], set()
    for p in parts:
        if p not in s:
            s.add(p)
            out.append(p)
    return " OR ".join(out)


# ---- practicality scoring -------------------------------------------------------

def practicality(text: str, onto: dict) -> tuple[int, list[str]]:
    """How hands-on a page is: count distinct tool names + action verbs it uses."""
    low = text.lower()
    sig = onto.get("practical_signals", {})
    hits = []
    for tool in sig.get("tools", []):
        if re.search(r"\b" + re.escape(tool) + r"\b", low):
            hits.append(tool)
    verbs = sum(1 for v in sig.get("verbs", []) if re.search(r"\b" + re.escape(v) + r"\b", low))
    score = len(hits) * 3 + verbs            # tools weigh more than verbs
    return score, hits


# ---- optional neural semantic rerank --------------------------------------------

def semantic_rerank(query: str, results: list[dict]) -> bool:
    """Blend cosine similarity (query vs page embeddings) into each result's rank.

    Returns True if the semantic layer was applied. Falls back silently-but-noted to
    BM25 when the index or fastembed is absent — never crashes.
    """
    if not VEC_DB.exists():
        print("  (semantic index not built — using BM25; build it with semantic_index.py)")
        return False
    try:
        from fastembed import TextEmbedding  # type: ignore
    except Exception:
        print("  (fastembed not installed — using BM25; see semantic_index.py --build)")
        return False
    import math
    import sqlite3 as _sq
    con = _sq.connect(VEC_DB)
    want = {(r["book"], r["page"]): r for r in results}
    vecs = {}
    for bid, page, blob in con.execute("SELECT book_id, page, vec FROM vectors"):
        if (bid, page) in want:
            vecs[(bid, page)] = struct_unpack(blob)
    con.close()
    if not vecs:
        print("  (semantic index has no vectors for these pages — using BM25)")
        return False
    qv = list(TextEmbedding(model_name="BAAI/bge-small-en-v1.5").embed([query]))[0]
    qn = math.sqrt(sum(x * x for x in qv)) or 1.0
    for key, r in want.items():
        pv = vecs.get(key)
        if not pv:
            continue
        dot = sum(a * b for a, b in zip(qv, pv))
        pn = math.sqrt(sum(x * x for x in pv)) or 1.0
        cos = dot / (qn * pn)
        r["rank"] += cos * 8.0          # cosine in [-1,1]; weight comparable to bm25/practical
    results.sort(key=lambda r: r["rank"], reverse=True)
    return True


def struct_unpack(blob: bytes):
    import struct
    return struct.unpack(f"{len(blob)//4}f", blob)


# ---- search ---------------------------------------------------------------------

def search(query: str, limit: int, expand: bool, pool: int = 120, semantic: bool = False) -> list[dict]:
    if not DB.exists():
        print("  ✗ no search index (content-source/library.db). Run build_search_index.py first.")
        return [], []
    onto = load_ontology()
    terms = expand_terms(query, onto, expand)
    match = fts_query(terms)
    con = sqlite3.connect(DB)
    try:
        rows = con.execute(
            "SELECT book_id, title, page, text, "
            "  snippet(pages, 3, '[', ']', ' … ', 12) AS snip, "
            "  bm25(pages) AS score "
            "FROM pages WHERE pages MATCH ? ORDER BY score LIMIT ?",
            (match, pool),
        ).fetchall()
    except sqlite3.OperationalError as e:
        con.close()
        print(f"  ✗ FTS query failed ({e}). Try --no-expand or a simpler query.")
        return [], []
    con.close()

    results = []
    for bid, title, page, text, snip, bm in rows:
        pscore, tools = practicality(text, onto)
        # blend relevance (bm25 is negative; lower=better) with practicality.
        combined = (-bm) + pscore * 0.6
        results.append({
            "book": bid, "title": title or "", "page": page,
            "snippet": re.sub(r"\s+", " ", snip).strip(),
            "tools": tools, "practical": pscore, "bm25": bm, "rank": combined,
        })
    results.sort(key=lambda r: r["rank"], reverse=True)
    if semantic:
        semantic_rerank(query, results)   # reranks the full pool in place, then we slice
    return results[:limit], terms


def cmd_search(query: str, limit: int, expand: bool, semantic: bool = False):
    res, terms = search(query, limit, expand, semantic=semantic)
    if not res:
        print(f'  search "{query}" — no matches.')
        return
    extra = len(terms) - 1
    note = f" (+{extra} related terms)" if expand and extra > 0 else ""
    print(f'  🔎 "{query}"{note} — top {len(res)} page(s), practical-first:\n')
    for r in res:
        flag = ("🔧 " + ",".join(r["tools"][:4])) if r["tools"] else "· theory"
        print(f"  {r['book']:<24} p{r['page']:<5} {flag}")
        print(f"      «{r['title'][:46]}»")
        print(f"      {r['snippet'][:160]}")
        print()


# ---- topic candidate discovery --------------------------------------------------

def existing_topic_terms() -> set[str]:
    if not TOPICS.exists():
        return set()
    ts = json.loads(TOPICS.read_text(encoding="utf-8")).get("topics", [])
    return {re.sub(r"[^a-z0-9]+", "_", t["id"].split(".", 1)[-1].lower()).strip("_") for t in ts}


def topic_slug(name: str) -> str:
    return "TOPIC." + re.sub(r"[^A-Z0-9]+", "_", name.upper()).strip("_")[:40]


def cmd_topics(query: str, limit: int, expand: bool):
    """Propose a TOPIC.* from the top evidence pages — practical-first, with book+pages."""
    res, terms = search(query, max(limit, 8), expand)
    if not res:
        print(f'  no evidence pages for "{query}" — nothing to propose.')
        return
    name = query.strip().title()
    pid = topic_slug(query)
    exists = topic_slug(query).split(".", 1)[-1].lower() in existing_topic_terms()
    # group evidence by book, practical pages first
    by_book: dict = {}
    for r in sorted(res, key=lambda r: (-r["practical"], r["page"])):
        by_book.setdefault((r["book"], r["title"]), []).append(r)
    practical_pages = sum(1 for r in res if r["practical"] > 0)
    print(f'  💡 topic candidate for "{query}":\n')
    print(f"    id:    {pid}" + ("   ⚠ a topic with this slug already exists" if exists else ""))
    print(f"    name:  {name}")
    print(f"    practical evidence: {practical_pages}/{len(res)} page(s) name a tool\n")
    print("    sources (paste into topics.json after review — pages are evidence hits, refine the range):")
    for (bid, title), rs in by_book.items():
        pages = sorted({r["page"] for r in rs})
        tools = sorted({t for r in rs for t in r["tools"]})
        tline = f"   🔧 {', '.join(tools[:6])}" if tools else ""
        span = f"{min(pages)}-{max(pages)}" if len(pages) > 1 else str(pages[0])
        print(f"      • {bid:<22} pages {', '.join(map(str, pages[:8]))}  → range \"{span}\"{tline}")
    print("\n    (TOPIC ids are permanent — add to topics.json by hand after confirming the page range.)")


def main() -> int:
    args = sys.argv[1:]
    expand = "--no-expand" not in args
    semantic = "--semantic" in args
    limit = 10
    if "--limit" in args:
        i = args.index("--limit")
        if i + 1 < len(args):
            limit = int(args[i + 1])
    want_topics = "--topics" in args
    flags = {"--no-expand", "--topics", "--semantic", "--limit", str(limit)}
    query = " ".join(a for a in args if a not in flags and not a.isdigit())
    if not query.strip():
        print(__doc__)
        return 1
    if want_topics:
        cmd_topics(query, limit, expand)
    else:
        cmd_search(query, limit, expand, semantic=semantic)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
