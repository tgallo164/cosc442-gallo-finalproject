package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.progression.Perk;
import edu.towson.cosc442.halls7800.world.Direction;
import org.junit.jupiter.api.Test;

class CommandCodecTest {

    @Test
    void decodesTimedCommandTokens() {
        assertEquals(new MoveCommand(Direction.NORTH), CommandCodec.decode(" M:NORTH "));
        assertEquals("W", CommandCodec.decode("W").encode());
        assertEquals("F", CommandCodec.decode("F").encode());
        assertEquals("G", CommandCodec.decode("G").encode());
        assertEquals("S:D", CommandCodec.decode("S:D").encode());
        assertEquals("S:U", CommandCodec.decode("S:U").encode());
        assertEquals("X:*", CommandCodec.decode("X:*").encode());
        assertEquals("X:EAST", CommandCodec.decode("X:EAST").encode());
        assertEquals("R:2", CommandCodec.decode("R:2").encode());
        assertEquals("U:1", CommandCodec.decode("U:1").encode());
        assertEquals("T:0", CommandCodec.decode("T:0").encode());
    }

    @Test
    void recognizesMenuTokensAndRejectsMalformedCommands() {
        assertNull(CommandCodec.decode("BUY:0"));
        assertNull(CommandCodec.decode("SELL:1"));
        assertNull(CommandCodec.decode("PERK:" + Perk.PRECISION.name()));
        assertNull(CommandCodec.decode("SHOP:CLOSE"));
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("unknown"));
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("M:not-a-direction"));
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("U:not-a-number"));
    }
}
