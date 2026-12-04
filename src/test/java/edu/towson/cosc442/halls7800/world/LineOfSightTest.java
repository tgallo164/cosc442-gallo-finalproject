package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class LineOfSightTest {

    @Test
    void lineIncludesBothEndpointsForHorizontalVerticalAndDiagonalPaths() {
        assertEquals(List.of(new Position(1, 1), new Position(2, 1), new Position(3, 1)),
                LineOfSight.line(new Position(1, 1), new Position(3, 1)));
        assertEquals(List.of(new Position(1, 1), new Position(1, 2), new Position(1, 3)),
                LineOfSight.line(new Position(1, 1), new Position(1, 3)));
        assertEquals(List.of(new Position(1, 1), new Position(2, 2), new Position(3, 3)),
                LineOfSight.line(new Position(1, 1), new Position(3, 3)));
        assertEquals(List.of(new Position(2, 2)),
                LineOfSight.line(new Position(2, 2), new Position(2, 2)));
    }

    @Test
    void sightChecksOnlyIntermediateTiles() {
        Floor floor = new Floor(5, 5, 1, "test");
        floor.fill(Terrain.FLOOR);
        Position from = new Position(0, 2);
        Position to = new Position(4, 2);

        assertTrue(LineOfSight.isClear(floor, from, to));
        floor.setTerrain(new Position(2, 2), Terrain.WALL);
        assertFalse(LineOfSight.isClear(floor, from, to));
        floor.setTerrain(new Position(2, 2), Terrain.FLOOR);
        floor.setTerrain(to, Terrain.WALL);
        assertTrue(LineOfSight.isClear(floor, from, to));
    }

    @Test
    void trajectoryStopsAtObstructionsAndHonorsRange() {
        Floor floor = new Floor(6, 3, 1, "test");
        floor.fill(Terrain.FLOOR);
        Position from = new Position(0, 1);
        Position target = new Position(5, 1);

        assertEquals(List.of(new Position(1, 1), new Position(2, 1)),
                LineOfSight.trajectory(floor, from, target, 2));
        floor.setTerrain(new Position(3, 1), Terrain.WALL);
        assertEquals(List.of(new Position(1, 1), new Position(2, 1)),
                LineOfSight.trajectory(floor, from, target, 5));
        assertEquals(List.of(), LineOfSight.trajectory(floor, from, target, 0));
    }
}
