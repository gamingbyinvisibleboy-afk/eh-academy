---
id: COURSE.NETWORK.LESSON.DNS_NSLOOKUP
course: COURSE.NETWORK
section: net_fundamentals
topic: dns
type: practice
order: 2
status: approved
title: "Look it up yourself"
objective: "Run your own DNS lookup"
briefing: "You've seen DNS — now you do it. One command, any domain, real answer."
concept: "nslookup asks a DNS server to resolve a name. Give it any domain and it hands back the IP."
why: "This is the first command in almost every recon workflow — you'll use it constantly."
target: "github.com"
tool: "nslookup"
demoCommand: "nslookup github.com"
expectedOutput: |
  Non-authoritative answer:
  Name:	github.com
  Address: 20.233.83.145
yourTurnPrompt: "Your turn: resolve wikipedia.org."
yourTurnCommand: "nslookup wikipedia.org"
hint: "Type: nslookup wikipedia.org"
check:
  question: "What does nslookup need as its argument?"
  options: ["A domain name", "An IP address only", "A password", "A port number"]
  correct: 0
  explanation: "You give nslookup a name; it returns the address."
estimatedMinutes: 3
xpReward: 15
difficulty: beginner
topics: [TOPIC.DNS]
sources:
  - { book: BOOK.STEVENS_TCPIP_V1, pages: "290-296" }
---
