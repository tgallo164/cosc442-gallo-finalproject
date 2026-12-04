package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class CloseDoorCommandTest {

    @Test
    void closesOneAdjacentDoorAndRequiresDirectionWhenSeveralAreOpen() {
        GameSession game = new GameSession(3, new FixedFloorSource()
                .add("Room", "#####", "#.+.#", "#.@+#", "#...#", "#####"), "Tester");
        game.floor().setTerrain(new Position(2, 1), Terrain.DOOR_OPEN);
        game.floor().setTerrain(new Position(3, 2), Terrain.DOOR_OPEN);

        assertFalse(game.submit(CloseDoorCommand.nearest()).performed());
        assertTrue(game.submit(new CloseDoorCommand(Direction.NORTH)).performed());
        assertEquals(Terrain.DOOR_CLOSED, game.floor().terrainAt(new Position(2, 1)));
        assertTrue(game.submit(CloseDoorCommand.nearest()).performed());
        assertEquals(Terrain.DOOR_CLOSED, game.floor().terrainAt(new Position(3, 2)));
    }

    @Test
    void rejectsMissingDoorsWithoutChangingTheFloor() {
        GameSession game = new GameSession(4, new FixedFloorSource()
                .add("Room", "#####", "#@..#", "#####"), "Tester");

        assertFalse(game.submit(CloseDoorCommand.nearest()).performed());
        assertFalse(game.submit(new CloseDoorCommand(Direction.EAST)).performed());
        assertEquals(Terrain.FLOOR, game.floor().terrainAt(new Position(2, 1)));
    }
}
