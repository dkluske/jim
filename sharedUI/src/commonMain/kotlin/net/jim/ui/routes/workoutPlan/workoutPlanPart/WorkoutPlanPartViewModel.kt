package net.jim.ui.routes.workoutPlan.workoutPlanPart

import androidx.paging.Pager
import androidx.paging.PagingConfig
import net.jim.Root
import net.jim.data.models.Identifier
import net.jim.data.models.JsonExerciseType
import net.jim.data.models.WorkoutPlanPart
import net.jim.data.paging.JsonExercisePagingSource
import net.jim.data.table.JsonExerciseTable
import net.jim.data.table.WorkoutPlanPartTable
import net.jim.ui.Route
import net.jim.ui.routes.util.ViewModel

data class WorkoutPlanPartViewModel(
    override val root: Root,
    override val routeOrigin: Route,
    val workoutPlanIdentifier: Identifier,
    val workoutPlanPartIdentifier: Identifier?,
    private val workoutPlanPartTable: WorkoutPlanPartTable,
    private val jsonExerciseTable: JsonExerciseTable,
) : ViewModel {
    fun getPart(): WorkoutPlanPart? = workoutPlanPartIdentifier?.let { workoutPlanPartTable.getById(it.id) }

    fun searchExercisesPaged(query: String) = Pager(
        config = PagingConfig(pageSize = 30, enablePlaceholders = false),
        pagingSourceFactory = { JsonExercisePagingSource(jsonExerciseTable, query) }
    ).flow

    fun getExercise(id: kotlin.uuid.Uuid): JsonExerciseType = jsonExerciseTable.getById(id)

    fun savePart(part: WorkoutPlanPart) {
        if (workoutPlanPartTable.getAll().any { it.id == part.id }) workoutPlanPartTable.update(part.id, part)
        else workoutPlanPartTable.save(part)
    }
}
