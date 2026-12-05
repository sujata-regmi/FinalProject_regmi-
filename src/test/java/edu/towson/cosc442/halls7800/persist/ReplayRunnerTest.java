package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.CommandResult;
import edu.towson.cosc442.halls7800.engine.CommandCodec;
import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.DropCommand;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.PickUpCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.StairsCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.item.EquippableItem;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Pathfinder;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Trap;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReplayRunnerTest {

    @Test
    void savedRecordReplaysToTheSameState() {
        GameSession original = GameFactory.newGame(2024L, "Ada", Difficulty.GRADUATE);
        for (int i = 0; i < 5; i++) {
            original.submit(new MoveCommand(Direction.EAST));
            original.submit(new SearchCommand());
            original.submit(new WaitCommand());
        }

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession restored = ReplayRunner.replay(saved);

        assertEquals(original.turn(), restored.turn());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.render(), restored.render());
    }

    @Test
    void replayPreservesTurnSpentStunnedBySnare() {
        GameSession original = newSnareGame();
        original.submit(new MoveCommand(Direction.EAST));
        assertTrue(original.player().effects().has(EffectType.STUNNED));
        original.submit(new WaitCommand());

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession restored = newSnareGame();
        for (String action : saved.actions()) {
            CommandCodec.apply(restored, action);
        }

        assertEquals(original.turn(), restored.turn());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.player().hp(), restored.player().hp());
        assertEquals(original.player().effects().remaining(EffectType.STUNNED),
                restored.player().effects().remaining(EffectType.STUNNED));
        assertEquals(monsterState(original), monsterState(restored));
    }

    private static GameSession newSnareGame() {
        GameSession game = new GameSession(61L,
                new FixedFloorSource().add("Snare test", "#######", "#@....#", "#######"),
                "Ada", Difficulty.GRADUATE);
        game.contents().addTrap(new Position(2, 1), new Trap(Trap.Type.SNARE, true));
        Monster monster = new Monster(MonsterType.GIANT_RAT, new Position(5, 1), false);
        game.contents().addMonster(monster);
        game.scheduler().add(monster, 1);
        return game;
    }

    @Test
    void continueReplayRestoresShrineChargesAndIdentifiedItem() {
        AltarScenario scenario = findAltarScenario();
        GameSession original = GameFactory.newGame(scenario.seed(), "Ada", Difficulty.FRESHMAN);

        moveTo(original, original.floor().positionsOf(Terrain.STAIRS_DOWN).get(0));
        original.submit(StairsCommand.descend());
        moveTo(original, scenario.itemPosition());
        original.submit(new PickUpCommand());
        Item carried = matchingUnknownItem(original, scenario.item());
        assertNotNull(carried);
        moveTo(original, scenario.altarPosition());
        original.submit(new DropCommand(original.player().inventory().indexOf(carried)));
        original.submit(new PickUpCommand());

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession restored = ReplayRunner.replay(saved);

        assertEquals(original.depth(), restored.depth());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.turn(), restored.turn());
        assertEquals(original.contents().shrineChargesAt(scenario.altarPosition()),
                restored.contents().shrineChargesAt(scenario.altarPosition()));
        assertEquals(original.identification().knownPotions(), restored.identification().knownPotions());
        assertEquals(original.identification().knownScrolls(), restored.identification().knownScrolls());
        assertEquals(inventoryState(original), inventoryState(restored));
        assertEquals(original.render(), restored.render());
    }

    private static AltarScenario findAltarScenario() {
        for (long seed = 0; seed < 100; seed++) {
            GameSession probe = GameFactory.newGame(seed, "Probe", Difficulty.FRESHMAN);
            probe.changeFloor(1);
            for (Position altar : probe.floor().positionsOf(Terrain.ALTAR)) {
                if (probe.isOccupied(altar)) {
                    continue;
                }
                for (var entry : probe.contents().piles().entrySet()) {
                    if ((entry.getKey().equals(probe.floor().entrance())
                            || !Pathfinder.findPath(probe.floor(), probe.floor().entrance(), entry.getKey(),
                            true, p -> probe.isOccupied(p) && !p.equals(entry.getKey())).isEmpty()
                            )
                            && (entry.getKey().equals(altar)
                                    || !Pathfinder.findPath(probe.floor(), entry.getKey(), altar, true,
                                            p -> probe.isOccupied(p) && !p.equals(altar)).isEmpty())) {
                        List<Item> pile = entry.getValue();
                        Item item = pile.get(pile.size() - 1);
                        if (isIdentifiable(item) && !probe.identification().isIdentified(item)) {
                            return new AltarScenario(seed, entry.getKey(), altar, item);
                        }
                    }
                }
            }
        }
        throw new AssertionError("Could not find a deterministic generated floor with a shrine and unknown item");
    }

    private static boolean isIdentifiable(Item item) {
        return item instanceof EquippableItem || item instanceof Potion || item instanceof Scroll;
    }

    private static Item matchingUnknownItem(GameSession session, Item expected) {
        return session.player().inventory().items().stream()
                .filter(item -> item.canStackWith(expected) || sameEquipment(item, expected))
                .filter(item -> !session.identification().isIdentified(item))
                .findFirst()
                .orElse(null);
    }

    private static boolean sameEquipment(Item left, Item right) {
        return left instanceof EquippableItem && right instanceof EquippableItem
                && left.getClass() == right.getClass() && left.name(null).equals(right.name(null));
    }

    private static List<String> inventoryState(GameSession session) {
        return session.player().inventory().items().stream()
                .map(item -> item.getClass().getName() + ":" + item.describe(session.identification()))
                .toList();
    }

    private static List<String> monsterState(GameSession session) {
        return session.monsters().stream()
                .map(monster -> monster.type() + ":" + monster.position() + ":" + monster.hp() + ":" + monster.isAlive())
                .toList();
    }

    private static void moveTo(GameSession session, Position destination) {
        for (int i = 0; i < 200 && !session.player().position().equals(destination); i++) {
            List<Position> path = Pathfinder.findPath(session.floor(), session.player().position(), destination,
                    true, p -> session.isOccupied(p) && !p.equals(destination));
            assertFalse(path.isEmpty(), "No path to " + destination);
            Position next = path.get(0);
            Direction direction = Direction.toward(session.player().position(), next).orElseThrow();
            CommandResult result = session.submit(new MoveCommand(direction));
            assertTrue(result.performed(), result.message());
        }
        assertEquals(destination, session.player().position());
    }

    private record AltarScenario(long seed, Position itemPosition, Position altarPosition, Item item) {
    }
}
