package net.jim.ui.routes.workoutPlan

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import cafe.adriel.lyricist.LocalStrings
import kotlinx.datetime.DayOfWeek
import net.jim.data.models.Identifier
import net.jim.data.models.WorkoutPlan
import net.jim.data.models.WorkoutPlanPart
import net.jim.theme.current
import net.jim.ui.WorkoutPlanPartRoute
import net.jim.ui.components.WorkoutCard
import net.jim.ui.components.WorkoutPage
import net.jim.ui.components.WorkoutSection
import net.jim.ui.components.WorkoutTag
import kotlin.uuid.Uuid

class WorkoutPlanFactory {
    private var name: String = ""
    private var default: Boolean = false

    private var id: Uuid = Uuid.random()

    private val parts: MutableList<WorkoutPlanPart> = mutableListOf()

    fun id(id: Uuid): WorkoutPlanFactory {
        this.id = id
        return this
    }

    fun id(): Uuid {
        return id
    }

    fun name(name: String): WorkoutPlanFactory {
        this.name = name
        return this
    }

    fun name(): String {
        return this.name
    }

    fun default(default: Boolean): WorkoutPlanFactory {
        this.default = default
        return this
    }

    fun default(): Boolean {
        return this.default
    }

    fun parts(parts: List<WorkoutPlanPart>): WorkoutPlanFactory {
        this.parts.clear()
        this.parts.addAll(parts)
        return this
    }

    fun parts(): List<WorkoutPlanPart> {
        return this.parts
    }

    fun build(): WorkoutPlan {
        return WorkoutPlan(
            id = id,
            name = name,
            default = default,
        )
    }

    companion object {
        fun fromWorkoutPlan(plan: WorkoutPlan, parts: List<WorkoutPlanPart>): WorkoutPlanFactory {
            return WorkoutPlanFactory()
                .id(plan.id)
                .name(plan.name)
                .default(plan.default)
                .parts(parts)
        }
    }
}

