#!/usr/bin/env python3
"""
suggest_topics.py — retire ORPHAN books (registered but tagged to no topic) so no
book sits unused and no knowledge is lost.

For every orphan book it reads the cached table of contents and proposes:
  • EXISTING topics it likely covers (match against topics.json) — safe to apply.
  • NEW candidate topics from its prominent chapter titles — for YOUR review.
    TOPIC.* ids are PERMANENT, so new topics are NEVER created automatically;
    they're written to a review file for you to add to topics.json by hand.

Outputs (regenerated each build, report-only):
  content-source/library/topic_suggestions.json   (machine — read by the dashboard)
  content-source/library/topic_suggestions.md      (human — copy-paste ready)

--apply tags each orphan book to its suggested EXISTING topics (writes the editable
library.json `book.topics` field; never touches the permanent topic id set).

Usage:
  python3 scripts/authoring/suggest_topics.py            # report only
  python3 scripts/authoring/suggest_topics.py --apply    # tag books to existing topics
"""

import json
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from add_book import suggest_topics  # reuse the existing-topic matcher
from book_search import search as library_search  # reuse Chunk 1 BM25 + practicality scorer

ROOT = Path(__file__).resolve().parents[2]
LIB = ROOT / "content-source" / "library.json"
TOPICS = ROOT / "content-source" / "topics.json"
TOC = ROOT / "content-source" / "toc"
OUT = ROOT / "content-source" / "library"

# words that mark front/back matter, not learnable topics (matched as substrings)
SKIP_SUBSTR = ("content", "index", "preface", "foreword", "introduction", "about the",
               "appendix", "bibliography", "glossary", "reference", "acknowledg", "cover",
               "title page", "copyright", "dedication", "exercise", "problem set",
               "further reading", "epilogue", "prologue", "colophon", "credits", "errata",
               "foreword", "afterword", "what's new", "whats new", "going further")


def clean_title(t: str) -> str:
    """Strip control chars + leading numbering ('Chapter 7', '7.3', '0x100.', 'III.')."""
    t = str(t).replace("\\r", " ").replace("\\n", " ").replace("\r", " ").replace("\n", " ")
    t = re.sub(r"^\s*(chapter|part|section|appendix)\s+[0-9ivxlc]+[:.\s-]*", "", t, flags=re.I)
    t = re.sub(r"^\s*0x[0-9a-f]+[:.\s)-]*", "", t, flags=re.I)        # hex numbering (Erickson)
    t = re.sub(r"^\s*[0-9]+(\.[0-9]+)*[:.\s)-]+", "", t)
    t = re.sub(r"\s+", " ", t).strip(" .-:—\t")
    return t


def topic_slug(name: str) -> str:
    return "TOPIC." + re.sub(r"[^A-Z0-9]+", "_", name.upper()).strip("_")[:40]


def new_candidates(toc: list[dict], existing_names: list[str], book_title: str, limit: int = 8) -> list[dict]:
    """Chapter-ish titles not already covered by an existing topic match."""
    covered = " ".join(existing_names).lower()
    bt = re.sub(r"[^a-z0-9 ]", " ", book_title.lower())
    bt = re.sub(r"\s+", " ", bt).strip()
    out, seen = [], set()
    for e in toc:
        name = clean_title(e.get("title", ""))
        low = name.lower()
        if len(name) < 5 or len(name) > 55 or low in seen:
            continue
        if any(s in low for s in SKIP_SUBSTR):       # front/back matter
            continue
        if low in covered:                           # an existing topic already covers it
            continue
        # skip the book's own title appearing as a TOC entry (title page / half title)
        nn = re.sub(r"[^a-z0-9 ]", " ", low); nn = re.sub(r"\s+", " ", nn).strip()
        if nn and (nn in bt or bt in nn):
            continue
        seen.add(low)
        out.append({"name": name, "proposed_id": topic_slug(name), "page": e.get("page")})
        if len(out) >= limit:
            break
    return out


