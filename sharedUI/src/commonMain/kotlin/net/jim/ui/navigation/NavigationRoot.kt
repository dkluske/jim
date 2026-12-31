package net.jim.ui.navigation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import net.jim.Root
import net.jim.data.TableHolder
import net.jim.ui.*
import net.jim.ui.routes.bottomsheet.workoutPlanPartSelection.WorkoutPlanPartSelectionBottomSheet
import net.jim.ui.routes.bottomsheet.workoutPlanPartSelection.WorkoutPlanPartSelectionBottomSheetViewModel
import net.jim.ui.routes.home.HomeView
import net.jim.ui.routes.home.HomeViewModel
import net.jim.ui.routes.settings.SettingsView
import net.jim.ui.routes.settings.SettingsViewModel
import net.jim.ui.routes.stats.StatsView
import net.jim.ui.routes.stats.StatsViewModel
import net.jim.ui.routes.workout.*
import net.jim.ui.routes.workoutPlan.WorkoutPlanView
import net.jim.ui.routes.workoutPlan.WorkoutPlanViewModel
import net.jim.ui.routes.workoutPlan.workoutPlanPart.WorkoutPlanPartView
import net.jim.ui.routes.workoutPlan.workoutPlanPart.WorkoutPlanPartViewModel
import net.jim.ui.routes.workoutPlanPartRun.WorkoutPlanPartRunView
import net.jim.ui.routes.workoutPlanPartRun.WorkoutPlanPartRunViewModel

@Composable
fun NavigationRoot(
    root: Root,
    tableHolder: TableHolder
) {
    val dialogSceneStrategy = remember { DialogSceneStrategy<Route>() }
    val bottomSheetSceneStrategy = remember { BottomSheetSceneStrategy<Route>() }

    Surface(
        content = {
            NavDisplay(
                backStack = root.navStack.value,
                sceneStrategy = dialogSceneStrategy.then(bottomSheetSceneStrategy)
            ) { key ->
                when (key) {
                    is HomeRoute -> NavEntry(key) {
                        HomeView(
                            viewModel = HomeViewModel(
                                root = root,
                                routeOrigin = key,
                                workoutEntryTable = tableHolder.workoutEntryTable,
                                workoutPlanTable = tableHolder.workoutPlanTable,
                                workoutPlanPartTable = tableHolder.workoutPlanPartTable
                            ),
                        )
                    }

                    is SettingsRoute -> NavEntry(key) {
                        SettingsView(
                            viewModel = SettingsViewModel(
                                root = root,
                                routeOrigin = key
                            ),
                        )
                    }

                    is StatsRoute -> NavEntry(key) {
                        StatsView(
                            viewModel = StatsViewModel(
                                root = root,
                                routeOrigin = key,
                                workoutEntryTable = tableHolder.workoutEntryTable,
                                workoutEntryExerciseTable = tableHolder.workoutEntryExerciseTable,
                                workoutPlanTable = tableHolder.workoutPlanTable,
                                workoutPlanPartTable = tableHolder.workoutPlanPartTable,
                                jsonExerciseTable = tableHolder.jsonExerciseTable
                            ),
                        )
                    }

                    is WorkoutPlanPartRunRoute -> NavEntry(key) {
                        WorkoutPlanPartRunView(
                            viewModel = WorkoutPlanPartRunViewModel(
                                root = root,
                                routeOrigin = key,
                                workoutPlanPartIdentifier = key.workoutPlanPartIdentifier,
                                workoutPlanPartTable = tableHolder.workoutPlanPartTable,
                                jsonExerciseTable = tableHolder.jsonExerciseTable,
                                workoutEntryTable = tableHolder.workoutEntryTable,
                                workoutEntryExerciseTable = tableHolder.workoutEntryExerciseTable
                            )
                        )
                    }
                    is WorkoutSummaryRoute -> NavEntry(key) {
                        WorkoutSummaryView(
                            viewModel = WorkoutSummaryViewModel(
                                root = root,
                                routeOrigin = key,
                                workoutEntryId = key.workoutEntryId,
                                workoutEntryTable = tableHolder.workoutEntryTable,
                                workoutEntryExerciseTable = tableHolder.workoutEntryExerciseTable,
                                workoutPlanPartTable = tableHolder.workoutPlanPartTable,
                                jsonExerciseTable = tableHolder.jsonExerciseTable
                            )
                        )
                    }

                    is WorkoutPlanRoute -> NavEntry(key) {
                        WorkoutPlanView(
                            workoutPlanIdentifier = key.workoutPlanIdentifier,
                            viewModel = WorkoutPlanViewModel(
                                root = root,
                                routeOrigin = key,
                                workoutPlanTable = tableHolder.workoutPlanTable,
                                workoutPlanPartTable = tableHolder.workoutPlanPartTable
                            )
                        )
                    }

                    is WorkoutPlanPartRoute -> NavEntry(key) {
                        WorkoutPlanPartView(
                            viewModel = WorkoutPlanPartViewModel(
                                root = root,
                                routeOrigin = key,
                                workoutPlanIdentifier = key.workoutPlanIdentifier,
                                workoutPlanPartIdentifier = key.workoutPlanPartIdentifier,
                                workoutPlanPartTable = tableHolder.workoutPlanPartTable,
                                jsonExerciseTable = tableHolder.jsonExerciseTable
                            )
                        )
                    }
                    is WorkoutEntryListRoute -> NavEntry(key) {
                        WorkoutEntryListView(
                            viewModel = WorkoutEntryListViewModel(
                                root = root,
                                routeOrigin = key,
                                workoutEntryTable = tableHolder.workoutEntryTable,
                                workoutPlanPartTable = tableHolder.workoutPlanPartTable
                            )
                        )
                    }

                    is WorkoutEntryDetailRoute -> NavEntry(key) {
                        WorkoutEntryDetailView(
                            viewModel = WorkoutEntryDetailViewModel(
                                root = root,
                                routeOrigin = key,
                                workoutIdentifier = key.workoutIdentifier,
                                workoutEntryTable = tableHolder.workoutEntryTable
                            )
                        )
                    }

                    is BottomSheet.WorkoutPlanPartSelectionModal -> NavEntry(
                        key,
                        metadata = BottomSheetSceneStrategy.bottomSheet()
                    ) {
                        WorkoutPlanPartSelectionBottomSheet(
                            viewModel = WorkoutPlanPartSelectionBottomSheetViewModel(
                                root = root,
                                routeOrigin = key,
                                workoutPlanIdentifier = key.workoutPlanIdentifier,
                                workoutPlanPartTable = tableHolder.workoutPlanPartTable
                            )
                        )
                    }
                    is BottomSheet.JsonExerciseSearchModal -> TODO()
                    is Dialog.ResetAppDialog -> TODO()
                }
            }
        },
        color = MaterialTheme.colorScheme.background
    )
}
