package com.muslim.app.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudAssistantActionTest {
    @Test fun buildsCreateTaskActionWithValidationAndClamping() {
        val action = CloudAssistant.buildAction("create_task", mapOf(
            "title" to "  Read chapter  ",
            "description" to "Ten pages",
            "due_at" to "2027-01-05 14:30",
            "priority" to "9"
        ))
        assertNotNull(action)
        action!!
        assertEquals("Read chapter", action.args["title"])
        assertEquals("2", action.args["priority"])
        val draft = CloudAssistant.taskDraft(action)!!
        assertEquals("Read chapter", draft.title)
        assertEquals(2, draft.priority)
        assertEquals("2027-01-05 14:30", draft.dueDateTime)
        assertFalse(action.isDestructive)
    }

    @Test fun createTaskRejectsMissingTitleOrInvalidDate() {
        assertNull(CloudAssistant.buildAction("create_task", mapOf("title" to "   ")))
        assertNull(CloudAssistant.buildAction("create_task", mapOf("title" to "Task", "due_at" to "2027-02-30 10:00")))
        assertNull(CloudAssistant.buildAction("create_task", mapOf("title" to "Task", "due_at" to "garbage")))
        val noDue = CloudAssistant.buildAction("create_task", mapOf("title" to "Task"))!!
        assertEquals("", noDue.args["dueAt"])
        assertEquals("", CloudAssistant.taskDraft(noDue)!!.dueDateTime)
    }

    @Test fun deleteActionIsDestructiveAndRequiresQuery() {
        val action = CloudAssistant.buildAction("delete_task", mapOf("query" to "old task"))!!
        assertTrue(action.isDestructive)
        assertNull(CloudAssistant.buildAction("delete_task", mapOf("query" to "  ")))
        assertNull(CloudAssistant.buildAction("run_shell", mapOf("query" to "rm -rf")))
    }

    @Test fun buildsEventProjectAndNoteDrafts() {
        val event = CloudAssistant.buildAction("create_event", mapOf(
            "title" to "Dentist", "starts_at" to "2027-01-06 10:00", "description" to "Clinic"
        ))!!
        val eventDraft = CloudAssistant.eventDraft(event)!!
        assertEquals("Dentist", eventDraft.title)
        assertEquals("2027-01-06 10:00", eventDraft.dateTime)
        assertNull(CloudAssistant.buildAction("create_event", mapOf("title" to "Dentist", "starts_at" to "bad")))

        val project = CloudAssistant.buildAction("create_project", mapOf("title" to "Graduation"))!!
        assertEquals("Graduation", CloudAssistant.projectDraft(project)!!.title)

        val note = CloudAssistant.buildAction("create_note", mapOf("title" to "Idea", "content" to "Write it down"))!!
        val noteDraft = CloudAssistant.noteDraft(note)!!
        assertEquals("Idea", noteDraft.title)
        assertEquals("Write it down", noteDraft.content)
        assertNull(CloudAssistant.taskDraft(note))
    }
}
