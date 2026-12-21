package net.jim.ui.routes.workoutPlanPartRun

import net.jim.Root
import net.jim.data.models.Identifier
import net.jim.data.models.JsonExerciseType
import net.jim.data.models.WorkoutEntry
import net.jim.data.models.WorkoutPlanPart
import net.jim.data.table.JsonExerciseTable
import net.jim.data.table.WorkoutEntryTable
import net.jim.data.table.WorkoutPlanPartTable
import net.jim.ui.Route
import net.jim.ui.routes.util.ViewModel
import kotlin.time.Clock
import kotlin.uuid.Uuid

data class WorkoutPlanPartRunViewModel(
    override val root: Root,
    override val routeOrigin: Route,
    val workoutPlanPartIdentifier: Identifier,
    private val workoutPlanPartTable: WorkoutPlanPartTable,
    private val jsonExerciseTable: JsonExerciseTable,
    private val workoutEntryTable: WorkoutEntryTable,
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

    fun finishWorkout(entry: WorkoutEntry) {
        workoutEntryTable.update(entry.id, entry.copy(finishTime = Clock.System.now()))
    }
}
