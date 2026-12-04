package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.progression.Achievement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SaveStoreTest {

    @TempDir
    Path directory;

    @Test
    void savesAndDeletesRunRecordsAndLoadsEmptyWhenMissing() {
        SaveStore store = new SaveStore(directory);
        RunRecord record = new RunRecord(42, Difficulty.UNDERGRADUATE, "Ada", List.of("M:NORTH"));

        assertFalse(store.hasSavedRun());
        assertTrue(store.loadRun().isEmpty());
        store.deleteRun();
        store.saveRun(record);
        assertTrue(store.hasSavedRun());
        assertEquals(record, store.loadRun().orElseThrow());
        store.deleteRun();
        assertFalse(store.hasSavedRun());
        assertTrue(store.loadRun().isEmpty());
    }

    @Test
    void persistsScoresLifetimeStatsAndDeduplicatedAchievements() throws Exception {
        SaveStore store = new SaveStore(directory);
        HighScoreTable scores = new HighScoreTable();
        scores.add(new HighScoreTable.Entry(
                500, "Ada", 3, GamePhase.DEAD, Difficulty.UNDERGRADUATE, 100, 8, "2026-12-01"));
        store.saveScores(scores);
        assertEquals(scores.toText(), store.loadScores().toText());

        LifetimeStats stats = LifetimeStats.parse("runs=2\nwins=1\ntotalTurns=50\n");
        store.saveLifetimeStats(stats);
        assertEquals(stats.toText(), store.loadLifetimeStats().toText());

        assertEquals(Set.of(Achievement.ORIENTATION, Achievement.HELLO_WORLD),
                store.recordAchievements(Set.of(Achievement.ORIENTATION, Achievement.HELLO_WORLD)));
        assertEquals(Set.of(Achievement.ORIENTATION, Achievement.HELLO_WORLD), store.loadAchievements());
        assertTrue(store.recordAchievements(Set.of(Achievement.ORIENTATION)).isEmpty());

        Files.writeString(directory.resolve(SaveStore.ACHIEVEMENTS), "ORIENTATION\nFUTURE_ACHIEVEMENT\n");
        assertEquals(Set.of(Achievement.ORIENTATION), store.loadAchievements());
    }
}
