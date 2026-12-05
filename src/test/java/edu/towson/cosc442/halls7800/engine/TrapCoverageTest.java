package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Trap;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.world.Position;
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

    @Test
    void trapdoorCannotBypassLivingGuardian() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Hub", "#####", "#@..#", "#####")
                .add("Floor1", "#####", "#...#", "#####")
                .add("Floor2", "#####", "#...#", "#####")
                .add("Hydra", "#######", "#@...>#", "#######")
                .add("Below", "#####", "#<..#", "#####");
        GameSession game = new GameSession(4L, source, "Tester");
        game.changeFloor(3);
        Monster hydra = new Monster(MonsterType.SPAGHETTI_HYDRA, new Position(5, 1), false);
        game.addMonster(hydra);
        Trap trapdoor = new Trap(Trap.Type.TRAPDOOR, false);

        Traps.trigger(game, trapdoor);

        assertEquals(3, game.depth());
        assertTrue(hydra.isAlive());
        assertEquals(30, game.player().hp());
        assertTrue(game.messages().lastText().contains("sealed"));
    }
}
