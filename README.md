# Well Data Viewer

## Container releases

Choose the next package version in [`VERSION`](VERSION) and merge the change to
`main`. Use a new `vMAJOR.MINOR.PATCH` version for each release, for example
`v1.0.1` for a bug fix, `v1.1.0` for a backward-compatible feature, or `v2.0.0`
for a breaking change. The first merge adding the file publishes
`ghcr.io/latinaenjoyer/welldataviewer:v1.0.0`.

CD publishes `latest` and a commit-SHA tag on every deploy. A push to `main`
that adds or changes the version also tags that same image with the version.

## Naming conventions

Everything in English. Use full words over abbreviations (`curveName`, not `crvNm`). Domain abbreviations are fine (`las`, `gr`, `md`).

| What | Rule | Example |
| --- | --- | --- |
| Java class | PascalCase, a noun | `Well`, `Curve`, `LasParser` |
| Spring layers | Suffix with the layer | `WellController`, `WellService`, `WellRepository` |
| DTO | Suffix `Dto` | `WellDto`, `CurveDataDto` |
| Method | camelCase, starts with a verb | `parseLasFile()`, `findByWellId()` |
| Variable / field | camelCase, a noun | `topDepth`, `nullValue` |
| Boolean | Starts with `is`, `has` or `can` | `isDiscrete`, `hasZones` |
| Constant | UPPER_SNAKE_CASE | `DEFAULT_NULL_VALUE` |
| Package | lowercase, by feature | `...welldataviewer.well`, `...welldataviewer.importer` |
| Test class | Class name + `Test` | `LasParserTest` |
| Test method | Describes behaviour | `parse_returnsNullForMissingValue()` |
| Database table | snake_case, singular | `well`, `curve`, `zone` |
| Database column | snake_case | `top_depth`, `well_id` |
| REST endpoint | Plural nouns, kebab-case, no verbs | `GET /api/wells`, `GET /api/wells/{id}/curves` |
| JS / CSS / HTML files | kebab-case | `log-plot.js`, `data-browser.css` |
| JS functions and variables | camelCase | `loadWells()`, `selectedCurveIds` |

## Git conventions

### Branches

- Never commit directly to `main`. All work goes through a branch and a pull request.
- Name branches `type/short-description` in kebab-case, ideally with the user story ID:
  `feature/m1-las-import`, `fix/null-value-parsing`, `docs/readme-setup`
- Delete the branch after it is merged.

### Commit messages

Format: `type: short summary`

| Type | Use for |
| --- | --- |
| `feat` | A new feature or user story |
| `fix` | A bug fix |
| `test` | Adding or changing tests |
| `refactor` | Code change that doesn't change behaviour |
| `docs` | README, comments, documentation |
| `chore` | Build, Docker, dependencies, config |

Rules:

1. Write the summary in the imperative, as if completing "This commit will …": `add LAS 2.0 parser`, not `added parser`.
2. Keep the summary under 50 characters, lowercase after the colon, no full stop.
3. One logical change per commit. If you need "and" in the summary, it is probably two commits.
4. Add a body after a blank line only when the *why* isn't obvious.
5. Reference the user story when there is one: `feat: add LAS 2.0 import (M1)`.

Examples:

```
feat: add LAS 2.0 import endpoint (M1)
fix: treat -999.25 as missing value in parser
test: add StatisticsService median tests
chore: add docker compose with MySQL
```

Avoid: `update`, `fixed stuff`, `WIP`, `final version 2`.