def score_candidate(name: str) -> dict:
    """Practical vs theory: search the library for the candidate name and measure how
    many top evidence pages name a real tool (reuses Chunk 1's book_search scorer)."""
    try:
        res, _ = library_search(name, 6, expand=True)
    except Exception:
        return {"practical": False, "practical_score": 0, "tools": []}
    tool_pages = [r for r in res if r.get("practical", 0) > 0]
    tools = sorted({t for r in tool_pages for t in r.get("tools", [])})
    return {
        "practical": len(tool_pages) >= 2,         # ≥2 hands-on evidence pages → practical
        "practical_score": sum(r.get("practical", 0) for r in res),
        "tools": tools[:6],
    }


def analyze():
    lib = json.loads(LIB.read_text(encoding="utf-8"))
    topics = json.loads(TOPICS.read_text(encoding="utf-8")).get("topics", [])
    topic_names = {t["id"]: t.get("name", t["id"]) for t in topics}
    orphans = [b for b in lib.get("books", []) if not b.get("topics")]
    results = []
    for b in orphans:
        tf = TOC / f"{b['id']}.json"
        toc = json.loads(tf.read_text(encoding="utf-8")) if tf.exists() else []
        existing = suggest_topics(toc, topics)
        cands = new_candidates(toc, [topic_names.get(t, t) for t in existing],
                               b.get("title") or b["id"])
        for c in cands:                            # tag each candidate practical vs theory
            c.update(score_candidate(c["name"]))
        cands.sort(key=lambda c: (not c["practical"], -c["practical_score"]))  # practical-first
        results.append({
            "book": b["id"], "title": b.get("title") or b["id"],
            "existing_topics": existing,
            "existing_names": [topic_names.get(t, t) for t in existing],
            "new_candidates": cands,
        })
    return lib, results


def write_reports(results):
    OUT.mkdir(parents=True, exist_ok=True)
    (OUT / "topic_suggestions.json").write_text(
        json.dumps({r["book"]: r for r in results}, indent=2, ensure_ascii=False), encoding="utf-8")
    lines = ["# Topic suggestions for orphan books",
             "",
             "Books below are registered but tagged to no topic. Apply existing matches with",
             "`suggest_topics.py --apply`. New candidates are for YOU to add to topics.json",
             "(TOPIC ids are permanent — never auto-created).", ""]
    for r in results:
        lines.append(f"## {r['title']}  `{r['book']}`")
        if r["existing_topics"]:
            lines.append(f"- ✅ existing topics (auto-appliable): "
                         + ", ".join(f"`{t}`" for t in r["existing_topics"]))
        else:
            lines.append("- existing topics: (none matched)")
        if r["new_candidates"]:
            lines.append("- 🆕 new topic candidates (practical-first; review → add to topics.json):")
            for c in r["new_candidates"]:
                tag = ("🔧 practical" if c.get("practical") else "📖 theory")
                tools = f" [{', '.join(c['tools'])}]" if c.get("tools") else ""
                lines.append(f"    - {tag}  `{c['proposed_id']}`  — \"{c['name']}\" "
                             f"(p.{c['page']}){tools}  ← from {r['book']}")
        lines.append("")
    (OUT / "topic_suggestions.md").write_text("\n".join(lines), encoding="utf-8")


def apply(lib, results) -> int:
    changed = 0
    by_id = {b["id"]: b for b in lib.get("books", [])}
    for r in results:
        if r["existing_topics"]:
            b = by_id[r["book"]]
            merged = sorted(set(b.get("topics") or []) | set(r["existing_topics"]))
            if merged != (b.get("topics") or []):
                b["topics"] = merged
                changed += 1
                print(f"    tagged {r['book']} → {', '.join(r['existing_topics'])}")
    if changed:
        LIB.write_text(json.dumps(lib, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"  ✓ applied existing-topic tags to {changed} book(s)."
          + ("" if changed else " (no existing matches to apply)"))
    return 0


def main() -> int:
    lib, results = analyze()
    write_reports(results)
    n = len(results)
    n_match = sum(1 for r in results if r["existing_topics"])
    n_cand = sum(len(r["new_candidates"]) for r in results)
    n_prac = sum(1 for r in results for c in r["new_candidates"] if c.get("practical"))
    print(f"  ✓ topic suggestions → {(OUT/'topic_suggestions.md').relative_to(ROOT)} "
          f"({n} orphan book(s) · {n_match} with existing matches · "
          f"{n_cand} new candidate(s), {n_prac} practical)")
    if "--apply" in sys.argv:
        return apply(lib, results)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
