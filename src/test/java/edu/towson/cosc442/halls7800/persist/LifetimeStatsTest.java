package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LifetimeStatsTest {

    @Test
    void parsesKnownTotalsAndIgnoresMalformedOrUnknownValues() {
        LifetimeStats stats = LifetimeStats.parse("""
                runs=3
                wins=1
                deaths=2
                totalTurns= ninety
                totalKills=8
                bossesDefeated=2
                goldCollected=1250
                deepestDepth=9
                bestScore=700
                potionsDrunk=4
                scrollsRead=5
                cause:poison=2
                cause:slain-by-boss=1
                difficulty:UNDERGRADUATE=2
                difficulty:OLD_VERSION=9
                ignored
                =missing-key
                """);

        assertEquals(3, stats.runs());
        assertEquals(1, stats.wins());
        assertEquals(2, stats.deaths());
        assertEquals(0, stats.totalTurns());
        assertEquals(8, stats.totalKills());
        assertEquals(2, stats.bossesDefeated());
        assertEquals(1250, stats.goldCollected());
        assertEquals(9, stats.deepestDepth());
        assertEquals(700, stats.bestScore());
        assertEquals(4, stats.potionsDrunk());
        assertEquals(5, stats.scrollsRead());
        assertEquals(33, stats.winPercent());
        assertEquals(0, stats.averageTurns());
        assertEquals("poison", stats.mostCommonCause());
        assertEquals(Map.of("poison", 2, "slain-by-boss", 1), stats.causesOfDeath());
        assertEquals(Map.of(Difficulty.UNDERGRADUATE, 2), stats.runsByDifficulty());
    }

    @Test
    void serializesAndParsesTotalsAndEmptyStatsHaveSafeDefaults() {
        LifetimeStats empty = new LifetimeStats();
        assertEquals(0, empty.winPercent());
        assertEquals(0, empty.averageTurns());
        assertNull(empty.mostCommonCause());

        LifetimeStats original = LifetimeStats.parse(
                "runs=4\nwins=2\ndeaths=2\ntotalTurns=100\ncause:fall=2\ndifficulty:GRADUATE=1\n");
        LifetimeStats copy = LifetimeStats.parse(original.toText());

        assertEquals(original.toText(), copy.toText());
        assertEquals(25, copy.averageTurns());
        assertThrows(UnsupportedOperationException.class, () -> copy.causesOfDeath().clear());
        assertThrows(UnsupportedOperationException.class, () -> copy.runsByDifficulty().clear());
    }
}
