package net.jim.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import jim.sharedui.generated.resources.JetBrainsMono_VariableFont_wght
import jim.sharedui.generated.resources.Res
import org.jetbrains.compose.resources.Font

/** The supplied design references Space Grotesk and Inter; JetBrains Mono is the font bundled here. */
val JimFontFamily: FontFamily
    @Composable get() = FontFamily(
        Font(Res.font.JetBrainsMono_VariableFont_wght, weight = FontWeight.Normal),
        Font(Res.font.JetBrainsMono_VariableFont_wght, weight = FontWeight.Medium),
        Font(Res.font.JetBrainsMono_VariableFont_wght, weight = FontWeight.SemiBold),
        Font(Res.font.JetBrainsMono_VariableFont_wght, weight = FontWeight.Bold),
    )

val jimTypography: Typography
    @Composable get() {
        val display = JimFontFamily
        val body = JimFontFamily
        return Typography(
            displayLarge = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 44.sp,
                lineHeight = 48.sp
            ),
            displayMedium = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 36.sp
            ),
            displaySmall = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 30.sp
            ),
            headlineLarge = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 32.sp
            ),
            headlineMedium = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 26.sp
            ),
            headlineSmall = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 24.sp
            ),
            titleLarge = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                lineHeight = 24.sp
            ),
            titleMedium = TextStyle(
                fontFamily = display,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                lineHeight = 22.sp
            ),
            titleSmall = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 20.sp
            ),
            bodyLarge = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp
            ),
            bodyMedium = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp
            ),
            bodySmall = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp
            ),
            labelLarge = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp
            ),
            labelMedium = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.08.em
            ),
            labelSmall = TextStyle(
                fontFamily = body,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.08.em
            ),
        )
    }
