# Initial Software Quality Baseline

## Snapshot

- **Repository baseline:** `71d94e6`
- **Release tag:** `initial-baseline`
- **Assessment date:** 2026-12-05
- **Java:** Oracle JDK 25.0.1
- **Project compilation target:** Java 17
- **Maven:** 3.9.16 (Maven Wrapper)
- **Main Java sources:** 125
- **JUnit test source files:** 13

## Build and Test Baseline

The inherited project was run with:

```text
./mvnw -B clean test
```

Result:

- Build: successful
- Tests: 14
- Failures: 0
- Errors: 0
- Skipped: 0
- JaCoCo report: generated in `target/site/jacoco/index.html`

## JaCoCo Coverage Baseline

| Metric | Covered | Missed | Total | Coverage |
|---|---:|---:|---:|---:|
| Instructions | 54,000 | 123,135 | 177,135 | 30.49% |
| Branches | 3,325 | 12,815 | 16,140 | 20.60% |
| Lines | 9,232 | 21,071 | 30,303 | 30.47% |
| Methods | 2,140 | 3,700 | 5,840 | 36.64% |
| Classes | 384 | 200 | 584 | 65.75% |

Coverage values come from `target/site/jacoco/jacoco.xml`. Because the first baseline includes generated and nested class structures, the 584-class JaCoCo count is not the same as the 125 application source-file count.

## Initial Quality Strengths

- The project compiles successfully for Java 17.
- The starter test suite executes successfully.
- Maven, JUnit 5, JaCoCo, PIT, and SpotBugs are already declared in the project configuration.
- The repository has a basic GitHub Actions build-and-test workflow.
- The project includes separate game-rule, persistence, generation, entity, UI, and item packages.
- Save, replay, inventory, generation, field-of-view, pathfinding, combat, and effect behavior already have limited test coverage.

## Initial Quality Risks

1. **Low automated coverage**
   - Line coverage is only 30.47% and branch coverage is only 20.60%, leaving much gameplay behavior without regression protection.

2. **Limited test volume**
   - Only 14 test cases exist across 13 test source files for a 125-file application.

3. **Transactional bugs are plausible**
   - The full-pack shop purchase report suggests state changes may occur before purchase validation succeeds.

4. **Save and replay correctness needs stronger evidence**
   - The seed 61 Continue report indicates incomplete or order-sensitive state persistence. Determinism should be verified with dedicated save/replay tests.

5. **Quest and stack handling may be under-tested**
   - The Archivist report indicates that stacked quest items may not be counted by quantity.

6. **Gameplay invariants need explicit tests**
   - Guardian floors and effect interactions are examples of rules that can be accidentally bypassed or incorrectly composed.

7. **CI feedback is not yet comprehensive**
   - The starter workflow builds and tests, but it does not yet publish quality reports or run mutation/static-analysis checks.

8. **Baseline static-analysis and mutation evidence is not yet collected**
   - SpotBugs and PIT were not included in this first baseline run.

## Additional SQA Tool Investigation: PMD

PMD was selected as an additional Java static-analysis tool because it can inspect the code without running the game and complements the project's existing coverage (JaCoCo), mutation-testing (PIT), and bug-pattern (SpotBugs) tools. The project's Maven configuration now declares the PMD Maven plugin, and the analysis was run with:

```text
./mvnw -B pmd:pmd
```

The run completed successfully using PMD 7.17.0 and produced `target/pmd.xml`. It reported 26 findings in the current source tree:

- 20 instances of unnecessary parentheses, mostly in `TileRenderer`.
- 4 empty catch blocks.
- 1 unused formal parameter.
- 1 unnecessary fully qualified name.

These are prompts for review, not confirmed defects. The readability findings are low-risk cleanup candidates; the empty catch blocks are the most valuable to inspect because swallowing exceptions can make failures harder to diagnose, though an empty catch may be intentional in context. This first run provides a static-analysis baseline and concrete review targets without changing application behavior.

The plugin is currently report-only: PMD findings do not fail the build, and the GitHub Actions workflow has not been changed to run PMD. The generated report is under `target/` and is not part of the source documentation.

## Reported-Bug Priority for Later Work

1. Lost gold buying from Conover — severe purchase integrity and inventory-state risk.
2. Continue restores incorrect state — severe seed/save/replay determinism risk.
3. Fell past a guardian — explicit gameplay invariant bypass.
4. Archivist counts only one requirements page — clear quest progress defect.
5. Shield does not prevent poison — lower but meaningful status-effect correctness issue.

## Proposed Baseline Improvements

- Establish a reliable issue and pull-request workflow.
- Add persistent repository instructions for AI/agent work.
- Add focused inventory, save/replay, quest, guardian, and status-effect tests.
- Integrate broader CI evidence, including coverage, static analysis, mutation testing, and artifacts.
- Investigate at least one additional quality tool or technique.
- Implement one feature and one Easter egg with deterministic tests.

## Limitations

- This baseline measures one local run using JDK 25 to execute a Java 17 project; later runs should be consistent with GitHub Actions JDK 17 for direct comparison.
- Mutation score and SpotBugs findings are not yet established.
- Coverage is broad evidence of executed code, not evidence of complete behavior or release readiness.
- The baseline has not yet reproduced or verified any of the five beta-user reports.
