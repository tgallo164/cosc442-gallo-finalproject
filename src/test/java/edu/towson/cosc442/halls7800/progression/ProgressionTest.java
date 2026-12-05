package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.quest.Quest;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.engine.Difficulty;
import org.junit.jupiter.api.Test;

class ProgressionTest {

    @Test
    void experienceThresholdsAndRewards() {
        assertThrows(IllegalArgumentException.class, () -> Experience.thresholdFor(0));
        assertThrows(IllegalArgumentException.class, () -> Experience.thresholdFor(16));
        assertEquals(976, Experience.thresholdFor(15));
        assertEquals(1, Experience.levelFor(-1));
        assertEquals(15, Experience.levelFor(100000));
        assertTrue(Experience.grantsPerk(3));
        assertFalse(Experience.grantsPerk(4));
        assertTrue(Experience.grantsEvasion(4));
        assertFalse(Experience.grantsEvasion(3));
    }

    @Test
    void everyPerkHasDisplayText() {
        for (Perk perk : Perk.values()) {
            assertFalse(perk.title().isEmpty());
            assertFalse(perk.description().isEmpty());
        }
    }

    @Test
    void achievementTrackerTracksAndPreventsDuplicates() {
        GameSession game = new GameSession(1L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
        AchievementTracker tracker = game.achievements();

        assertTrue(tracker.unlock(game, Achievement.HELLO_WORLD));
        assertFalse(tracker.unlock(game, Achievement.HELLO_WORLD));
        assertTrue(tracker.earned().contains(Achievement.HELLO_WORLD));
        tracker.check(game);
        tracker.onBossDefeated(game);
    }

    @Test
    void scoreCalculatorMatchesItsPublicRules() {
        GameSession game = new GameSession(1L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
        assertEquals(0, ScoreCalculator.score(game));
    }

    @Test
    void achievementTitlesAndDescriptionsAreAvailable() {
        for (Achievement achievement : Achievement.values()) {
            assertFalse(achievement.title().isEmpty());
            assertFalse(achievement.description().isEmpty());
        }
    }

    @Test
    void scoreCalculatorUsesDepthExperienceGoldBossesAndVictory() {
        GameSession game = new GameSession(1L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
        int base = ScoreCalculator.score(game);
        assertTrue(base >= 0);

        game.player().addExperience(20);
        game.player().addGold(100);
        game.stats().recordBoss();
        game.stats().addGoldCollected(100);
        game.quests().get(Quest.Id.CARTOGRAPHY).start();
        game.quests().get(Quest.Id.CARTOGRAPHY).setProgress(3);
        game.quests().get(Quest.Id.CARTOGRAPHY).complete();
        game.endGame(GamePhase.VICTORY, "Winner");

        assertTrue(ScoreCalculator.score(game) > base);
    }
}
