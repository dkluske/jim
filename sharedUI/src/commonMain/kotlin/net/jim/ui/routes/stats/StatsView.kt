package net.jim.ui.routes.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cafe.adriel.lyricist.LocalStrings
import ir.ehsannarmani.compose_charts.LineChart
import ir.ehsannarmani.compose_charts.ColumnChart
import ir.ehsannarmani.compose_charts.models.Bars
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.models.LabelProperties
import ir.ehsannarmani.compose_charts.models.Line
import net.jim.data.models.WorkoutEntry
import net.jim.data.models.WorkoutEntryExercise
import net.jim.theme.current
import net.jim.ui.StatsRoute
import net.jim.ui.components.MainRouteScaffold
import kotlin.time.Duration.Companion.days

private enum class StatsSection { GENERAL, PLAN, EXERCISE }
private enum class StatsRange(val days: Int) { FOUR_WEEKS(28), THREE_MONTHS(90), ONE_YEAR(365), ALL(Int.MAX_VALUE) }

@Composable
fun StatsView(viewModel: StatsViewModel) {
    val strings = LocalStrings.current
    val colors = MaterialTheme.colorScheme
    val entries =
        remember { viewModel.workoutEntryTable.getAll().filter { it.finishTime != null }.sortedBy { it.startTime } }
    val executions = remember { viewModel.workoutEntryExerciseTable.getAll() }
    val plans = remember { viewModel.workoutPlanTable.getAll() }
    val parts = remember { viewModel.workoutPlanPartTable.getAll() }
    val exercises = remember { viewModel.jsonExerciseTable.getAll() }
    var section by remember { mutableStateOf(StatsSection.GENERAL) }
    var range by remember { mutableStateOf(StatsRange.THREE_MONTHS) }
    var selectedPlan by remember { mutableStateOf<kotlin.uuid.Uuid?>(null) }
    var selectedPart by remember { mutableStateOf<kotlin.uuid.Uuid?>(null) }
    var exerciseQuery by remember { mutableStateOf("") }
    var selectedExercise by remember { mutableStateOf<kotlin.uuid.Uuid?>(null) }
    var planMenu by remember { mutableStateOf(false) }
    var partMenu by remember { mutableStateOf(false) }
    var exerciseMenu by remember { mutableStateOf(false) }

    val now = remember { kotlin.time.Clock.System.now() }
    val cutoff = if (range == StatsRange.ALL) null else now - range.days.days
    val rangeEntries = entries.filter { cutoff == null || it.startTime >= cutoff }
    val planParts = parts.filter { it.workoutPlanId == selectedPlan }
    val currentPart = planParts.firstOrNull { it.id == selectedPart }
    val matchingExercises = exercises.filter { it.name.contains(exerciseQuery, ignoreCase = true) }.take(8)
    val exercise = exercises.firstOrNull { it.id == selectedExercise }
    val activeEntries = when (section) {
        StatsSection.GENERAL -> rangeEntries
        StatsSection.PLAN -> rangeEntries.filter { it.workoutPlanId == selectedPlan && (currentPart == null || it.workoutPlanPartId == currentPart.id) }
        StatsSection.EXERCISE -> rangeEntries
    }
    val activeExecutions = executions.filter { execution ->
        activeEntries.any { it.id == execution.workoutEntryId } &&
                (section != StatsSection.EXERCISE || execution.jsonExerciseId == selectedExercise)
    }
    val allHistoryWeeks = entries.firstOrNull()?.let { oldest ->
        (((now.toEpochMilliseconds() - oldest.startTime.toEpochMilliseconds()).coerceAtLeast(0L)) / (7L * 86_400_000L) + 1L).toInt()
            .coerceIn(4, 104)
    } ?: 4
    val chartWeeks = when (range) {
        StatsRange.FOUR_WEEKS -> 4; StatsRange.THREE_MONTHS -> 13; StatsRange.ONE_YEAR -> 52; StatsRange.ALL -> allHistoryWeeks
    }
    val weeklyWorkouts = weeklyCounts(activeEntries, now, chartWeeks)
    val weeklyVolume = weeklyVolumes(activeEntries, executions, now, chartWeeks)
    val totalVolume = activeExecutions.sumOf(::volume)
    val averageDuration =
        activeEntries.mapNotNull { entry -> entry.finishTime?.let { (it - entry.startTime).inWholeMinutes } }.average()
            .takeIf { it.isFinite() } ?: 0.0
    val progression = exercise?.let { selected ->
        activeEntries.mapNotNull { entry ->
            val top = executions.filter { it.workoutEntryId == entry.id && it.jsonExerciseId == selected.id }
                .maxOfOrNull { maxWeight(it) }
            top?.let { entry.startTime.toEpochMilliseconds().toDouble() to it }
        }.sortedBy { it.first }.map { it.second }
    }.orEmpty()
    val hasSelection = when (section) {
        StatsSection.GENERAL -> true
        StatsSection.PLAN -> selectedPlan != null && currentPart != null
        StatsSection.EXERCISE -> exercise != null
    }

    MainRouteScaffold(root = viewModel.root, selected = StatsRoute, scrollable = hasSelection) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = MaterialTheme.current.spacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.md)
        ) {
            Spacer(Modifier.height(MaterialTheme.current.spacing.xs))
            Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.xxs)) {
                Text(strings.stats, style = MaterialTheme.typography.titleLarge, color = colors.onBackground)
                Text(strings.statsSubtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }

            Row(
                modifier = Modifier.fillMaxWidth().background(colors.surfaceContainer, MaterialTheme.shapes.large)
                    .padding(MaterialTheme.current.spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.xs)
            ) {
                SectionButton(strings.statsGeneral, section == StatsSection.GENERAL, Modifier.weight(1f)) {
                    section = StatsSection.GENERAL
                }
                SectionButton(strings.statsPlan, section == StatsSection.PLAN, Modifier.weight(1f)) {
                    section = StatsSection.PLAN
                }
                SectionButton(strings.statsExercise, section == StatsSection.EXERCISE, Modifier.weight(1f)) {
                    section = StatsSection.EXERCISE
                }
            }

            if (section == StatsSection.PLAN) {
                Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)) {
                    Column(Modifier.weight(1f)) {
                        PickerButton(
                            plans.firstOrNull { it.id == selectedPlan }?.name ?: strings.statsChoosePlan,
                            { planMenu = true })
                        DropdownMenu(expanded = planMenu, onDismissRequest = { planMenu = false }) {
                            plans.forEach { plan ->
                                DropdownMenuItem(
                                    text = { Text(plan.name) },
                                    onClick = { selectedPlan = plan.id; selectedPart = null; planMenu = false })
                            }
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        PickerButton(
                            currentPart?.name ?: strings.statsChooseTrainingDay,
                            { partMenu = true },
                            enabled = selectedPlan != null && planParts.isNotEmpty()
                        )
                        DropdownMenu(
                            expanded = partMenu && selectedPlan != null,
                            onDismissRequest = { partMenu = false }) {
                            planParts.forEach { part ->
                                DropdownMenuItem(
                                    text = { Text(part.name) },
                                    onClick = { selectedPart = part.id; partMenu = false })
                            }
                        }
                    }
                }
            } else if (section == StatsSection.EXERCISE) {
                Column {
                    OutlinedTextField(
                        value = exerciseQuery,
                        onValueChange = { exerciseQuery = it; selectedExercise = null; exerciseMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(strings.statsSearchExercise) },
                        singleLine = true
                    )
                    DropdownMenu(
                        expanded = exerciseMenu && matchingExercises.isNotEmpty(),
                        onDismissRequest = { exerciseMenu = false }) {
                        matchingExercises.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.name) },
                                onClick = {
                                    selectedExercise = item.id; exerciseQuery = item.name; exerciseMenu = false
                                })
                        }
                    }
                }
            }

            if (hasSelection) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)
                ) {
                    StatsRange.entries.forEach { option ->
                        SectionButton(rangeLabel(option, strings), range == option, Modifier.weight(1f)) {
                            range = option
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)
                ) {
                    MetricCard(activeEntries.size.toString(), strings.statsTrainings, "", Modifier.weight(1f))
                    MetricCard("${totalVolume.toInt()} ${strings.kgShort}", strings.volume, "", Modifier.weight(1f))
                    MetricCard(
                        "${averageDuration.toInt()} ${strings.minutesShort}",
                        strings.statsAverageDuration,
                        "",
                        Modifier.weight(1f)
                    )
                }

                ChartCard(
                    strings.statsWorkoutsPerWeek,
                    strings.statsWorkoutsPerWeekAverage.format(weeklyWorkouts.average())
                ) {
                    ColumnChart(
                        modifier = Modifier.fillMaxWidth().height(132.dp),
                        data = weeklyWorkouts.mapIndexed { index, count ->
                            Bars(
                                label = "${index + 1}",
                                values = listOf(
                                    Bars.Data(
                                        value = count.toDouble(),
                                        color = SolidColor(if (index == weeklyWorkouts.lastIndex) colors.primary else colors.tertiary)
                                    )
                                )
                            )
                        },
                        labelProperties = LabelProperties(enabled = false),
                        indicatorProperties = HorizontalIndicatorProperties(enabled = false),
                        labelHelperProperties = LabelHelperProperties(enabled = false)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            when (range) {
                                StatsRange.FOUR_WEEKS -> strings.statsFourWeeksAgo
                                StatsRange.THREE_MONTHS -> strings.statsThreeMonthsAgo
                                StatsRange.ONE_YEAR -> strings.statsOneYearAgo
                                StatsRange.ALL -> strings.statsAllHistory
                            }, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant
                        )
                        Text(
                            strings.statsToday,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                ChartCard(
                    if (section == StatsSection.EXERCISE) strings.statsWeightPerWorkout else strings.statsVolumePerWeek,
                    exercise?.name ?: "${totalVolume.toInt()} ${strings.kgShort}"
                ) {
                    if (section == StatsSection.EXERCISE && progression.isNotEmpty()) {
                        LineChart(
                            modifier = Modifier.fillMaxWidth().height(150.dp),
                            data = listOf(
                                Line(
                                    label = exercise?.name.orEmpty(),
                                    values = progression,
                                    color = SolidColor(colors.primary),
                                    firstGradientFillColor = colors.primary.copy(alpha = 0.18f),
                                    secondGradientFillColor = colors.surfaceContainer,
                                    curvedEdges = true
                                )
                            ),
                            indicatorProperties = HorizontalIndicatorProperties(enabled = false),
                            labelHelperProperties = LabelHelperProperties(enabled = false)
                        )
                    } else if (section == StatsSection.EXERCISE) {
                        Text(
                            strings.statsNoExerciseData,
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        LineChart(
                            modifier = Modifier.fillMaxWidth().height(150.dp),
                            data = listOf(
                                Line(
                                    label = strings.volume,
                                    values = weeklyVolume.map { it.coerceAtLeast(0.0) },
                                    color = SolidColor(colors.primary),
                                    firstGradientFillColor = colors.primary.copy(alpha = 0.18f),
                                    secondGradientFillColor = colors.surfaceContainer,
                                    curvedEdges = true
                                )
                            ),
                            indicatorProperties = HorizontalIndicatorProperties(enabled = false),
                            labelHelperProperties = LabelHelperProperties(enabled = false)
                        )
                    }
                }

                if (section == StatsSection.PLAN && currentPart != null) {
                    ChartCard(strings.statsExercisesForTrainingDay, currentPart.name) {
                        val partExecutions = activeExecutions.groupBy { it.jsonExerciseId }
                        partExecutions.entries.take(6).forEach { (id, values) ->
                            val name = exercises.firstOrNull { it.id == id }?.name ?: strings.statsExercise
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    name,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    "${values.sumOf(::volume).toInt()} ${strings.kgShort}",
                                    color = colors.primary,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                        if (partExecutions.isEmpty()) Text(
                            strings.statsNoTrainingDayData,
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (section == StatsSection.PLAN) strings.statsSelectPlanAndDay else strings.statsSelectExercise,
                        modifier = Modifier.padding(horizontal = MaterialTheme.current.spacing.xxl),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            Spacer(Modifier.height(MaterialTheme.current.spacing.xxl))
        }
    }
}

@Composable
private fun SectionButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        modifier = modifier.height(MaterialTheme.current.sizes.buttonMedium),
        shape = MaterialTheme.current.extraShapes.segmentedControl,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) colors.primary else colors.surfaceContainer,
            contentColor = if (selected) colors.onPrimary else colors.onSurfaceVariant
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = MaterialTheme.current.spacing.sm)
    ) { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge) }
}

