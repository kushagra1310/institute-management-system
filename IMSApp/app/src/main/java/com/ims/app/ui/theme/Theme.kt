package com.ims.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary          = Primary,
    onPrimary        = SurfaceColor,
    secondary        = Accent,
    onSecondary      = SurfaceColor,
    background       = Background,
    onBackground     = TextPrimary,
    surface          = SurfaceColor,
    onSurface        = TextPrimary,
    error            = ErrorColor,
    onError          = SurfaceColor,
)

@Composable
fun IMSTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography  = IMSTypography,
        content     = content
    )
}
