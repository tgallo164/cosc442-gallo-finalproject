package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class FloorTest {

    @Test
    void constructorAndGridQueriesExposeFloorDimensionsAndBounds() {
        Floor floor = new Floor(5, 4, 4, "Stacks");

        assertEquals(5, floor.width());
        assertEquals(4, floor.height());
        assertEquals(4, floor.depth());
        assertEquals("Stacks", floor.name());
        assertEquals(Zone.CLOCKWORK_STACKS, floor.zone());
        assertTrue(floor.isInBounds(new Position(0, 0)));
        assertTrue(floor.isInBounds(new Position(4, 3)));
        assertFalse(floor.isInBounds(new Position(-1, 0)));
        assertFalse(floor.isInBounds(new Position(0, -1)));
        assertFalse(floor.isInBounds(new Position(5, 3)));
        assertFalse(floor.isInBounds(new Position(4, 4)));
        assertFalse(floor.isInterior(new Position(0, 1)));
        assertFalse(floor.isInterior(new Position(1, 0)));
        assertFalse(floor.isInterior(new Position(4, 1)));
        assertFalse(floor.isInterior(new Position(1, 3)));
        assertTrue(floor.isInterior(new Position(2, 2)));
        assertEquals(Terrain.WALL, floor.terrainAt(new Position(-1, 0)));
        assertEquals(Terrain.WALL, floor.terrainAt(new Position(5, 0)));
    }

    @Test
    void constructorRejectsInvalidDimensionsDepthAndName() {
        assertThrows(IllegalArgumentException.class, () -> new Floor(2, 3, 0, "Invalid"));
        assertThrows(IllegalArgumentException.class, () -> new Floor(3, 2, 0, "Invalid"));
        assertThrows(IllegalArgumentException.class, () -> new Floor(3, 3, -1, "Invalid"));
        assertThrows(NullPointerException.class, () -> new Floor(3, 3, 0, null));
    }

    @Test
    void terrainMutationAndQueriesUseInclusiveRectanglesAndRowMajorOrder() {
        Floor floor = new Floor(5, 4, 0, "Atrium");
        floor.fill(Terrain.PILLAR);
        floor.fillRect(3, 2, 1, 1, Terrain.FLOOR);

        assertEquals(Terrain.FLOOR, floor.terrainAt(new Position(1, 1)));
        assertEquals(Terrain.FLOOR, floor.terrainAt(new Position(3, 2)));
        assertEquals(Terrain.PILLAR, floor.terrainAt(new Position(0, 0)));
        assertEquals(6, floor.count(Terrain.FLOOR));
        assertEquals(List.of(
                new Position(1, 1), new Position(2, 1), new Position(3, 1),
                new Position(1, 2), new Position(2, 2), new Position(3, 2)),
                floor.positionsOf(Terrain.FLOOR));
        assertThrows(IndexOutOfBoundsException.class,
                () -> floor.setTerrain(new Position(5, 1), Terrain.FLOOR));
        assertThrows(IndexOutOfBoundsException.class, () -> floor.setTerrain(null, Terrain.FLOOR));
        assertThrows(NullPointerException.class,
                () -> floor.setTerrain(new Position(0, 0), null));
    }

    @Test
    void passabilityAndSightRespectTerrainAndFloorBounds() {
        Floor floor = new Floor(5, 5, 1, "Test");
        floor.setTerrain(new Position(1, 1), Terrain.FLOOR);
        floor.setTerrain(new Position(2, 1), Terrain.CHASM);
        floor.setTerrain(new Position(3, 1), Terrain.TALL_GRASS);

        assertTrue(floor.isPassable(new Position(1, 1)));
        assertFalse(floor.isPassable(new Position(2, 1)));
        assertFalse(floor.isPassable(new Position(-1, 1)));
        assertFalse(floor.blocksSight(new Position(1, 1)));
        assertTrue(floor.blocksSight(new Position(3, 1)));
        assertTrue(floor.blocksSight(new Position(5, 1)));
    }

    @Test
    void steppingChecksDoorsCornersAndBounds() {
        Floor floor = new Floor(5, 5, 1, "Test");
        floor.fill(Terrain.FLOOR);
        Position start = new Position(2, 2);

        assertTrue(floor.canStep(start, Direction.EAST, false));
        assertTrue(floor.canStep(start, Direction.NORTH_EAST, false));
        assertFalse(floor.canStep(new Position(4, 2), Direction.EAST, true));

        floor.setTerrain(new Position(3, 2), Terrain.DOOR_CLOSED);
        assertFalse(floor.canStep(start, Direction.EAST, false));
        assertTrue(floor.canStep(start, Direction.EAST, true));
        floor.setTerrain(new Position(3, 2), Terrain.FLOOR);
        floor.setTerrain(new Position(3, 1), Terrain.DOOR_OPEN);
        assertFalse(floor.canStep(start, Direction.NORTH_EAST, true));
        floor.setTerrain(new Position(3, 1), Terrain.FLOOR);

        floor.setTerrain(new Position(3, 2), Terrain.WALL);
        assertFalse(floor.canStep(start, Direction.NORTH_EAST, false));
        floor.setTerrain(new Position(3, 2), Terrain.FLOOR);
        floor.setTerrain(new Position(2, 1), Terrain.PILLAR);
        assertFalse(floor.canStep(start, Direction.NORTH_EAST, false));

        floor.setTerrain(new Position(2, 1), Terrain.DOOR_OPEN);
        assertFalse(floor.canStep(new Position(2, 1), Direction.SOUTH_EAST, false));
    }

    @Test
    void visibilityUpdatesCurrentSightButKeepsExploration() {
        Floor floor = new Floor(4, 4, 1, "Test");
        Position first = new Position(1, 1);
        Position second = new Position(2, 2);

        floor.updateVisibility(List.of(first, new Position(-1, 0)));
        assertTrue(floor.isVisible(first));
        assertTrue(floor.isExplored(first));
        assertFalse(floor.isVisible(second));

        floor.updateVisibility(List.of(second));
        assertFalse(floor.isVisible(first));
        assertTrue(floor.isExplored(first));
        assertTrue(floor.isVisible(second));
        assertFalse(floor.isExplored(new Position(4, 2)));

        floor.revealAll();
        assertTrue(floor.isExplored(new Position(3, 3)));
        assertFalse(floor.isVisible(new Position(3, 3)));
        assertFalse(floor.isVisible(new Position(-1, 0)));
        assertFalse(floor.isExplored(new Position(4, 2)));
    }

    @Test
    void explorationThresholdValidatesPercentAndUsesExploredOpenTiles() {
        Floor floor = new Floor(4, 4, 1, "Test");
        floor.setTerrain(new Position(1, 1), Terrain.FLOOR);
        floor.setTerrain(new Position(2, 1), Terrain.WATER);
        floor.updateVisibility(List.of(new Position(1, 1)));

        assertEquals(2, floor.openTileCount());
        assertEquals(1, floor.exploredOpenTileCount());
        assertFalse(floor.hasExploredAtLeast(51));
        assertTrue(floor.hasExploredAtLeast(50));
        assertTrue(floor.hasExploredAtLeast(0));
        assertThrows(IllegalArgumentException.class, () -> floor.hasExploredAtLeast(-1));
        assertThrows(IllegalArgumentException.class, () -> floor.hasExploredAtLeast(101));
    }

    @Test
    void roomsAndStairPositionsAreRecordedAndValidated() {
        Floor floor = new Floor(5, 5, 1, "Test");
        Room entranceRoom = new Room(1, 1, 1, 2, 2);
        entranceRoom.setRole(Room.Role.ENTRANCE);
        Room ordinaryRoom = new Room(2, 3, 3, 1, 1);
        floor.addRoom(entranceRoom);
        floor.addRoom(ordinaryRoom);

        assertSame(entranceRoom, floor.roomAt(new Position(2, 2)));
        assertNull(floor.roomAt(new Position(0, 0)));
        assertSame(entranceRoom, floor.roomWithRole(Room.Role.ENTRANCE));
        assertNull(floor.roomWithRole(Room.Role.VAULT));
        assertEquals(List.of(entranceRoom, ordinaryRoom), floor.rooms());
        assertThrows(UnsupportedOperationException.class, () -> floor.rooms().clear());
        assertThrows(NullPointerException.class, () -> floor.addRoom(null));

        Position entrance = new Position(1, 2);
        Position exit = new Position(3, 4);
        floor.setEntrance(entrance);
        floor.setExit(exit);
        assertSame(entrance, floor.entrance());
        assertSame(exit, floor.exit());
        floor.setExit(null);
        assertNull(floor.exit());
        assertThrows(IndexOutOfBoundsException.class, () -> floor.setEntrance(null));
        assertThrows(IndexOutOfBoundsException.class,
                () -> floor.setExit(new Position(5, 4)));
    }

    @Test
    void passablePositionsReturnOnlyPassableTilesInRowMajorOrder() {
        Floor floor = new Floor(4, 3, 1, "Test");
        floor.setTerrain(new Position(2, 0), Terrain.FLOOR);
        floor.setTerrain(new Position(0, 1), Terrain.STAIRS_UP);
        floor.setTerrain(new Position(1, 1), Terrain.DOOR_OPEN);
        floor.setTerrain(new Position(2, 1), Terrain.CHASM);

        assertEquals(List.of(
                new Position(2, 0), new Position(0, 1), new Position(1, 1)),
                floor.passablePositions());
    }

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
