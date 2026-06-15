---
id: COURSE.NETWORK.LESSON.DNS_DIG
course: COURSE.NETWORK
section: net_fundamentals
topic: dns
type: practice
order: 4
status: approved
title: "Dig deeper"
objective: "Query exactly the record you want"
briefing: "nslookup is fine — dig is what the pros use. Sharper output, any record type."
concept: "dig +short gives you just the answer. Add a record type to ask for exactly that: dig +short google.com MX."
why: "dig is the recon tool of choice — scriptable, precise, and it shows the full DNS response when you need it."
target: "google.com"
tool: "dig"
demoCommand: "dig +short google.com MX"
expectedOutput: |
  10 smtp.google.com.
yourTurnPrompt: "Your turn: get just the IPv4 of github.com."
yourTurnCommand: "dig +short github.com A"
hint: "dig +short github.com A"
check:
  question: "What does +short do?"
  options: ["Trims output to just the answer", "Speeds up the query", "Hides errors", "Uses a faster server"]
  correct: 0
  explanation: "+short strips dig down to the answer line(s)."
estimatedMinutes: 3
xpReward: 15
difficulty: beginner
topics: [TOPIC.DNS]
sources:
  - { book: BOOK.STEVENS_TCPIP_V1, pages: "290-296" }
---
