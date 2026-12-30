package net.jim.ui.routes.workout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import cafe.adriel.lyricist.LocalStrings
import net.jim.theme.current
import net.jim.ui.WorkoutSummaryRoute
import net.jim.ui.components.SecondaryRouteScaffold

@Composable
fun WorkoutEntryListView(
    viewModel: WorkoutEntryListViewModel
) {
    val strings = LocalStrings.current
    val entries = remember { viewModel.completedEntries() }
    SecondaryRouteScaffold(
        viewModel = viewModel,
        title = {
            Text(strings.workoutHistory)
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(MaterialTheme.current.spacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.sm)
        ) {
            entries.forEach { entry ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable {
                        viewModel.root.navStack.value += WorkoutSummaryRoute(entry.id)
                    },
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier.padding(MaterialTheme.current.spacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.xs)
                    ) {
                        Text(viewModel.partName(entry), style = MaterialTheme.typography.titleMedium)
                        Text(entry.finishTime.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (entries.isEmpty()) Text(strings.noWorkoutsStartNow, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
