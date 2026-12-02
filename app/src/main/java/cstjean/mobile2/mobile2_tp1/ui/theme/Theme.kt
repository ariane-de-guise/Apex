package cstjean.mobile2.mobile2_tp1.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PinkPrimaryDark,
    onPrimary = OnPinkPrimaryDark,
    primaryContainer = PinkPrimaryContainerDark,
    onPrimaryContainer = OnPinkPrimaryContainerDark,
    secondary = RedSecondaryDark,
    onSecondary = OnRedSecondaryDark,
    secondaryContainer = RedSecondaryContainerDark,
    onSecondaryContainer = OnRedSecondaryContainerDark,
    tertiary = PinkTertiaryDark,
    onTertiary = OnPinkTertiaryDark,
    tertiaryContainer = PinkTertiaryContainerDark,
    onTertiaryContainer = OnPinkTertiaryContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = DarkBackground,
    onBackground = OnDarkBackground,
    surface = DarkSurface,
    onSurface = OnDarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = OnDarkSurfaceVariant,
    outline = DarkOutline
)

private val LightColorScheme = lightColorScheme(
    primary = PinkPrimary,
    onPrimary = OnPinkPrimary,
    primaryContainer = PinkPrimaryContainer,
    onPrimaryContainer = OnPinkPrimaryContainer,
    secondary = RedSecondary,
    onSecondary = OnRedSecondary,
    secondaryContainer = RedSecondaryContainer,
    onSecondaryContainer = OnRedSecondaryContainer,
    tertiary = PinkTertiary,
    onTertiary = OnPinkTertiary,
    tertiaryContainer = PinkTertiaryContainer,
    onTertiaryContainer = OnPinkTertiaryContainer,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    background = LightBackground,
    onBackground = OnLightBackground,
    surface = LightSurface,
    onSurface = OnLightSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = OnLightSurfaceVariant,
    outline = LightOutline
)

/**
 * Thème Material de l'application, appliquant la palette de couleurs rose/rouge
 * et la typographie propres à l'application selon le mode clair ou sombre.
 *
 * @param darkTheme Indique si le thème sombre doit être utilisé.
 * @param dynamicColor Indique si les couleurs dynamiques du système doivent être utilisées.
 * @param content Contenu composable auquel appliquer le thème.
 */
@Composable
fun Mobile2TP1Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Couleurs dynamiques désactivées pour toujours utiliser la palette rose/rouge
    dynamicColor: Boolean = false,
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}