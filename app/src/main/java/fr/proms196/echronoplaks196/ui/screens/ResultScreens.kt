package fr.proms196.echronoplaks196.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.proms196.echronoplaks196.R
import fr.proms196.echronoplaks196.core.GameResult
import fr.proms196.echronoplaks196.core.GameState
import fr.proms196.echronoplaks196.core.Trigger
import fr.proms196.echronoplaks196.game.GameFeedback
import fr.proms196.echronoplaks196.ui.components.BigTime
import fr.proms196.echronoplaks196.ui.components.ChunkyButton
import fr.proms196.echronoplaks196.ui.components.ChunkyStyle
import fr.proms196.echronoplaks196.ui.components.GameScreen
import fr.proms196.echronoplaks196.ui.components.Mascot
import fr.proms196.echronoplaks196.ui.components.MascotMood
import fr.proms196.echronoplaks196.ui.components.Pill
import fr.proms196.echronoplaks196.ui.components.timeA11y
import fr.proms196.echronoplaks196.ui.components.timeText
import fr.proms196.echronoplaks196.ui.theme.ChronoColors
import fr.proms196.echronoplaks196.ui.theme.ChronoTheme

/** Résultat. Le fond sombre tient la place de la photo de preuve (P5). */
@Composable
fun ResultScreen(state: GameState.Finished, feedback: GameFeedback, onReplay: () -> Unit, onHome: () -> Unit) {
    LaunchedEffect(state) { feedback.result(state.isNewRecord) }
    ResultContent(state, onReplay, onHome)
}

@Composable
private fun ResultContent(state: GameState.Finished, onReplay: () -> Unit, onHome: () -> Unit) {
    val centis = state.result.centiseconds
    val spokenTime = timeA11y(centis)
    GameScreen(
        paneTitle = stringResource(R.string.pane_result),
        background = ChronoColors.Dark,
        buttons = {
            ChunkyButton(stringResource(R.string.result_replay), onReplay)
            ChunkyButton(stringResource(R.string.home), onHome, style = ChunkyStyle.Secondary)
        },
    ) {
        Pill(stringResource(R.string.result_photo_placeholder), ChronoColors.DarkChip, ChronoColors.OnDark)
        if (state.isNewRecord) {
            Pill(
                stringResource(R.string.result_new_record),
                ChronoColors.Highlight,
                ChronoColors.Text,
                style = MaterialTheme.typography.labelLarge,
            )
        }
        BigTime(
            timeText(centis),
            ChronoColors.OnDark,
            maxSize = 110.dp,
            Modifier.fillMaxWidth().clearAndSetSemantics {
                contentDescription = spokenTime
                liveRegion = LiveRegionMode.Polite
            },
        )
        state.improvementCentis?.let {
            Pill(stringResource(R.string.result_improvement, timeText(it)), ChronoColors.DarkChip, ChronoColors.OnDark)
        }
        if (state.result.isManual) {
            Pill(stringResource(R.string.result_manual), ChronoColors.DarkChip, ChronoColors.OnDark)
        }
        Mascot(
            if (state.isNewRecord) MascotMood.Cheer else MascotMood.Ok,
            Modifier.size(width = 160.dp, height = 168.dp),
        )
    }
}

/** Faux départ : mouvement détecté pendant le compte à rebours (atteignable en jeu à partir de P3). */
@Composable
fun FalseStartScreen(feedback: GameFeedback, onRetry: () -> Unit, onHome: () -> Unit) {
    LaunchedEffect(Unit) { feedback.falseStart() }
    FalseStartContent(onRetry, onHome)
}

@Composable
private fun FalseStartContent(onRetry: () -> Unit, onHome: () -> Unit) {
    GameScreen(
        paneTitle = stringResource(R.string.pane_false_start),
        background = ChronoColors.FalseStartBackground,
        buttons = {
            ChunkyButton(stringResource(R.string.false_start_retry), onRetry)
            ChunkyButton(stringResource(R.string.home), onHome, style = ChunkyStyle.Secondary)
        },
    ) {
        Mascot(MascotMood.Referee, Modifier.size(width = 200.dp, height = 210.dp))
        Text(
            stringResource(R.string.false_start_title),
            style = MaterialTheme.typography.headlineLarge,
            color = ChronoColors.Text,
            modifier = Modifier.semantics { heading() },
        )
        Pill(
            stringResource(R.string.false_start_card),
            ChronoColors.Highlight,
            ChronoColors.Text,
            style = MaterialTheme.typography.labelLarge,
        )
        Text(
            stringResource(R.string.false_start_message),
            style = MaterialTheme.typography.bodyLarge,
            color = ChronoColors.Text,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun ResultRecordPreview() {
    ChronoTheme {
        ResultContent(
            GameState.Finished(GameResult(8_410_000_000L, Trigger.MANUAL, Trigger.MANUAL), previousBestCentis = 892),
            onReplay = {},
            onHome = {},
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun FalseStartPreview() {
    ChronoTheme { FalseStartContent(onRetry = {}, onHome = {}) }
}
