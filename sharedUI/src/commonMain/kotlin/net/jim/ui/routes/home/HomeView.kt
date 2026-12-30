package net.jim.ui.routes.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import cafe.adriel.lyricist.LocalStrings
import kotlinx.datetime.toLocalDateTime
import net.jim.theme.current
import net.jim.ui.BottomSheet
import net.jim.ui.HomeRoute
import net.jim.ui.WorkoutPlanRoute
import net.jim.ui.WorkoutSummaryRoute
import net.jim.ui.components.*

@Composable
fun HomeView(viewModel: HomeViewModel) {
    val strings = LocalStrings.current
    val calendarEntries = viewModel.getCalendarWorkoutEntries()
    val showingPlanPartPicker = viewModel.root.navStack.value.lastOrNull() is BottomSheet.WorkoutPlanPartSelectionModal
    WorkoutPage(
        title = strings.readyToWorkQuestion,
        subtitle = strings.homeDate,
        bottomBar = { PrimaryNavigationBar(viewModel.root, HomeRoute) },
        modifier = if (showingPlanPartPicker) Modifier.blur(MaterialTheme.current.sizes.blurRadius) else Modifier
    ) {
        WorkoutCard {
            WorkoutSection(
                strings.lastSevenDays,
                strings.workoutsCount.replace(
                    "%d",
                    calendarEntries.count { it.hasWorkedOut }.toString()
                )
            )
            Spacer(Modifier.height(MaterialTheme.current.spacing.lg))
            SegmentedButtonGroup(
                labels = calendarEntries.map { entry ->
                    "${dayLabel(entry.date.dayOfWeek, strings)}\n${entry.date.dayOfMonth}"
                },
                selectedIndices = calendarEntries.indices.filter { calendarEntries[it].hasWorkedOut }.toSet(),
                onSelectionChange = {},
                multipleSelection = true,
                enabled = false
            )
        }
        WorkoutSection(strings.yourPlans)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.md)
        ) {
            viewModel.getWorkoutPlans().forEach { plan ->
                WorkoutCard(modifier = Modifier.width(MaterialTheme.current.sizes.exerciseCardWidth)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                plan.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                strings.nextWorkout,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        IconButton(onClick = {
                            viewModel.root.navStack.value += BottomSheet.WorkoutPlanPartSelectionModal(
                                net.jim.data.models.Identifier(plan.id, plan.name)
                            )
                        }) {
                            Icon(
                                Icons.Default.PlayArrow,
                                strings.startButton,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Button(
                        onClick = {
                            viewModel.root.navStack.value += WorkoutPlanRoute(
                                net.jim.data.models.Identifier(
                                    plan.id,
                                    plan.name
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.background
                        )
                    ) { Text(strings.viewPlan) }
                }
            }
        }
        OutlinedButton(
            onClick = {
                viewModel.root.navStack.value += WorkoutPlanRoute(
                    net.jim.data.models.Identifier(
                        kotlin.uuid.Uuid.random(),
                        strings.newWorkoutPlan
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.small
        ) {
            Icon(
                Icons.Default.Add,
                null
            ); Spacer(Modifier.width(MaterialTheme.current.spacing.sm)); Text(strings.createPlan)
        }
        WorkoutSection(strings.history, strings.allHistory)
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.listGap)) {
            viewModel.getLastWorkouts().forEach { workout ->
                WorkoutCard(modifier = Modifier.clip(MaterialTheme.shapes.medium).clickable {
                    viewModel.root.navStack.value += WorkoutSummaryRoute(workout.id)
                }) {
                    Text(workout.workoutPlanPartIdentifier.name, fontWeight = FontWeight.SemiBold)
                    Text(
                        workout.finishDate.toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault())
                            .let { date ->
                                "${date.dayOfMonth.toString().padStart(2, '0')}.${
                                    date.monthNumber.toString().padStart(2, '0')
                                }.${date.year} | ${date.hour.toString().padStart(2, '0')}:${
                                    date.minute.toString().padStart(2, '0')
                                }"
                            },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        Spacer(Modifier.height(MaterialTheme.current.spacing.md))
    }
}

private fun dayLabel(day: kotlinx.datetime.DayOfWeek, strings: net.jim.i18n.Strings): String = when (day) {
    kotlinx.datetime.DayOfWeek.MONDAY -> strings.mondayAbbreviated
    kotlinx.datetime.DayOfWeek.TUESDAY -> strings.tuesdayAbbreviated
    kotlinx.datetime.DayOfWeek.WEDNESDAY -> strings.wednesdayAbbreviated
    kotlinx.datetime.DayOfWeek.THURSDAY -> strings.thursdayAbbreviated
    kotlinx.datetime.DayOfWeek.FRIDAY -> strings.fridayAbbreviated
    kotlinx.datetime.DayOfWeek.SATURDAY -> strings.saturdayAbbreviated
    kotlinx.datetime.DayOfWeek.SUNDAY -> strings.sundayAbbreviated
}