@Composable
fun WorkoutPlanView(
    workoutPlanIdentifier: Identifier?,
    viewModel: WorkoutPlanViewModel
) {
    val strings = LocalStrings.current
    val workoutPlan = remember {
        mutableStateOf(
            WorkoutPlanFactory()
                .name(workoutPlanIdentifier?.name ?: strings.newWorkoutPlan)
                .also { factory -> workoutPlanIdentifier?.let { factory.id(it.id) } }
        )
    }
    var planName by remember { mutableStateOf(workoutPlan.value.name()) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    // The parent route is the same before and after editing a training day, so
    // observing only lastOrNull() does not restart this effect when the child is popped.
    LaunchedEffect(viewModel.root.navStack.value.toList()) {
        viewModel.getWorkoutPlanByIdOrNull(workoutPlan.value.id())?.let { plan ->
            workoutPlan.value = WorkoutPlanFactory.fromWorkoutPlan(
                plan = plan,
                parts = viewModel.getPlanPartsByWorkoutPlanId(plan.id)
            )
            planName = plan.name
        }
    }

    WorkoutPage(
        title = strings.workoutPlanTitle,
        subtitle = strings.edit,
        action = strings.save,
        bottomBar = {
            if (viewModel.getWorkoutPlanByIdOrNull(workoutPlan.value.id()) != null) {
                OutlinedButton(
                    onClick = { showDeleteConfirmation = true },
                    modifier = Modifier.fillMaxWidth().padding(
                        horizontal = MaterialTheme.current.spacing.screenHorizontal,
                        vertical = MaterialTheme.current.spacing.md
                    )
                ) {
                    Text(strings.deleteWorkoutPlan, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        onBack = { viewModel.root.navStack.value.remove(viewModel.routeOrigin) },
        onAction = {
            viewModel.saveWorkoutPlan(workoutPlan.value.name(planName).build())
            viewModel.saveWorkoutPlanParts(workoutPlan.value.parts())
            viewModel.root.navStack.value.remove(viewModel.routeOrigin)
        }
    ) {
        WorkoutSection(strings.planName)
        OutlinedTextField(
            planName,
            { planName = it },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.current.extraShapes.innerTile,
            singleLine = true
        )
        WorkoutSection(strings.weeklyOverview)
        WorkoutCard {
            Text(
                "${
                    strings.trainingDays.replace(
                        "%d",
                        workoutPlan.value.parts().size.toString()
                    )
                } · ${strings.restDays.replace("%d", (7 - workoutPlan.value.parts().size).toString())}",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(MaterialTheme.current.spacing.lg))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)
            ) {
                workoutPlan.value.parts().forEach { part ->
                    WorkoutTag(
                        if (part.isFlexible) "${part.name} · ${part.quantity}×/${strings.perWeek}"
                        else "${part.name} · ${
                            part.fixedDays.sortedBy { it.ordinal }.joinToString { dayLabel(it, strings) }
                        }",
                        active = true
                    )
                }
            }
            Spacer(Modifier.height(MaterialTheme.current.spacing.cardPadding)); WorkoutSection(strings.flexibleWeek)
            Text(
                strings.flexibleWeekDescription,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
        WorkoutSection(strings.trainingDaysHeading)
        workoutPlan.value.parts().forEachIndexed { index, part ->
            WorkoutCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(
                            part.name,
                            style = MaterialTheme.typography.titleMedium
                        ); Text(
                        strings.exercisesCount.replace("%d", part.exercises.size.toString()),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ); Text(
                        if (part.isFlexible) "${part.quantity}× ${strings.perWeek}" else part.fixedDays.sortedBy { it.ordinal }
                            .joinToString { dayLabel(it, strings) },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    }
                    WorkoutTag("${index + 1}", true)
                }
                Spacer(Modifier.height(MaterialTheme.current.spacing.md)); OutlinedButton(onClick = {
                val plan = workoutPlan.value
                viewModel.saveWorkoutPlan(plan.name(planName).build())
                viewModel.saveWorkoutPlanParts(plan.parts())
                viewModel.root.navStack.value += WorkoutPlanPartRoute(
                    workoutPlanIdentifier = Identifier(plan.id(), plan.name()),
                    workoutPlanPartIdentifier = Identifier(part.id, part.name)
                )
            }, modifier = Modifier.fillMaxWidth()) { Text(strings.editExercisesForDay) }
            }
        }
        OutlinedButton(onClick = {
            val plan = workoutPlan.value
            viewModel.saveWorkoutPlan(plan.name(planName).build())
            viewModel.saveWorkoutPlanParts(plan.parts())
            viewModel.root.navStack.value += WorkoutPlanPartRoute(
                workoutPlanIdentifier = Identifier(plan.id(), plan.name())
            )
        }, modifier = Modifier.fillMaxWidth()) { Text("+ ${strings.addTrainingDay}") }
        Spacer(Modifier.height(MaterialTheme.current.spacing.md))
    }

    if (showDeleteConfirmation) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text(strings.deleteWorkoutPlan) },
            text = { Text(strings.deleteWorkoutPlanConfirmation) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    viewModel.deleteWorkoutPlan(workoutPlan.value.id())
                    viewModel.root.navStack.value.remove(viewModel.routeOrigin)
                }) { Text(strings.deleteWorkoutPlan, color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text(strings.previous)
                }
            }
        )
    }
}

private fun dayLabel(day: DayOfWeek, strings: net.jim.i18n.Strings): String = when (day) {
    DayOfWeek.MONDAY -> strings.mondayAbbreviated
    DayOfWeek.TUESDAY -> strings.tuesdayAbbreviated
    DayOfWeek.WEDNESDAY -> strings.wednesdayAbbreviated
    DayOfWeek.THURSDAY -> strings.thursdayAbbreviated
    DayOfWeek.FRIDAY -> strings.fridayAbbreviated
    DayOfWeek.SATURDAY -> strings.saturdayAbbreviated
    DayOfWeek.SUNDAY -> strings.sundayAbbreviated
}
