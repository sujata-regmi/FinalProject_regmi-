package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import edu.towson.cosc442.halls7800.quest.Quest;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ShrineAltarTest {

    private static final Position ALTAR = new Position(2, 1);
    private static final Position SECOND_ALTAR = new Position(4, 1);
    private static final int SHRINE_DEPTH = 1;

    @Test
    void shrineAltarsOnDepthsOneThroughNineStartWithThreeCharges() {
        GameSession game = newGame();

        for (int depth = 1; depth <= 9; depth++) {
            game.changeFloor(depth);

            String description = Examiner.describe(game, ALTAR);
            String secondDescription = Examiner.describe(game, SECOND_ALTAR);
            assertTrue(description.contains("3 charges"), description);
            assertTrue(secondDescription.contains("3 charges"), secondDescription);
        }
    }

    @Test
    void atriumAltarHasNoPower() {
        GameSession game = newGame();

        String description = Examiner.describe(game, ALTAR);

        assertTrue(description.contains("no power"), description);
    }

    @Test
    void sanctumAltarHasNoPower() {
        GameSession game = newGame();
        game.changeFloor(10);

        String description = Examiner.describe(game, ALTAR);

        assertTrue(description.contains("no power"), description);
    }

    @Test
    void rememberedShrineAltarStillShowsItsChargesInLookMode() {
        GameSession game = newGameWithDistantAltar();
        game.changeFloor(1);
        for (int i = 0; i < 3; i++) {
            game.submit(new MoveCommand(Direction.EAST));
        }
        for (int i = 0; i < 3; i++) {
            game.submit(new MoveCommand(Direction.WEST));
        }

        String description = Examiner.describe(game, new Position(13, 1));

        assertTrue(description.contains("3 charges"), description);
    }

    @Test
    void documentationScrollRevealsHarmlessAltarEasterEggInLookMode() {
        GameSession game = shrineGame();
        Scroll scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        game.player().inventory().add(scroll);
        int turnBefore = game.turn();

        String description = Examiner.describe(game, ALTAR);

        assertTrue(description.contains("It works on my machine"), description);
        assertEquals(3, game.contents().shrineChargesAt(ALTAR));
        assertTrue(game.player().inventory().contains(scroll));
        assertEquals(turnBefore, game.turn());

        GameSession withoutScroll = shrineGame();
        assertFalse(Examiner.describe(withoutScroll, ALTAR).contains("It works on my machine"));
    }

    @Test
    void droppingUnidentifiedWeaponRevealsItsUpgradeAndCurse() {
        GameSession game = shrineGame();
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, -2, false);

        dropOnAltar(game, weapon);

        assertTrue(weapon.isKnown());
        assertEquals(2, game.contents().shrineChargesAt(ALTAR));
        String messages = recentMessages(game);
        assertTrue(messages.contains("-2"), messages);
        assertTrue(messages.contains("cursed"), messages);
    }

    @Test
    void droppingUnidentifiedArmorReportsThatItIsNotCursed() {
        GameSession game = shrineGame();
        Armor armor = new Armor(Armor.Kind.LEATHER, 1, false);

        dropOnAltar(game, armor);

        assertTrue(armor.isKnown());
        assertEquals(2, game.contents().shrineChargesAt(ALTAR));
        String messages = recentMessages(game);
        assertTrue(messages.contains("+1"), messages);
        assertTrue(messages.contains("not cursed"), messages);
    }

    @Test
    void droppingUnidentifiedPotionOrScrollIdentifiesItsWholeKind() {
        GameSession game = shrineGame();
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        Scroll scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 1);

        dropOnAltar(game, potion);
        assertTrue(game.identification().isKnown(Potion.Kind.POISON));
        assertEquals(2, game.contents().shrineChargesAt(ALTAR));

        dropOnAltar(game, new Potion(Potion.Kind.POISON, 1));
        assertEquals(2, game.contents().shrineChargesAt(ALTAR));

        game.player().inventory().add(scroll);
        dropFromInventory(game, scroll);
        assertTrue(game.identification().isKnown(Scroll.Kind.DOCUMENTATION));
        assertEquals(1, game.contents().shrineChargesAt(ALTAR));
    }

    @Test
    void droppingKnownCursedEquipmentUsesTwoChargesAndRaisesUpgradeToZero() {
        GameSession game = shrineGame();
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, -3, true);

        dropOnAltar(game, weapon);

        assertEquals(0, weapon.upgrade());
        assertFalse(weapon.isCursed());
        assertEquals(1, game.contents().shrineChargesAt(ALTAR));
        assertTrue(recentMessages(game).contains("curse"), recentMessages(game));
    }

    @Test
    void unidentifiedCursedEquipmentMustBeDroppedAgainToLiftItsCurse() {
        GameSession game = shrineGame();
        Armor armor = new Armor(Armor.Kind.LEATHER, -1, false);

        dropOnAltar(game, armor);

        assertTrue(armor.isKnown());
        assertTrue(armor.isCursed());
        assertEquals(2, game.contents().shrineChargesAt(ALTAR));

        game.submit(new PickUpCommand());
        dropFromInventory(game, armor);

        assertEquals(0, armor.upgrade());
        assertEquals(0, game.contents().shrineChargesAt(ALTAR));
    }

    @Test
    void oneRemainingChargeCannotLiftKnownCurseOrBeConsumed() {
        GameSession game = shrineGame();
        Potion first = new Potion(Potion.Kind.POISON, 1);
        Potion second = new Potion(Potion.Kind.CONFUSION, 1);
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, -2, true);
        dropOnAltar(game, first);
        game.player().inventory().add(second);
        dropFromInventory(game, second);

        game.player().inventory().add(weapon);
        dropFromInventory(game, weapon);

        assertEquals(-2, weapon.upgrade());
        assertEquals(1, game.contents().shrineChargesAt(ALTAR));
    }

    @Test
    void identifiedEquipmentAndQuestItemsDoNotUseCharges() {
        GameSession game = shrineGame();
        Armor armor = new Armor(Armor.Kind.LEATHER, 1, true);
        QuestItem page = new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1);

        dropOnAltar(game, armor);
        game.player().inventory().add(page);
        dropFromInventory(game, page);

        assertEquals(3, game.contents().shrineChargesAt(ALTAR));
        assertTrue(game.itemsAt(ALTAR).contains(armor));
        assertTrue(game.itemsAt(ALTAR).contains(page));
    }

    @Test
    void altarsTrackChargesIndependently() {
        GameSession game = shrineGame();
        dropOnAltar(game, new Potion(Potion.Kind.POISON, 1));

        game.submit(new MoveCommand(Direction.EAST));
        game.submit(new MoveCommand(Direction.EAST));
        dropOnAltar(game, new Potion(Potion.Kind.CONFUSION, 1));

        assertEquals(2, game.contents().shrineChargesAt(ALTAR));
        assertEquals(2, game.contents().shrineChargesAt(SECOND_ALTAR));
    }

    @Test
    void chargesRemainWithTheirFloorWhenLeavingAndReturning() {
        GameSession game = shrineGame();
        dropOnAltar(game, new Potion(Potion.Kind.POISON, 1));

        game.changeFloor(2);
        assertEquals(3, game.contents().shrineChargesAt(ALTAR));

        game.changeFloor(SHRINE_DEPTH);
        assertEquals(2, game.contents().shrineChargesAt(ALTAR));
    }

    @Test
    void recordedAltarDropReplaysWithTheSameChargeAndIdentificationState() {
        GameSession original = newGame();
        Potion potion = new Potion(Potion.Kind.POISON, 1);
        original.player().inventory().add(potion);
        original.changeFloor(SHRINE_DEPTH);
        original.submit(new MoveCommand(Direction.EAST));
        dropFromInventory(original, potion);
        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());

        GameSession restored = newGame();
        restored.player().inventory().add(new Potion(Potion.Kind.POISON, 1));
        restored.changeFloor(SHRINE_DEPTH);
        for (String action : saved.actions()) {
            CommandCodec.apply(restored, action);
        }

        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.turn(), restored.turn());
        assertEquals(original.contents().shrineChargesAt(ALTAR), restored.contents().shrineChargesAt(ALTAR));
        assertEquals(original.identification().knownPotions(), restored.identification().knownPotions());
        assertEquals(original.itemsAt(ALTAR).size(), restored.itemsAt(ALTAR).size());
    }

    @Test
    void dormantAltarsDoNotIdentifyItemsOrSpendCharges() {
        GameSession game = shrineGame();
        dropOnAltar(game, new Potion(Potion.Kind.POISON, 1));
        dropOnAltar(game, new Potion(Potion.Kind.CONFUSION, 1));
        dropOnAltar(game, new Potion(Potion.Kind.BLINDNESS, 1));

        assertEquals(0, game.contents().shrineChargesAt(ALTAR));
        String dormantDescription = Examiner.describe(game, ALTAR);
        assertTrue(dormantDescription.contains("dormant"), dormantDescription);

        Potion unrecognized = new Potion(Potion.Kind.LIQUID_FIRE, 1);
        dropOnAltar(game, unrecognized);

        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        assertEquals(0, game.contents().shrineChargesAt(ALTAR));
    }

    @Test
    void identifyingScrollAtAltarUpdatesTranslationQuestProgress() {
        GameSession game = shrineGame();
        game.quests().get(Quest.Id.TRANSLATION).start();
        Scroll scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 1);

        dropOnAltar(game, scroll);

        assertEquals(1, game.quests().get(Quest.Id.TRANSLATION).progress());
        assertEquals(Quest.State.ACTIVE, game.quests().get(Quest.Id.TRANSLATION).state());
        assertEquals(1, game.identification().knownScrolls().size());
    }

    @Test
    void powerlessAltarStillAcceptsNormalDrops() {
        GameSession game = newGame();
        game.submit(new MoveCommand(Direction.EAST));
        Potion potion = new Potion(Potion.Kind.POISON, 1);

        dropOnAltar(game, potion);

        assertEquals(-1, game.contents().shrineChargesAt(ALTAR));
        assertFalse(game.identification().isKnown(Potion.Kind.POISON));
        assertTrue(game.itemsAt(ALTAR).contains(potion));
    }

    private static GameSession shrineGame() {
        GameSession game = newGame();
        game.changeFloor(SHRINE_DEPTH);
        game.submit(new MoveCommand(Direction.EAST));
        return game;
    }

    private static void dropOnAltar(GameSession game, Item item) {
        game.player().inventory().add(item);
        dropFromInventory(game, item);
    }

    private static void dropFromInventory(GameSession game, Item item) {
        int slot = game.player().inventory().indexOf(item);
        game.submit(new DropCommand(slot));
    }

    private static String recentMessages(GameSession game) {
        return game.messages().all().stream().map(MessageLog.Entry::text)
                .reduce("", (first, second) -> first + "\n" + second);
    }

    private static GameSession newGame() {
        FixedFloorSource source = new FixedFloorSource();
        for (int depth = 0; depth <= 10; depth++) {
            source.add("Floor " + depth,
                    "#########",
                    "#@_._...#",
                    "#########");
        }
        return new GameSession(1L, source, "Tester");
    }

    private static GameSession newGameWithDistantAltar() {
        FixedFloorSource source = new FixedFloorSource();
        String row = "##@.........._........##";
        for (int depth = 0; depth <= 10; depth++) {
            source.add("Floor " + depth,
                    "########################",
                    row,
                    "########################");
        }
        return new GameSession(1L, source, "Tester");
    }
}
