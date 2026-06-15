# STRUCTURE.md — how a course is organized (Duolingo-granular, scalable)

> The content hierarchy, the ordering, the folder layout, and how every page of
> every lesson is planned and previewed BEFORE it ships. Pairs with
> `CONTENT_SYSTEM.md` (the books→lesson factory) and `LESSON_SCHEMA.md` (the page
> data). Read this to understand how thousands of small lessons stay organized.

## The hierarchy (5 levels)
```
COURSE            Network Security
└─ SECTION        Network Fundamentals          (a big area)
   └─ TOPIC       DNS                            (one subject)
      └─ LESSON   "What is DNS?"                 (ONE tiny idea — Duolingo-small)
         └─ PAGE  Mission / Concept / Output / CommandInput / Quiz   (blocks)
```
**Rule of granularity:** a LESSON teaches ONE thing (one concept, or 1–2 commands).
A TOPIC is split into MANY small lessons (concept → practice → quiz → boss), never
one big page. This is what makes it feel like Duolingo and stay engaging.

## Lesson types (the `type` field)
| type | purpose | typical blocks |
|---|---|---|
| `concept`   | teach one idea, show it live | Mission → Concept → Output → (mini-check) |
| `practice`  | learner runs the real command | Mission → CommandInput → Why |
| `quiz`      | check understanding | Mission → MultipleChoice ×N |
| `drill`     | timed/lives recall | Mission → CommandInput ×N |
| `boss`      | topic capstone challenge | Mission → Challenge → Summary |

## Ordering (explicit — "which is first/next/last")
Every level has an integer `order`. The course **outline** file is the single
source of order; reorder by editing it. The app path + storyboard read this order.

## Folder layout (mirrors the hierarchy — fully browsable)
```
content-source/
├── outlines/<course>.outline.json          ← the COURSE MAP (sections→topics→lessons, ordered)
├── blueprints/<course>/<section>/<topic>/<lesson>.md   ← per-lesson design contract
└── storyboard/<course>/index.html          ← GENERATED visual of every page (review here)
```
The shipped data lesson lands at
`feature/feature-lesson/src/main/assets/lessons/<course>/<lesson>.json` (flat —
the outline carries the section/topic structure; the lesson only needs its id).

## The outline.json schema (the course map)
```jsonc
{
  "course": "network", "title": "Network Security",
  "sections": [
    { "id": "net_fundamentals", "title": "Network Fundamentals", "order": 1,
      "topics": [
        { "id": "dns", "title": "DNS", "order": 1,
          "lessons": [
            { "id": "dns_what_is", "title": "What is DNS?", "type": "concept",
              "order": 1, "xp": 15, "teaches": "How a name becomes an IP address",
              "status": "blueprinted" },          // planned | blueprinted | built
            { "id": "dns_nslookup", "title": "Look it up yourself", "type": "practice",
              "order": 2, "xp": 15, "teaches": "Run a real DNS query with nslookup",
              "status": "planned" }
          ] } ] } ] }
```
`teaches` + `type` feed the lesson START dialog ("You'll learn: …" + a type chip).

## The workflow (plan → see → approve → build)
```
1 OUTLINE    write/extend outlines/<course>.outline.json (sections→topics→tiny lessons)
2 BLUEPRINT  for each lesson, a blueprint .md in the mirrored folder (status: blueprinted)
3 STORYBOARD python3 scripts/authoring/storyboard.py <course>  → HTML (+PDF) of EVERY page
4 REVIEW     scroll the storyboard — see the whole course, every lesson, every page
5 BUILD      scaffold approved lessons → data JSON → app + portal (existing pipeline)
```
Nothing is built into the app until its lessons are in the outline, blueprinted,
and seen in the storyboard. That is how the content stays organized at scale.
