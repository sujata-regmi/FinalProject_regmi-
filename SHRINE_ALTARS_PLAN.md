# Shrine Altars Implementation Plan

## Selected feature

Implement **Option B: Shrine Altars** from `FEATURES.md`. Option A is out of scope.
This plan follows the existing drop, identification, floor-content, examination, and
action-recording mechanisms. It does not choose or invent an Easter egg.

## Goals and constraints

- Implement every Option B acceptance criterion.
- Preserve existing item-drop behavior away from powered shrine altars.
- Keep Atrium (depth 0) and Sanctum (depth 10) altars powerless.
- Give each shrine altar on depths 1–9 three charges, independent of other altars.
- Do not add random draws, alter generation calls, or change generated floor layouts,
  monsters, or items for existing seeds.
- Preserve current save/continue and replay format. Altar interactions are recorded
  through the existing drop/pickup actions and reconstructed deterministically.
- Add tests before or alongside implementation, using fixed test layouts and seeds.

## Existing implementation context

- `DropCommand` drops an entire inventory stack onto the player's current tile.
- `Terrain.ALTAR` is already used by generated shrine rooms and by the Sanctum boss reward.
- `RoomDecorator.paintShrine` puts an altar at the center of a generated shrine room.
- `GameSession` retains `FloorContents` per visited depth when changing floors.
- `Identification` already tracks run-wide known potion and scroll kinds and reveals
  equipment upgrade levels.
- `EquippableItem.removeCurse()` changes a negative upgrade level to zero.
- `QuestLog.update()` derives the translation quest progress from known scroll kinds.
- `Examiner` describes visible terrain in look mode.
- `RunRecord` records player actions; `ReplayRunner` reconstructs a run by replaying them.

## Design decisions

1. **Per-altar state:** Store charges by altar position with the corresponding
   `FloorContents`, rather than one global counter. Initialize the map deterministically
   from altar tiles when that floor is populated. For shrine depths 1–9, each altar starts
   at 3; non-shrine depth 0 and depth 10 altars have no powered state.
2. **No generation changes:** Do not change `RoomDecorator`, placement probabilities,
   `RandomStream`, or any random draw. Derive initial charges from already-created terrain.
3. **Drop interaction:** Preserve the existing whole-stack drop command. Apply one altar
   interaction to the dropped stack/item; a successful reveal consumes one charge, and a
   curse removal consumes two. The item remains on the altar after the interaction.
4. **Identification order:** On a drop, first identify an unidentified item using one
   charge and report the equipment's upgrade and whether it is cursed. Do not remove a
   newly revealed curse during that same drop. A later drop of an already-known cursed
   weapon or armor may lift the curse if at least two charges remain.
5. **Insufficient charge:** An already-known cursed item on an altar with exactly one
   charge is simply dropped; no altar charge is consumed and the curse remains.
6. **Dormant and inactive altars:** A powered altar with zero charges is dormant. Depth 0
   and depth 10 altars have no altar powers and behave like ordinary floor tiles. Dropping
   unrelated items has no altar effect.
7. **Continue behavior:** Rely on replay of the existing action record to reconstruct the
   same charge state. Do not introduce a new record format or alter old records.

## Implementation tasks

### Task 1 — Add altar charge state per floor

- Add a charge map to the per-depth floor state (`FloorContents` or the narrowest existing
  owner that persists with a visited floor).
- Initialize each eligible `Terrain.ALTAR` to three charges only for depths 1–9.
- Provide read/decrement operations with validation so charges cannot become negative or
  be consumed when insufficient.
- Verify that two altars (if a test floor contains more than one) maintain independent
  counts.

### Task 2 — Apply altar behavior to item drops

- Integrate the altar interaction into `DropCommand` without changing ordinary drops.
- For an unidentified `EquippableItem`, reveal its upgrade and clearly state whether it
  is cursed; consume one charge.
- For an unidentified `Potion` or `Scroll`, identify its whole kind using the session's
  `Identification`; consume one charge and report the revealed kind.
