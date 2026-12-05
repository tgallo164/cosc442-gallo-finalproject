package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import org.junit.jupiter.api.Test;

class MonsterAiTest {

    private GameSession largeRoom() {
        return new GameSession(99L, new FixedFloorSource().add("Room",
                "########",
                "#......#",
                "#......#",
                "#...@..#",
                "########"), "Tester");
    }

    @Test
    void stationaryMonsterUsesOnlyItsActionCost() {
        GameSession game = largeRoom();
        Monster dummy = new Monster(MonsterType.TRAINING_DUMMY, new Position(2, 2), false);
        game.addMonster(dummy);

        assertEquals(dummy.actionCost(), MonsterAi.takeTurn(dummy, game));
        assertEquals(Monster.State.WANDERING, dummy.state());
    }

    @Test
    void sleepingBossAlwaysWakesAndRangedMonsterCanSeePlayer() {
        GameSession game = largeRoom();
        game.player().setPosition(new Position(2, 1));
        Monster boss = new Monster(MonsterType.HOLLOW_REGISTRAR, new Position(5, 1), true);
        game.addMonster(boss);
        game.setRng(RandomStream.AI, new ScriptedRng(0));

        MonsterAi.takeTurn(boss, game);

        assertEquals(Monster.State.HUNTING, boss.state());
        assertTrue(boss.bossPhase() >= 0);
    }

    @Test
    void wanderingMonsterMovesOrWaits() {
        GameSession game = largeRoom();
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(2, 2), false);
        game.addMonster(rat);
        game.setRng(RandomStream.AI, new ScriptedRng(99, 1, 2));

        MonsterAi.takeTurn(rat, game);

        assertTrue(rat.position().x() >= 1);
        assertTrue(rat.position().y() >= 1);
    }

    @Test
    void fleeingAndRecoveringStatesRemainValid() {
        GameSession game = largeRoom();
        Monster sprite = new Monster(MonsterType.SYNTAX_ERROR_SPRITE, new Position(2, 2), false);
        sprite.setState(Monster.State.FLEEING);
        sprite.frighten(2);
        game.addMonster(sprite);

        MonsterAi.takeTurn(sprite, game);

        assertTrue(sprite.state() == Monster.State.FLEEING || sprite.state() == Monster.State.HUNTING);
        assertTrue(sprite.turnsFleeing() >= 1);
    }
}
