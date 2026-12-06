package fr.proms196.echronoplaks196.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Palette de l'identité visuelle (voir CLAUDE.md). Les couleurs vives ne servent jamais de couleur de texte.
 */
object ChronoColors {
    /** Texte principal : 11:1 sur blanc. */
    val Text = Color(0xFF3C3C3C)
    val Background = Color(0xFFFFFFFF)

    /** Bouton principal : fond vert vif, rebord plus foncé, texte [Text] (5,3:1). */
    val Primary = Color(0xFF58CC02)
    val PrimaryLedge = Color(0xFF46A302)

    /** Titres verts : 4,4:1, réservé aux grands textes. */
    val TitleGreen = Color(0xFF2B8A00)

    /** Chiffres du chrono et liens : 5,5:1 sur blanc. */
    val Info = Color(0xFF0A6FA8)

    /** Fonds d'illustration, jamais en texte. */
    val Illustration = Color(0xFF1CB0F6)

    /** Faux départ et record : fond jaune, texte [Text] (7,1:1). */
    val Highlight = Color(0xFFFFC800)
    val HighlightLedge = Color(0xFFD9A900)
    val FalseStartBackground = Color(0xFFFFF8E1)

    /** Alerte : 5,6:1 sur blanc. */
    val Alert = Color(0xFFC62828)

    /** Contours des cartes et boutons secondaires, piste de l'anneau du compte à rebours. */
    val Outline = Color(0xFFE5E5E5)

    /** Fond sombre qui remplace la photo de preuve (P5) et l'image caméra (P3). */
    val Dark = Color(0xFF2F3A45)
    val DarkShape = Color(0xFF465564)
    val DarkChip = Color(0xFF1A1F24)
    val OnDark = Color(0xFFFFFFFF)
}
