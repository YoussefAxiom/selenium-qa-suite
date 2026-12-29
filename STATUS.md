# Status

| item | status | evidence |
| --- | --- | --- |
| Java 11 + Selenium 4 + TestNG suite against a public practice shop | done | `src/`, `pom.xml`, `testng.xml` |
| Real run published | done | `docs/results/results-report.png`, 7 tests, 7 passed |
| Permission recorded | done | `AUTHORIZATION.md` quotes the site owner's own wording |
| CI | done | `.github/workflows/ci.yml` runs the suite on every push |
| Optional second suite | done, separate | `testng-optional.xml`, not part of the default run |

## Mastery

| level | state | evidence |
| --- | --- | --- |
| Uploaded | done | this repository |
| Explained | done | the README maps each test to the claim it proves |
| Practiced | done | real runs against a live site, report committed |
| Mastered | **not claimed** | would need a suite maintained across a site change, or a Page Object refactor plus flake rate measured over many runs |
