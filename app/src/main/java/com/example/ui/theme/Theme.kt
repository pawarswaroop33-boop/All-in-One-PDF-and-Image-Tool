package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryColor,
    onPrimary = OnPrimaryColor,
    primaryContainer = PrimaryContainerColor,
    onPrimaryContainer = OnPrimaryContainerColor,
    background = ColorUtils.darken(BackgroundColor, 0.9f),
    onBackground = OnPrimaryColor,
    surface = ColorUtils.darken(SurfaceColor, 0.85f),
    onSurface = OnPrimaryColor,
    surfaceVariant = ColorUtils.darken(SurfaceVariantColor, 0.8f),
    onSurfaceVariant = OnPrimaryColor,
    outline = OutlineColor
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryColor,
    onPrimary = OnPrimaryColor,
    primaryContainer = PrimaryContainerColor,
    onPrimaryContainer = OnPrimaryContainerColor,
    background = BackgroundColor,
    onBackground = OnBackgroundColor,
    surface = SurfaceColor,
    onSurface = OnSurfaceColor,
    surfaceVariant = SurfaceVariantColor,
    onSurfaceVariant = OnSurfaceVariantColor,
    outline = OutlineColor
)

object ColorUtils {
    fun darken(color: androidx.compose.ui.graphics.Color, factor: Float): androidx.compose.ui.graphics.Color {
        return androidx.compose.ui.graphics.Color(
            red = color.red * (1f - factor),
            green = color.green * (1f - factor),
            blue = color.blue * (1f - factor),
            alpha = color.alpha
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Force vibrant, crisp white 3D light mode
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
