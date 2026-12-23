package net.jim.ui.routes.workoutPlan

import net.jim.Root
import net.jim.data.models.WorkoutPlan
import net.jim.data.models.WorkoutPlanPart
import net.jim.data.table.WorkoutPlanPartTable
import net.jim.data.table.WorkoutPlanTable
import net.jim.ui.Route
import net.jim.ui.routes.util.ViewModel
import kotlin.uuid.Uuid

data class WorkoutPlanViewModel(
    override val root: Root,
    override val routeOrigin: Route,
    private val workoutPlanTable: WorkoutPlanTable,
    private val workoutPlanPartTable: WorkoutPlanPartTable,
) : ViewModel {
    fun getWorkoutPlanById(id: Uuid): WorkoutPlan {
        return workoutPlanTable.getById(id)
    }

    fun getWorkoutPlanByIdOrNull(id: Uuid): WorkoutPlan? = workoutPlanTable.getAll().firstOrNull { it.id == id }

    fun getPlanPartsByWorkoutPlanId(id: Uuid): List<WorkoutPlanPart> {
        return workoutPlanPartTable.getByWorkoutPlanId(id)
    }

    fun saveWorkoutPlan(plan: WorkoutPlan) {
        if (workoutPlanTable.getAll().any { it.id == plan.id }) workoutPlanTable.update(plan.id, plan)
        else workoutPlanTable.save(plan)
    }

    fun saveWorkoutPlanParts(parts: List<WorkoutPlanPart>) {
        parts.forEach {
            if (workoutPlanPartTable.getAll()
                    .any { existing -> existing.id == it.id }
            ) workoutPlanPartTable.update(it.id, it)
            else workoutPlanPartTable.save(it)
        }
    }

    fun deleteWorkoutPlan(id: Uuid) {
        workoutPlanPartTable.deleteByWorkoutPlanId(id)
        workoutPlanTable.delete(id)
    }
}
