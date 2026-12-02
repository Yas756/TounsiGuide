package com.tounsiguide.mobile.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Red40,
    secondary = Blue40,
    tertiary = Sand40
)

private val DarkColors = darkColorScheme(
    primary = Red80,
    secondary = Blue80,
    tertiary = Sand80
)

/**
 * Material 3 theme of the app (Unit 3, "Material Theming").
 * darkTheme comes from DataStore (user choice), not from the system setting.
 */
@Composable
fun TounsiGuideTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
