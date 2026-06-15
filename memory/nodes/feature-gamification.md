---
id: MEM.FEATURE.GAMIFICATION
title: Gamification (hearts, XP, streaks)
type: feature
covers: [core/core-gamification, feature/feature-quiz, feature/feature-drill, core/core-work]
links: [MEM.FEATURE.LESSON]
status: active
updated: 2026-06-14
---

# Gamification (hearts, XP, streaks)

> The Duolingo backbone: a shared heart pool, XP engine, streaks, scheduled workers.

## What it is / where it lives
- `core-gamification` — `XpEngine`, `GamificationRepository`, `HeartsRepository` (heartsState flow, loseHeart, refillAll,
  MAX_HEARTS=5, 30-min refill, remote `heartRefillMinutes`), DailyGoal/League/Badge/UserLevel models.
- `core-work` `WorkScheduler` — StreakReminder(24h) / LeagueReset(7d) / DailyChallenge(24h).
- `core-datastore` — daily-goal + streak-reminder-hour; streak shown on Home/Profile.

## Rules & gotchas
- ONE shared heart pool (`HeartsRepository`) is consumed by feature-quiz AND feature-drill:
  wrong answer → `loseHeart()`; empty pool → blocked (OutOfHeartsCard) until refill.
- `LessonEngineViewModel` calls `addXp(LESSON_COMPLETE)` on finish (+15 XP) via the shared singleton.
- `DrillScreenContent` hearts param defaults to full so portal capture tests still compile.
- GAP still open: the in-lesson quiz BLOCKS in feature-lesson could lose hearts the same way (same repo, not yet wired).

## Related
- [[MEM.FEATURE.LESSON]] — where lesson XP + (future) in-lesson hearts hook in.
