package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.ItemGenerator;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class ShopTest {

    @Test
    void fullPackPurchaseIsRejectedWithoutChangingPlayerOrStock() {
        Shop shop = newShop();
        Player player = new Player("Tester", new Position(1, 1));
        fillPack(player, null);
        player.addGold(1000);
        Identification identification = new Identification(new SplitMixRng(2));
        List<Item> stockBefore = List.copyOf(shop.stock());
        int goldBefore = player.gold();

        String result = shop.buy(2, player, identification);

        assertTrue(result.contains("pack's full"));
        assertEquals(goldBefore, player.gold());
        assertEquals(Inventory.DEFAULT_CAPACITY, player.inventory().size());
        assertEquals(stockBefore, shop.stock());
        assertFalse(identification.isKnown(Potion.Kind.SHIELDING));
    }

    @Test
    void stackableItemCanBeBoughtIntoFullPackWhenItMerges() {
        Shop shop = newShop();
        Player player = new Player("Tester", new Position(1, 1));
        Potion healing = new Potion(Potion.Kind.HEALING, 1);
        fillPack(player, healing);
        player.addGold(1000);
        Identification identification = new Identification(new SplitMixRng(2));
        int goldBefore = player.gold();
        int stockBefore = shop.stock().size();
        int price = Shop.buyPrice(shop.stock().get(0));

        String result = shop.buy(0, player, identification);

        assertTrue(result.contains("You buy"));
        assertEquals(goldBefore - price, player.gold());
        assertEquals(stockBefore - 1, shop.stock().size());
        assertEquals(Inventory.DEFAULT_CAPACITY, player.inventory().size());
        assertSame(healing, player.inventory().get(0));
        assertEquals(2, healing.quantity());
        assertTrue(identification.isKnown(Potion.Kind.HEALING));
    }

    private static Shop newShop() {
        return new Shop(new ItemGenerator(), new SplitMixRng(1));
    }

    private static void fillPack(Player player, Potion potion) {
        if (potion != null) {
            assertTrue(player.inventory().add(potion));
        }
        while (!player.inventory().isFull()) {
            assertTrue(player.inventory().add(new Weapon(Weapon.Kind.DAGGER, 0, true)));
        }
    }
}
