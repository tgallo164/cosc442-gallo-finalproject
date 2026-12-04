package edu.towson.cosc442.halls7800.ui.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import java.util.List;
import org.junit.jupiter.api.Test;

class TuneTest {

    @Test
    void parsesNotesRestsAndBarSeparators() {
        assertEquals(List.of(
                new Tune.Note(60, 2),
                new Tune.Note(61, 1),
                new Tune.Note(-1, 3),
                new Tune.Note(57, 4)),
                Tune.parse(" C4:2 C#4:1 R:3 | A3:4 "));
        assertEquals(10, Tune.lengthOf("C4:2 R:3 | A3:5"));
        assertEquals(69, Tune.midiOf("A4"));
        assertEquals(49, Tune.midiOf("C#3"));
    }

    @Test
    void tunesRenderNonemptyPcmAndJinglesDoNotLoop() {
        for (Tune tune : Tune.values()) {
            byte[] pcm = tune.render(0.5);
            assertTrue(pcm.length > 0, tune.name());
        }
        assertTrue(Tune.TITLE.loops());
        assertTrue(Tune.TUTORIAL.loops());
        assertFalse(Tune.VICTORY.loops());
        assertFalse(Tune.DEFEAT.loops());
    }

    @Test
    void sessionInAtriumUsesAtriumTuneAndDeathUsesDefeatJingle() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Atrium", "#####", "#@..#", "#####");
        GameSession session = new GameSession(12, source, "Tester");

        assertEquals(Tune.ATRIUM, Tune.forSession(session));
        session.playerKilled("a test");
        assertEquals(Tune.DEFEAT, Tune.forSession(session));
    }
}
