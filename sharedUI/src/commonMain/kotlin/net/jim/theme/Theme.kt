package net.jim.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalExtendedColors = staticCompositionLocalOf { ExtendedColors() }
private val LocalExtraShapes = staticCompositionLocalOf { ExtraShapes() }
private val LocalSpacing = staticCompositionLocalOf { Spacing() }
private val LocalSizes = staticCompositionLocalOf { Sizes() }

/** Dark only Jim theme, shared across Android, desktop, and iOS. */
@Composable
internal fun AppTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalExtendedColors provides ExtendedColors(),
        LocalExtraShapes provides ExtraShapes(),
        LocalSpacing provides Spacing(),
        LocalSizes provides Sizes(),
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
    @Composable @ReadOnlyComposable get() = LocalExtendedColors.current

val MaterialTheme.extraShapes: ExtraShapes
    @Composable @ReadOnlyComposable get() = LocalExtraShapes.current

val MaterialTheme.spacing: Spacing
    @Composable @ReadOnlyComposable get() = LocalSpacing.current

val MaterialTheme.sizes: Sizes
    @Composable @ReadOnlyComposable get() = LocalSizes.current
