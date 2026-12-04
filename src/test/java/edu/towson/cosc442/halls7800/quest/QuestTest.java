package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class QuestTest {

    @Test
    void progressMovesQuestThroughActiveReadyAndCompletedStates() {
        Quest quest = new Quest(Quest.Id.LOST_REQUIREMENTS);

        assertEquals(Quest.State.NOT_STARTED, quest.state());
        assertFalse(quest.isOpen());
        assertThrows(IllegalStateException.class, quest::complete);

        quest.start();
        quest.start();
        quest.setProgress(2);
        assertEquals(2, quest.progress());
        assertEquals(Quest.State.ACTIVE, quest.state());
        assertTrue(quest.isOpen());

        quest.setProgress(99);
        assertEquals(3, quest.progress());
        assertEquals(Quest.State.READY, quest.state());
        quest.setProgress(-1);
        assertEquals(0, quest.progress());
        assertEquals(Quest.State.ACTIVE, quest.state());

        quest.setProgress(3);
        quest.complete();
        assertEquals(Quest.State.COMPLETED, quest.state());
        assertFalse(quest.isOpen());
        quest.setProgress(0);
        assertEquals(3, quest.progress());
    }

    @Test
    void progressIsIgnoredUntilQuestIsStartedAndIdIsRequired() {
        Quest quest = new Quest(Quest.Id.DIPLOMA);

        quest.setProgress(1);
        assertEquals(0, quest.progress());
        assertThrows(NullPointerException.class, () -> new Quest(null));
    }
}
