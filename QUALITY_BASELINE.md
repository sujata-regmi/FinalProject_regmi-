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

PMD is currently report-only: findings do not fail the build. The GitHub Actions workflow runs PMD after the test step. The generated report is under `target/` and is not part of the source documentation.

## Reported-Bug Disposition

All five beta reports in `BUGS.md` have a fix and focused regression coverage:

- Lost gold buying from Conover — purchase validation now precedes state changes.
- Continue/replay state — stunned player actions are recorded before stun processing.
- Guardian trapdoor bypass — descent is blocked while the floor guardian is alive.
- Archivist page count — quest progress sums stack quantities rather than counting stacks.
- Shield and poison — on-hit effects require damage to get through the shield.

The exact seed-61 Continue report was not reproduced; its underlying missed-action recording mechanism is covered by a deterministic replay regression test.

## Final Follow-up Evidence

After the reported defects and feature work, `./mvnw -B clean test` completed successfully:

- Tests: 43
- Failures, errors, skipped: 0
- Java compiler release: 17

The resulting JaCoCo report is under `target/site/jacoco/`. Aggregate coverage from `jacoco.csv`:

| Metric | Covered | Total | Coverage |
|---|---:|---:|---:|
| Instructions | 14,863 | 35,712 | 41.62% |
| Branches | 1,127 | 3,284 | 34.32% |
| Lines | 2,649 | 6,122 | 43.27% |
| Methods | 624 | 1,175 | 53.11% |

These percentages should not be treated as a definitive before/after comparison with the inherited JaCoCo baseline: the baseline report records 30,303 lines and 584 classes, while the final report records 6,122 lines and 146 classes. The measured report scope differs and needs reconciliation before claiming a like-for-like coverage delta.

### PIT mutation analysis

PIT was run on the `quest`, `item`, and `combat` packages with:

```text
./mvnw -B org.pitest:pitest-maven:mutationCoverage '-DtargetClasses=edu.towson.cosc442.halls7800.quest.*,edu.towson.cosc442.halls7800.item.*,edu.towson.cosc442.halls7800.combat.*'
```

Result: 610 mutations generated, 150 killed (25% mutation coverage), 326 with no coverage, and 53% test strength. PIT reported 134 tests examined and ran 1,455 mutant tests. The report is under `target/pit-reports/`. This package-scoped result indicates meaningful remaining opportunity to strengthen tests; it is not a project-wide mutation score.

### SpotBugs analysis

SpotBugs was restricted to the same three packages:

```text
./mvnw -B spotbugs:spotbugs '-Dspotbugs.onlyAnalyze=edu.towson.cosc442.halls7800.quest.*,edu.towson.cosc442.halls7800.item.*,edu.towson.cosc442.halls7800.combat.*'
```

The analysis completed successfully and reported 12 priority-2 `CT_CONSTRUCTOR_THROW` findings: 11 in `item` classes and one in `quest.Quest`; none were reported in `combat`. This pattern flags exceptions escaping constructors and possible partially initialized objects. The findings need human review and are not, by themselves, confirmed exploitable vulnerabilities. The XML report is `target/spotbugsXml.xml`.

## Limitations

- This baseline measures one local run using JDK 25 to execute a Java 17 project; later runs should be consistent with GitHub Actions JDK 17 for direct comparison.
- Coverage is broad evidence of executed code, not evidence of complete behavior or release readiness.
- At baseline, none of the five beta-user reports had been reproduced or verified.
- PIT and SpotBugs results above cover only the selected packages, not the whole application.
- The final JaCoCo scope differs from the inherited baseline, so a comparable coverage delta is not established.
