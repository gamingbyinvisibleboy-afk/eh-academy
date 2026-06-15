# CONTENT_SYSTEM.md — how lessons are made (the what / how / why)

> This is the manual for the **content factory**: how unlimited reference books
> become unlimited lessons, cleanly and traceably. It is to *content* what
> `PROJECT_MEMORY.md` is to the *app*. Read it before authoring any lesson.

---

## 0. THE ONE RULE

**Lessons are GENERATED from sources, never written from memory.**
Every lesson is grounded in a real reference book (accurate, deep, citable) and
follows one fixed teaching style. The chain is:

```
books (pdf/) ─▶ library.json ─▶ topics.json ─▶ blueprint ─▶ scaffold ─▶ Lesson.kt ─▶ portal
   register       index           research      design       generate     author      build
```

Same DNA as the app: **stable IDs (locked & permanent), source-is-truth,
small single-job files, one build loop, self-documenting.**

---

## 1. THE BACKBONE — registries (small, append-only, queryable)

| File | What | Stable IDs |
|---|---|---|
| `content-source/library.json` | every reference book | `BOOK.*` |
| `content-source/topics.json` | topic → which books+pages teach it | `TOPIC.*` |
| `content-source/blueprints/<course>/<module>/<lesson>.md` | per-lesson design contract | the lesson id |
| `content-source/status.json` | AUTO production dashboard (planned→built) | — |

Cached so thousands of books stay cheap to use (never re-parse a raw PDF):
`content-source/text/<BOOK.ID>.txt` (full text) and
`content-source/toc/<BOOK.ID>.json` (bookmarks: `[{title,page,depth}]`).

**ID rule:** `BOOK.*` and `TOPIC.*` ids are permanent — never rename or delete.
Add new ones; the app's ID contract already forbids breaking locked ids.

---

## 2. THE SCRIPTS (in `scripts/authoring/`)

| Script | Does | Run when |
|---|---|---|
| `index_books.py` | caches each book's TOC + full text; backfills page counts | after adding a book to `library.json` (`--force` to rebuild) |
| `scaffold_lesson.py <blueprint.md>` | turns an **approved** blueprint into a compilable lesson folder + appends it to the course aggregator | after a blueprint is approved |
| `content_status.py` | regenerates `status.json` (the dashboard) | every build (wired into `build.sh`) |

---

## 3. THE TEACHING RULE (locked block sequence — every lesson)

```
Mission        → the goal as a "mission", not a definition
Concept (≤2 lines) → the LIVE phenomenon ("google.com = 142.250.80.46. That's DNS.")
Output (real)  → the command's actual captured output
CommandInput   → the learner runs it themselves
Why            → why it matters, AFTER they've seen it
MultipleChoice → quick check
```

**Lead with the live thing; name it after. No dates / inventors / port-number
memorization in the opener. Every command must produce output we actually ran.**
`content-source/blueprints/_TEMPLATE.md` is the canonical blueprint; copy it.

---

## 4. THE PER-LESSON LOOP (research per lesson — fully parallel, never big-bang)

```
1 RESEARCH   query topics.json + the cached text/TOC (+ targeted internet for
             current tool syntax) → write content-source/research/<course>/<lesson>.md,
             cite BOOK.* + pages, capture the REAL command output.
2 BLUEPRINT  copy _TEMPLATE.md → fill the contract → set status: approved   ← GATE (human review)
3 SCAFFOLD   python3 scripts/authoring/scaffold_lesson.py <blueprint>        → lesson folder
4 AUTHOR     refine the generated blocks with the sourced content + real output
5 BUILD      ./scripts/build.sh  → portal page + real capture
6 DONE       status flips to "built"; lock new ids; PROJECT_MEMORY session log
```

Each lesson is independent → the course grows to thousands of lessons without
ever rewriting what came before.

---

## 5. ADD A NEW BOOK (one folder, one command — scales to thousands)
Books are a **flat library**, NOT filed by course (a networking book also covers
crypto, a pentest book also covers networking). The Topic Index (`topics.json`)
says which book+pages cover which topic — that cross-cutting layer is the point.

