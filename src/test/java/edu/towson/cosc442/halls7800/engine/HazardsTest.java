package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class HazardsTest {

    @Test
    void ignitionRequiresUnlitTallGrassAndFireEventuallyBurnsOut() {
        GameSession session = new GameSession(2L, new FixedFloorSource()
                .add("Test floor", "######", "#@...#", "#....#", "######"), "Tester");
        Position grass = new Position(4, 2);
        session.floor().setTerrain(grass, Terrain.TALL_GRASS);

        assertFalse(Hazards.ignite(session, new Position(3, 2)));
        assertTrue(Hazards.ignite(session, grass));
        assertFalse(Hazards.ignite(session, grass));
        assertEquals(Hazards.FIRE_DURATION, session.contents().fireAt(grass));

        for (int i = 1; i < Hazards.FIRE_DURATION; i++) {
            Hazards.tick(session);
            assertEquals(Hazards.FIRE_DURATION - i, session.contents().fireAt(grass));
        }
        Hazards.tick(session);
        assertEquals(0, session.contents().fireAt(grass));
        assertEquals(Terrain.FLOOR, session.floor().terrainAt(grass));
    }

    @Test
    void fireIgnitesBeneathBurningCreaturesAndBurnsThoseStandingInIt() {
        GameSession session = new GameSession(3L, new FixedFloorSource()
                .add("Test floor", "######", "#@...#", "#....#", "######"), "Tester");
        Position playerPosition = session.player().position();
        session.floor().setTerrain(playerPosition, Terrain.TALL_GRASS);
        session.player().applyEffect(EffectType.BURNING, 3, 2);

        Hazards.tick(session);

        assertEquals(Hazards.FIRE_DURATION - 1, session.contents().fireAt(playerPosition));
        assertTrue(session.player().effects().has(EffectType.BURNING));
        session.contents().addFire(new Position(3, 2), 2);
        Hazards.enter(session, session.player(), new Position(3, 2));
        assertTrue(session.player().effects().has(EffectType.BURNING));
    }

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
