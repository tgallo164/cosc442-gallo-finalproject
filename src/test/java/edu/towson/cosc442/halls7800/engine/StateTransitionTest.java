package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectManager;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.quest.Quest;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class StateTransitionTest {

    @Test
    void questLifecycleTransitionsAreGuarded() {
        Quest quest = new Quest(Quest.Id.LOST_REQUIREMENTS);

        assertEquals(Quest.State.NOT_STARTED, quest.state());
        assertThrows(IllegalStateException.class, quest::complete);
        assertFalse(quest.isOpen());

        quest.start();
        assertEquals(Quest.State.ACTIVE, quest.state());
        assertTrue(quest.isOpen());

        quest.setProgress(2);
        assertEquals(Quest.State.ACTIVE, quest.state());

        quest.setProgress(3);
        assertEquals(Quest.State.READY, quest.state());

        quest.setProgress(1);
        assertEquals(Quest.State.ACTIVE, quest.state());

        quest.setProgress(3);
        quest.complete();
        assertEquals(Quest.State.COMPLETED, quest.state());
        assertFalse(quest.isOpen());

        quest.start();
        quest.setProgress(0);
        assertEquals(Quest.State.COMPLETED, quest.state());
        assertEquals(3, quest.progress());
    }

    @Test
    void gamePhaseTransitionsEndCommandsAndPreserveTerminalState() {
        GameSession game = new GameSession(1L,
                new FixedFloorSource()
                        .add("Hub", "#####", "#@..#", "#####"),
                "Tester");

        assertEquals(GamePhase.PLAYING, game.phase());
        assertThrows(IllegalArgumentException.class,
                () -> game.endGame(GamePhase.PLAYING, "Invalid"));
        assertEquals(GamePhase.PLAYING, game.phase());

        game.endGame(GamePhase.DEAD, "Defeated");
        assertEquals(GamePhase.DEAD, game.phase());
        assertFalse(game.submit(new WaitCommand()).performed());

        game.endGame(GamePhase.VICTORY, "Victory");
        assertEquals(GamePhase.VICTORY, game.phase());
        assertFalse(game.submit(new WaitCommand()).performed());
    }

    @Test
    void monsterBehaviorStateTransitionsFollowAlertAndFearRules() {
        Monster sleeping = new Monster(MonsterType.GIANT_RAT, new Position(2, 2), true);
        assertEquals(Monster.State.SLEEPING, sleeping.state());
        sleeping.alert();
        assertEquals(Monster.State.HUNTING, sleeping.state());

        Monster wandering = new Monster(MonsterType.GIANT_RAT, new Position(3, 3), false);
        assertEquals(Monster.State.WANDERING, wandering.state());
        wandering.alert();
        assertEquals(Monster.State.HUNTING, wandering.state());

        wandering.frighten(2);
        assertEquals(Monster.State.FLEEING, wandering.state());
        assertEquals(2, wandering.fearTurns());
        wandering.countDownFear();
        assertEquals(1, wandering.fearTurns());
        assertEquals(Monster.State.FLEEING, wandering.state());

        wandering.setState(Monster.State.HUNTING);
        assertEquals(Monster.State.HUNTING, wandering.state());
        assertThrows(NullPointerException.class, () -> wandering.setState(null));
        assertEquals(Monster.State.HUNTING, wandering.state());
    }

    @Test
    void effectStateTransitionsApplyCancelAndExpire() {
        EffectManager effects = new EffectManager();

        assertEquals(EffectManager.Outcome.APPLIED,
                effects.apply(EffectType.HASTED, 3, 0));
        assertTrue(effects.has(EffectType.HASTED));

        effects.apply(EffectType.SLOWED, 2, 0);
        assertFalse(effects.has(EffectType.HASTED));
        assertTrue(effects.has(EffectType.SLOWED));

        effects.apply(EffectType.HASTED, 4, 0);
        assertTrue(effects.has(EffectType.HASTED));
        assertFalse(effects.has(EffectType.SLOWED));

        assertEquals(EffectManager.Outcome.APPLIED,
                effects.apply(EffectType.BURNING, 2, 1));
        assertTrue(effects.has(EffectType.BURNING));
        effects.apply(EffectType.WET, 3, 0);
        assertFalse(effects.has(EffectType.BURNING));
        assertTrue(effects.has(EffectType.WET));

        assertTrue(effects.remove(EffectType.WET));
        assertFalse(effects.has(EffectType.WET));
        assertTrue(effects.remove(EffectType.HASTED));
        assertTrue(effects.isEmpty());
    }
}
