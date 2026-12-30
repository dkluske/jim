package net.jim.ui

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Polymorphic
import kotlinx.serialization.Serializable
import net.jim.data.models.Identifier

@Serializable
@Polymorphic
sealed interface Route : NavKey {
    @Serializable
    @Polymorphic
    sealed interface MainRoute : Route, NavKey

    @Serializable
    @Polymorphic
    sealed interface SecondaryRoute : Route, NavKey
}

sealed interface BottomSheet : Route, NavKey {
    @Serializable
    data class WorkoutPlanPartSelectionModal(
        val workoutPlanIdentifier: Identifier
    ) : BottomSheet

    @Serializable
    data object JsonExerciseSearchModal : BottomSheet
}

sealed interface Dialog : Route, NavKey {
    @Serializable
    data object ResetAppDialog : Dialog
}

@Serializable
data object HomeRoute : Route.MainRoute

@Serializable
data object SettingsRoute : Route.MainRoute

@Serializable
data object StatsRoute : Route.MainRoute

@Serializable
data class WorkoutPlanPartRunRoute(
    val workoutPlanPartIdentifier: Identifier
) : Route.SecondaryRoute

@Serializable
data class WorkoutPlanRoute(
    val workoutPlanIdentifier: Identifier?
) : Route.SecondaryRoute

@Serializable
data class WorkoutPlanPartRoute(
    val workoutPlanIdentifier: Identifier,
    val workoutPlanPartIdentifier: Identifier? = null,
) : Route.SecondaryRoute

@Serializable
data class WorkoutEntryDetailRoute(
    val workoutIdentifier: Identifier
) : Route.SecondaryRoute

@Serializable
data class WorkoutSummaryRoute(
    val workoutEntryId: kotlin.uuid.Uuid
) : Route.SecondaryRoute

@Serializable
data object WorkoutEntryListRoute : Route.SecondaryRoute