@Composable
private fun PickerButton(label: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.current.extraShapes.actionButton,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Icon(
                Icons.Filled.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.width(MaterialTheme.current.sizes.iconMedium)
            )
        }
    }
}

@Composable
private fun MetricCard(value: String, label: String, change: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier = modifier, shape = MaterialTheme.shapes.large, color = colors.surfaceContainer) {
        Column(
            Modifier.padding(MaterialTheme.current.spacing.cardPaddingCompact),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.xxs)
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = colors.onSurface, maxLines = 1)
            Text(label, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1)
            if (change.isNotEmpty()) Text(change, style = MaterialTheme.typography.labelSmall, color = colors.primary)
        }
    }
}

@Composable
private fun ChartCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = colors.surfaceContainer) {
        Column(
            Modifier.padding(MaterialTheme.current.spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            content()
        }
    }
}

private fun volume(exercise: WorkoutEntryExercise): Double = when (val execution = exercise.execution) {
    is WorkoutEntryExercise.WeighedRepetitionExerciseExecution -> execution.sets.sumOf {
        (it.weightKg ?: 0.0) * it.repetitions
    }
}

private fun maxWeight(exercise: WorkoutEntryExercise): Double = when (val execution = exercise.execution) {
    is WorkoutEntryExercise.WeighedRepetitionExerciseExecution -> execution.sets.maxOfOrNull { it.weightKg ?: 0.0 }
        ?: 0.0
}

