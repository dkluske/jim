package net.jim.ui.routes.stats

import net.jim.Root
import net.jim.data.table.*
import net.jim.ui.Route
import net.jim.ui.routes.util.ViewModel

data class StatsViewModel(
    override val root: Root,
    override val routeOrigin: Route,
    val workoutEntryTable: WorkoutEntryTable,
    val workoutEntryExerciseTable: WorkoutEntryExerciseTable,
    val workoutPlanTable: WorkoutPlanTable,
    val workoutPlanPartTable: WorkoutPlanPartTable,
    val jsonExerciseTable: JsonExerciseTable
) : ViewModel
