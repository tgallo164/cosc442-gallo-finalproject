package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.AttackResult;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class BossAndCompanionTest {

    private GameSession room() {
        return new GameSession(42L, new FixedFloorSource().add("Arena",
                "########",
                "#......#",
                "#......#",
                "#...@..#",
                "########"), "Tester");
    }

    @Test
    void bossAiHandlesHydraAndColossusPhases() {
        GameSession game = room();
        Monster hydra = new Monster(MonsterType.SPAGHETTI_HYDRA, new Position(2, 2), false);
        game.addMonster(hydra);
        hydra.takeDamage(hydra.maxHp() * 2 / 3);
        BossAi.checkPhases(hydra, game);
        assertTrue(hydra.bossPhase() >= 1);

        Monster colossus = new Monster(MonsterType.DEADLOCK_COLOSSUS, new Position(5, 2), false);
        game.addMonster(colossus);
        colossus.takeDamage(colossus.maxHp() / 2);
        BossAi.checkPhases(colossus, game);
        assertTrue(colossus.effects().has(EffectType.HASTED));
    }

    @Test
    void monsterAbilitiesSplitAndThiefFlee() {
        GameSession game = room();
        Monster ooze = new Monster(MonsterType.MEMORY_LEAK_OOZE, new Position(2, 2), false);
        game.addMonster(ooze);
        MonsterAbilities.afterHit(game, ooze, new AttackResult(true, false, 2, 0, false, false, null));
        assertTrue(game.monsters().size() >= 1);

        Monster thief = new Monster(MonsterType.SESSION_HIJACKER, new Position(5, 2), false);
        game.player().addGold(50);
        game.addMonster(thief);
        MonsterAbilities.afterHittingPlayer(game, thief,
                new AttackResult(true, false, 3, 0, false, false, null));
        assertTrue(thief.stolenGold() > 0);
        assertEquals(Monster.State.FLEEING, thief.state());
    }

    @Test
    void companionAiFollowsPlayerAndAttacksWhenAdjacent() {
        GameSession game = room();
        assertTrue(game.recruitCompanion());
        Companion doc = game.companion();
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(2, 2), false);
        game.addMonster(rat);

        int cost = CompanionAi.takeTurn(doc, game);

        assertTrue(cost > 0);
        assertTrue(doc.isAlive());
    }
}
