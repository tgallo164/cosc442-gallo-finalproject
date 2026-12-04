package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.Potion;
import org.junit.jupiter.api.Test;

class PickUpCommandTest {

    @Test
    void rejectsEmptyPileAndAddsGoldDirectlyToPurse() {
        GameSession game = game();
        assertFalse(game.submit(new PickUpCommand()).performed());

        game.placeItem(game.player().position(), new Gold(7));
        assertTrue(game.submit(new PickUpCommand()).performed());
        assertEquals(7, game.player().gold());
        assertEquals(7, game.stats().goldCollected());
        assertTrue(game.itemsAt(game.player().position()).isEmpty());
    }

    @Test
    void picksUpItemsIntoInventory() {
        GameSession game = game();
        Potion potion = new Potion(Potion.Kind.HASTE, 1);
        game.placeItem(game.player().position(), potion);

        assertTrue(game.submit(new PickUpCommand()).performed());
        assertTrue(game.player().inventory().contains(potion));
        assertTrue(game.itemsAt(game.player().position()).isEmpty());
    }

    private static GameSession game() {
        return new GameSession(5,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"),
                "Tester");
    }
}
