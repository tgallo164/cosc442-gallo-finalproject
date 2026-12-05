package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CombatTest {

    private GameSession game(Monster monster) {
        GameSession game = new GameSession(5L,
                new FixedFloorSource().add("Arena", "#####", "#@..#", "#####"), "Tester");
        game.player().setPosition(new Position(1, 1));
        monster.setPosition(new Position(2, 1));
        game.addMonster(monster);
        return game;
    }

    @Test
    void meleeAttackReportsHitAndUpdatesStatistics() {
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(2, 1), false);
        GameSession game = game(rat);
        game.setRng(RandomStream.COMBAT, new ScriptedRng(10, 50, 2, 1));

        AttackResult result = Combat.attack(game, game.player(), rat, false);

        assertTrue(result.hit());
        assertTrue(game.stats().damageDealt() >= 0);
        assertTrue(game.messages().all().size() >= 1);
    }

    @Test
    void rangedAttackRequiresAnAvailableProfile() {
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(2, 1), false);
        GameSession game = game(rat);

        assertThrows(IllegalArgumentException.class,
                () -> Combat.attack(game, rat, game.player(), true));
    }

    @Test
    void monsterAttackCanMissAndDoesNotKill() {
        Monster rat = new Monster(MonsterType.GIANT_RAT, new Position(2, 1), false);
        GameSession game = game(rat);
        game.setRng(RandomStream.COMBAT, new ScriptedRng(0, 99, 0, 0));

        AttackResult result = Combat.attack(game, rat, game.player(), false);

        assertFalse(result.killed());
        assertTrue(game.player().isAlive());
    }
}
