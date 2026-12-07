package dev.cabr.batchplanner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BatchPlanTest {
    @Test fun restoresKnownTasksAndIgnoresStaleIds() {
        val plan = BatchPlan(sampleTasks, setOf("weigh", "retired-task"))
        assertEquals(setOf("weigh"), plan.completedIds)
        assertEquals(4, plan.remainingCount)
        assertEquals(20, plan.progressPercent)
    }

    @Test fun repeatedUpdatesAreIdempotentAndCanBeUndone() {
        val plan = BatchPlan(sampleTasks)
        repeat(2) { plan.setCompleted("weigh", true) }
        assertEquals(20, plan.progressPercent)
        plan.setCompleted("weigh", false)
        assertEquals(0, plan.progressPercent)
    }

    @Test fun completeThenReset() {
        val plan = BatchPlan(sampleTasks)
        sampleTasks.forEach { plan.setCompleted(it.id, true) }
        assertEquals(100, plan.progressPercent)
        assertEquals(0, plan.remainingCount)
        plan.reset()
        assertTrue(plan.completedIds.isEmpty())
        assertEquals(5, plan.remainingCount)
    }

    @Test fun emptyPlanHasZeroProgress() {
        val plan = BatchPlan(emptyList(), setOf("weigh"))
        assertEquals(0, plan.progressPercent)
        assertEquals(0, plan.remainingCount)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownTaskChanges() {
        BatchPlan(sampleTasks).setCompleted("missing", true)
    }
}
