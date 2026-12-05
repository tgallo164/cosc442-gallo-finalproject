package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.RunStats;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import org.junit.jupiter.api.Test;

class ItemBehaviorTest {

    @Test
    void inventoryStackAndCapacityRules() {
        Inventory inventory = new Inventory(2);
        Potion potion = new Potion(Potion.Kind.HEALING, 2);
        Potion same = new Potion(Potion.Kind.HEALING, 3);

        assertTrue(inventory.canAdd(potion));
        assertTrue(inventory.add(potion));
        assertTrue(inventory.add(same));
        assertEquals(5, inventory.get(0).quantity());
        assertEquals(1, inventory.size());
        assertEquals(0, Inventory.letterFor(0) - 'a');
        assertEquals('`', Inventory.letterFor(-1));
        assertThrows(IllegalArgumentException.class, () -> inventory.add(new Gold(1)));
        assertThrows(IllegalArgumentException.class, () -> inventory.remove(potion, 0));
    }

    @Test
    void inventoryCapacityAndInvalidConstruction() {
        assertThrows(IllegalArgumentException.class, () -> new Inventory(0));
        assertThrows(IllegalArgumentException.class, () -> new Inventory(27));
        Inventory inventory = new Inventory(1);
        assertTrue(inventory.add(new Weapon(Weapon.Kind.DAGGER, 0, true)));
        assertFalse(inventory.add(new Armor(Armor.Kind.LEATHER, 0, true)));
        assertTrue(inventory.isFull());
        assertEquals(1, inventory.capacity());
        assertEquals(-1, inventory.indexOf(new Weapon(Weapon.Kind.DAGGER, 0, true)));
    }

    @Test
    void everyPotionKindHasPublicMetadata() {
        for (Potion.Kind kind : Potion.Kind.values()) {
            Potion potion = new Potion(kind, 2);
            assertFalse(potion.name(new Identification(new SplitMixRng(1L))).isEmpty());
            assertFalse(potion.pluralName(new Identification(new SplitMixRng(1L))).isEmpty());
            assertTrue(potion.value() > 0);
            assertTrue(potion.isStackable());
            assertTrue(potion.canStackWith(new Potion(kind, 1)));
        }
    }

    @Test
    void everyScrollKindHasPublicMetadata() {
        for (Scroll.Kind kind : Scroll.Kind.values()) {
            Scroll scroll = new Scroll(kind, 2);
            assertFalse(scroll.name(new Identification(new SplitMixRng(1L))).isEmpty());
            assertTrue(scroll.value() > 0);
            assertTrue(scroll.isStackable());
            assertTrue(scroll.canStackWith(new Scroll(kind, 1)));
        }
    }

    @Test
    void everyFoodKindHasMetadataAndHealingValues() {
        for (Food.Kind kind : Food.Kind.values()) {
            Food food = new Food(kind, 2);
            assertTrue(kind.satiety() > 0);
            assertTrue(kind.healing() >= 0);
            assertTrue(kind.spawnWeight() > 0);
            assertTrue(food.value() > 0);
            assertTrue(food.isStackable());
            assertTrue(food.canStackWith(new Food(kind, 1)));
        }
    }

    @Test
    void equipmentAndUpgradeRules() {
        Weapon weapon = new Weapon(Weapon.Kind.RAPIER, -1, false);
        Armor armor = new Armor(Armor.Kind.CHAIN_MAIL, 2, false);

        assertTrue(weapon.isCursed());
        weapon.removeCurse();
        assertFalse(weapon.isCursed());
        assertFalse(weapon.isKnown());
        weapon.reveal();
        assertTrue(weapon.isKnown());
        weapon.addUpgrade(1);
        assertTrue(weapon.accuracyBonus() >= 0);
        assertTrue(weapon.profile(10).maxDamage() >= weapon.profile(10).minDamage());

        assertEquals(6, armor.armorValue());
        armor.removeCurse();
        assertFalse(armor.isCursed());
        assertTrue(armor.value() > 0);
        assertTrue(armor.category() == ItemCategory.ARMOR);
    }

    @Test
    void wandChargesAndRechargeBehavior() {
        Wand wand = new Wand(Wand.Kind.FIREBOLT, 3);
        assertTrue(wand.useCharge());
        assertEquals(2, wand.charges());
        assertFalse(wand.tickRecharge());
        for (int i = 0; i < Wand.RECHARGE_TURNS; i++) {
            wand.tickRecharge();
        }
        assertEquals(3, wand.charges());
        assertTrue(wand.useCharge());
        while (wand.charges() > 0) {
            wand.useCharge();
        }
        assertFalse(wand.useCharge());
        assertThrows(IllegalArgumentException.class, () -> new Wand(Wand.Kind.INTERRUPTS, 0));
    }

    @Test
    void runStatsAccumulatesAndClampsNegativeAmounts() {
        RunStats stats = new RunStats();
        stats.recordKill(MonsterType.GIANT_RAT);
        stats.addDamageDealt(-10);
        stats.addDamageTaken(-10);
        stats.addGoldCollected(-10);
        stats.recordPotion();
        stats.recordScroll();
        stats.recordTrap();
        stats.recordBoss();

        assertEquals(0, stats.damageDealt());
        assertEquals(0, stats.damageTaken());
        assertEquals(0, stats.goldCollected());
        assertEquals(1, stats.potionsDrunk());
        assertEquals(1, stats.scrollsRead());
        assertEquals(1, stats.trapsTriggered());
        assertEquals(1, stats.bossesDefeated());
    }
}
