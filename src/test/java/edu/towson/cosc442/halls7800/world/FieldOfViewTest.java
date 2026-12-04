package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class FieldOfViewTest {

    @Test
    void radiusIncludesOnlyTilesInsideTheCircleAndKeepsOriginVisible() {
        Floor floor = new Floor(9, 9, 1, "test");
        floor.fill(Terrain.FLOOR);
        Position origin = new Position(4, 4);

        Set<Position> visible = FieldOfView.compute(floor, origin, 2);

        assertTrue(visible.contains(origin));
        assertTrue(visible.contains(new Position(6, 4)));
        assertTrue(visible.contains(new Position(5, 5)));
        assertFalse(visible.contains(new Position(6, 5)));
        assertEquals(1, FieldOfView.compute(floor, origin, 0).size());
        assertTrue(FieldOfView.compute(floor, new Position(-1, 4), 2).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> FieldOfView.compute(floor, origin, -1));
    }

    @Test
    void wallHidesTilesBehindIt() {
        Floor floor = FloorParser.parse("test", 1,
                "#########",
                "#@..#...#",
                "#########");

        Set<Position> visible = FieldOfView.compute(floor, new Position(1, 1), 8);

        assertTrue(visible.contains(new Position(3, 1)));
        assertTrue(visible.contains(new Position(4, 1)), "the wall itself is visible");
        assertFalse(visible.contains(new Position(5, 1)));
    }

    @Test
    void canSeeChecksRadiusAndOcclusion() {
        Floor floor = FloorParser.parse("test", 1,
                "#########",
                "#@..#...#",
                "#########");
        Position origin = new Position(1, 1);

        assertTrue(FieldOfView.canSee(floor, origin, new Position(3, 1), 2));
        assertFalse(FieldOfView.canSee(floor, origin, new Position(4, 1), 2));
        assertFalse(FieldOfView.canSee(floor, origin, new Position(5, 1), 8));
    }
}
