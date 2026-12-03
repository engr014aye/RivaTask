package com.baghammai.rivatask

import com.baghammai.rivatask.domain.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskDomainTest {

    @Test
    fun testTaskCalculationsAndProgress() {
        val subtask1 = Subtask(id = 1, taskId = 1, title = "Subtask 1", isCompleted = true)
        val subtask2 = Subtask(id = 2, taskId = 1, title = "Subtask 2", isCompleted = false)

        val task = Task(
            id = 1,
            title = "Test Task",
            priority = TaskPriority.HIGH,
            category = TaskCategory.WORK,
            subtasks = listOf(subtask1, subtask2)
        )

        assertTrue(task.hasSubtasks)
        assertEquals(2, task.totalSubtasksCount)
        assertEquals(1, task.completedSubtasksCount)
        assertEquals(0.5f, task.subtasksProgress)
        assertFalse(task.isCompleted)
    }

    @Test
    fun testPriorityWeights() {
        assertTrue(TaskPriority.HIGH.sortWeight > TaskPriority.MEDIUM.sortWeight)
        assertTrue(TaskPriority.MEDIUM.sortWeight > TaskPriority.LOW.sortWeight)
    }

    @Test
    fun testCategoryFromString() {
        assertEquals(TaskCategory.WORK, TaskCategory.fromString("work"))
        assertEquals(TaskCategory.STUDY, TaskCategory.fromString("study"))
        assertEquals(TaskCategory.ERRANDS, TaskCategory.fromString("errands"))
        assertEquals(TaskCategory.PERSONAL, TaskCategory.fromString("invalid"))
    }
}
