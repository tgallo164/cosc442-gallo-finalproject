package edu.towson.cosc442.halls7800.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class RngTest {

    @Test
    void defaultProbabilityAndRangeHelpersRespectBounds() {
        ScriptedRng rng = new ScriptedRng(499, 50, 1, 2);

        assertFalse(rng.chance(0));
        assertTrue(rng.chance(1));
        assertTrue(rng.chance(0.5));
        assertFalse(rng.percent(50));
        assertTrue(rng.percent(51));
        assertEquals(4, rng.nextInt(2, 4));
        assertEquals(0, rng.remaining());
        assertThrows(IllegalArgumentException.class, () -> rng.nextInt(3, 2));
        assertThrows(IllegalArgumentException.class, () -> rng.pick(List.of()));
    }

    @Test
    void picksAndShufflesUsingTheSuppliedRandomSequence() {
        ScriptedRng rng = new ScriptedRng(1, 0, 1, 0);
        assertEquals("b", rng.pick(List.of("a", "b", "c")));

        List<String> values = new ArrayList<>(List.of("a", "b", "c", "d"));
        rng.shuffle(values);

        assertEquals(List.of("c", "d", "b", "a"), values);
        assertEquals(0, rng.remaining());
    }

    @Test
    void splitMixGeneratorReplaysFromItsSavedState() {
        SplitMixRng rng = new SplitMixRng(42);
        long first = rng.nextLong();
        long stateAfterFirst = rng.state();
        long second = rng.nextLong();
        rng.setState(stateAfterFirst);

        assertEquals(second, rng.nextLong());
        assertEquals(first, new SplitMixRng(42).nextLong());
        assertThrows(IllegalArgumentException.class, () -> rng.nextInt(0));
        assertTrue(rng.nextDouble() >= 0);
        assertTrue(rng.nextDouble() < 1);
    }
}
