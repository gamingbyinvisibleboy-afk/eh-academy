---
id: MEM.SYSTEM.LIBRARY
title: Library pipeline (books, search, knowledge graph)
type: system
covers: [content-source/library, content-source/library.json, scripts/authoring/book_search.py, scripts/authoring/index_books.py]
links: [MEM.SYSTEM.CONTENT]
status: active
updated: 2026-06-14
---

# Library pipeline (books, search, knowledge graph)

> Drop a PDF in `pdf/` → next build registers, dedupes, indexes, health-checks it. Nothing lost.

## What it is / where it lives
- `library.json` (BOOK.* flat registry — a book covers many topics), `text/` + `toc/` caches, `library.db` (FTS5, generated).
- Build step 2a (`scripts/authoring/`): `add_book.py` (auto-register, dedupe by hash) → `library_doctor.py --auto-ocr`
  → `build_search_index.py` (FTS5, 1 row/page) → `topic_coverage.py` → `knowledge_graph.py` → `suggest_topics.py`
  → `citation_integrity.py` → `objective_coverage.py` → `library_dashboard.py`.
- Browse: `content-source/library/index.html` (hub) + knowledge.html / coverage.html / objectives.html.
- Search: `book_search.py "query"` (BM25 + ontology `search_synonyms.json` + practicality boost);
  `search_library.py --list|--new|--dupes|--book "name"`.

## Rules & gotchas
- Books are a FLAT library, NOT per-course — the Topic Index cross-references.
- `library.db` + `semantic.db` are GENERATED (wiped/rebuilt each run) — gitignored. Don't hand-edit.
- Semantic layer (`semantic_index.py`) is opt-in, refuses to build below 3 GB free RAM (no-freeze rule).
- Lessons declare sources in BLUEPRINT frontmatter (`topics:` + `sources:`); that feeds the knowledge graph.

## Related
- [[MEM.SYSTEM.CONTENT]] — consumes library sources to author lessons.
- [[MEM.ENV.LAPTOP]] — the RAM guard on the semantic index.
