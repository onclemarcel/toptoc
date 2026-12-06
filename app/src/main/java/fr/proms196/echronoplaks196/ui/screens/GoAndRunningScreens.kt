package fr.proms196.echronoplaks196.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.proms196.echronoplaks196.R
import fr.proms196.echronoplaks196.core.ElapsedTime
import fr.proms196.echronoplaks196.core.MonotonicClock
import fr.proms196.echronoplaks196.game.GameFeedback
import fr.proms196.echronoplaks196.ui.components.BigTime
import fr.proms196.echronoplaks196.ui.components.ChunkyButton
import fr.proms196.echronoplaks196.ui.components.GameScreen
import fr.proms196.echronoplaks196.ui.components.Mascot
import fr.proms196.echronoplaks196.ui.components.MascotMood
import fr.proms196.echronoplaks196.ui.components.timeText
import fr.proms196.echronoplaks196.ui.theme.ChronoColors
import fr.proms196.echronoplaks196.ui.theme.ChronoTheme
import fr.proms196.echronoplaks196.ui.theme.fixedSize

/** GO : son + vibration, puis départ (manuel en P1, au premier mouvement à partir de P3). */
@Composable
fun GoScreen(feedback: GameFeedback, onManualStart: () -> Unit) {
    LaunchedEffect(Unit) { feedback.go() }
    GoContent(onManualStart)
}

@Composable
private fun GoContent(onManualStart: () -> Unit) {
    val spoken = stringResource(R.string.go_title_a11y)
    GameScreen(
        paneTitle = stringResource(R.string.pane_go),
        buttons = {
            ChunkyButton(stringResource(R.string.go_manual_start), onManualStart, triggerOnPress = true)
        },
    ) {
        Text(
            stringResource(R.string.go_title),
            style = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = fixedSize(120.dp)),
            color = ChronoColors.TitleGreen,
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = spoken
                liveRegion = LiveRegionMode.Assertive
            },
        )
        Text(
            stringResource(R.string.go_hint_manual),
            style = MaterialTheme.typography.bodyLarge,
            color = ChronoColors.Text,
            textAlign = TextAlign.Center,
        )
        Mascot(MascotMood.Ring, Modifier.size(width = 200.dp, height = 210.dp))
    }
}

/**
 * Chrono en cours. Le temps affiché est recalculé à chaque image depuis l'horloge unique ; il ne sert
 * qu'à l'affichage (le résultat vient des horodatages des événements). Appui n'importe où = arrêt,
 * déclenché dès le contact du doigt. Aucun son ici (règle de silence).
 */
@Composable
fun RunningScreen(startNanos: Long, clock: MonotonicClock, onStop: () -> Unit) {
    var elapsedNanos by remember(startNanos) { mutableLongStateOf(0L) }
    LaunchedEffect(startNanos) {
        while (true) {
            withFrameNanos { }
            elapsedNanos = (clock.nowNanos() - startNanos).coerceAtLeast(0)
        }
    }
    RunningContent(ElapsedTime.centisTruncated(elapsedNanos), onStop)
}

@Composable
private fun RunningContent(centis: Long, onStop: () -> Unit) {
    val currentOnStop by rememberUpdatedState(onStop)
    val pane = stringResource(R.string.pane_running)
    val stopLabel = stringResource(R.string.running_stop_a11y)
    Box(
        Modifier
            .fillMaxSize()
            .background(ChronoColors.Background)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    currentOnStop()
                }
            }
            .semantics(mergeDescendants = true) {
                paneTitle = pane
                role = Role.Button
                contentDescription = stopLabel
                onClick { currentOnStop(); true }
            }
            .safeDrawingPadding()
            .padding(24.dp),
    ) {
        Column(
            Modifier.align(Alignment.Center).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BigTime(timeText(centis), ChronoColors.Info, maxSize = 96.dp, Modifier.fillMaxWidth())
            Text(
                stringResource(R.string.running_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = ChronoColors.Text,
                textAlign = TextAlign.Center,
            )
        }
        Mascot(MascotMood.Hold, Modifier.align(Alignment.BottomEnd).size(width = 100.dp, height = 105.dp))
    }
}

@Preview(showSystemUi = true)
@Composable
private fun GoPreview() {
    ChronoTheme { GoContent(onManualStart = {}) }
}

@Preview(showSystemUi = true)
@Composable
private fun RunningPreview() {
    ChronoTheme { RunningContent(centis = 412, onStop = {}) }
}
