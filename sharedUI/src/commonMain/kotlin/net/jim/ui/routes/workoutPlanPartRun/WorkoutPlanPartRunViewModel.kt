package net.jim.ui.routes.workoutPlanPartRun

import net.jim.Root
import net.jim.data.models.*
import net.jim.data.table.JsonExerciseTable
import net.jim.data.table.WorkoutEntryExerciseTable
import net.jim.data.table.WorkoutEntryTable
import net.jim.data.table.WorkoutPlanPartTable
import net.jim.ui.Route
import net.jim.ui.routes.util.ViewModel
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class WorkoutExerciseHistory(
    val finishTime: Instant,
    val execution: WorkoutEntryExercise.ExerciseExecution
)

data class WorkoutPlanPartRunViewModel(
    override val root: Root,
    override val routeOrigin: Route,
    val workoutPlanPartIdentifier: Identifier,
    private val workoutPlanPartTable: WorkoutPlanPartTable,
    private val jsonExerciseTable: JsonExerciseTable,
    private val workoutEntryTable: WorkoutEntryTable,
    private val workoutEntryExerciseTable: WorkoutEntryExerciseTable,
) : ViewModel {
    fun getPart(): WorkoutPlanPart = workoutPlanPartTable.getById(workoutPlanPartIdentifier.id)
    fun getExercise(id: kotlin.uuid.Uuid): JsonExerciseType = jsonExerciseTable.getById(id)

    fun startWorkout(part: WorkoutPlanPart): WorkoutEntry = WorkoutEntry(
        id = Uuid.random(),
        startTime = Clock.System.now(),
        finishTime = null,
        workoutPlanId = part.workoutPlanId,
        workoutPlanPartId = part.id
    ).also(workoutEntryTable::save)

    fun finishWorkout(
        entry: WorkoutEntry,
        executions: Map<Uuid, WorkoutEntryExercise.ExerciseExecution>
    ) {
        getPart().exercises.forEach { exercise ->
            workoutEntryExerciseTable.save(
                WorkoutEntryExercise(
                    id = Uuid.random(),
                    workoutPlanPartId = entry.workoutPlanPartId,
                    workoutEntryId = entry.id,
                    jsonExerciseId = exercise.jsonExerciseId,
                    execution = executions[exercise.id]
                        ?: WorkoutEntryExercise.WeighedRepetitionExerciseExecution(emptyList(), intensity = 0)
                )
            )
        }
        workoutEntryTable.update(entry.id, entry.copy(finishTime = Clock.System.now()))
    }

    fun getPreviousExerciseHistory(jsonExerciseId: Uuid, currentEntryId: Uuid): WorkoutExerciseHistory? {
        val entries = workoutEntryTable.getAll().associateBy { it.id }
        return workoutEntryExerciseTable.getByJsonExerciseId(jsonExerciseId)
            .asSequence()
            .filter { it.workoutEntryId != currentEntryId }
            .mapNotNull { exerciseEntry ->
                val finishTime = entries[exerciseEntry.workoutEntryId]?.finishTime ?: return@mapNotNull null
                val execution = exerciseEntry.execution
                if ((execution as? WorkoutEntryExercise.WeighedRepetitionExerciseExecution)?.sets.isNullOrEmpty()) {
                    null
                } else WorkoutExerciseHistory(finishTime, execution)
            }
            .sortedByDescending { it.finishTime }
            .firstOrNull()
    }
}
