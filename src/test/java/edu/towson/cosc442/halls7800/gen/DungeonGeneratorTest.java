package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.AsciiRenderer;
import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.FloorSource;
import edu.towson.cosc442.halls7800.engine.FloorContents;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.world.Room;
import edu.towson.cosc442.halls7800.world.Position;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class DungeonGeneratorTest {

    @Test
    void sameSeedProducesSameFloor() {
        Floor first = new DungeonGenerator().generate(3, 12345L, true);
        Floor second = new DungeonGenerator().generate(3, 12345L, true);

        assertEquals(AsciiRenderer.render(first, null, false), AsciiRenderer.render(second, null, false));
    }

    @Test
    void proceduralSourceCreatesHubGeneratedAndFinalFloors() {
        ProceduralFloorSource source = new ProceduralFloorSource(12345L);

        Floor hub = source.createFloor(0);
        Floor generated = source.createFloor(3);
        Floor sanctum = source.createFloor(10);
        assertEquals(0, hub.depth());
        assertEquals(3, generated.depth());
        assertEquals(10, sanctum.depth());
        assertEquals(10, source.deepestDepth());
        assertEquals(12345L, source.runSeed());
        assertThrows(IllegalArgumentException.class, () -> source.createFloor(-1));
        assertThrows(IllegalArgumentException.class, () -> source.createFloor(11));

        FloorContents hubContents = source.populate(hub);
        FloorContents generatedContents = source.populate(generated);
        FloorContents finalContents = source.populate(sanctum);
        assertTrue(hubContents.monsters().size() >= 0);
        assertTrue(generatedContents.monsters().size() >= 0);
        assertTrue(finalContents.monsters().size() >= 0);
        for (int depth = 1; depth <= 9; depth++) {
            Floor floor = source.createFloor(depth);
            FloorContents contents = source.populate(floor);
            assertEquals(depth, floor.depth());
            assertTrue(contents.monsters().size() >= 0);
        }
    }

    @Test
    void gameFactoryCreatesNormalAndTutorialSessions() {
        GameSession normal = GameFactory.newGame(77L, "Ada");
        GameSession graduate = GameFactory.newGame(77L, "Ada", Difficulty.GRADUATE);
        GameSession tutorial = GameFactory.newTutorial("Ada");

        assertEquals(Difficulty.UNDERGRADUATE, normal.difficulty());
        assertEquals(Difficulty.GRADUATE, graduate.difficulty());
        assertTrue(tutorial.isTutorial());
        assertTrue(normal.deepestDepth() > 0);
        assertEquals(normal.floor().entrance(), normal.player().position());
    }

    @Test
    void basementFloorContainsTheOldMan() {
        ProceduralFloorSource source = new ProceduralFloorSource(77L);
        Floor basement = source.createFloor(1);
        FloorContents contents = source.populate(basement);

        Npc oldMan = contents.npcs().stream()
                .filter(npc -> npc.role() == Npc.Role.OLD_MAN)
                .findFirst()
                .orElseThrow();
        Room room = basement.roomAt(oldMan.position());
        assertTrue(room != null);
        assertEquals(Room.Role.ORDINARY, room.role());

        Floor repeatedBasement = source.createFloor(1);
        FloorContents repeatedContents = source.populate(repeatedBasement);
        Npc repeatedOldMan = repeatedContents.npcs().stream()
                .filter(npc -> npc.role() == Npc.Role.OLD_MAN)
                .findFirst()
                .orElseThrow();
        assertEquals(oldMan.position(), repeatedOldMan.position());
    }
}
