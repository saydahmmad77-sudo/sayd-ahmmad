package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class AttendanceStatusColors(
    val present: Color,
    val presentContainer: Color,
    val onPresentContainer: Color,
    val absent: Color,
    val absentContainer: Color,
    val onAbsentContainer: Color,
    val goldAccent: Color,
    val goldContainer: Color,
    val onGoldContainer: Color
)

val LocalAttendanceColors = staticCompositionLocalOf {
    AttendanceStatusColors(
        present = PresentGreen,
        presentContainer = PresentGreenContainer,
        onPresentContainer = OnPresentGreenContainer,
        absent = AbsentCrimson,
        absentContainer = AbsentCrimsonContainer,
        onAbsentContainer = OnAbsentCrimsonContainer,
        goldAccent = AntiqueGold,
        goldContainer = GoldContainer,
        onGoldContainer = OnGoldContainer
    )
}

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = AntiqueGold,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = PresentGreen,
    onTertiary = Color.White,
    tertiaryContainer = PresentGreenContainer,
    onTertiaryContainer = OnPresentGreenContainer,
    error = AbsentCrimson,
    onError = Color.White,
    errorContainer = AbsentCrimsonContainer,
    onErrorContainer = OnAbsentCrimsonContainer,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = IvorySurface,
    onSurface = InkPrimary,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = WarmOutlineStrong,
    outlineVariant = WarmOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldLight,
    onPrimary = Color(0xFF022619),
    primaryContainer = EmeraldDeep,
    onPrimaryContainer = EmeraldContainer,
    secondary = GoldBright,
    onSecondary = Color(0xFF332200),
    secondaryContainer = GoldDarkContainer,
    onSecondaryContainer = GoldContainer,
    tertiary = PresentGreenDark,
    onTertiary = Color(0xFF062916),
    tertiaryContainer = PresentGreenDarkContainer,
    onTertiaryContainer = PresentGreenContainer,
    error = AbsentCrimsonDark,
    onError = Color(0xFF470B08),
    errorContainer = AbsentCrimsonDarkContainer,
    onErrorContainer = AbsentCrimsonContainer,
    background = DarkBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF23342D)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RahimiyahTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val statusColors = if (darkTheme) {
        AttendanceStatusColors(
            present = PresentGreenDark,
            presentContainer = PresentGreenDarkContainer,
            onPresentContainer = PresentGreenContainer,
            absent = AbsentCrimsonDark,
            absentContainer = AbsentCrimsonDarkContainer,
            onAbsentContainer = AbsentCrimsonContainer,
            goldAccent = GoldBright,
            goldContainer = GoldDarkContainer,
            onGoldContainer = GoldContainer
        )
    } else {
        AttendanceStatusColors(
            present = PresentGreen,
            presentContainer = PresentGreenContainer,
            onPresentContainer = OnPresentGreenContainer,
            absent = AbsentCrimson,
            absentContainer = AbsentCrimsonContainer,
            onAbsentContainer = OnAbsentCrimsonContainer,
            goldAccent = AntiqueGold,
            goldContainer = GoldContainer,
            onGoldContainer = OnGoldContainer
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalAttendanceColors provides statusColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
