package net.jim.ui.routes.workout

import net.jim.Root
import net.jim.data.models.WorkoutEntry
import net.jim.data.models.WorkoutEntryExercise
import net.jim.data.models.WorkoutPlanPart
import net.jim.data.table.JsonExerciseTable
import net.jim.data.table.WorkoutEntryExerciseTable
import net.jim.data.table.WorkoutEntryTable
import net.jim.data.table.WorkoutPlanPartTable
import net.jim.ui.Route
import net.jim.ui.routes.util.ViewModel
import kotlin.uuid.Uuid

data class WorkoutSummaryExercise(
    val name: String,
    val execution: WorkoutEntryExercise.ExerciseExecution,
    val previousExecution: WorkoutEntryExercise.ExerciseExecution?
)

data class WorkoutSummaryViewModel(
    override val root: Root,
    override val routeOrigin: Route,
    private val workoutEntryId: Uuid,
    private val workoutEntryTable: WorkoutEntryTable,
    private val workoutEntryExerciseTable: WorkoutEntryExerciseTable,
    private val workoutPlanPartTable: WorkoutPlanPartTable,
    private val jsonExerciseTable: JsonExerciseTable
) : ViewModel {
    val entry: WorkoutEntry get() = workoutEntryTable.getById(workoutEntryId)
    val part: WorkoutPlanPart get() = workoutPlanPartTable.getById(entry.workoutPlanPartId)

    fun exercises(): List<WorkoutSummaryExercise> {
        val currentEntry = entry
        val recorded = workoutEntryExerciseTable.getAll().filter { it.workoutEntryId == currentEntry.id }
        val allEntries = workoutEntryTable.getAll().associateBy { it.id }
        return part.exercises.sortedBy { it.index }.mapNotNull { planned ->
            val exercise =
                recorded.firstOrNull { it.jsonExerciseId == planned.jsonExerciseId } ?: return@mapNotNull null
            val previous = workoutEntryExerciseTable.getByJsonExerciseId(planned.jsonExerciseId)
                .asSequence()
                .filter { it.workoutEntryId != currentEntry.id }
                .mapNotNull { candidate ->
                    allEntries[candidate.workoutEntryId]?.finishTime?.let { finish -> candidate to finish }
                }
                .sortedByDescending { it.second }
                .firstOrNull()?.first?.execution
            WorkoutSummaryExercise(
                name = jsonExerciseTable.getById(planned.jsonExerciseId).name,
                execution = exercise.execution,
                previousExecution = previous
            )
        }
    }

    fun goBack() {
        root.navStack.value.remove(routeOrigin)
    }
}
