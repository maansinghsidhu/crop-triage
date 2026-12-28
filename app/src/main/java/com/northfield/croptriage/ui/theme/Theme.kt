package com.northfield.croptriage.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightHerbariumScheme =
    lightColorScheme(
        primary = ChlorophyllPrimary,
        onPrimary = ChlorophyllOnPrimary,
        primaryContainer = ChlorophyllContainer,
        onPrimaryContainer = ChlorophyllOnContainer,
        secondary = TerracottaSecondary,
        onSecondary = TerracottaOnSecondary,
        secondaryContainer = TerracottaContainer,
        onSecondaryContainer = TerracottaOnContainer,
        tertiary = RainBarrelTertiary,
        onTertiary = RainBarrelOnTertiary,
        tertiaryContainer = RainBarrelContainer,
        onTertiaryContainer = RainBarrelOnContainer,
        background = HerbariumSurface,
        onBackground = HerbariumInk,
        surface = HerbariumSurface,
        onSurface = HerbariumInk,
        surfaceVariant = HerbariumSurfaceContainer,
        onSurfaceVariant = HerbariumMossSlate,
        surfaceContainer = HerbariumSurfaceContainer,
        surfaceContainerHigh = HerbariumSurfaceContainerHigh,
        outline = HerbariumOutline,
        error = BlightErrorLight,
        onError = BlightOnErrorLight,
    )

private val DarkGreenhouseScheme =
    darkColorScheme(
        primary = ChlorophyllDarkPrimary,
        onPrimary = ChlorophyllDarkOnPrimary,
        primaryContainer = ChlorophyllDarkContainer,
        onPrimaryContainer = ChlorophyllDarkOnContainer,
        secondary = TerracottaDarkSecondary,
        onSecondary = TerracottaDarkOnSecondary,
        secondaryContainer = TerracottaDarkContainer,
        onSecondaryContainer = TerracottaDarkOnContainer,
        tertiary = RainBarrelDarkTertiary,
        onTertiary = RainBarrelDarkOnTertiary,
        tertiaryContainer = RainBarrelDarkContainer,
        onTertiaryContainer = RainBarrelDarkOnContainer,
        background = GreenhouseSurface,
        onBackground = GreenhouseInk,
        surface = GreenhouseSurface,
        onSurface = GreenhouseInk,
        surfaceVariant = GreenhouseSurfaceContainer,
        onSurfaceVariant = GreenhouseSageMuted,
        surfaceContainer = GreenhouseSurfaceContainer,
        surfaceContainerHigh = GreenhouseSurfaceContainerHigh,
        outline = GreenhouseOutline,
        error = BlightErrorDark,
        onError = BlightOnErrorDark,
    )

@Composable
fun CropTriageTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme =
        when {
            useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkGreenhouseScheme
            else -> LightHerbariumScheme
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CropTriageTypography,
        content = content,
    )
}
