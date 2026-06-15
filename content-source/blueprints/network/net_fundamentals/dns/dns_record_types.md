---
id: COURSE.NETWORK.LESSON.DNS_RECORD_TYPES
course: COURSE.NETWORK
section: net_fundamentals
topic: dns
type: concept
order: 3
status: approved
title: "A, CNAME & MX records"
objective: "Know what DNS actually returns"
briefing: "DNS doesn't store just one thing per name. Let's meet the record types."
concept: "A = the IPv4 address. AAAA = IPv6. CNAME = an alias to another name. MX = the mail server. One name, many record types."
why: "Picking the right record type is how you find a target's real servers — especially mail (MX)."
target: "google.com"
tool: "nslookup"
demoCommand: "nslookup -type=MX google.com"
expectedOutput: |
  google.com	mail exchanger = 10 smtp.google.com.
why2: ""
check:
  question: "Which record type points to a domain's mail server?"
  options: ["MX", "A", "CNAME", "AAAA"]
  correct: 0
  explanation: "MX = Mail eXchanger."
estimatedMinutes: 3
xpReward: 15
difficulty: beginner
topics: [TOPIC.DNS]
sources:
  - { book: BOOK.TANENBAUM_CN5, pages: "616-619" }
---
