package dev.cabr.batchplanner

internal data class BatchTask(val id: String, val title: String, val detail: String)

internal val sampleTasks = listOf(
    BatchTask("weigh", "Weigh ingredients", "Butter rolls · 12 pieces"),
    BatchTask("mix", "Mix dough", "Check dough consistency"),
    BatchTask("proof", "Proof rolls", "Rest until visibly puffed"),
    BatchTask("bake", "Bake and cool", "Move to a wire rack"),
    BatchTask("pack", "Pack the batch", "Label the finished box")
)

/** In-memory state reducer; it does not depend on Android or storage. */
internal class BatchPlan(
    tasks: List<BatchTask>,
    savedCompletedIds: Set<String> = emptySet()
) {
    val tasks: List<BatchTask> = tasks.toList()
    private val validIds = this.tasks.map(BatchTask::id).toSet()

    init {
        require(validIds.size == this.tasks.size) { "Task IDs must be unique" }
    }

    var completedIds: Set<String> = savedCompletedIds.intersect(validIds)
        private set

    val remainingCount get() = tasks.size - completedIds.size
    val progressPercent get() = if (tasks.isEmpty()) 0 else completedIds.size * 100 / tasks.size

    fun setCompleted(id: String, completed: Boolean) {
        require(id in validIds) { "Unknown task ID: $id" }
        completedIds = if (completed) completedIds + id else completedIds - id
    }

    fun reset() {
        completedIds = emptySet()
    }
}