private fun rangeLabel(range: StatsRange, strings: net.jim.i18n.Strings): String = when (range) {
    StatsRange.FOUR_WEEKS -> strings.statsRangeFourWeeks
    StatsRange.THREE_MONTHS -> strings.statsRangeThreeMonths
    StatsRange.ONE_YEAR -> strings.statsRangeOneYear
    StatsRange.ALL -> strings.statsRangeAll
}

private fun weeklyCounts(entries: List<WorkoutEntry>, now: kotlin.time.Instant, count: Int): List<Int> {
    val firstDay = ((now.toEpochMilliseconds() / 86_400_000L) / 7L) * 7L
    return (count - 1 downTo 0).map { offset ->
        val start = (firstDay - offset * 7L) * 86_400_000L
        entries.count { it.startTime.toEpochMilliseconds() >= start && it.startTime.toEpochMilliseconds() < start + 7L * 86_400_000L }
    }
}

private fun weeklyVolumes(
    entries: List<WorkoutEntry>,
    exercises: List<WorkoutEntryExercise>,
    now: kotlin.time.Instant,
    count: Int
): List<Double> {
    val firstDay = ((now.toEpochMilliseconds() / 86_400_000L) / 7L) * 7L
    return (count - 1 downTo 0).map { offset ->
        val start = (firstDay - offset * 7L) * 86_400_000L
        val ids =
            entries.filter { it.startTime.toEpochMilliseconds() >= start && it.startTime.toEpochMilliseconds() < start + 7L * 86_400_000L }
                .map { it.id }.toSet()
        exercises.filter { it.workoutEntryId in ids }.sumOf(::volume)
    }
}
