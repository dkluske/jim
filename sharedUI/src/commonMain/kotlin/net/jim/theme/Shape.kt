package net.jim.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val jimShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Immutable
data class ExtraShapes(
    val pill: RoundedCornerShape = RoundedCornerShape(percent = 50),
    val circle: Shape = CircleShape,
    val innerField: RoundedCornerShape = RoundedCornerShape(18.dp),
    val innerTile: RoundedCornerShape = RoundedCornerShape(14.dp),
    val segmentedControl: RoundedCornerShape = RoundedCornerShape(13.dp),
    val actionButton: RoundedCornerShape = RoundedCornerShape(15.dp),
    val compact: RoundedCornerShape = RoundedCornerShape(8.dp),
    val sheet: RoundedCornerShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
)

@Immutable
data class Spacing(
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 20.dp,
    val xxl: Dp = 24.dp,
    val xxxl: Dp = 32.dp,
    val screenHorizontal: Dp = 20.dp,
    val cardPaddingCompact: Dp = 14.dp,
    val cardPadding: Dp = 18.dp,
    val listGap: Dp = 8.dp,
    val cardGap: Dp = 10.dp,
    val sectionGap: Dp = 22.dp,
    val bottomBarBottom: Dp = 28.dp,
    val tight: Dp = 5.dp,
    val compact: Dp = 6.dp,
    val rowInset: Dp = 7.dp,
    val buttonInset: Dp = 9.dp,
)

@Immutable
data class Sizes(
    val touchTarget: Dp = 44.dp,
    val iconButton: Dp = 44.dp,
    val stepperButton: Dp = 48.dp,
    val buttonSmall: Dp = 48.dp,
    val buttonMedium: Dp = 52.dp,
    val buttonLarge: Dp = 56.dp,
    val indexBadge: Dp = 32.dp,
    val progressHeight: Dp = 4.dp,
    val iconSmall: Dp = 16.dp,
    val iconMedium: Dp = 20.dp,
    val exerciseCellHeight: Dp = 42.dp,
    val exerciseSetControl: Dp = 38.dp,
    val exerciseCardWidth: Dp = 280.dp,
    val blurRadius: Dp = 14.dp,
    val borderWidth: Dp = 1.dp,
    val activeBorderWidth: Dp = 1.5.dp,
)
