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

## Running locally with Docker Compose

### Prerequisites

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (includes Docker Compose)
- Nothing else: Maven and Java run inside the build container.

### 1. Create a `.env` file

Create `.env` in the project root. It is git-ignored, so never commit it.

```
DB_NAME=welldata
DB_USER=welldata
DB_PASSWORD=change-me
DB_ROOT_PASSWORD=change-me-too
```

### 2. Build and start the app and the database

```
docker compose -f compose.full.yaml up --build -d
```

This starts two containers:

| Container | What it is | Host port |
| --- | --- | --- |
| `welldata-db` | MySQL 8.4 | `3307` (so it doesn't clash with a local MySQL on 3306) |
| `welldata-app` | The Spring Boot app, built from the `Dockerfile` | `8080` |

The app waits until MySQL passes its health check, so the first start can take a minute.

### 3. Open the app

- Web app: http://localhost:8080
- API check: http://localhost:8080/api/wells

### Useful commands

| Task | Command |
| --- | --- |
| Follow the app logs | `docker compose -f compose.full.yaml logs -f app` |
| Rebuild after code changes | `docker compose -f compose.full.yaml up --build -d` |
| Stop (keeps the data) | `docker compose -f compose.full.yaml down` |
| Stop and delete all data | `docker compose -f compose.full.yaml down -v` |

### Running the app from the IDE instead

Start only the database with `docker compose -f compose.full.yaml up -d db`, then run the app from IntelliJ.
`application.properties` connects to `localhost:3307` and reads the same `.env` file.

## Production on Azure

Each merge to `main` runs the CD workflow (`.github/workflows/cd.yml`). It:

1. builds the image and pushes it to `ghcr.io/latinaenjoyer/welldataviewer`
2. copies `compose.prod.yaml` to the Azure VM
3. pulls the new image and restarts it with `docker compose -f compose.prod.yaml up -d`
4. runs a smoke test against the VM

The production app is public on port 80. The database has no public port and can only be reached inside the Docker network.

### Testing production

Production URL: **http://74.248.124.88**

1. Check that the latest **CD** run on `main` passed in GitHub Actions.
2. Open http://74.248.124.88 in a browser and check that the start page loads.
3. Check the API from a terminal:

   ```
   curl -i http://74.248.124.88/api/wells
   ```

   You should get `HTTP/1.1 200` and a JSON list of wells.
4. Try the main flows by hand: create a well, import a LAS/CSV file, then open the log plot and the crossplot.

### Troubleshooting and rollback

On the VM (`~/welldata`):

| Task | Command |
| --- | --- |
| See container status | `docker compose -f compose.prod.yaml ps` |
| Read the app logs | `docker compose -f compose.prod.yaml logs --tail 200 app` |
| Roll back to an earlier image | `IMAGE_TAG=<old-commit-sha> docker compose -f compose.prod.yaml up -d` |
