package net.jim.ui.routes.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cafe.adriel.lyricist.LocalStrings
import net.jim.theme.current
import net.jim.ui.SettingsRoute
import net.jim.ui.components.MainRouteScaffold

@Composable
fun SettingsView(
    viewModel: SettingsViewModel
) {
    val strings = LocalStrings.current
    MainRouteScaffold(
        root = viewModel.root,
        selected = SettingsRoute
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(MaterialTheme.current.spacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = strings.settings
            )
            IconButton(
                onClick = {
                    // TODO: reset whole system
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.Clear,
                    contentDescription = strings.settings
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxSize().padding(MaterialTheme.current.spacing.sm)
        ) {
            // TODO: nice settings content
        }
    }
}
