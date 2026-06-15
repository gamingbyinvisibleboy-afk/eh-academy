# Vision

## What We Are Building

EH Academy is a mobile cybersecurity education platform that teaches defensive security skills through hands-on, authorized terminal practice.

The platform runs on Android. Students learn by doing — not by watching. Every interactive lesson connects to a live SSH terminal where commands are executed against real machines.

---

## The Scale Target

The platform is not designed for 10 lessons.

It is designed for:

| Metric | Target |
|---|---|
| Lessons | 5,000+ |
| Courses | 200+ |
| Block types | 80+ |
| Content modules | 20+ |
| Concurrent authors | Unlimited |

Every architectural decision must hold at this scale.

---

## The Architectural Test

> Can we add 500 lessons and 5 content modules without modifying the engine, registries, search, inspector, or developer tools?

If the answer is yes, the architecture is working.

If adding content requires touching engine code, the architecture has failed.

This test is not theoretical. Run it against every design decision.

---

## What the Platform Provides

**Students get:**
- Structured learning paths from beginner to expert
- Hands-on terminal practice with real SSH connections
- Gamification (XP, streaks, achievements, leaderboards)
- Progress tracking across all devices

**Authors get:**
- A Kotlin DSL for writing lessons that requires no rendering knowledge
- Automatic documentation and search from metadata alone
- Preview system that shows lessons without launching the APK

**Developers get:**
- Clean separation between content, engine, registries, and tools
- A self-documenting platform that grows without maintenance
- Build-time tooling that catches missing registrations

---

## What Success Looks Like

A content author adds Lesson #5,000 by:

1. Writing the Kotlin lesson file in the correct content module
2. Registering it with a stable ID and metadata
3. Running `./scripts/generate_docs.sh`

That is the complete workflow.

No engine changes. No documentation work. No search updates. No preview updates.

Everything else is automatic.

---

## What This Platform Is Not

- **Not a video platform.** Content is interactive terminal practice.
- **Not a documentation site.** Documentation is a generated side effect.
- **Not a CMS.** Content lives in Kotlin source, not a database.
- **Not a monolith.** Content modules are Gradle libraries that know nothing about each other.
