# Chapter 9 — The UI Capture Contract (Rules)

**Status: binding. These rules apply to the *entire* project — every screen,
section, component, action, and element, present and future.**

The portal is a generated window into the real APK. To keep that promise as the
app grows, the UI itself must be the source of truth — never a hand-drawn
approximation. These rules make that automatic and enforced.

---

## Rule 9.1 — Every UI element has a stable ID

Every registered UI object (screen, section, component, action) **must** have a
permanent, human-readable stable ID (`SCREEN.HOME`, `HOME.TOPBAR.SEARCH`,
`COMPONENT.COURSE_CARD`). IDs are registered as `UiComponentEntry` in
`app/.../EthicalHackingApplication.kt`. Once locked (Chapter 7) an ID is
permanent — never renamed, reused, or deleted.

## Rule 9.2 — Every UI element is tagged in Compose

The composable that renders an element **must** carry that element's ID:

```kotlin
Modifier.stableId("HOME.TOPBAR.SEARCH")
```

Because capture walks the **whole** subtree, tagging a screen's **root** is
enough to capture every element inside it. Tag the root of each screen; tag
shared components at their root.

## Rule 9.3 — Every screen has a capture test

Each feature module **must** have a `*PortalCaptureTest` that renders its
screen(s)/component(s) with sample state and calls `LayoutCapture.capture(rule)`.
The build auto-discovers these — no script edit is needed when you add one.
Output is real Compose bounds + screenshots, regenerated on every build.

To make a screen testable in isolation, split it into a stateless
`XScreenContent(state, callbacks)` (tagged at its root) wrapped by the stateful
`XScreen()`. See `HomeTopBar` / `HomeScreen` as the reference pattern.

## Rule 9.4 — Real capture, never a mock, in production

A registered UI element shown in the portal as **“≈ approximated (HTML mock)”**
is a **defect**, not an acceptable state. The HTML mock exists only as a
temporary fallback while an element is being wired. The target is **100%**
real-Compose coverage.

## Rule 9.5 — Coverage is measured and enforced

Every build prints UI capture coverage and writes `generated-portal/coverage.json`
and a **Capture Coverage** page. CI runs:

```bash
./scripts/build.sh --strict-capture
```

which **fails** if any registered UI element lacks a real capture. New UI may not
merge while it is uncovered.

## Rule 9.6 — Add / remove / edit all flow through automatically

- **Add** a screen/component/element → register its ID (9.1), tag it (9.2), add
  or extend a capture test (9.3). It then appears in the portal with real layout,
  drillable to its leaves.
- **Edit** → just rebuild; capture re-renders the current UI every build.
- **Remove** → delete it; the scanner drops it, stale pages are cleared, and the
  ID-contract check (Chapter 7) fails the build if a *locked* ID vanished.

## Definition of Done (UI)

A UI change is **done** only when:

1. every new element has a stable ID (9.1) and is registered;
2. its composable is tagged (9.2);
3. a capture test renders it (9.3);
4. `./scripts/build.sh --strict-capture` passes (9.5);
5. the element's portal page shows **✓ REAL COMPOSE LAYOUT** and drills down to
   its real sub-elements.

No approximations. No hand-maintained coordinates. The APK is the source of
truth.
