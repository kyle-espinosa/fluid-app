package com.gabriel.employeeapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = DarkInk,
    secondary = Gray400,
    tertiary = Gray200,
    background = DarkPaper,
    surface = DarkPaper,
    onPrimary = DarkPaper,
    onSecondary = DarkInk,
    onTertiary = DarkInk,
    onBackground = DarkInk,
    onSurface = DarkInk,
    onSurfaceVariant = Gray400,
    outline = DarkGray200
)

private val LightColorScheme = lightColorScheme(
    primary = Ink,
    secondary = Gray500,
    tertiary = Gray300,
    background = Paper,
    surface = Paper,
    onPrimary = Paper,
    onSecondary = Paper,
    onTertiary = Paper,
    onBackground = Ink,
    onSurface = Ink,
    onSurfaceVariant = Gray500,
    outline = Gray200
)

data class EisenhowerColors(
    val q1: androidx.compose.ui.graphics.Color,
    val q2: androidx.compose.ui.graphics.Color,
    val q3: androidx.compose.ui.graphics.Color,
    val q4: androidx.compose.ui.graphics.Color
)

val LocalEisenhowerColors = staticCompositionLocalOf {
    EisenhowerColors(
        q1 = EisenhowerQ1,
        q2 = EisenhowerQ2,
        q3 = EisenhowerQ3,
        q4 = EisenhowerQ4
    )
}

@Composable
fun EmployeeAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false, // Disabled for consistent branding
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = {
            androidx.compose.runtime.CompositionLocalProvider(
                LocalEisenhowerColors provides EisenhowerColors(
                    q1 = EisenhowerQ1,
                    q2 = EisenhowerQ2,
                    q3 = EisenhowerQ3,
                    q4 = EisenhowerQ4
                )
            ) {
                content()
            }
        }
    )
}

val MaterialTheme.eisenhower: EisenhowerColors
    @Composable
    @ReadOnlyComposable
    get() = LocalEisenhowerColors.current
