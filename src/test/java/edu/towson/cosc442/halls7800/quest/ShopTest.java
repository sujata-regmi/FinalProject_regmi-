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
import edu.towson.cosc442.halls7800.item.QuestItem;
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

    @Test
    void invalidAndUnaffordablePurchasesLeaveStateUnchanged() {
        Shop shop = newShop();
        Player player = new Player("Tester", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(2));
        List<Item> stockBefore = List.copyOf(shop.stock());

        assertTrue(shop.buy(-1, player, identification).contains("Don't have one"));
        assertTrue(shop.buy(shop.stock().size(), player, identification).contains("Don't have one"));
        assertTrue(shop.buy(0, player, identification).contains("Come back"));

        assertEquals(0, player.gold());
        assertTrue(player.inventory().items().isEmpty());
        assertEquals(stockBefore, shop.stock());
        assertFalse(identification.isKnown(Potion.Kind.HEALING));
    }

    @Test
    void sellingStackPaysForWholeQuantityAndAddsItToStock() {
        Shop shop = newShop();
        Player player = new Player("Tester", new Position(1, 1));
        Potion healing = new Potion(Potion.Kind.HEALING, 3);
        player.inventory().add(healing);
        Identification identification = new Identification(new SplitMixRng(2));
        int expectedPrice = Shop.sellPrice(healing);

        String result = shop.sell(healing, player, identification);

        assertTrue(result.startsWith("You sell "));
        assertEquals(expectedPrice, player.gold());
        assertFalse(player.inventory().contains(healing));
        assertTrue(shop.stock().contains(healing));
    }

    @Test
    void questItemsCannotBeSold() {
        Shop shop = newShop();
        Player player = new Player("Tester", new Position(1, 1));
        Item diploma = new QuestItem(QuestItem.Kind.DIPLOMA, 1);
        player.inventory().add(diploma);

        String result = shop.sell(diploma, player, new Identification(new SplitMixRng(2)));

        assertTrue(result.contains("couldn't put a price"));
        assertTrue(player.inventory().contains(diploma));
        assertEquals(0, player.gold());
        assertFalse(shop.stock().contains(diploma));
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
