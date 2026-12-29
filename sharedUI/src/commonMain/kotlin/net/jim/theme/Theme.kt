package net.jim.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*

/** Additional application tokens that are not part of Material's standard theme slots. */
@Immutable
data class CurrentStyles(
    val extendedColors: ExtendedColors,
    val extraShapes: ExtraShapes,
    val spacing: Spacing,
    val sizes: Sizes,
)

private val LocalCurrentStyles = staticCompositionLocalOf {
    CurrentStyles(ExtendedColors(), ExtraShapes(), Spacing(), Sizes())
}

/** Dark only Jim theme, shared across Android, desktop, and iOS. */
@Composable
internal fun AppTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalCurrentStyles provides CurrentStyles(
            ExtendedColors(),
            ExtraShapes(),
            Spacing(),
            Sizes()
        )
    ) {
        MaterialTheme(
            colorScheme = JimDarkColorScheme,
            typography = jimTypography,
            shapes = jimShapes,
            content = content,
        )
    }
}

val MaterialTheme.extendedColors: ExtendedColors
    @Composable @ReadOnlyComposable get() = LocalCurrentStyles.current.extendedColors

val MaterialTheme.extraShapes: ExtraShapes
    @Composable @ReadOnlyComposable get() = LocalCurrentStyles.current.extraShapes

val MaterialTheme.spacing: Spacing
    @Composable @ReadOnlyComposable get() = LocalCurrentStyles.current.spacing

val MaterialTheme.sizes: Sizes
    @Composable @ReadOnlyComposable get() = LocalCurrentStyles.current.sizes

/** Central access point for Jim-specific style tokens alongside MaterialTheme's standard values. */
val MaterialTheme.current: CurrentStyles
    @Composable @ReadOnlyComposable get() = LocalCurrentStyles.current
