package net.jim.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import net.jim.theme.Spacing
import net.jim.theme.current
import net.jim.ui.HomeRoute
import net.jim.ui.Route
import net.jim.ui.SettingsRoute
import net.jim.ui.StatsRoute


@Composable
fun WorkoutPage(
    title: String,
    subtitle: String? = null,
    action: String? = null,
    onBack: (() -> Unit)? = null,
    onAction: () -> Unit = {},
    bottomBar: @Composable (() -> Unit)? = null,
    verticalSpacing: Dp = Spacing().cardPadding,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { bottomBar?.invoke() }) { scaffoldPadding ->
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(scaffoldPadding)) {
            Row(
                Modifier.fillMaxWidth().padding(
                    horizontal = MaterialTheme.current.spacing.screenHorizontal,
                    vertical = MaterialTheme.current.spacing.cardPaddingCompact
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) OutlinedButton(
                    onClick = onBack,
                    shape = MaterialTheme.shapes.large,
                    contentPadding = PaddingValues(
                        horizontal = 1.dp,
                        vertical = MaterialTheme.current.spacing.buttonInset
                    )
                ) { Text("‹", fontSize = androidx.compose.ui.unit.TextUnit.Unspecified) }
                Column(
                    Modifier.weight(1f).padding(start = if (onBack == null) 0.dp else MaterialTheme.current.spacing.md)
                ) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (subtitle != null) Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (action != null) Button(
                    onClick = onAction,
                    shape = MaterialTheme.shapes.large,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.background
                    ),
                    contentPadding = PaddingValues(
                        horizontal = MaterialTheme.current.spacing.cardPadding,
                        vertical = MaterialTheme.current.spacing.buttonInset
                    )
                ) { Text(action, fontWeight = FontWeight.SemiBold) }
            }
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = MaterialTheme.current.spacing.screenHorizontal),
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
        modifier = Modifier.fillMaxWidth()
            .padding(start = MaterialTheme.current.spacing.lg, bottom = MaterialTheme.current.spacing.lg),
        horizontalArrangement = Arrangement.Start
    ) {
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                .border(MaterialTheme.current.sizes.borderWidth, MaterialTheme.colorScheme.outline, CircleShape)
                .padding(horizontal = MaterialTheme.current.spacing.xs, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { root.navStack.value += HomeRoute }) {
                Icon(
                    Icons.Filled.Home,
                    contentDescription = strings.home,
                    tint = if (selected == HomeRoute) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = { root.navStack.value += StatsRoute }) {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = strings.stats,
                    tint = if (selected == StatsRoute) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = { root.navStack.value += SettingsRoute }) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = strings.settings,
                    tint = if (selected == SettingsRoute) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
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
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified
        )
        if (trailing != null) Text(
            trailing,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun WorkoutCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.medium)
            .border(
                MaterialTheme.current.sizes.borderWidth,
                MaterialTheme.colorScheme.surfaceContainerHighest,
                MaterialTheme.shapes.medium
            ).padding(MaterialTheme.current.spacing.lg), content = content
    )
}

@Composable
fun WorkoutTag(text: String, active: Boolean = false) {
    Text(
        text,
        modifier = Modifier.background(
            if (active) MaterialTheme.colorScheme.primary.copy(alpha = .14f) else MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.current.extraShapes.pill
        )
            .padding(
                horizontal = MaterialTheme.current.spacing.cardGap,
                vertical = MaterialTheme.current.spacing.compact
            ),
        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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
        modifier = modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background, MaterialTheme.shapes.small)
            .padding(MaterialTheme.current.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.current.spacing.xs)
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
                shape = MaterialTheme.current.extraShapes.segmentedControl,
                colors = ButtonDefaults.textButtonColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                    disabledContainerColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    disabledContentColor = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                contentPadding = PaddingValues(horizontal = 1.dp, vertical = MaterialTheme.current.spacing.cardGap)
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
