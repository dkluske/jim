package net.jim.ui.routes.bottomsheet.workoutPlanPartSelection

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import cafe.adriel.lyricist.LocalStrings
import net.jim.components.ListItem
import net.jim.data.models.Identifier
import net.jim.data.models.WorkoutPlanPart
import net.jim.theme.current
import net.jim.ui.WorkoutPlanPartRunRoute

@Composable
fun WorkoutPlanPartSelectionBottomSheet(viewModel: WorkoutPlanPartSelectionBottomSheetViewModel) {
    val strings = LocalStrings.current
    val parts = remember { mutableStateListOf<WorkoutPlanPart>() }
    LaunchedEffect(Unit) {
        parts.clear()
        parts.addAll(viewModel.getPlanParts())
    }

    Column(
        Modifier.fillMaxWidth().padding(horizontal = MaterialTheme.current.spacing.lg)
            .padding(bottom = MaterialTheme.current.spacing.lg)
    ) {
        Text(viewModel.workoutPlanIdentifier.name, style = MaterialTheme.typography.titleLarge)
        if (parts.isEmpty()) {
            ListItem { Text(strings.noWorkoutPlanParts, style = MaterialTheme.typography.bodyLarge) }
        } else {
            LazyColumn {
                items(parts, key = { it.id }) { part ->
                    ListItem(onClick = {
                        viewModel.root.navStack.value += WorkoutPlanPartRunRoute(Identifier(part.id, part.name))
                        viewModel.root.navStack.value.remove(viewModel.routeOrigin)
                    }) { Text(part.name) }
                }
            }
        }
    }
}
