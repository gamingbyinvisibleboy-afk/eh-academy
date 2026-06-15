# Release Rules

## The ID Freeze Rule

Once a release is shipped to users, all stable IDs in that release are frozen.

**Frozen means:**
- The ID string never changes
- The ID never moves to a different object
- The ID is never deleted without a migration plan

User data is keyed on stable IDs. Progress records, achievements, analytics events, and cloud lab sessions all reference objects by ID. Changing a released ID orphans this data silently — no error, no warning, just lost progress.

---

## Pre-Release Checklist

Before every release, verify:

- [ ] All new stable IDs follow `09-Stable-ID-Rules.md`
- [ ] All new registry entries have complete metadata
- [ ] `./gradlew assembleDebug` passes with no warnings
- [ ] `./scripts/generate_docs.sh` runs without errors
- [ ] All new lessons appear in Platform Preview
- [ ] All new lessons appear in Platform Explorer search
- [ ] No debug-only code in release build variant
- [ ] `isPublished = true` only on lessons approved for student access
- [ ] Version numbers incremented for changed entries

---

## What Can Change After Release

**Allowed:**
- Improving `description` or `tags` in metadata
- Fixing typos in block content (patch-level change)
- Adding new blocks to an existing lesson (increment `version`)
- Adding new lessons to an existing course
- Adding new courses

**Requires migration plan:**
- Changing a stable ID
- Removing a registered entry
- Changing `courseId` of a lesson (moves user progress to a different course)
- Changing the block `id` within a lesson

**Allowed only in debug builds:**
- Removing `isPublished = true` from a lesson (hides from students in next release)
- Developer tool changes

---

## Version Incrementing

Increment `version` in metadata when:

- A lesson's block list changes (blocks added or removed)
- A block's `id` changes
- An interactive block's `command` or `correctAnswer` changes
- A feature's behavior changes

Do not increment version for:
- Typo fixes in displayed text
- Description or tag improvements
- Metadata-only changes with no behavioral impact

---

## The `isPublished` Gate

New lessons must ship with `isPublished = false` unless they have been:

1. Content-reviewed by at least one other author
2. Tested against a real SSH terminal (for CommandInput lessons)
3. Verified in Platform Preview
4. Approved for student access

Setting `isPublished = true` on an untested lesson exposes unreviewed content to students.

---

## Release Branch Protocol

Before cutting a release branch:

1. Run the full generation pipeline and verify output
2. Ensure all stable IDs in the release are finalized
3. Verify no manually-maintained catalogs have drifted from registry data
4. Run all tests
5. Merge freeze: no non-critical content changes after branch cut

---

## Generated Output and Releases

Generated directories (`generated-docs/`, `generated-platform/`, `generated-platform-preview/`) are never included in releases.

The APK contains only:
- Kotlin source (compiled)
- Content (lessons, blocks, courses)
- Assets

All tooling output (explorer, docs, preview) is deployed separately to GitHub Pages via the CI workflow.
