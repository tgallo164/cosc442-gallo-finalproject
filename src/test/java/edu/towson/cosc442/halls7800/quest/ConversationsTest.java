package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Weapon;
import org.junit.jupiter.api.Test;

class ConversationsTest {

    private GameSession game() {
        return new GameSession(123L,
                new FixedFloorSource().add("Atrium",
                        "########",
                        "#@.....#",
                        "########"),
                "Tester");
    }

    @Test
    void everyNpcRoleProducesDialogue() {
        GameSession game = game();
        for (Npc.Role role : Npc.Role.values()) {
            Npc npc = new Npc(role, new Position(3, 1),
                    role == Npc.Role.SIGN ? "Tutorial text" : null);
            String dialogue = Conversations.talk(game, npc);
            assertNotNull(dialogue);
            assertFalse(dialogue.isEmpty());
        }
    }

    @Test
    void archivistStartsAndReportsOnLostRequirements() {
        GameSession game = game();
        Npc archivist = new Npc(Npc.Role.ARCHIVIST, new Position(3, 1));

        String first = Conversations.talk(game, archivist);
        String second = Conversations.talk(game, archivist);

        assertTrue(first.contains("Welcome"));
        assertTrue(second.contains("requirements"));
    }

    @Test
    void loremasterAndLocksmithGiveTheirQuests() {
        GameSession game = game();
        String survey = Conversations.talk(game, new Npc(Npc.Role.LOREMASTER, new Position(3, 1)));
        String vault = Conversations.talk(game, new Npc(Npc.Role.LOCKSMITH, new Position(4, 1)));

        assertTrue(survey.contains("floor"));
        assertTrue(vault.contains("vault"));
    }

    @Test
    void questLifecycleClampsProgressAndCompletesOnlyWhenReady() {
        Quest quest = new Quest(Quest.Id.LOST_REQUIREMENTS);
        quest.start();
        quest.setProgress(-5);
        assertEquals(Quest.State.ACTIVE, quest.state());
        quest.setProgress(3);
        assertEquals(Quest.State.READY, quest.state());
        quest.complete();
        assertEquals(Quest.State.COMPLETED, quest.state());
    }

    @Test
    void readySideQuestsCanBeTurnedIn() {
        GameSession game = game();
        game.quests().get(Quest.Id.LOST_REQUIREMENTS).start();
        game.quests().get(Quest.Id.LOST_REQUIREMENTS).setProgress(3);
        assertTrue(Conversations.talk(game,
                new Npc(Npc.Role.ARCHIVIST, new Position(3, 1))).contains("All three"));

        game.quests().get(Quest.Id.CARTOGRAPHY).start();
        game.quests().get(Quest.Id.CARTOGRAPHY).setProgress(3);
        assertFalse(Conversations.talk(game,
                new Npc(Npc.Role.LOREMASTER, new Position(3, 1))).isEmpty());

        game.quests().get(Quest.Id.SECURE_VAULTS).start();
        game.quests().get(Quest.Id.SECURE_VAULTS).setProgress(3);
        assertFalse(Conversations.talk(game,
                new Npc(Npc.Role.LOCKSMITH, new Position(3, 1))).isEmpty());

        game.quests().get(Quest.Id.TRANSLATION).start();
        game.quests().get(Quest.Id.TRANSLATION).setProgress(5);
        assertFalse(Conversations.talk(game,
                new Npc(Npc.Role.SCRIBE, new Position(3, 1))).isEmpty());
    }

    @Test
    void archivistRefreshesProgressForStackedRequirementsPages() {
        GameSession game = game();
        Quest pages = game.quests().get(Quest.Id.LOST_REQUIREMENTS);
        pages.start();
        assertEquals(Quest.State.ACTIVE, pages.state());
        assertEquals(0, pages.progress());

        game.player().inventory().add(
                new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3));

        String dialogue = Conversations.talk(game,
                new Npc(Npc.Role.ARCHIVIST, new Position(3, 1)));

        assertTrue(dialogue.contains("3 of 3 pages"));
        assertEquals(Quest.State.READY, pages.state());
        assertEquals(3, pages.progress());
    }

    @Test
    void oldManGivesOneMasterSwordWhenInventoryHasSpace() {
        GameSession game = game();
        Npc oldMan = new Npc(Npc.Role.OLD_MAN, new Position(3, 1));

        String first = Conversations.talk(game, oldMan);
        String second = Conversations.talk(game, oldMan);

        assertEquals("The Old Man: \"It is dangerous to go alone. Take this\"", first);
        assertTrue(second.contains("Use the Master Sword wisely"));
        assertTrue(game.hasReceivedMasterSword());
        assertEquals(1, game.player().inventory().ofType(Weapon.class).stream()
                .filter(w -> w.kind() == Weapon.Kind.MASTER_SWORD)
                .count());
        Weapon sword = game.player().inventory().ofType(Weapon.class).stream()
                .filter(w -> w.kind() == Weapon.Kind.MASTER_SWORD)
                .findFirst()
                .orElseThrow();
        assertEquals(20, sword.profile(100).minDamage());
        assertEquals(20, sword.profile(100).maxDamage());
    }

    @Test
    void oldManDoesNotGiveSwordWhenInventoryIsFull() {
        GameSession game = game();
        for (int i = 0; i < game.player().inventory().capacity(); i++) {
            game.player().inventory().add(new Weapon(Weapon.Kind.DAGGER, 0, true));
        }
        Npc oldMan = new Npc(Npc.Role.OLD_MAN, new Position(3, 1));

        String dialogue = Conversations.talk(game, oldMan);

        assertEquals("The Old Man: \"Come back when you have enough inventory space\"", dialogue);
        assertFalse(game.hasReceivedMasterSword());
        assertEquals(game.player().inventory().capacity(), game.player().inventory().size());
    }
}
