package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InventoryTest {

    @Test
    void matchingPotionsShareOneSlot() {
        Inventory pack = new Inventory(5);

        pack.add(new Potion(Potion.Kind.HEALING, 1));
        pack.add(new Potion(Potion.Kind.HEALING, 2));

        assertEquals(1, pack.size());
        assertEquals(3, pack.get(0).quantity());
    }

    @Test
    void fullPackRejectsNewStackWithoutChangingExistingItems() {
        Inventory pack = new Inventory(2);
        Potion healing = new Potion(Potion.Kind.HEALING, 2);
        Potion poison = new Potion(Potion.Kind.POISON, 1);
        Potion vitality = new Potion(Potion.Kind.VITALITY, 1);
        pack.add(healing);
        pack.add(poison);

        assertTrue(pack.isFull());
        assertFalse(pack.canAdd(vitality));
        assertFalse(pack.add(vitality));
        assertEquals(2, pack.size());
        assertEquals(2, healing.quantity());
        assertEquals(1, poison.quantity());
    }

    @Test
    void removingPartOfStackPreservesRemainderAndFullRemovalClearsSlot() {
        Inventory pack = new Inventory(2);
        Potion healing = new Potion(Potion.Kind.HEALING, 5);
        pack.add(healing);

        Potion removed = (Potion) pack.remove(healing, 2);

        assertEquals(2, removed.quantity());
        assertEquals(3, healing.quantity());
        assertEquals(1, pack.size());

        Potion remainder = (Potion) pack.remove(healing, 3);

        assertEquals(3, remainder.quantity());
        assertTrue(pack.items().isEmpty());
    }
}
