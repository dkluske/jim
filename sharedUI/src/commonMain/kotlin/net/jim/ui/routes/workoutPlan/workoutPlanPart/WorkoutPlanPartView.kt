package net.jim.ui.routes.workoutPlan.workoutPlanPart

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import cafe.adriel.lyricist.LocalStrings
import kotlinx.coroutines.delay
import kotlinx.datetime.DayOfWeek
import net.jim.data.models.JsonExerciseType
import net.jim.data.models.WorkoutPlanExercise
import net.jim.data.models.WorkoutPlanPart
import net.jim.theme.current
import net.jim.ui.components.*
import kotlin.uuid.Uuid

@Composable
fun WorkoutPlanPartView(viewModel: WorkoutPlanPartViewModel) {
    val strings = LocalStrings.current
    val currentPart = remember { viewModel.getPart() }
    var name by remember { mutableStateOf(currentPart?.name ?: strings.defaultTrainingDayName) }
    var isFlexible by remember { mutableStateOf(currentPart?.isFlexible ?: true) }
    var frequency by remember { mutableIntStateOf(currentPart?.quantity ?: 1) }
    val fixedDays = remember { mutableStateListOf<DayOfWeek>().apply { currentPart?.fixedDays?.let(::addAll) } }
    val partId = remember { currentPart?.id ?: Uuid.random() }
    val exercises =
        remember { mutableStateListOf<WorkoutPlanExercise>().apply { currentPart?.exercises?.let(::addAll) } }
    var showExerciseSearch by remember { mutableStateOf(false) }

    WorkoutPage(
        title = strings.edit,
        subtitle = strings.trainingDaysHeading,
        action = strings.save,
        onBack = { viewModel.root.navStack.value.remove(viewModel.routeOrigin) },
        onAction = {
            viewModel.savePart(
                WorkoutPlanPart(
                    id = partId,
                    workoutPlanId = viewModel.workoutPlanIdentifier.id,
                    name = name,
                    quantity = frequency,
                    isFlexible = isFlexible,
                    fixedDays = fixedDays.toSet(),
                    exercises = exercises.toList().mapIndexed { index, exercise -> exercise.copy(index = index) }
                )
            )
            viewModel.root.navStack.value.remove(viewModel.routeOrigin)
        }
    ) {
        WorkoutSection(strings.planName)
        OutlinedTextField(
            name,
            { name = it },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.current.extraShapes.innerTile,
            singleLine = true
        )
        WorkoutSection(strings.trainingDaySchedule)
        WorkoutCard {
            SegmentedButtonGroup(
                labels = listOf(strings.fixedDays, strings.flexible),
                selectedIndices = setOf(if (isFlexible) 1 else 0),
                onSelectionChange = { isFlexible = 1 in it }
            )
            if (isFlexible) {
                WorkoutSection(strings.frequency)
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { frequency = (frequency - 1).coerceAtLeast(1) }) { Text("−") }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "$frequency×",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            strings.perWeek,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    TextButton(onClick = { frequency = (frequency + 1).coerceAtMost(7) }) { Text("+") }
                }
                Text(
                    strings.flexibleWeekDescription,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                WorkoutSection(strings.weekdays)
                SegmentedButtonGroup(
                    labels = DayOfWeek.entries.map { dayLabel(it, strings) },
                    selectedIndices = fixedDays.map { it.ordinal }.toSet(),
                    onSelectionChange = { selected ->
                        fixedDays.clear()
                        fixedDays.addAll(selected.map { DayOfWeek.entries[it] })
                    },
                    multipleSelection = true
                )
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.cardGap)
        ) {
            ExerciseSummaryMetric(
                value = exercises.size.toString(),
                label = strings.exercises,
                modifier = Modifier.weight(1f)
            )
            ExerciseSummaryMetric(
                value = exercises.sumOf { repetitionCount(it) }.toString(),
                label = strings.setsLabel,
                modifier = Modifier.weight(1f)
            )
            ExerciseSummaryMetric(
                value = (exercises.size * 10).toString(),
                label = strings.minutesApprox,
                modifier = Modifier.weight(1f)
            )
        }

        WorkoutSection(strings.exercises)
        exercises.forEachIndexed { index, exercise ->
            key(exercise.id) {
                ExercisePlanCard(
                    exercise = exercise,
                    exerciseName = remember(exercise.jsonExerciseId) { viewModel.getExercise(exercise.jsonExerciseId).name },
                    metadata = remember(exercise.jsonExerciseId) {
                        viewModel.getExercise(exercise.jsonExerciseId).let { "${it.category.name} · ${it.level.name}" }
                    },
                    strings = strings,
                    onChange = { exercises[index] = it },
                    onRemove = { exercises.removeAt(index) }
                )
            }
        }
        Button(
            onClick = { showExerciseSearch = true },
            modifier = Modifier.fillMaxWidth().height(MaterialTheme.current.sizes.buttonMedium),
            shape = MaterialTheme.current.extraShapes.actionButton,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) { Text("+ ${strings.addExercise}") }

        if (showExerciseSearch) {
            ExerciseSearchModal(
                viewModel = viewModel,
                onDismiss = { showExerciseSearch = false },
                onSelect = { result ->
                    exercises.add(
                        WorkoutPlanExercise(
                            id = Uuid.random(),
                            index = exercises.size,
                            jsonExerciseId = result.id,
                            repetitionInterval = WorkoutPlanExercise.Repeating(
                                listOf(WorkoutPlanExercise.Repeating.Repetition(10, null))
                            )
                        )
                    )
                    showExerciseSearch = false
                }
            )
        }
        Spacer(Modifier.height(MaterialTheme.current.spacing.md))
    }
}

