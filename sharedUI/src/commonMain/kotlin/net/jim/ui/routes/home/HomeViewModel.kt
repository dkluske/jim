package net.jim.ui.routes.home

import kotlinx.datetime.*
import net.jim.Root
import net.jim.components.CalendarWidgetEntry
import net.jim.components.WorkoutHistoryWidget
import net.jim.components.WorkoutWidgetPlan
import net.jim.data.models.Identifier
import net.jim.data.table.WorkoutEntryTable
import net.jim.data.table.WorkoutPlanPartTable
import net.jim.data.table.WorkoutPlanTable
import net.jim.ui.Route
import net.jim.ui.routes.util.ViewModel
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

data class HomeViewModel(
    override val root: Root,
    override val routeOrigin: Route,
    private val workoutEntryTable: WorkoutEntryTable,
    private val workoutPlanTable: WorkoutPlanTable,
    private val workoutPlanPartTable: WorkoutPlanPartTable
) : ViewModel {
    fun getCalendarWorkoutEntries(): List<CalendarWidgetEntry> {
        val timeZone = TimeZone.currentSystemDefault()
        val today = Clock.System.now().toLocalDateTime(timeZone).date
        val start = today.minus(6, DateTimeUnit.DAY)
        val workedOutDates = workoutEntryTable.getAllAfter(Clock.System.now().minus(7.days))
            .mapNotNull { it.finishTime?.toLocalDateTime(timeZone)?.date }

        return (0..6).map { offset ->
            val date = start.plus(offset, DateTimeUnit.DAY)
            CalendarWidgetEntry(
                date = date,
                hasWorkedOut = date in workedOutDates
            )
        }
    }

    fun getWorkoutPlans(): List<WorkoutWidgetPlan> {
        return workoutPlanTable.getAll().map { workoutPlan ->
            WorkoutWidgetPlan(
                id = workoutPlan.id,
                name = workoutPlan.name,
                isDefault = workoutPlan.default,
                primaryMuscles = listOf() //TODO: get info from json exercises
            )
        }
    }

    fun getLastWorkouts(): List<WorkoutHistoryWidget> {
        return workoutEntryTable.getLast(count = 3).map {
            WorkoutHistoryWidget(
                id = it.id,
                finishDate = it.finishTime!!,
                workoutPlanPartIdentifier = workoutPlanPartTable.getById(it.workoutPlanPartId).let { planPart ->
                    Identifier(planPart.id, planPart.name)
                }
            )
        }
    }
}