- For an already-known cursed `Weapon` or `Armor`, remove the curse only with at least
  two charges, set its upgrade to +0 using the existing curse-removal behavior, consume
  two charges, and report the result.
- Do not consume charges for identified non-cursed equipment, unrelated item types,
  quest items, gold, inactive altars, or dormant altars.
- An unidentified cursed item must only be identified on its first altar drop; its curse
  may be lifted on a later drop.
- Preserve normal turn cost, item-stack removal, equipment unequipping, and floor-pile
  behavior.

### Task 3 — Expose charges in look mode

- Update `Examiner` so examining a visible powered altar reports the remaining charge
  count.
- Report plainly that a zero-charge powered altar is dormant.
- Describe Atrium and Sanctum altars as having no power (or otherwise make clear that
  they are not charge-bearing shrines).
- Confirm examining still consumes no time and does not change run recordings.

### Task 4 — Add focused regression tests

Cover at minimum:

- Eligible depth altars start with three charges; depth 0 and depth 10 do not have powers.
- Unidentified weapon and armor reveal upgrade and cursed status for both cursed and
  non-cursed cases.
- Unidentified potion and scroll reveal the whole kind, not only the dropped instance.
- Known cursed weapon and armor require two charges and become +0.
- An unidentified cursed item consumes only one charge to reveal and can be cleansed on
  a later drop.
- Exactly one remaining charge cannot cleanse a known curse and does not consume that
  charge.
- Unrelated/identified items and dormant altars preserve normal drop behavior without
  charge use.
- Charges remain independent by altar, persist after leaving and returning to a floor,
  and reconstruct identically after `RunRecord` save/parse/replay.
- A scroll identified at an altar updates the known-scroll state used by the translation
  quest.
- Look mode reports charge count and dormant state without advancing time.

### Task 5 — Verify seed stability and compatibility

- Run existing tests before and after the implementation.
- Compare generated floors, monsters, and items for a representative fixed seed set,
  including a seed with a generated shrine, against the pre-feature baseline.
- Verify an old run record that contains no drop on a shrine replays to the same state.
- Verify a new run containing altar drops replays to the same floor contents, charges,
  inventory, identification, and player state.
- Run the full Maven test suite and inspect JaCoCo results for the changed behavior.

## Acceptance-criteria traceability

| Requirement | Planned coverage |
|---|---|
| 1. Three charges on depths 1–9; hub/Sanctum powerless | Tasks 1, 4 |
| 2. Identify equipment, potion, and scroll; report upgrade and curse | Tasks 2, 4 |
| 3. Known curse costs two charges and becomes +0; one charge is insufficient | Tasks 2, 4 |
| 4. Identify cursed equipment first; cleanse on a later drop | Tasks 2, 4 |
| 5. Other drops and dormant altars use no charge | Tasks 2, 4 |
| 6. Per-altar state survives travel and Continue | Tasks 1, 4, 5 |
| 7. Known scrolls affect translation quest progress | Tasks 2, 4 |
| 8. Look mode shows charges/dormancy; generation and old replay unchanged | Tasks 3, 5 |

## Risks and open verification points

- The existing drop command drops an entire stack. Confirm through tests that one drop of
  an unidentified stackable potion/scroll identifies its kind once and consumes one charge,
  matching the requirement's singular “dropping an item” behavior.
- Confirm generated shrine altars occur only on ordinary floors or explicitly handle any
  other depth 0/10 altar as powerless.
- Replay reconstructs interactions by replaying actions rather than serializing snapshots;
  include charge state in replay assertions to ensure this remains true.
- If tests reveal that altar charge state must be stored outside `FloorContents` to survive
  current session reconstruction, revisit the design before changing the run-record format.

## Out of scope

- Throwable Potions (Option A).
- Any Easter egg or new user-interface screen.
- Changes to dungeon generation, floor placement, combat, or unrelated beta bugs.
- Broad quality-tool or CI work not necessary to validate this feature.
