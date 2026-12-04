package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

import edu.towson.cosc442.halls7800.engine.CloseDoorCommand;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.PickUpCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.StairsCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.world.Direction;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

class InputMapperTest {

    @Test
    void mapsMovementKeysAndAliasesToDirections() {
        assertEquals(Direction.NORTH, InputMapper.directionFor(KeyCode.UP));
        assertEquals(Direction.NORTH, InputMapper.directionFor(KeyCode.W));
        assertEquals(Direction.NORTH, InputMapper.directionFor(KeyCode.NUMPAD8));
        assertEquals(Direction.NORTH, InputMapper.directionFor(KeyCode.KP_UP));
        assertEquals(Direction.SOUTH, InputMapper.directionFor(KeyCode.DOWN));
        assertEquals(Direction.SOUTH, InputMapper.directionFor(KeyCode.S));
        assertEquals(Direction.SOUTH, InputMapper.directionFor(KeyCode.NUMPAD2));
        assertEquals(Direction.SOUTH, InputMapper.directionFor(KeyCode.KP_DOWN));
        assertEquals(Direction.WEST, InputMapper.directionFor(KeyCode.LEFT));
        assertEquals(Direction.WEST, InputMapper.directionFor(KeyCode.A));
        assertEquals(Direction.WEST, InputMapper.directionFor(KeyCode.NUMPAD4));
        assertEquals(Direction.WEST, InputMapper.directionFor(KeyCode.KP_LEFT));
        assertEquals(Direction.EAST, InputMapper.directionFor(KeyCode.RIGHT));
        assertEquals(Direction.EAST, InputMapper.directionFor(KeyCode.D));
        assertEquals(Direction.EAST, InputMapper.directionFor(KeyCode.NUMPAD6));
        assertEquals(Direction.EAST, InputMapper.directionFor(KeyCode.KP_RIGHT));
        assertEquals(Direction.NORTH_WEST, InputMapper.directionFor(KeyCode.Q));
        assertEquals(Direction.NORTH_WEST, InputMapper.directionFor(KeyCode.NUMPAD7));
        assertEquals(Direction.NORTH_EAST, InputMapper.directionFor(KeyCode.E));
        assertEquals(Direction.NORTH_EAST, InputMapper.directionFor(KeyCode.NUMPAD9));
        assertEquals(Direction.SOUTH_WEST, InputMapper.directionFor(KeyCode.Z));
        assertEquals(Direction.SOUTH_WEST, InputMapper.directionFor(KeyCode.NUMPAD1));
        assertEquals(Direction.SOUTH_EAST, InputMapper.directionFor(KeyCode.C));
        assertEquals(Direction.SOUTH_EAST, InputMapper.directionFor(KeyCode.NUMPAD3));
    }

    @Test
    void mapsActionKeysAndTypedStairSymbols() {
        assertInstanceOf(WaitCommand.class, InputMapper.fromKey(KeyCode.SPACE));
        assertInstanceOf(WaitCommand.class, InputMapper.fromKey(KeyCode.NUMPAD5));
        assertInstanceOf(CloseDoorCommand.class, InputMapper.fromKey(KeyCode.X));
        assertInstanceOf(PickUpCommand.class, InputMapper.fromKey(KeyCode.G));
        assertInstanceOf(SearchCommand.class, InputMapper.fromKey(KeyCode.F));
        assertInstanceOf(StairsCommand.class, InputMapper.fromKey(KeyCode.PAGE_DOWN));
        assertInstanceOf(StairsCommand.class, InputMapper.fromKey(KeyCode.PAGE_UP));
        assertInstanceOf(StairsCommand.class, InputMapper.fromTyped(">"));
        assertInstanceOf(StairsCommand.class, InputMapper.fromTyped("<"));
    }

    @Test
    void unsupportedKeysAndTypedCharactersHaveNoAction() {
        assertNull(InputMapper.fromKey(KeyCode.ESCAPE));
        assertNull(InputMapper.directionFor(KeyCode.SPACE));
        assertNull(InputMapper.fromTyped("x"));
        assertInstanceOf(MoveCommand.class, InputMapper.fromKey(KeyCode.UP));
    }
}
