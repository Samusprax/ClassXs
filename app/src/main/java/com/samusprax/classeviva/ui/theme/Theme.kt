package com.samusprax.classeviva.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.material3.dynamicColorScheme

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),d
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)
enum class AppThemeChoice(val label: String, val primary: Color?) {
    Dynamic("Dynamic", null),

    Red("Red", Color(0xFFFA5F49)),
    Orange("Orange", Color(0xFFFF9800)),
    Yellow("Yellow", Color(0xFF59B4BC)),
    Green("Green", Color(0xFFD8F79A)),
    Blue("Blue", Color(0xFF95B8F6)),
    Purple("Purple", Color(0xFF7FF9C7)),
    Pink("Pink", Color(0xFFF3EDC8)),
    Brown("Brown", Color(0xFFF7CAE4)),
    Black("Black", Color(0xFFB186F1)),
}


@Composable
fun ClassevivaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    choice: AppThemeChoice = AppThemeChoice.Dynamic,
    pureBlack: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val useSystemDynamicColors =
        choice == AppThemeChoice.Dynamic &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val colorScheme = when {
        useSystemDynamicColors && darkTheme ->
            dynamicDarkColorScheme(context)

        useSystemDynamicColors ->
            dynamicLightColorScheme(context)

        choice.primary != null ->
            dynamicColorScheme(
                seedColor = choice.primary,
                isDark = darkTheme,
                isAmoled = darkTheme && pureBlack,
                style = PaletteStyle.Vibrant,
                specVersion = ColorSpec.SpecVersion.SPEC_2021
            )

        darkTheme ->
            DarkColorScheme

        else ->
            LightColorScheme
    }

    val finalColorScheme = if (darkTheme && pureBlack) {
        colorScheme.copy(
            background = Color.Black,
            surface = Color.Black
        )
    } else {
        colorScheme
    }

    MaterialTheme(
        colorScheme = finalColorScheme,
        typography = Typography,
        content = content
    )
}