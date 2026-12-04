package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import org.junit.jupiter.api.Test;

class QuestLogTest {

    @Test
    void tracksItemsCountersAndExploredFloorsToUpdateQuestProgress() {
        GameSession game = new GameSession(19, new FixedFloorSource()
                .add("Hub", "#####", "#@..#", "#####")
                .add("Middle", "#####", "#<..#", "#####")
                .add("Sanctum", "#####", "#<..#", "#####"), "Tester");
        QuestLog log = game.quests();

        assertEquals(1, log.started().size());
        log.get(Quest.Id.LOST_REQUIREMENTS).start();
        log.get(Quest.Id.MUTATION_TRIAL).start();
        log.get(Quest.Id.CARTOGRAPHY).start();
        log.get(Quest.Id.SECURE_VAULTS).start();
        log.get(Quest.Id.TRANSLATION).start();
        log.onMonsterKilled(MonsterType.MUTANT);
        log.onMonsterKilled(MonsterType.MUTANT);
        log.onMonsterKilled(MonsterType.MUTANT);
        log.onVaultUnlocked();
        log.onVaultUnlocked();
        log.onVaultUnlocked();
        log.markMutantsReleased();
        log.markTigerBlessingUsed();

        Inventory inventory = game.player().inventory();
        inventory.add(new QuestItem(QuestItem.Kind.DIPLOMA, 1));
        inventory.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3));
        assertEquals(3, QuestLog.countQuestItems(inventory, QuestItem.Kind.REQUIREMENTS_PAGE));
        assertEquals(1, QuestLog.countQuestItems(inventory, QuestItem.Kind.DIPLOMA));
        for (Scroll.Kind kind : Scroll.Kind.values()) {
            game.identification().learn(kind);
            if (game.identification().knownScrolls().size() == 5) {
                break;
            }
        }

        game.changeFloor(1);
        game.floor().updateVisibility(game.floor().passablePositions());
        assertEquals(1, QuestLog.exploredFloors(game));

        log.update(game);
        assertEquals(Quest.State.READY, log.state(Quest.Id.DIPLOMA));
        assertEquals(Quest.State.READY, log.state(Quest.Id.LOST_REQUIREMENTS));
        assertEquals(Quest.State.READY, log.state(Quest.Id.MUTATION_TRIAL));
        assertEquals(Quest.State.ACTIVE, log.state(Quest.Id.CARTOGRAPHY));
        assertEquals(Quest.State.READY, log.state(Quest.Id.SECURE_VAULTS));
        assertEquals(Quest.State.READY, log.state(Quest.Id.TRANSLATION));
        assertEquals(3, log.mutantsKilled());
        assertEquals(3, log.vaultsUnlocked());
        assertTrue(log.mutantsReleased());
        assertTrue(log.tigerBlessingUsed());
        assertTrue(log.get(Quest.Id.CARTOGRAPHY).isOpen());
    }

    @Test
    void monsterKillsOnlyCountWhileTrialIsOpen() {
        QuestLog log = new QuestLog();
        log.onMonsterKilled(MonsterType.MUTANT);
        assertEquals(0, log.mutantsKilled());
        log.get(Quest.Id.MUTATION_TRIAL).start();
        log.onMonsterKilled(MonsterType.GIANT_RAT);
        log.onMonsterKilled(MonsterType.MUTANT);
        assertEquals(1, log.mutantsKilled());
    }
}
