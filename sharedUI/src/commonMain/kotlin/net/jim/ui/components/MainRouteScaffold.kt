package net.jim.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.jim.Root
import net.jim.ui.HomeRoute
import net.jim.ui.Route

@Composable
fun MainRouteScaffold(
    root: Root,
    selected: Route.MainRoute = HomeRoute,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(bottomBar = { PrimaryNavigationBar(root, selected) }) { paddingValues ->
        val scrollModifier = if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier
        Column(Modifier.fillMaxSize().padding(paddingValues).then(scrollModifier)) {
            content()
        }
    }
}
