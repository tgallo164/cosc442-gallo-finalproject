package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import java.util.List;
import org.junit.jupiter.api.Test;

class FloorContentsTest {

    @Test
    void managesMonsterAndNpcOccupants() {
        FloorContents contents = new FloorContents();
        Position position = new Position(2, 1);
        Monster monster = new Monster(MonsterType.GIANT_RAT, position, false);
        Npc npc = new Npc(Npc.Role.SIGN, new Position(3, 1));

        assertNull(contents.monsterAt(position));
        contents.addMonster(monster);
        assertSame(monster, contents.monsterAt(position));
        assertFalse(contents.removeMonster(new Monster(MonsterType.GIANT_RAT, position, false)));
        assertTrue(contents.removeMonster(monster));
        assertNull(contents.monsterAt(position));
        assertThrows(NullPointerException.class, () -> contents.addMonster(null));

        contents.addNpc(npc);
        assertSame(npc, contents.npcAt(npc.position()));
        assertNull(contents.npcAt(position));
        assertThrows(UnsupportedOperationException.class, () -> contents.npcs().clear());
        assertThrows(UnsupportedOperationException.class, () -> contents.monsters().clear());
    }

    @Test
    void stacksItemsAndRemovesEmptyPiles() {
        FloorContents contents = new FloorContents();
        Position position = new Position(1, 1);
        Gold first = new Gold(3);
        contents.addItem(position, first);
        contents.addItem(position, new Gold(4));
        Potion potion = new Potion(Potion.Kind.HEALING, 1);
        contents.addItem(position, potion);

        assertEquals(7, first.quantity());
        assertEquals(List.of(first, potion), contents.itemsAt(position));
        assertEquals(2, contents.itemStackCount());
        assertFalse(contents.removeItem(new Position(0, 0), first));
        assertFalse(contents.removeItem(position, new Gold(1)));
        assertTrue(contents.removeItem(position, first));
        assertTrue(contents.removeItem(position, potion));
        assertTrue(contents.itemsAt(position).isEmpty());
        assertEquals(0, contents.itemStackCount());
        assertThrows(NullPointerException.class, () -> contents.addItem(position, null));
        assertThrows(UnsupportedOperationException.class, () -> contents.piles().clear());
    }

    @Test
    void tracksTrapsAndFires() {
        FloorContents contents = new FloorContents();
        Position position = new Position(1, 2);
        Trap trap = new Trap(Trap.Type.SPIKE, true);

        contents.addTrap(position, trap);
        assertSame(trap, contents.trapAt(position));
        assertThrows(NullPointerException.class, () -> contents.addTrap(position, null));
        assertThrows(UnsupportedOperationException.class, () -> contents.traps().clear());

        assertEquals(0, contents.fireAt(position));
        assertThrows(IllegalArgumentException.class, () -> contents.addFire(position, 0));
        contents.addFire(position, 3);
        contents.addFire(position, 5);
        assertEquals(5, contents.fireAt(position));
        assertEquals(5, contents.fires().get(position));
        contents.removeFire(position);
        assertEquals(0, contents.fireAt(position));
        assertTrue(contents.fires().isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> contents.fires().clear());
    }
}
