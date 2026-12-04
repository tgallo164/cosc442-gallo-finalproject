package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class StairsCommandTest {

    @Test
    void descendsAndReturnsToThePreviousFloorsStaircase() {
        GameSession game = new GameSession(17, new FixedFloorSource()
                .add("Hub", "#######", "#@>..<#", "#######")
                .add("Below", "#######", "#<....#", "#######"), "Tester");

        assertTrue(StairsCommand.descend().isDown());
        assertFalse(StairsCommand.ascend().isDown());
        assertFalse(game.submit(StairsCommand.descend()).performed());
        game.submit(new MoveCommand(Direction.EAST));
        assertEquals(Terrain.STAIRS_DOWN, game.floor().terrainAt(game.player().position()));

        assertTrue(game.submit(StairsCommand.descend()).performed());
        assertEquals(1, game.depth());
        assertEquals(new Position(1, 1), game.player().position());
        assertTrue(game.visitedDepths().contains(0));
        assertTrue(game.visitedDepths().contains(1));

        assertTrue(game.submit(StairsCommand.ascend()).performed());
        assertEquals(0, game.depth());
        assertEquals(new Position(2, 1), game.player().position());
    }

    @Test
    void cannotDescendPastTheDeepestFloor() {
        GameSession game = new GameSession(18, new FixedFloorSource()
                .add("Last", "#####", "#@..#", "#####"), "Tester");
        game.floor().setTerrain(game.player().position(), Terrain.STAIRS_DOWN);

        assertFalse(game.submit(StairsCommand.descend()).performed());
        assertEquals(0, game.depth());
    }
}