@Composable
private fun ExerciseSummaryMetric(value: String, label: String, modifier: Modifier = Modifier) {
    WorkoutCard(modifier = modifier) {
        Text(
            value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ExercisePlanCard(
    exercise: WorkoutPlanExercise,
    exerciseName: String,
    metadata: String,
    strings: net.jim.i18n.Strings,
    onChange: (WorkoutPlanExercise) -> Unit,
    onRemove: () -> Unit
) {
    val repeating = exercise.repetitionInterval as? WorkoutPlanExercise.Repeating
    var setsText by remember(exercise.id) { mutableStateOf((repeating?.repetitions?.size ?: 1).toString()) }
    var repsText by remember(exercise.id) {
        mutableStateOf(
            (repeating?.repetitions?.firstOrNull()?.repetitions ?: 10).toString()
        )
    }

    WorkoutCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(exerciseName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    metadata,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            TextButton(onClick = onRemove) { Text(strings.removeExercise, color = MaterialTheme.colorScheme.error) }
        }
        Spacer(Modifier.height(MaterialTheme.current.spacing.cardGap))
        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.cardGap)) {
            OutlinedTextField(
                value = setsText,
                onValueChange = { input ->
                    setsText = input.filter(Char::isDigit).take(2)
                    val count = setsText.toIntOrNull()?.coerceIn(1, 20) ?: return@OutlinedTextField
                    val old = repeating?.repetitions.orEmpty()
                    val values = (0 until count).map {
                        old.getOrNull(it) ?: WorkoutPlanExercise.Repeating.Repetition(
                            repsText.toIntOrNull() ?: 10,
                            null
                        )
                    }
                    onChange(exercise.copy(repetitionInterval = WorkoutPlanExercise.Repeating(values)))
                },
                modifier = Modifier.weight(1f),
                label = { Text(strings.setsLabel) },
                singleLine = true,
                shape = MaterialTheme.shapes.extraSmall
            )
            OutlinedTextField(
                value = repsText,
                onValueChange = { input ->
                    repsText = input.filter(Char::isDigit).take(3)
                    val count = repsText.toIntOrNull()?.coerceIn(1, 100) ?: return@OutlinedTextField
                    val previous = repeating?.repetitions.orEmpty()
                    val setCount = setsText.toIntOrNull()?.coerceIn(1, 20) ?: previous.size.coerceAtLeast(1)
                    val values = (0 until setCount).map { i ->
                        WorkoutPlanExercise.Repeating.Repetition(
                            count,
                            previous.getOrNull(i)?.weight
                        )
                    }
                    onChange(exercise.copy(repetitionInterval = WorkoutPlanExercise.Repeating(values)))
                },
                modifier = Modifier.weight(1f),
                label = { Text(strings.repsLabel) },
                singleLine = true,
                shape = MaterialTheme.shapes.extraSmall
            )
        }
    }
}

@Composable
private fun ExerciseSearchModal(
    viewModel: WorkoutPlanPartViewModel,
    onDismiss: () -> Unit,
    onSelect: (JsonExerciseType) -> Unit
) {
    val strings = LocalStrings.current
    var query by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    LaunchedEffect(query) {
        delay(350)
        debouncedQuery = query.trim()
    }
    val pagingFlow = remember(debouncedQuery) { viewModel.searchExercisesPaged(debouncedQuery) }
    val results = pagingFlow.collectAsLazyPagingItems()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    LaunchedEffect(Unit) { sheetState.expand() }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier.fillMaxWidth().fillMaxHeight().padding(horizontal = MaterialTheme.current.spacing.screenHorizontal)
                .padding(bottom = MaterialTheme.current.spacing.screenHorizontal)
        ) {
            Text(strings.chooseExercise, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(MaterialTheme.current.spacing.cardPaddingCompact))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(strings.searchExercisesHint) },
                singleLine = true,
                shape = MaterialTheme.current.extraShapes.innerTile
            )
            Spacer(Modifier.height(MaterialTheme.current.spacing.md))
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)
            ) {
                items(results.itemCount) { index ->
                    results[index]?.let { result ->
                        WorkoutCard {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(result.name, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${result.category.name} · ${result.level.name}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                TextButton(onClick = { onSelect(result) }) { Text(strings.add) }
                            }
                        }
                    }
                }
                if (results.loadState.append is LoadState.Loading) {
                    item { CircularProgressIndicator(modifier = Modifier.padding(MaterialTheme.current.spacing.md)) }
                }
                if (results.itemCount == 0 && results.loadState.refresh is LoadState.NotLoading) {
                    item {
                        Text(
                            strings.noExerciseResults,
                            modifier = Modifier.padding(MaterialTheme.current.spacing.md),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun repetitionCount(exercise: WorkoutPlanExercise): Int =
    (exercise.repetitionInterval as? WorkoutPlanExercise.Repeating)?.repetitions?.size ?: 1

private fun dayLabel(day: DayOfWeek, strings: net.jim.i18n.Strings): String = when (day) {
    DayOfWeek.MONDAY -> strings.mondayAbbreviated
    DayOfWeek.TUESDAY -> strings.tuesdayAbbreviated
    DayOfWeek.WEDNESDAY -> strings.wednesdayAbbreviated
    DayOfWeek.THURSDAY -> strings.thursdayAbbreviated
    DayOfWeek.FRIDAY -> strings.fridayAbbreviated
    DayOfWeek.SATURDAY -> strings.saturdayAbbreviated
    DayOfWeek.SUNDAY -> strings.sundayAbbreviated
}
