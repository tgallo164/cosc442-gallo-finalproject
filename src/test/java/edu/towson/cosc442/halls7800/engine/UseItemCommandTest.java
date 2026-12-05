package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Food;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UseItemCommandTest {

    private GameSession game;

    @BeforeEach
    void setUp() {
        game = new GameSession(7L, new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
    }

    @Test
    void drinkingAnUnknownPotionIdentifiesIt() {
        Potion potion = new Potion(Potion.Kind.HASTE, 1);
        game.player().inventory().add(potion);
        int slot = game.player().inventory().indexOf(potion);
        assertFalse(game.identification().isKnown(Potion.Kind.HASTE));

        CommandResult result = game.submit(new UseItemCommand(slot));

        assertTrue(result.performed());
        assertTrue(game.identification().isKnown(Potion.Kind.HASTE));
    }

    @Test
    void everyPotionKindHasAUsableEffect() {
        for (Potion.Kind kind : Potion.Kind.values()) {
            game.player().takeDamage(game.player().hp() - 10);
            Potion potion = new Potion(kind, 1);
            game.player().inventory().add(potion);
            Potion packPotion = null;
            for (Potion candidate : game.player().inventory().ofType(Potion.class)) {
                if (candidate.kind() == kind) {
                    packPotion = candidate;
                    break;
                }
            }

            CommandResult result = game.submit(new UseItemCommand(game.player().inventory().indexOf(packPotion)));

            assertTrue(result.performed(), kind + " should be usable");
            assertFalse(game.player().inventory().contains(potion));
        }
    }

    @Test
    void foodAndEquipmentCommandsUpdateThePlayer() {
        Food food = new Food(Food.Kind.TRAIL_RATION, 1);
        Weapon weapon = new Weapon(Weapon.Kind.SHORT_SWORD, 0, true);
        Armor armor = new Armor(Armor.Kind.LEATHER, 0, true);
        game.player().inventory().add(food);
        game.player().inventory().add(weapon);
        game.player().inventory().add(armor);

        Food packFood = null;
        for (Food candidate : game.player().inventory().ofType(Food.class)) {
            if (candidate.kind() == Food.Kind.TRAIL_RATION) {
                packFood = candidate;
                break;
            }
        }
        assertTrue(game.submit(new UseItemCommand(game.player().inventory().indexOf(packFood))).performed());
        assertTrue(game.submit(new UseItemCommand(game.player().inventory().indexOf(weapon))).performed());
        assertEquals(weapon, game.player().weapon());
        assertTrue(game.submit(new UseItemCommand(game.player().inventory().indexOf(armor))).performed());
        assertEquals(armor, game.player().wornArmor());
        assertTrue(game.submit(new UseItemCommand(game.player().inventory().indexOf(weapon))).performed());
        assertEquals(null, game.player().weapon());
    }

    @Test
    void everyScrollKindCanBeRead() {
        for (Scroll.Kind kind : Scroll.Kind.values()) {
            Scroll scroll = new Scroll(kind, 1);
            game.player().inventory().add(scroll);

            CommandResult result = game.submit(new UseItemCommand(game.player().inventory().indexOf(scroll)));

            assertTrue(result.performed(), kind + " should be readable");
            assertFalse(game.player().inventory().contains(scroll));
        }
    }

    @Test
    void missingAndBlindReadCasesAreRejected() {
        assertFalse(game.submit(new UseItemCommand(99)).performed());
        game.player().applyEffect(EffectType.BLINDED, 5, 0);
        Scroll scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 1);
        game.player().inventory().add(scroll);
        assertFalse(game.submit(new UseItemCommand(game.player().inventory().indexOf(scroll))).performed());
    }
}
