---
# Lesson blueprint — DNS basics (Network Fundamentals, lesson 1)
id:            COURSE.NETWORK.LESSON.DNS_BASICS
course:        COURSE.NETWORK
module:        network_fundamentals
missionNumber: 1
status:        approved
title:         "What is DNS?"

# WHY (verb-first goal)
objective:     "See how a name becomes an address"
briefing:      "Every connection you make starts by turning a name into an address. Let's watch it happen — live."

# Concept — the LIVE phenomenon, <=2 lines (not history/ports)
concept:       "Your phone knows google.com lives at an IP like 142.251.37.142. Something had to translate that name into that number. That translator is DNS."

# Why it matters (shown AFTER they run it)
why:           "Every site you open and every API your apps call begins with a lookup exactly like the one you just ran. Break DNS and nothing else connects — that's why it's the first thing you learn and the first thing attackers target."

# The live demo — REAL output captured from `nslookup google.com` on 2026-06-14
target:        google.com
tool:          nslookup
demoCommand:   "nslookup google.com"
expectedOutput: |
  Server:		192.168.1.1
  Address:	192.168.1.1#53

  Non-authoritative answer:
  Name:	google.com
  Address: 142.251.37.142
  Name:	google.com
  Address: 2a00:1450:4019:819::200e

# The learner does it
yourTurnPrompt:  "Your turn: look up github.com and watch its address come back."
yourTurnCommand: "nslookup github.com"
hint:            "Type: nslookup github.com — then press Enter."

# Bust the misconception
misconception: "DNS is NOT trivia to memorize ('invented 1983, UDP port 53'). It's the translation step that runs before every single connection you make."

# Check
check:
  question: "What did nslookup return for google.com?"
  options:
    - "An IP address the name maps to"
    - "The website's password"
    - "The page's HTML source"
    - "The server's CPU usage"
  correct: 0
  explanation: "nslookup asks a DNS server to translate the name into its IP address(es) — here an IPv4 (142.x) and an IPv6 (2a00:...)."

# Sources (traceable)
topics:        [TOPIC.DNS]
sources:
  - { book: BOOK.TANENBAUM_CN5,    pages: "611-619" }
  - { book: BOOK.STEVENS_TCPIP_V1, pages: "290-296" }
citations:
  concept: { book: BOOK.TANENBAUM_CN5,    pages: "611-613" }
  output:  { book: BOOK.STEVENS_TCPIP_V1, pages: "290-292" }
  check:   { book: BOOK.TANENBAUM_CN5,    pages: "614" }

estimatedMinutes: 4
xpReward:         15
difficulty:       beginner
---

## Notes
First lesson of Network Fundamentals. Pure-safe public command (no target host
needed). Demo output captured live; IPs are real and may rotate — that's fine,
it's authentic. Follow-ups in this module: IP addresses, ports, ping/traceroute.
