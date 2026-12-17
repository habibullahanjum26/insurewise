package com.insurewise.app.core.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.insurewise.app.core.datastore.ThemeMode

data class InsureWiseExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val warning: Color,
    val onWarning: Color,
    val cardBorder: Color,
    val elevatedCard: Color,
    val subtleBanner: Color
)

val LocalInsureWiseColors = staticCompositionLocalOf {
    InsureWiseExtendedColors(
        success = SuccessGreen,
        onSuccess = PrimaryNavy,
        warning = WarningAmber,
        onWarning = PrimaryNavy,
        cardBorder = BorderDark,
        elevatedCard = ElevatedCardNavy,
        subtleBanner = SecondaryNavy
    )
}

private val InsureWiseDarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = PrimaryTextDark,
    primaryContainer = SecondaryBlue,
    onPrimaryContainer = PrimaryTextDark,
    secondary = SecondaryBlue,
    onSecondary = PrimaryTextDark,
    secondaryContainer = ElevatedCardNavy,
    onSecondaryContainer = PrimaryTextDark,
    tertiary = SuccessGreen,
    onTertiary = PrimaryNavy,
    background = PrimaryNavy,
    onBackground = PrimaryTextDark,
    surface = SecondaryNavy,
    onSurface = PrimaryTextDark,
    surfaceVariant = CardNavy,
    onSurfaceVariant = SecondaryTextDark,
    outline = BorderDark,
    outlineVariant = BorderDark,
    error = DangerRed,
    onError = PrimaryTextDark
)

private val InsureWiseLightColorScheme = lightColorScheme(
    primary = SecondaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF0A2540),
    secondary = PrimaryBlue,
    onSecondary = Color.White,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightPrimaryText,
    tertiary = Color(0xFF15803D),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightPrimaryText,
    surface = LightSurface,
    onSurface = LightPrimaryText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightSecondaryText,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val InsureWiseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun InsureWiseTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDark) InsureWiseDarkColorScheme else InsureWiseLightColorScheme
    val extended = if (useDark) {
        InsureWiseExtendedColors(
            success = SuccessGreen,
            onSuccess = PrimaryNavy,
            warning = WarningAmber,
            onWarning = PrimaryNavy,
            cardBorder = BorderDark,
            elevatedCard = ElevatedCardNavy,
            subtleBanner = SecondaryNavy
        )
    } else {
        InsureWiseExtendedColors(
            success = Color(0xFF15803D),
            onSuccess = Color.White,
            warning = Color(0xFFB45309),
            onWarning = Color.White,
            cardBorder = LightBorder,
            elevatedCard = LightSurface,
            subtleBanner = Color(0xFFEFF6FF)
        )
    }

    CompositionLocalProvider(LocalInsureWiseColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = InsureWiseTypography,
            shapes = InsureWiseShapes,
            content = content
        )
    }
}
