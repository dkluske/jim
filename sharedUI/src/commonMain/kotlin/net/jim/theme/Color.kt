package net.jim.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Raw colors from the Jim theme. Prefer MaterialTheme.colorScheme in UI code. */
internal object JimPalette {
    val Lime = Color(0xFFC6F432)
    val LimeAlt1 = Color(0xFFA3E635)
    val LimeAlt2 = Color(0xFFB6FF3B)
    val LimeContainer = Color(0xFF1B2008)
    val LimeContainerBorder = Color(0xFF3A4710)

    val Background = Color(0xFF0B0B0C)
    val SurfaceLow = Color(0xFF161618)
    val SurfaceHigh = Color(0xFF1F1F22)
    val SurfaceHighest = Color(0xFF26262A)
    val Outline = Color(0xFF3A3A40)
    val OutlineVariant = Color(0xFF26262A)
    val OnSurface = Color(0xFFF4F4F5)
    val OnSurfaceMuted = Color(0xFFA1A1AA)
    val OnSurfaceDim = Color(0xFF71717A)
    val Error = Color(0xFFFF8A8A)
    val ErrorContainer = Color(0xFF2A1416)
}

internal val JimDarkColorScheme: ColorScheme = darkColorScheme(
    primary = JimPalette.Lime,
    onPrimary = JimPalette.Background,
    primaryContainer = JimPalette.LimeContainer,
    onPrimaryContainer = JimPalette.Lime,
    inversePrimary = Color(0xFF4A5C00),
    secondary = JimPalette.OnSurfaceMuted,
    onSecondary = JimPalette.Background,
    secondaryContainer = JimPalette.SurfaceHigh,
    onSecondaryContainer = JimPalette.OnSurface,
    tertiary = JimPalette.LimeAlt1,
    onTertiary = JimPalette.Background,
    tertiaryContainer = JimPalette.LimeContainer,
    onTertiaryContainer = JimPalette.LimeAlt1,
    background = JimPalette.Background,
    onBackground = JimPalette.OnSurface,
    surface = JimPalette.Background,
    onSurface = JimPalette.OnSurface,
    surfaceVariant = JimPalette.SurfaceHigh,
    onSurfaceVariant = JimPalette.OnSurfaceMuted,
    surfaceTint = JimPalette.Lime,
    inverseSurface = JimPalette.OnSurface,
    inverseOnSurface = JimPalette.Background,
    surfaceContainerLowest = JimPalette.Background,
    surfaceContainerLow = JimPalette.SurfaceLow,
    surfaceContainer = JimPalette.SurfaceLow,
    surfaceContainerHigh = JimPalette.SurfaceHigh,
    surfaceContainerHighest = JimPalette.SurfaceHighest,
    surfaceDim = JimPalette.Background,
    surfaceBright = JimPalette.SurfaceHighest,
    error = JimPalette.Error,
    onError = JimPalette.Background,
    errorContainer = JimPalette.ErrorContainer,
    onErrorContainer = JimPalette.Error,
    outline = JimPalette.Outline,
    outlineVariant = JimPalette.OutlineVariant,
    scrim = Color.Black,
)

@Immutable
data class ExtendedColors(
    val accentContainerBorder: Color = JimPalette.LimeContainerBorder,
    val onSurfaceDim: Color = JimPalette.OnSurfaceDim,
    val activeFieldOutline: Color = Color(0xFF38383D),
    val inactiveValue: Color = Color(0xFF55555A),
    val activeSetContainer: Color = Color(0xFF151709),
)
