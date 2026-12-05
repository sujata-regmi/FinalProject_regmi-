# Project Instructions

## Project context
- This is The Halls of 7800, a Java dungeon game.
- Preserve Java 17 source compatibility.
- Keep game rules independent of JavaFX.
- Preserve seeded determinism, save/continue behavior, and replay compatibility.

## Making changes
- Make focused changes that address a reported issue or accepted feature.
- Read nearby implementation and tests before editing.
- Do not change unrelated behavior or generated documentation.
- Treat beta reports as hypotheses until reproduced or supported by a regression test.
- Do not invent product behavior; ask when requirements permit multiple reasonable interpretations.

## Testing and verification
- Add or update tests for each bug fix or behavior change.
- Use fixed seeds or scripted randomness for tests involving randomness.
- Run the smallest relevant test set first, then the full suite when appropriate.
- Report the exact commands and outcomes; do not claim unrun checks passed.
- Check save/continue and replay behavior when changing game state or random-number use.

## GitHub workflow
- Link work to the relevant GitHub Issue.
- Use a focused branch and pull request for implementation work.
- Include test evidence and known limitations in the pull request.
- Do not commit generated build output, local saves, credentials, or other machine-specific files.
- Keep changes reviewable and request human review before merging AI-generated code.
