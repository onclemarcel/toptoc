package fr.proms196.echronoplaks196.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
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
import fr.proms196.echronoplaks196.core.MonotonicClock
import fr.proms196.echronoplaks196.core.NANOS_PER_SECOND
import fr.proms196.echronoplaks196.game.GameFeedback
import fr.proms196.echronoplaks196.ui.components.ChunkyButton
import fr.proms196.echronoplaks196.ui.components.ChunkyStyle
import fr.proms196.echronoplaks196.ui.components.GameScreen
import fr.proms196.echronoplaks196.ui.components.Mascot
import fr.proms196.echronoplaks196.ui.components.MascotMood
import fr.proms196.echronoplaks196.ui.theme.ChronoColors
import fr.proms196.echronoplaks196.ui.theme.ChronoTheme
import fr.proms196.echronoplaks196.ui.theme.timerDigits
import kotlinx.coroutines.delay

/**
 * Compte à rebours jusqu'à [goAtNanos]. Les secondes affichées sont recalculées depuis l'horloge
 * (le GO ne dérive pas même si une image saute) ; le délai ne sert qu'à se réveiller.
 */
@Composable
fun CountdownScreen(
    goAtNanos: Long,
    totalNanos: Long,
    clock: MonotonicClock,
    feedback: GameFeedback,
    onFinished: () -> Unit,
    onCancel: () -> Unit,
) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    var secondsLeft by remember(goAtNanos) { mutableIntStateOf(secondsUntil(goAtNanos, clock)) }

    LaunchedEffect(goAtNanos) {
        while (true) {
            val remaining = goAtNanos - clock.nowNanos()
            if (remaining <= 0) {
                currentOnFinished()
                break
            }
            secondsLeft = ceilSeconds(remaining)
            val untilNextChange = remaining - (secondsLeft - 1) * NANOS_PER_SECOND
            delay((untilNextChange + 999_999) / 1_000_000)
        }
    }
    LaunchedEffect(secondsLeft) { feedback.countdownTick(secondsLeft) }

    CountdownContent(
        secondsLeft = secondsLeft,
        totalSeconds = ceilSeconds(totalNanos),
        onCancel = onCancel,
    )
}

private fun ceilSeconds(nanos: Long): Int = ((nanos + NANOS_PER_SECOND - 1) / NANOS_PER_SECOND).toInt()

private fun secondsUntil(goAtNanos: Long, clock: MonotonicClock): Int =
    ceilSeconds((goAtNanos - clock.nowNanos()).coerceAtLeast(0))

@Composable
private fun CountdownContent(secondsLeft: Int, totalSeconds: Int, onCancel: () -> Unit) {
    GameScreen(
        paneTitle = stringResource(R.string.pane_countdown),
        buttons = {
            ChunkyButton(
                text = stringResource(R.string.countdown_cancel),
                onClick = {},
                style = ChunkyStyle.Secondary,
                onLongClick = onCancel,
                onLongClickLabel = stringResource(R.string.countdown_cancel_a11y),
            )
        },
    ) {
        Text(
            stringResource(R.string.countdown_title),
            style = MaterialTheme.typography.headlineLarge,
            color = ChronoColors.Text,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(R.string.countdown_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = ChronoColors.Text,
            textAlign = TextAlign.Center,
        )
        CountdownRing(secondsLeft, totalSeconds, Modifier.size(240.dp))
        Mascot(MascotMood.Stamp, Modifier.size(width = 140.dp, height = 147.dp))
    }
}

@Composable
private fun CountdownRing(secondsLeft: Int, totalSeconds: Int, modifier: Modifier = Modifier) {
    val spoken = pluralStringResource(R.plurals.countdown_seconds_a11y, secondsLeft, secondsLeft)
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 20.dp.toPx()
            val inset = stroke / 2
            val arcSize = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            drawArc(ChronoColors.Outline, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
            drawArc(
                ChronoColors.Illustration,
                startAngle = -90f,
                sweepAngle = 360f * secondsLeft / totalSeconds.coerceAtLeast(1),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Text(
            text = secondsLeft.toString(),
            style = timerDigits(110.dp),
            color = ChronoColors.Info,
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = spoken
                liveRegion = LiveRegionMode.Polite
            },
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun CountdownPreview() {
    ChronoTheme { CountdownContent(secondsLeft = 7, totalSeconds = 10, onCancel = {}) }
}
