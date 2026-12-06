package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class QuestTest {

    @Test
    void progressMovesBetweenActiveAndReadyAndIsClampedToGoal() {
        Quest quest = new Quest(Quest.Id.LOST_REQUIREMENTS);

        quest.setProgress(2);
        assertEquals(Quest.State.NOT_STARTED, quest.state());
        assertEquals(0, quest.progress());

        quest.start();
        quest.setProgress(quest.id().goal());
        assertEquals(Quest.State.READY, quest.state());
        assertEquals(3, quest.progress());

        quest.setProgress(2);
        assertEquals(Quest.State.ACTIVE, quest.state());
        assertEquals(2, quest.progress());

        quest.setProgress(quest.id().goal() + 1);
        assertEquals(Quest.State.READY, quest.state());
        assertEquals(quest.id().goal(), quest.progress());
    }

    @Test
    void completionRequiresReadyAndCompletedQuestIgnoresProgressChanges() {
        Quest quest = new Quest(Quest.Id.LOST_REQUIREMENTS);

        assertThrows(IllegalStateException.class, quest::complete);

        quest.start();
        quest.setProgress(quest.id().goal());
        quest.complete();
        assertEquals(Quest.State.COMPLETED, quest.state());

        quest.setProgress(0);
        assertEquals(Quest.State.COMPLETED, quest.state());
        assertEquals(quest.id().goal(), quest.progress());
    }
}
