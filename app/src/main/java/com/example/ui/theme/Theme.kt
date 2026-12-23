package com.example.ui.theme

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
import androidx.compose.ui.unit.dp

@Immutable
data class VavasiyaAccentColors(
    val onlineGreen: Color,
    val offlineAmber: Color,
    val orbCyan: Color,
    val orbBlue: Color,
    val orbViolet: Color,
    val subtleBorder: Color,
    val glassSurface: Color,
)

val LocalVavasiyaAccents = staticCompositionLocalOf {
    VavasiyaAccentColors(
        onlineGreen = EmeraldOnline,
        offlineAmber = AmberOffline,
        orbCyan = CyanElectric,
        orbBlue = BlueSapphire,
        orbViolet = VioletLuminous,
        subtleBorder = NavyOutlineSubtle,
        glassSurface = NavySurface,
    )
}

private val VavasiyaDarkScheme = darkColorScheme(
    primary = CyanElectric,
    onPrimary = TextNavyDark,
    primaryContainer = CyanContainer,
    onPrimaryContainer = CyanSoft,
    secondary = BlueSapphire,
    onSecondary = Color.White,
    secondaryContainer = BlueContainer,
    onSecondaryContainer = BlueGlow,
    tertiary = VioletLuminous,
    onTertiary = Color.White,
    tertiaryContainer = VioletContainer,
    onTertiaryContainer = Color(0xFFD9C7FF),
    background = NavyVoid,
    onBackground = TextIcePrimary,
    surface = NavyDeep,
    onSurface = TextIcePrimary,
    surfaceVariant = NavySurfaceHigh,
    onSurfaceVariant = TextIceSecondary,
    surfaceContainerLowest = NavyVoid,
    surfaceContainerLow = NavyDeep,
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavySurfaceHigh,
    surfaceContainerHighest = NavySurfaceHighest,
    outline = NavyOutline,
    outlineVariant = NavyOutlineSubtle,
    error = CoralError,
    onError = Color.White,
    errorContainer = CoralContainer,
    onErrorContainer = Color(0xFFFFC1C8),
)

private val VavasiyaLightScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = Color(0xFF002631),
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = Color(0xFF0B2569),
    tertiary = LightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = Color(0xFF28086E),
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightBg,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = LightSurfaceHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineSubtle,
    error = LightError,
    onError = Color.White,
    errorContainer = LightErrorContainer,
    onErrorContainer = Color(0xFF660814),
)

val VavasiyaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun VavasiyaTheme(
    darkTheme: Boolean = true,
    isHindi: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) VavasiyaDarkScheme else VavasiyaLightScheme
    val accents = if (darkTheme) {
        VavasiyaAccentColors(
            onlineGreen = EmeraldOnline,
            offlineAmber = AmberOffline,
            orbCyan = CyanElectric,
            orbBlue = BlueSapphire,
            orbViolet = VioletLuminous,
            subtleBorder = NavyOutlineSubtle,
            glassSurface = NavySurface.copy(alpha = 0.88f),
        )
    } else {
        VavasiyaAccentColors(
            onlineGreen = Color(0xFF0C8F5F),
            offlineAmber = Color(0xFFB76E00),
            orbCyan = Color(0xFF00A8CC),
            orbBlue = Color(0xFF2F5FD4),
            orbViolet = Color(0xFF7B4FE0),
            subtleBorder = LightOutlineSubtle,
            glassSurface = LightSurface.copy(alpha = 0.94f),
        )
    }

    CompositionLocalProvider(LocalVavasiyaAccents provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = vavasiyaTypography(isHindi = isHindi),
            shapes = VavasiyaShapes,
            content = content,
        )
    }
}
