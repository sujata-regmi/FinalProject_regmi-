package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.EquippableItem;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.world.Position;

/**
 * Drops a whole stack from the pack onto the floor. Equipped items are unequipped first, unless
 * they are cursed.
 *
 * @param slot the pack slot index (0 = 'a')
 */
public record DropCommand(int slot) implements Command {

    @Override
    public String encode() {
        return "R:" + slot;
    }

    @Override
    public CommandResult execute(GameSession session) {
        Player player = session.player();
        Item item = player.inventory().get(slot);
        if (item == null) {
            return CommandResult.rejected("You don't have that item.");
        }
        if (player.isEquipped(item)) {
            if (item instanceof EquippableItem e && e.isCursed()) {
                return CommandResult.rejected("The cursed " + session.describe(item).replaceFirst("^an? ", "")
                        + " won't come off!");
            }
            if (item == player.weapon()) {
                player.setWeapon(null);
            } else {
                player.setWornArmor(null);
            }
        }
        String description = session.describe(item);
        String altarMessage = useShrineAltar(session, player.position(), item);
        player.inventory().remove(item, item.quantity());
        session.placeItem(player.position(), item);
        String message = "You drop " + description + ".";
        if (altarMessage != null) {
            message += " " + altarMessage;
        }
        return CommandResult.acted(player.actionCost(), message);
    }

    private static String useShrineAltar(GameSession session, Position position, Item item) {
        FloorContents contents = session.contents();
        int charges = contents.shrineChargesAt(position);
        if (charges < 0) {
            return null;
        }

        if (item instanceof EquippableItem equipment) {
            if (!equipment.isKnown() && charges >= 1) {
                spendCharges(contents, position, 1);
                equipment.reveal();
                return "The shrine altar reveals " + session.describe(item) + "; it is "
                        + (equipment.isCursed() ? "cursed." : "not cursed.");
            }
            if (equipment.isKnown() && equipment.isCursed() && charges >= 2) {
                spendCharges(contents, position, 2);
                equipment.removeCurse();
                return "The shrine altar lifts the curse; the item's upgrade is now +0.";
            }
            return null;
        }

        if ((item instanceof Potion || item instanceof Scroll) && !session.identification().isIdentified(item)
                && charges >= 1) {
            spendCharges(contents, position, 1);
            session.identification().identify(item);
            return "The shrine altar identifies it as " + session.describe(item) + ".";
        }
        return null;
    }

    private static void spendCharges(FloorContents contents, Position position, int amount) {
        if (!contents.spendShrineCharges(position, amount)) {
            throw new IllegalStateException("Shrine altar charges changed during item drop");
        }
    }
}
