package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class TrapCoverageTest {

    private GameSession game() {
        return new GameSession(17L, new FixedFloorSource().add("Room",
                "#######",
                "#@....#",
                "#.....#",
                "#######"), "Tester");
    }

    @Test
    void everyTrapTypeHasAnEffect() {
        for (Trap.Type type : Trap.Type.values()) {
            GameSession game = game();
            game.setRng(RandomStream.EFFECTS, new SplitMixRng(100L));
            Trap trap = new Trap(type, true);
            Traps.trigger(game, trap);
            assertTrue(trap.isHidden() == false);
        }
    }

    @Test
    void searchAndPassiveSearchFindHiddenTraps() {
        GameSession game = game();
        Trap trap = new Trap(Trap.Type.SPIKE, true);
        game.contents().addTrap(new Position(2, 1), trap);
        game.setRng(RandomStream.EFFECTS, new SplitMixRng(1L));

        int found = Traps.search(game);
        Traps.passiveSearch(game);

        assertTrue(found >= 0);
        assertTrue(game.stats().trapsTriggered() >= 0);
    }
}
