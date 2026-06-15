# Automation Rules

## The Core Rule (Rules 1, 2, 14)

The platform source of truth is:

```
Code + Registry + Metadata
```

Everything else is generated.

Before creating any document, list, page, or catalog, ask:

> "Can this be generated from Registry + Metadata?"

If yes — generate it. If not yet — build the generator. If it genuinely cannot be automated, it belongs as part of the source (Kotlin code or Metadata), not as a standalone document.

---

## The Pipeline

One command generates everything:

```bash
./scripts/generate_docs.sh
```

Step 1 — Parse registry from Kotlin source → `/tmp/registry.json`
Step 2 — Generate static docs → `generated-docs/` (58+ HTML pages)
Step 3 — Generate Platform Explorer SPA → `generated-platform/`
Step 4 — Generate Platform Preview → `generated-platform-preview/`

**The pipeline is the contract.** If a system is not covered by the pipeline, it is not automated.

---

## What Is Automated

Every item below updates automatically when `./scripts/generate_docs.sh` runs:

| Item | Generator | Output |
|---|---|---|
| Course catalog | `generate_docs.py` | `generated-docs/courses/` |
| Lesson catalog | `generate_docs.py` | `generated-docs/lessons/` |
| Block type catalog | `generate_docs.py` | `generated-docs/blocks/` |
| Feature catalog | `generate_docs.py` | `generated-docs/features/` |
| UI component hierarchy | `generate_docs.py` | `generated-docs/ui/` |
| Search index | `generate_explorer.py` | `platform-data.js` |
| Platform Explorer | `generate_explorer.py` | `generated-platform/` |
| Lesson previews | `generate_preview.py` | `generated-platform-preview/lessons/` |
| Block type previews | `generate_preview.py` | `generated-platform-preview/blocks/` |
| Screen wireframes | `generate_preview.py` | `generated-platform-preview/screens/` |
| Component pages | `generate_preview.py` | `generated-platform-preview/components/` |
| Sitemap | `generate_docs.py` | `generated-docs/sitemap.xml` |

---

## What Is Never Generated (Manual Only)

| Item | Why manual |
|---|---|
| Lesson content (blocks) | Requires educational judgment |
| Course structure (stage order) | Requires pedagogical design |
| Block type renderers | Requires Compose engineering |
| Screen layouts | Requires UX design |
| Animation and voice | Requires creative authoring |
| Architecture rules | Requires engineering judgment |

The automation handles discovery, documentation, and indexing. Humans handle creation and design.

---

## CI/CD Automation

The `.github/workflows/docs.yml` workflow runs on every push to `main`:

1. Checks out the repository
2. Runs `./scripts/generate_docs.sh`
3. Deploys `generated-platform/` to GitHub Pages at `/platform`
4. Uploads generated artifacts for 7 days

This means every merged commit automatically updates the team's docs, explorer, and preview site. Zero human involvement after initial setup.

---

## Parser Rules

The build-time parser (`tools/generator/parse_registry.py`) reads Kotlin source and produces the registry JSON. It is the build-time mirror of `RegistryHub`.

Rules:
- `KNOWN_BLOCK_TYPES` must be updated when a new block type is added to `LessonBlock.kt`
- The parser scans recursively — adding a new content module requires no parser changes
- The parser must not be bypassed by manually editing `registry.json`

Adding a new block type requires one parser change:

```python
# In parse_registry.py
KNOWN_BLOCK_TYPES = [
    'Why', 'Concept', ...,
    'YourNewBlockType',    ← add here
]
```

---

## Generated Output Rules

Generated directories are never committed to version control:

```gitignore
generated-docs/
generated-platform/
generated-platform-preview/
```

If a team member cannot regenerate these locally, the generator is broken — fix the generator, do not commit the output.

---

## Design Token Synchronization

The preview system derives colors from `LessonColors.kt` and `Color.kt`. When the application theme changes:

1. Update the Kotlin color files (source of truth)
2. Update the matching constants in `generate_preview.py`
3. Run `./scripts/generate_docs.sh` to regenerate previews

The two places that must stay in sync:
- `feature/feature-lesson/src/.../LessonColors.kt`
- `tools/generator/generate_preview.py` (top section `TOKENS`)
