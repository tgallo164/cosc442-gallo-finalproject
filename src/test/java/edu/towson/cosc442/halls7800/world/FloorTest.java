package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class FloorTest {

    @Test
    void explorationThresholdIncludesExactPercentageBoundary() {
        Floor floor = new Floor(12, 3, 1, "Test floor");
        List<Position> openTiles = new ArrayList<>();
        for (int x = 1; x <= 10; x++) {
            Position p = new Position(x, 1);
            floor.setTerrain(p, Terrain.FLOOR);
            openTiles.add(p);
        }

        floor.updateVisibility(openTiles.subList(0, 6));
        assertFalse(floor.hasExploredAtLeast(70));

        floor.updateVisibility(openTiles.subList(0, 7));
        assertTrue(floor.hasExploredAtLeast(70));
    }

    @Test
    void floorWithNoOpenTilesDoesNotMeetExplorationThreshold() {
        Floor floor = new Floor(3, 3, 1, "Test floor");

        assertFalse(floor.hasExploredAtLeast(70));
    }
}
