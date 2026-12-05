# Task 8 — Final Software-Quality Reassessment

## Overall assessment

The project has stronger regression protection and all five beta-reported defects have been fixed with focused tests. The 43-test clean run passed, PMD runs in CI, and scoped PIT and SpotBugs analyses provide additional quality evidence. Important limitations remain: JaCoCo report scopes are not comparable, mutation coverage is modest, and analysis was limited to selected packages.

## Baseline comparison

| Evidence | Inherited baseline | Final run |
|---|---:|---:|
| Tests | 14 passed | 43 passed, 0 failures |
| Line coverage | 30.47% | 43.27% |
| Branch coverage | 20.60% | 34.32% |
| Method coverage | 36.64% | 53.11% |
| CI analysis | Build and tests | Build, tests, and PMD |

The coverage percentages are directional only, not a confirmed like-for-like comparison. The inherited JaCoCo report lists 30,303 lines and 584 classes; the final report lists 6,122 lines and 146 classes. This difference in measured scope must be reconciled before making a definitive coverage improvement claim.

## Improvements delivered

- Fixed all five beta-reported defects: shop purchase integrity, stunned-turn replay recording, guardian trapdoor protection, requirements-page stack counting, and shield/poison interaction.
- Added focused tests for the reported behaviors and related inventory, replay, and shrine behavior.
- Implemented Shrine Altars and a harmless Documentation-scroll Easter egg.
- Added PMD to the GitHub Actions workflow. PMD remains report-only.
- Final validation: `./mvnw -B clean test` — 43 tests, 0 failures, errors, or skips.

## Additional analysis

PIT was run against `quest`, `item`, and `combat`: 610 mutations generated, 150 killed (25%), 326 had no coverage, and test strength was 53%. It examined 134 tests and ran 1,455 mutant tests. This is scoped evidence, not a project-wide mutation score.

SpotBugs was run against the same packages and reported 12 priority-2 `CT_CONSTRUCTOR_THROW` findings: 11 in `item` classes and one in `quest.Quest`, with none in `combat`. These flag exceptions escaping constructors and warrant review; they are not automatically confirmed vulnerabilities.

PMD reported 26 findings in its latest recorded run: 20 unnecessary-parentheses findings, four empty catch blocks, one unused parameter, and one unnecessary fully qualified name. The findings are prompts for review rather than confirmed defects.

## Remaining risks and limitations

- Coverage is still limited: final JaCoCo reports 43.27% line and 34.32% branch coverage.
- Coverage figures cannot yet support a strict before-and-after claim because report scopes differ.
- PIT killed 25% of generated mutations in the selected packages; 326 mutations had no coverage.
- SpotBugs constructor warnings and PMD empty-catch findings require human review.
- The exact seed-61 Continue sequence was not reproduced, though a deterministic test covers the underlying missed-action recording mechanism.
- PIT and SpotBugs analyses cover only `quest`, `item`, and `combat`; full-project analysis and UI/end-to-end testing remain additional work.

## Recommendation

The system is better protected and appropriate for continued testing and demonstration, but the available evidence does not establish release readiness. Prioritize reconciling JaCoCo scope, reviewing static-analysis findings, improving mutation resistance, and adding broader end-to-end coverage. See [QUALITY_BASELINE.md](QUALITY_BASELINE.md) for commands, totals, and report locations.

