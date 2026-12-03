package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class HazardsTest {

    @Test
    void overlappingFiresCheckSharedGrassOnlyOnce() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Test floor",
                        "#######",
                        "#@....#",
                        "#.....#",
                        "#.....#",
                        "#######");
        GameSession session = new GameSession(1L, source, "Tester");
        Position firstFire = new Position(2, 2);
        Position sharedGrass = new Position(3, 2);
        Position secondFire = new Position(4, 2);
        for (Position p : new Position[] {firstFire, sharedGrass, secondFire}) {
            session.floor().setTerrain(p, Terrain.TALL_GRASS);
        }
        session.contents().addFire(firstFire, Hazards.FIRE_DURATION);
        session.contents().addFire(secondFire, Hazards.FIRE_DURATION);
        ScriptedRng rng = new ScriptedRng(0);
        session.setRng(RandomStream.EFFECTS, rng);

        Hazards.tick(session);

        assertEquals(0, rng.remaining());
        assertEquals(Hazards.FIRE_DURATION, session.contents().fireAt(sharedGrass));
    }
}
