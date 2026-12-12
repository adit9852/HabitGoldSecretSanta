package com.aditya.habitgoldsanta.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.aditya.habitgoldsanta.R

/** HabitGold's purple and gold, with a Christmas layer of evergreen, berry and snow. See DESIGN.md. */
object HG {
    val Purple600 = Color(0xFF7B2CBF)
    val Purple700 = Color(0xFF6420A3)
    val Purple800 = Color(0xFF4A1577)
    val Purple50 = Color(0xFFF4ECFB)
    val Night900 = Color(0xFF1E0B33)
    val Night700 = Color(0xFF3A1462)
    val Gold400 = Color(0xFFF5C61A)
    val Gold300 = Color(0xFFF9D96A)
    val Gold200 = Color(0xFFFBE499)
    val Gold500 = Color(0xFFE5AE0B)
    val Gold700 = Color(0xFFB8860B)
    val Cream50 = Color(0xFFFFFBF2)
    val Cream100 = Color(0xFFF6EDD9)
    val Evergreen500 = Color(0xFF2E9B62)
    val Evergreen600 = Color(0xFF1E7A4C)
    val Evergreen800 = Color(0xFF0F4D2E)
    val Berry500 = Color(0xFFD7263D)
    val Berry100 = Color(0xFFFDE3E6)
    val Ink900 = Color(0xFF1F1430)
    val Ink500 = Color(0xFF6E6480)
    val Ink300 = Color(0xFFA79FB5)
    val White = Color(0xFFFFFFFF)

    // HabitGold's everyday screens: white base, lavender surfaces, champagne-gold line work.
    val Lavender50 = Color(0xFFFAF6FE)
    val Lavender100 = Color(0xFFF1E7FB)
    val Lavender200 = Color(0xFFE2CFF6)
    val Lavender400 = Color(0xFFB98BE6)
    val Line = Color(0xFFEDE6F3)
    val Champagne = Color(0xFFE8D09C)
    val ChampagneDeep = Color(0xFFCAA870)
    val LeafGold = Color(0xFFD4A63A)
    val BrandGold = Color(0xFFF8B500)
    val lavenderCard = Brush.linearGradient(listOf(Color(0xFFEBDDFB), Color(0xFFF8F2FE)))

    val nightSky = Brush.verticalGradient(listOf(Night900, Night700, Purple800))
    val goldFoil = Brush.horizontalGradient(listOf(Gold300, Gold400, Gold500))
    val purpleCard = Brush.linearGradient(listOf(Purple600, Purple800))
}

val Jakarta = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
)

val Fraunces = FontFamily(Font(R.font.fraunces_72pt_soft_semibold, FontWeight.SemiBold))

/** Big festive headlines and reveal amounts. */
val DisplayStyle = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 38.sp)

private fun TextStyle.jakarta() = copy(fontFamily = Jakarta)

private val AppTypography: Typography = Typography().let { t ->
    Typography(
        displayLarge = t.displayLarge.copy(fontFamily = Fraunces),
        displayMedium = t.displayMedium.copy(fontFamily = Fraunces),
        displaySmall = t.displaySmall.copy(fontFamily = Fraunces),
        headlineLarge = t.headlineLarge.jakarta(),
        headlineMedium = t.headlineMedium.jakarta(),
        headlineSmall = t.headlineSmall.jakarta(),
        titleLarge = t.titleLarge.jakarta(),
        titleMedium = t.titleMedium.jakarta(),
        titleSmall = t.titleSmall.jakarta(),
        bodyLarge = t.bodyLarge.jakarta(),
        bodyMedium = t.bodyMedium.jakarta(),
        bodySmall = t.bodySmall.jakarta(),
        labelLarge = t.labelLarge.jakarta(),
        labelMedium = t.labelMedium.jakarta(),
        labelSmall = t.labelSmall.jakarta(),
    )
}

private val AppColors = lightColorScheme(
    primary = HG.Purple600,
    onPrimary = HG.White,
    primaryContainer = HG.Purple50,
    onPrimaryContainer = HG.Purple800,
    secondary = HG.Gold400,
    onSecondary = HG.Ink900,
    tertiary = HG.Evergreen600,
    background = HG.Cream50,
    onBackground = HG.Ink900,
    surface = HG.White,
    onSurface = HG.Ink900,
    onSurfaceVariant = HG.Ink500,
    outline = HG.Cream100,
    error = HG.Berry500,
)

@Composable
fun HabitGoldTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppColors, typography = AppTypography, content = content)
}
