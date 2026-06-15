---
id: MEM.SYSTEM.CAPTURE
title: Compose layout capture (the real-APK pipeline)
type: system
covers: [core/core-capture, core/core-ui/src/main/kotlin/com/ethicalhacking/core/ui/semantics/StableId.kt]
links: [MEM.SYSTEM.PORTAL, MEM.ENV.LAPTOP]
status: active
updated: 2026-06-14
---

# Compose layout capture (the real-APK pipeline)

> Renders real composables on the JVM (Roborazzi) to get true screenshots + bounds.

## What it is / where it lives
- `Modifier.stableId("ID")` (core-ui) tags a composable with its registry ID — the bridge.
- `:core:core-capture` `LayoutCapture` walks the WHOLE semantics tree → per-element PNG + bounds.
- `*PortalCaptureTest` renders a composable + calls `LayoutCapture.capture(rule)`; build auto-discovers them.
- `Modifier.opensId("ID")` next to a stableId → interaction-graph edge.

## Rules & gotchas
- Capture is a single STATIC frame in the DEFAULT state — animations/alt-states need their own variant capture; audio has none.
- Overlays (ModalBottomSheet/AlertDialog) can't be captured directly → extract CONTENT into a plain composable, tag it, render in a test (DialogCard pattern).
- `LaunchedEffect { focusRequester.requestFocus() }` crashes the windowless test → wrap in `runCatching {}`.
- Tall screens: a LazyColumn only composes on-screen items → capture tests use tall windows; deep course paths use `hdpi` (1.5×) NOT xxhdpi (3×) or the bitmap OOM-kills the laptop. Keep capture serialized (`--max-workers=1`).
- `MAX_NODES` cap in LayoutCapture (currently 800).

## Related
- [[MEM.SYSTEM.PORTAL]] — consumes these PNGs/bounds.
- [[MEM.ENV.LAPTOP]] — why captures are serialized + density-capped.
