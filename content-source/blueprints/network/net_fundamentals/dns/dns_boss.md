---
id: COURSE.NETWORK.LESSON.DNS_BOSS
course: COURSE.NETWORK
section: net_fundamentals
topic: dns
type: boss
order: 6
status: approved
title: "DNS Boss"
objective: "Find a domain's mail server on your own"
briefing: "Boss fight. No hand-holding — use what you learned to uncover the mail server."
concept: "You know A, MX, nslookup and dig. Put them together to find where a domain's email goes."
target: "wikipedia.org"
tool: "dig"
demoCommand: "dig +short wikipedia.org MX"
expectedOutput: |
  10 mx1001.wikimedia.org.
  50 mx2001.wikimedia.org.
yourTurnPrompt: "Find the mail server for wikipedia.org."
yourTurnCommand: "dig +short wikipedia.org MX"
hint: "Which record type is mail? Use dig +short <domain> MX."
check:
  question: "How would you find ANY domain's mail server?"
  options:
    - "dig +short <domain> MX"
    - "ping <domain>"
    - "nslookup -type=A <domain>"
    - "curl <domain>"
  correct: 0
  explanation: "MX records hold the mail servers; dig +short <domain> MX returns them."
estimatedMinutes: 4
xpReward: 40
difficulty: beginner
topics: [TOPIC.DNS]
---
