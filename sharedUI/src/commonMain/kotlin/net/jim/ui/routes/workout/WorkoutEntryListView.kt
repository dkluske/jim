package net.jim.ui.routes.workout

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import cafe.adriel.lyricist.LocalStrings
import net.jim.ui.components.SecondaryRouteScaffold

@Composable
fun WorkoutEntryListView(
    viewModel: WorkoutEntryListViewModel
) {
    val strings = LocalStrings.current
    SecondaryRouteScaffold(
        viewModel = viewModel,
        title = {
            Text(strings.workoutHistory)
        }
    ) {

    }
}
