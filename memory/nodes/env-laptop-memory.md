---
id: MEM.ENV.LAPTOP
title: Laptop memory limits (no-freeze rules)
type: env
covers: [gradle.properties, scripts/lib/preflight.sh, scripts/lib/capture.sh]
links: [MEM.SYSTEM.BUILD]
status: active
updated: 2026-06-14
---

# Laptop memory limits (no-freeze rules)

> This 15 GB laptop swap-FREEZES under parallel Gradle/Kotlin daemons. These guards are permanent — never undo.

## The three-layer fix (do not remove)
1. `~/.gradle/gradle.properties` — global caps for EVERY project (jvmargs 3g, kotlin daemon 2g, workers.max 2, 15-min idle timeout).
2. project `gradle.properties` — same caps.
3. `scripts/lib/preflight.sh` — runs before capture in build.sh: kills foreign-version gradle daemons + warns below 3 GB free.

## Rules & gotchas
- ONE gradle run at a time. `scripts/lib/capture.sh` uses `--max-workers=1` (parallel big renders OOM).
- Deep course captures run at `hdpi` (1.5×), never xxhdpi (3×) — a 39-lesson path at 3× is ~107 MB bitmap → exit 137.
- Kotlin daemon "Failed to exec spawn helper" under pressure → `./gradlew --stop; pkill -9 -f 'GradleDaemon|KotlinCompileDaemon'; sleep 3` then retry.
- The semantic search index refuses to build below 3 GB free (honors this rule).
- If a build feels slow, that is the price of not freezing — accept it.

## Related
- [[MEM.SYSTEM.BUILD]] — preflight runs inside the master build.
- [[MEM.SYSTEM.CAPTURE]] — the density/serialization caps live in the capture step.