1. **Drop the PDF in `pdf/`** (any subject — that's the one folder).
2. `python3 scripts/authoring/add_book.py` → for every NEW pdf: reads title/author/
   pages, assigns a permanent `BOOK.*` id, caches text+TOC, **detects duplicates**
   (content hash — a renamed copy is caught), registers it, and suggests topics.
   Idempotent: re-run anytime; only new books are added. **Nothing is lost** —
   `build.sh` even warns if a pdf/ book is still unregistered.
3. See / find books (you never browse the folder at scale):
   - **Browser dashboard** `content-source/library/index.html` — a card per book
     (cover, health badge) + a fuzzy search box to check "do I already have this?"
     before adding. Regenerated each build.
   - `search_library.py --book "rough name"` — CLI fuzzy "do we have it?" → YES/NO
   - `search_library.py --list` — every book
   - `search_library.py --new` — pdfs not yet registered
   - `search_library.py --dupes` — duplicate books
   - `search_library.py "arp spoofing"` — full-text search across ALL books → book + pages
   - **`book_search.py "<query>"`** — DEEP ranked search for *finding what to teach*:
     BM25 ranking + `[highlighted]` snippets, **query expansion** via the editable
     `search_synonyms.json` ontology (so "sniff traffic" also finds tcpdump/wireshark/
     pcap), and a **practicality boost** (pages naming real tools rank first). Add
     `--topics` to turn the top pages into a `TOPIC.*` candidate with book+page evidence;
     `--semantic` for the optional neural layer; `--no-expand` for literal-only.
   - **`semantic_index.py --build`** — OPTIONAL local neural index (fastembed, CPU/ONNX)
     for meaning-based search. RAM-gated (refuses below 3 GB free — no-freeze rule) and
     never auto-installs; run it only when the machine has headroom. `book_search.py
     --semantic` uses it when built, else falls back to BM25.
4. As you research lessons, add `TOPIC.*` rows in `topics.json` pointing at the books.
   Check **`content-source/library/coverage.html`** (the 🎯 topic-coverage report, also
   `topic_coverage.py`) to see which topics have NO book (gaps to fill), which books
   are tagged to no topic (orphans), and any drift between topics.json and library.json.

**Knowledge is never lost — the topic is the reuse unit.** A TOPIC is researched from
book pages ONCE; every lesson that needs it reuses the same `TOPIC.*` instead of
re-researching. The 🧠 **knowledge graph** (`content-source/library/knowledge.html`,
built by `knowledge_graph.py`) shows it all, both directions, automatically:
  - **TOPIC** → which books + exact page numbers teach it, and which lessons use it (+ count)
  - **BOOK** → which topics it feeds, which lessons it sources, which pages are cited
  - **LESSON** → which topics + books + page numbers it is built from
It also flags **unsourced built lessons** (built but citing no topic/book) so no
knowledge slips in untraceable. The graph reads the **blueprint frontmatter** —
so EVERY lesson blueprint must declare `topics: [TOPIC.*]` and `sources: [{book, pages}]`.
The dashboard book cards link straight into the graph ("feeds N topics · used by M lessons").

**Per-block citations (optional, recommended).** A blueprint can pin a specific
book+page to a specific block via a `citations:` map, keyed by block role
(`mission · concept · output · command · why · check`):

```yaml
sources:
  - { book: BOOK.TANENBAUM_CN5, pages: "611-619" }
citations:
  concept: { book: BOOK.TANENBAUM_CN5,    pages: "611-613" }
  output:  { book: BOOK.STEVENS_TCPIP_V1, pages: "290-292" }
```

`scaffold_lesson.py` writes a `source` onto every block (the per-block citation, or
`sources[0]` as fallback — so NO block is ever unsourced). The **portal lesson/block
pages then show "📖 <Book> · p.N"** on each block plus a per-lesson Sources summary.

**Orphan books never sit unused.** `suggest_topics.py` (runs each build, report-only)
scans every orphan book (tagged to no topic), reads its TOC, and proposes existing
`TOPIC.*` matches + new candidate topics from its chapters →
`content-source/library/topic_suggestions.md` (and the dashboard shows "💡 suggested"
on orphan cards). Apply the safe existing matches with `suggest_topics.py --apply`;
**new TOPIC ids are never auto-created** (they're permanent) — add reviewed ones to
`topics.json` by hand.

**One screen for everything — the Library Hub.** Open `content-source/library/index.html`:
a health banner shows, in one glance, **topic gaps · orphan books · unsourced lessons ·
broken citations · research-blocked objectives · objectives-covered %** (green/red, each
links to its report), plus nav to 🧠 knowledge / 🎯 coverage / 🎓 objectives / 💡 suggestions.
Two build-time guards keep it honest:
  - `citation_integrity.py` — every citation must point at a real book + an in-range page
    + a real topic (report-only in build; `--strict` fails CI on any broken link).
  - `objective_coverage.py` — every lesson's `teaches:` objective is classified
    covered / built-unsourced / planned-sourced / **research-blocked (no book)** so no
    promised objective is silently un-sourced or un-built.

**Quality is self-checking.** Every build runs `library_doctor.py` (flags scanned /
no-text-layer / missing-metadata books) and `library_doctor.py --auto-ocr` (any
scanned book is OCR'd once via tesseract+poppler so it becomes searchable instead of
silently dead — install `tesseract-ocr poppler-utils` to enable; otherwise it just
warns). Manual single-book OCR: `library_doctor.py --ocr BOOK.ID`.

**Books are old — combine with the live web.** When researching a lesson, use books
for depth/fundamentals AND a web search for current tool syntax/versions/output;
cite BOTH (`BOOK.* p.NNN` and the url) in the blueprint `sources`.

## 6. ADD A NEW COURSE'S CONTENT (one-time per course)
1. Add the course to `CONTENT_TARGETS` in `scaffold_lesson.py` (where its
   `Lesson.kt` files live + package + aggregator name).
2. Make that feature module depend on `:feature:feature-lesson` (build.gradle.kts).
3. After the first lesson is scaffolded, register the aggregator once in
   `EthicalHackingApplication.onCreate`:
   `LessonRegistry.register(<COURSE>_LESSONS)`.
4. From then on, every new lesson is just: blueprint → scaffold → author → build.

---

## 7. DEFINITION OF DONE — a lesson is finished only when ALL are true
1. Its blueprint exists and is `status: approved` (sources cited: `BOOK.* + pages`).
2. `expectedOutput` is from a REAL command run, not invented.
3. It follows the teaching-rule block sequence (§3).
4. `./scripts/build.sh` is clean; the lesson shows in the portal with real capture.
5. New `BOOK.*`/`TOPIC.*`/lesson ids are locked; `status.json` shows it `built`.
6. A `PROJECT_MEMORY.md` §10 session-log entry is appended.

> Books currently registered: see `library.json` (9 networking titles as of
> 2026-06-14: Tanenbaum, Stevens TCP/IP, Wireshark, Forshaw, Bejtlich, 2× NSA,
> Erickson, Android cheatsheet). First course to author: **Network**, module
> **Network Fundamentals**, starting with the DNS lesson (`blueprints/network/
> network_fundamentals/dns_basics.md` is the worked example).
