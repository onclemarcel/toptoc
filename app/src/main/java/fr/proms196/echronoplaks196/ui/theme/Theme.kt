package fr.proms196.echronoplaks196.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Thème clair uniquement, sans couleurs dynamiques (Android 12+) : l'identité de l'appli prime.
// Le thème sombre proposé dans les réglages viendra plus tard.
private val ChronoColorScheme = lightColorScheme(
    primary = ChronoColors.Info,
    onPrimary = ChronoColors.OnDark,
    secondary = ChronoColors.Primary,
    onSecondary = ChronoColors.Text,
    background = ChronoColors.Background,
    onBackground = ChronoColors.Text,
    surface = ChronoColors.Background,
    onSurface = ChronoColors.Text,
    error = ChronoColors.Alert,
    onError = ChronoColors.OnDark,
    outline = ChronoColors.Outline,
)

@Composable
fun ChronoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ChronoColorScheme,
        typography = ChronoTypography,
        content = content,
    )
}
