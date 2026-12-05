package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class TrapdoorTest {

    @Test
    void trapdoorCannotSkipLivingGuardianAndStillDealsDamage() {
        GameSession game = newGame();
        game.changeFloor(3);
        Monster guardian = new Monster(MonsterType.SPAGHETTI_HYDRA, new Position(5, 1), false);
        game.contents().addMonster(guardian);
        game.contents().addTrap(new Position(2, 1), new Trap(Trap.Type.TRAPDOOR, true));
        int hpBefore = game.player().hp();

        game.submit(new MoveCommand(Direction.EAST));

        assertEquals(3, game.depth());
        assertEquals(hpBefore - 3, game.player().hp());
        assertTrue(recentMessages(game).contains("seal holds you on this floor"));
    }

    @Test
    void trapdoorStillDescendsWhenNoGuardianIsAlive() {
        GameSession game = newGame();
        game.changeFloor(1);
        game.contents().addTrap(new Position(2, 1), new Trap(Trap.Type.TRAPDOOR, true));
        int hpBefore = game.player().hp();

        game.submit(new MoveCommand(Direction.EAST));

        assertEquals(2, game.depth());
        assertEquals(hpBefore - 3, game.player().hp());
    }

    private static GameSession newGame() {
        FixedFloorSource source = new FixedFloorSource();
        for (int depth = 0; depth <= 5; depth++) {
            source.add("Floor " + depth,
                    "########",
                    "#@.....#",
                    "########");
        }
        return new GameSession(1L, source, "Tester");
    }

    private static String recentMessages(GameSession game) {
        return game.messages().all().stream().map(MessageLog.Entry::text)
                .reduce("", (first, second) -> first + "\n" + second);
    }
}
