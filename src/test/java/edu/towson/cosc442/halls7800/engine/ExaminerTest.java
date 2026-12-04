package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Trap;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExaminerTest {

    @Test
    void describesUnknownRememberedAndVisibleTiles() {
        GameSession game = new GameSession(13, new FixedFloorSource()
                .add("Room", "#######", "#@....#", "#.....#", "#######"), "Ada");
        Position playerPosition = game.player().position();
        Position wall = new Position(0, 2);

        assertTrue(Examiner.describe(game, new Position(7, 2)).contains("haven't seen"));
        game.floor().updateVisibility(List.of(wall));
        game.floor().updateVisibility(List.of(playerPosition));
        assertTrue(Examiner.describe(game, wall).contains("remember a wall"));
        assertTrue(Examiner.describe(game, playerPosition).contains("That's you, Ada"));
    }

    @Test
    void describesCreaturesNpcItemsTrapsFireAndTerrain() {
        GameSession game = new GameSession(14, new FixedFloorSource()
                .add("Room", "#######", "#@....#", "#.....#", "#######"), "Ada");
        Position playerPosition = game.player().position();
        Position monsterPosition = new Position(2, 1);
        Position npcPosition = new Position(3, 1);
        Position contentsPosition = new Position(4, 1);
        Monster monster = new Monster(MonsterType.GIANT_RAT, monsterPosition, false);
        game.addMonster(monster);
        game.contents().addNpc(new Npc(Npc.Role.SIGN, npcPosition));
        game.contents().addFire(contentsPosition, 2);
        game.contents().addTrap(contentsPosition, new Trap(Trap.Type.SPIKE, false));
        game.placeItem(contentsPosition, new Gold(5));
        game.floor().updateVisibility(List.of(playerPosition, monsterPosition, npcPosition, contentsPosition));

        assertTrue(Examiner.describe(game, monsterPosition).contains("giant rat"));
        assertTrue(Examiner.describe(game, npcPosition).contains("A signpost"));
        String description = Examiner.describe(game, contentsPosition);
        assertTrue(description.contains("Flames are burning here!"));
        assertTrue(description.contains("spike"));
        assertTrue(description.contains("On the floor"));
        assertTrue(description.contains("Terrain: floor"));

        game.contents().addTrap(contentsPosition, new Trap(Trap.Type.SPIKE, true));
        assertFalse(Examiner.describe(game, contentsPosition).contains("There is a spike"));
        assertEquals(Terrain.FLOOR, game.floor().terrainAt(contentsPosition));
    }
}
