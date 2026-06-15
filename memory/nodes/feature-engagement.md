---
id: MEM.FEATURE.ENGAGEMENT
title: Engagement surfaces (achievements, challenges, leaderboard, missions, shop, stats, review, labs)
type: feature
covers: [feature/feature-achievements, feature/feature-challenges, feature/feature-leaderboard, feature/feature-missions, feature/feature-shop, feature/feature-stats, feature/feature-review, feature/feature-labs]
links: [MEM.FEATURE.GAMIFICATION]
status: active
updated: 2026-06-14
---

# Engagement surfaces

> The Duolingo-style motivation screens that sit on top of the gamification backbone.

## What it is / where it lives
- `feature-achievements` (badges), `feature-challenges` (daily/weekly), `feature-leaderboard` (league),
  `feature-missions` (narrative ops, SAMPLE_MISSION), `feature-shop` (gems/items), `feature-stats`
  (XP/streak dashboards), `feature-review` (spaced repetition), `feature-labs` (practice labs).
- Most read state from `core-gamification` (XP/hearts/streak/league) and `core-datastore`.

## Rules & gotchas
- These are display/entry surfaces — the source of truth for XP/hearts/streak/league is `core-gamification`, NOT these modules. Don't duplicate the logic here.
- Several are placeholder-grade (mission detail / drill were fleshed out; others may still be TODO) — the portal mirrors their real state.

## Related
- [[MEM.FEATURE.GAMIFICATION]] — the engine these surfaces visualize.
