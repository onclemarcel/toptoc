package fr.proms196.echronoplaks196.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

// Styles provisoires sur la police système ; Fredoka (titres) et Nunito (textes) arriveront en P6.
val ChronoTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 34.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
)

/**
 * Taille en dp, insensible à la taille de police système : réservée aux chiffres géants (chrono,
 * compte à rebours, GO) déjà lisibles de loin, qui sortiraient de l'écran à 200 %.
 */
@Composable
fun fixedSize(size: Dp): TextUnit = with(LocalDensity.current) { size.toSp() }

/** Chiffres du chrono : chiffres tabulaires (« tnum ») pour que l'affichage ne tremble pas. */
@Composable
fun timerDigits(size: Dp): TextStyle = TextStyle(
    fontWeight = FontWeight.ExtraBold,
    fontSize = fixedSize(size),
    lineHeight = fixedSize(size * 1.1f),
    fontFeatureSettings = "tnum",
)
