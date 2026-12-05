package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Companion;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.item.ItemCategory;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Trap;
import edu.towson.cosc442.halls7800.world.Zone;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

class TileRendererTest {

    @Test
    void drawsEveryTerrainAndEntityCategoryIntoCanvas() {
        GraphicsContext graphics = new Canvas(640, 480).getGraphicsContext2D();
        TileRenderer.clear(graphics, 640, 480);
        for (Zone zone : Zone.values()) {
            TileRenderer.usePalette(zone);
        }
        for (Terrain terrain : Terrain.values()) {
            TileRenderer.drawTerrain(graphics, terrain, 10, 10, 24, 7, true);
        }
        for (ItemCategory category : ItemCategory.values()) {
            TileRenderer.drawItem(graphics, category, 10, 10, 24);
        }
        for (MonsterType type : MonsterType.values()) {
            TileRenderer.drawMonster(graphics, new Monster(type, new Position(1, 1), false), 10, 10, 24);
        }
        for (Npc.Role role : Npc.Role.values()) {
            TileRenderer.drawNpc(graphics, new Npc(role, new Position(1, 1)), 10, 10, 24);
        }
        for (Trap.Type type : Trap.Type.values()) {
            TileRenderer.drawTrap(graphics, new Trap(type, false), 10, 10, 24);
        }
        TileRenderer.drawPlayer(graphics, 10, 10, 24);
        TileRenderer.drawCompanion(graphics, new Companion(new Position(1, 1)), 10, 10, 24);
        TileRenderer.drawFire(graphics, 10, 10, 24, 2);
        TileRenderer.shade(graphics, 10, 10, 24, 0.4, false);
        TileRenderer.shade(graphics, 10, 10, 24, 0.8, true);
    }

    @Test
    void tileVariationIsDeterministicAndNonnegative() {
        int hash = TileRenderer.hash(12, 34);
        assertEquals(hash, TileRenderer.hash(12, 34));
        assertNotEquals(hash, TileRenderer.hash(34, 12));
        assertTrue(hash >= 0);
    }

}
