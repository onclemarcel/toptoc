package fr.proms196.echronoplaks196.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import fr.proms196.echronoplaks196.ui.theme.ChronoColors

enum class ChunkyStyle { Primary, Secondary }

private val Depth = 4.dp
private val Shape = RoundedCornerShape(16.dp)

/**
 * Gros bouton en relief : rebord inférieur de 4 dp plus foncé, le bouton s'enfonce à l'appui.
 * Hauteur minimale 60 dp (cible ≥ 48 dp).
 *
 * @param onLongClickLabel action annoncée par TalkBack pour l'appui long (« Annuler le compte à rebours »).
 * @param triggerOnPress déclenche [onClick] dès que le doigt touche l'écran (et non au relâcher) :
 *   pour le départ manuel du chrono, afin que l'horodatage colle au geste.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ChunkyStyle = ChunkyStyle.Primary,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    triggerOnPress: Boolean = false,
) {
    val primary = style == ChunkyStyle.Primary
    val face = if (primary) ChronoColors.Primary else ChronoColors.Background
    val ledge = if (primary) ChronoColors.PrimaryLedge else ChronoColors.Outline
    val content = if (primary) ChronoColors.Text else ChronoColors.Info

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val currentOnClick by rememberUpdatedState(onClick)

    val gesture = if (triggerOnPress) {
        Modifier
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    currentOnClick()
                }
            }
            .semantics(mergeDescendants = true) {
                role = Role.Button
                onClick { currentOnClick(); true }
            }
    } else {
        Modifier.combinedClickable(
            interactionSource = interaction,
            indication = null,
            role = Role.Button,
            onLongClick = onLongClick,
            onLongClickLabel = onLongClickLabel,
            onClick = onClick,
        )
    }

    Box(modifier.fillMaxWidth().then(gesture)) {
        // Rebord : même forme que la face, décalée de 4 dp vers le bas.
        Box(
            Modifier
                .matchParentSize()
                .padding(top = Depth)
                .background(ledge, Shape),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, if (pressed) Depth.roundToPx() else 0) }
                .padding(bottom = Depth)
                .heightIn(min = 56.dp)
                .background(face, Shape)
                .then(if (primary) Modifier else Modifier.border(2.dp, ChronoColors.Outline, Shape))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = if (primary) text.uppercase() else text,
                style = MaterialTheme.typography.labelLarge,
                color = content,
                textAlign = TextAlign.Center,
            )
        }
    }
}
