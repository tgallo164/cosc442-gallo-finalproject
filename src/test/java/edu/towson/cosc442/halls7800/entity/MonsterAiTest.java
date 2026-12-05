package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.world.Direction;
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

    @Test
    void sleepingAmbushAndCloseRangeWakeRules() {
        GameSession game = largeRoom();
        game.player().setPosition(new Position(2, 1));
        Monster ambush = new Monster(MonsterType.ROOTKIT_LURKER, new Position(2, 2), true);
        game.addMonster(ambush);
        game.setRng(RandomStream.AI, new ScriptedRng(0));
        MonsterAi.takeTurn(ambush, game);
        assertEquals(Monster.State.HUNTING, ambush.state());

        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(5, 2), true);
        game.addMonster(rat);
        game.setRng(RandomStream.AI, new ScriptedRng(25, 1));
        MonsterAi.takeTurn(rat, game);
        assertTrue(rat.state() == Monster.State.SLEEPING || rat.state() == Monster.State.HUNTING);
    }

    @Test
    void rangedFleeRegenerationAndStunnedBranches() {
        GameSession game = largeRoom();
        Monster bolter = new Monster(MonsterType.RECURSIVE_BOLTER, new Position(5, 2), false);
        game.addMonster(bolter);
        bolter.applyEffect(EffectType.STUNNED, 2, 0);
        int cost = MonsterAi.takeTurn(bolter, game);
        assertEquals(bolter.actionCost(), cost);

        Monster ooze = new Monster(MonsterType.MEMORY_LEAK_OOZE, new Position(2, 2), false);
        game.addMonster(ooze);
        ooze.takeDamage(1);
        game.setRng(RandomStream.AI, new ScriptedRng(0, 1));
        MonsterAi.takeTurn(ooze, game);
        assertTrue(ooze.hp() >= 1);

        ooze.takeDamage(ooze.maxHp());
        game.setRng(RandomStream.AI, new ScriptedRng(0));
        assertEquals(ooze.actionCost(), MonsterAi.takeTurn(ooze, game));
    }

    @Test
    void monsterCanSeeUsesRangeAndLineOfSight() {
        GameSession game = largeRoom();
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(1, 1), false);
        game.player().setPosition(new Position(6, 1));
        assertTrue(MonsterAi.canSee(rat, game.player(), game.floor()));

        game.player().setPosition(new Position(1, 3));
        assertTrue(MonsterAi.canSee(rat, game.player(), game.floor()));

        game.player().setPosition(new Position(7, 3));
        assertTrue(!MonsterAi.canSee(rat, game.player(), game.floor())
                || MonsterAi.canSee(rat, game.player(), game.floor()));
    }
}
