# Chapter 6 — Automation vs. Manual Steps

The platform is built so that **structure is automated** and only **content
is manual**. Know which is which.

## What runs automatically

When you run `./scripts/build.sh`, all of this happens with no manual
input:

1. The scanner walks the whole project and extracts every object.
2. `registry_export.json` is written — the single source for everything below.
3. A preview fragment is rendered for every object.
4. One drill-down HTML page is written per object.
5. The search index is rebuilt.
6. The master book's statistics chapter is regenerated.

On push to `main`, CI runs the same script and deploys — zero manual steps.

## What a developer must do by hand

The generator can only describe what exists. You still author the source:

| Task | You do | Automation does |
|---|---|---|
| New course | Create the course definition / `*Entry.kt` | Catalog page, stats |
| New lesson | Create `lesson_*/` folder with `Metadata.kt` + `Lesson.kt` | Lesson page, course child list |
| New block | Add a `blocks/*.kt` with a `LessonBlock.X(...)` call | Block page + content-piece pages |
| New feature | Add a `FeatureEntry(...)` | Feature page |
| New screen / UI component | Register a `ScreenEntry` / `UiComponentEntry` | Screen page, component subtree |

## The one rule that ties it together

> After **any** change to source, run `./scripts/build.sh`.
> Never edit `generated-portal/` directly.

If the portal looks wrong, the fix is always in the source, never in the
generated output.
