---
# ── Lesson Blueprint — the design contract for ONE lesson ─────────────────────
# Copy this file to blueprints/<course>/<module>/<lesson>.md, fill it, get it
# APPROVED, then the scaffolder turns it into the lesson folder. One lesson = one
# blueprint. All ids are permanent.

id:            COURSE.NETWORK.LESSON.DNS_BASICS   # permanent lesson stable id
course:        COURSE.NETWORK
module:        network_fundamentals
missionNumber: 1
status:        draft            # draft | approved | authored | built

# ── WHY (the goal — verb-first, never a definition) ───────────────────────────
objective:     "See how a name becomes an address"

# briefing: one-line hook for the Mission page (defaults to objective if omitted)
briefing:      "Every connection you make starts by turning a name into an address. Let's watch it happen."

# concept: the live phenomenon, <=2 lines — NOT a definition/history (the Concept block)
concept:       "Your phone knows google.com = 142.250.80.46. Something had to translate that. That's DNS."

# why: why it matters, 1-2 sentences (the Why block, shown after they've done it)
why:           "Every site you visit, every API your apps call — all of it starts with a DNS lookup like the one you just ran."

# ── The live demonstration (HOW — must produce REAL output we capture) ────────
target:        google.com
tool:          nslookup
demoCommand:   "nslookup google.com"
# expectedOutput is filled from a REAL run during authoring, not invented:
expectedOutput: |
  Server:   1.1.1.1
  Address:  1.1.1.1#53
  Non-authoritative answer:
  Name:     google.com
  Address:  142.250.80.46

# ── The learner does it themselves ────────────────────────────────────────────
yourTurnPrompt: "Your turn: look up github.com"
yourTurnCommand: "nslookup github.com"

# ── Bust the misconception (keeps it practical, not encyclopedic) ─────────────
misconception: "DNS is just trivia — 'invented 1983, UDP port 53'. No: it's the
                translation step that happens before EVERY connection you make."

# ── The check (lock it in) ────────────────────────────────────────────────────
check:
  question: "What did the nslookup return for the domain?"
  options:  ["An IP address", "A password", "The page HTML", "The server's CPU"]
  correct:  0

# ── Sources (TRACEABLE — book ids + pages from the Topic Index) ───────────────
topics:        [TOPIC.DNS]
sources:
  - { book: BOOK.TANENBAUM_CN5,    pages: "611-640" }
  - { book: BOOK.STEVENS_TCPIP_V1, pages: "187-200" }

# Per-block citations (OPTIONAL). Pin a specific book+page to a specific block so
# the lesson page shows "source: <Book> p.N" right on that block. Any block you
# DON'T cite here falls back to sources[0] above, so NOTHING is ever unsourced.
# Keys = block roles: mission · concept · output · command · why · check
citations:
  concept: { book: BOOK.TANENBAUM_CN5,    pages: "611-613" }
  output:  { book: BOOK.STEVENS_TCPIP_V1, pages: "187-190" }
  check:   { book: BOOK.TANENBAUM_CN5,    pages: "614" }

estimatedMinutes: 4
xpReward:         15
difficulty:       beginner
---

## Notes / extra blocks (optional)

Free-form authoring notes here: extra Tip/Warning blocks, a second demo, edge
cases, anything the scaffolder should include beyond the standard sequence.

> THE TEACHING RULE (every lesson obeys this block sequence):
> Mission → Concept(≤2 lines, the live phenomenon) → Output(real) →
> CommandInput(your turn) → Why → MultipleChoice(check).
> Lead with the live thing; name it AFTER. No dates/inventors/port-memorization
> in the opener. Every command must produce output we actually captured.
