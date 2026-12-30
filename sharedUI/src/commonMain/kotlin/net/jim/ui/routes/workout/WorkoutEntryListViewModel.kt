package net.jim.ui.routes.workout

import net.jim.Root
import net.jim.data.models.WorkoutEntry
import net.jim.data.table.WorkoutEntryTable
import net.jim.data.table.WorkoutPlanPartTable
import net.jim.ui.Route
import net.jim.ui.routes.util.ViewModel

data class WorkoutEntryListViewModel(
    override val root: Root,
    override val routeOrigin: Route,
    private val workoutEntryTable: WorkoutEntryTable,
    val workoutPlanPartTable: WorkoutPlanPartTable,
) : ViewModel {
    fun completedEntries(): List<WorkoutEntry> = workoutEntryTable.getAll()
        .filter { it.finishTime != null }
        .sortedByDescending { it.finishTime }

    fun partName(entry: WorkoutEntry): String = workoutPlanPartTable.getById(entry.workoutPlanPartId).name
}
