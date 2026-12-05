package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.persist.HighScoreTable;
import edu.towson.cosc442.halls7800.persist.LifetimeStats;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

class TitleScreenTest {

    @Test
    void acceptsNameAndDifficultyAndStartsNewGame() {
        List<String> calls = new ArrayList<>();
        TitleScreen screen = screen(actions(calls), "", false);

        screen.keyTyped("A");
        screen.keyTyped("/");
        screen.keyPressed(KeyCode.RIGHT);
        screen.keyPressed(KeyCode.ENTER);

        assertEquals(List.of("new:A:GRADUATE"), calls);
    }

    @Test
    void menuStartsTutorialContinuesWhenSavedAndQuits() {
        List<String> calls = new ArrayList<>();
        TitleScreen screen = screen(actions(calls), "Ada", false);
        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.ENTER);
        assertEquals(List.of("tutorial:Ada"), calls);

        TitleScreen saved = screen(actions(calls), "Ada", true);
        saved.keyPressed(KeyCode.ENTER);
        assertEquals("continue", calls.get(1));
        saved.keyPressed(KeyCode.ESCAPE);
        assertEquals("quit", calls.get(2));
    }

    @Test
    void opensAndDismissesInformationScreens() {
        List<String> calls = new ArrayList<>();
        TitleScreen screen = screen(actions(calls), "Ada", false);

        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.ENTER);
        screen.keyPressed(KeyCode.ESCAPE);

        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.ENTER);
        screen.keyPressed(KeyCode.ENTER);
        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.ENTER);
        screen.keyPressed(KeyCode.ENTER);
        assertEquals(List.of(), calls);
    }

    @Test
    void nameBackspaceDifficultyAndMenuBoundaries() {
        List<String> calls = new ArrayList<>();
        TitleScreen screen = screen(actions(calls), "Ada", true);

        screen.keyPressed(KeyCode.LEFT);
        screen.keyPressed(KeyCode.LEFT);
        screen.keyPressed(KeyCode.LEFT);
        screen.keyPressed(KeyCode.RIGHT);
        screen.keyPressed(KeyCode.BACK_SPACE);
        screen.keyTyped("");
        screen.keyTyped("@");
        screen.keyTyped("Z");
        screen.keyPressed(KeyCode.UP);
        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.ENTER);

        assertEquals(List.of("continue"), calls);
    }

    @Test
    void highScoresAchievementsAndStatisticsScreensDismiss() {
        for (KeyCode key : new KeyCode[] {KeyCode.DOWN, KeyCode.DOWN, KeyCode.DOWN,
                KeyCode.DOWN, KeyCode.ENTER, KeyCode.ESCAPE}) {
            List<String> calls = new ArrayList<>();
            TitleScreen screen = screen(actions(calls), "Ada", false);
            screen.keyPressed(key);
        }

        List<String> calls = new ArrayList<>();
        TitleScreen screen = screen(actions(calls), "Ada", false);
        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.DOWN);
        screen.keyPressed(KeyCode.ENTER);
        screen.keyPressed(KeyCode.SPACE);
        assertEquals(List.of(), calls);
    }

    private static TitleScreen screen(TitleScreen.Actions actions, String name, boolean hasSave) {
        return new TitleScreen(actions, name, Difficulty.UNDERGRADUATE, hasSave,
                new HighScoreTable(), Set.of(), new LifetimeStats(), 0, null);
    }

    private static TitleScreen.Actions actions(List<String> calls) {
        return new TitleScreen.Actions() {
            @Override
            public void newGame(String name, Difficulty difficulty) {
                calls.add("new:" + name + ":" + difficulty.name());
            }

            @Override
            public void tutorial(String name) {
                calls.add("tutorial:" + name);
            }

            @Override
            public void continueGame() {
                calls.add("continue");
            }

            @Override
            public void quit() {
                calls.add("quit");
            }
        };
    }
}
