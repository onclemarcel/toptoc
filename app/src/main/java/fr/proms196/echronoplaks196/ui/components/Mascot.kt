package fr.proms196.echronoplaks196.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.proms196.echronoplaks196.R

/**
 * Les 8 humeurs de la mascotte. Chaque édition fournit ses propres images sous les mêmes noms
 * (réveil pour grandPublic, bock pour proms) : le code commun ne sait pas laquelle il affiche.
 */
enum class MascotMood(@param:DrawableRes val drawable: Int) {
    /** Attend en tapotant du pied (accueil). */
    Idle(R.drawable.mascot_idle),

    /** S'assoupit (inactivité, temps lent). */
    Sleep(R.drawable.mascot_sleep),

    /** Valide, pouce levé (installation, résultat). */
    Ok(R.drawable.mascot_ok),

    /** Trépigne (compte à rebours). */
    Stamp(R.drawable.mascot_stamp),

    /** GO : sonne de toutes ses cloches / la mousse jaillit. */
    Ring(R.drawable.mascot_ring),

    /** Retient son souffle (chrono en cours). */
    Hold(R.drawable.mascot_hold),

    /** Triomphe (nouveau record). */
    Cheer(R.drawable.mascot_cheer),

    /** Arbitre au carton jaune (faux départ). */
    Referee(R.drawable.mascot_referee),
}

/** Mascotte décorative : l'état est toujours annoncé par un texte, jamais par l'image seule. */
@Composable
fun Mascot(mood: MascotMood, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(mood.drawable),
        contentDescription = null,
        modifier = modifier,
    )
}

@Preview(showBackground = true, widthDp = 420)
@Composable
private fun MascotMoodsPreview() {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MascotMood.entries.forEach { Mascot(it, Modifier.size(width = 100.dp, height = 105.dp)) }
    }
}
