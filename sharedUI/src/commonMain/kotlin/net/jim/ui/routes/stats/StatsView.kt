package net.jim.ui.routes.stats

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cafe.adriel.lyricist.LocalStrings
import net.jim.theme.current
import net.jim.ui.StatsRoute
import net.jim.ui.components.MainRouteScaffold

@Composable
fun StatsView(
    viewModel: StatsViewModel
) {
    val strings = LocalStrings.current
    MainRouteScaffold(
        root = viewModel.root,
        selected = StatsRoute
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(MaterialTheme.current.spacing.sm)
        ) {
            Text(
                text = strings.stats
            )
        }
        Row(
            modifier = Modifier.fillMaxSize().padding(MaterialTheme.current.spacing.sm)
        ) {
            // TODO: some nice charts
        }
    }
}
