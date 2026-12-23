package net.jim.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cafe.adriel.lyricist.LocalStrings
import net.jim.Root
import net.jim.ui.HomeRoute
import net.jim.ui.Route
import net.jim.ui.SettingsRoute
import net.jim.ui.StatsRoute

private val Lime = Color(0xFFC6F432)
private val Panel = Color(0xFF161618)
private val PanelRaised = Color(0xFF1F1F22)
private val Muted = Color(0xFFA1A1AA)

@Composable
fun WorkoutPage(
    title: String,
    subtitle: String? = null,
    action: String? = null,
    onBack: (() -> Unit)? = null,
    onAction: () -> Unit = {},
    bottomBar: @Composable (() -> Unit)? = null,
    verticalSpacing: Dp = 18.dp,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        modifier = modifier,
        containerColor = Color(0xFF0B0B0C),
        bottomBar = { bottomBar?.invoke() }) { scaffoldPadding ->
        Column(Modifier.fillMaxSize().background(Color(0xFF0B0B0C)).padding(scaffoldPadding)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(horizontal = 15.dp, vertical = 9.dp)
                ) { Text("‹", fontSize = androidx.compose.ui.unit.TextUnit.Unspecified) }
                Column(Modifier.weight(1f).padding(start = if (onBack == null) 0.dp else 12.dp)) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF4F4F5)
                    )
                    if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
                }
                if (action != null) Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Color(0xFF0B0B0C)),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 9.dp)
                ) { Text(action, fontWeight = FontWeight.SemiBold) }
            }
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(verticalSpacing),
                content = content
            )
        }
    }
}

@Composable
fun PrimaryNavigationBar(root: Root, selected: Route.MainRoute? = null) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Row(
            modifier = Modifier
                .background(Color(0xFF1F1F22), CircleShape)
                .border(1.dp, Color(0xFF3A3A40), CircleShape)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { root.navStack.value += HomeRoute }) {
                Icon(
                    Icons.Filled.Home,
                    contentDescription = strings.home,
                    tint = if (selected == HomeRoute) Lime else Color(0xFFF4F4F5)
                )
            }
            IconButton(onClick = { root.navStack.value += StatsRoute }) {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = strings.stats,
                    tint = if (selected == StatsRoute) Lime else Color(0xFFF4F4F5)
                )
            }
            IconButton(onClick = { root.navStack.value += SettingsRoute }) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = strings.settings,
                    tint = if (selected == SettingsRoute) Lime else Color(0xFFF4F4F5)
                )
            }
        }
    }
}

@Composable
fun WorkoutSection(title: String, trailing: String? = null) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Muted,
            letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified
        )
        if (trailing != null) Text(trailing, style = MaterialTheme.typography.labelSmall, color = Lime)
    }
}

@Composable
fun WorkoutCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().background(Panel, RoundedCornerShape(20.dp))
            .border(1.dp, Color(0xFF26262A), RoundedCornerShape(20.dp)).padding(16.dp), content = content
    )
}

@Composable
fun WorkoutTag(text: String, active: Boolean = false) {
    Text(
        text,
        modifier = Modifier.background(if (active) Lime.copy(alpha = .14f) else PanelRaised, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        color = if (active) Lime else Muted,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
fun SegmentedButtonGroup(
    labels: List<String>,
    selectedIndices: Set<Int>,
    onSelectionChange: (Set<Int>) -> Unit,
    multipleSelection: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().background(Color(0xFF0B0B0C), RoundedCornerShape(16.dp)).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index in selectedIndices
            TextButton(
                onClick = {
                    onSelectionChange(
                        if (multipleSelection) {
                            if (selected) selectedIndices - index else selectedIndices + index
                        } else setOf(index)
                    )
                },
                enabled = enabled,
                modifier = Modifier.weight(1f).defaultMinSize(minWidth = 0.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.textButtonColors(
                    containerColor = if (selected) Lime else Color.Transparent,
                    contentColor = if (selected) Color(0xFF0B0B0C) else Color(0xFFF4F4F5),
                    disabledContainerColor = if (selected) Lime else Color.Transparent,
                    disabledContentColor = if (selected) Color(0xFF0B0B0C) else Color(0xFFA1A1AA)
                ),
                contentPadding = PaddingValues(horizontal = 1.dp, vertical = 10.dp)
            ) {
                Text(
                    label,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
