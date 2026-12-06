package fr.proms196.echronoplaks196.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.proms196.echronoplaks196.R
import fr.proms196.echronoplaks196.ui.components.BackButton
import fr.proms196.echronoplaks196.ui.components.ChunkyButton
import fr.proms196.echronoplaks196.ui.components.GameScreen
import fr.proms196.echronoplaks196.ui.components.Mascot
import fr.proms196.echronoplaks196.ui.components.MascotMood
import fr.proms196.echronoplaks196.ui.components.Pill
import fr.proms196.echronoplaks196.ui.components.SpeechBubble
import fr.proms196.echronoplaks196.ui.theme.ChronoColors
import fr.proms196.echronoplaks196.ui.theme.ChronoTheme

/** Installation. En P1, pas encore de caméra : silhouette et cadre centre-bas dessinés. */
@Composable
fun SetupScreen(onBack: () -> Unit, onStart: () -> Unit) {
    GameScreen(
        paneTitle = stringResource(R.string.pane_setup),
        buttons = { ChunkyButton(stringResource(R.string.setup_start), onStart) },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackButton(onBack)
            Text(
                stringResource(R.string.setup_title),
                style = MaterialTheme.typography.headlineMedium,
                color = ChronoColors.Text,
                modifier = Modifier.semantics { heading() },
            )
        }
        CameraPlaceholder(Modifier.fillMaxWidth().aspectRatio(1f))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Mascot(MascotMood.Ok, Modifier.size(width = 100.dp, height = 105.dp))
            SpeechBubble(stringResource(R.string.setup_hint), Modifier.weight(1f))
        }
    }
}

@Composable
private fun CameraPlaceholder(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.setup_camera_a11y)
    Box(
        modifier
            .clip(RoundedCornerShape(28.dp))
            .background(ChronoColors.Dark)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Silhouette : tête et buste
            drawCircle(ChronoColors.DarkShape, radius = w * 0.17f, center = Offset(w / 2, h * 0.3f))
            drawRoundRect(
                ChronoColors.DarkShape,
                topLeft = Offset(w * 0.22f, h * 0.5f),
                size = Size(w * 0.56f, h * 0.6f),
                cornerRadius = CornerRadius(w * 0.28f),
            )
            // Cadre centre-bas où doivent rester les mains et l'objet
            drawRoundRect(
                ChronoColors.Primary,
                topLeft = Offset(w * 0.2f, h * 0.62f),
                size = Size(w * 0.6f, h * 0.3f),
                cornerRadius = CornerRadius(16.dp.toPx()),
                style = Stroke(
                    width = 4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12.dp.toPx(), 8.dp.toPx())),
                ),
            )
        }
        Pill(
            stringResource(R.string.setup_camera_chip),
            ChronoColors.DarkChip,
            ChronoColors.OnDark,
            Modifier.padding(16.dp),
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun SetupScreenPreview() {
    ChronoTheme { SetupScreen(onBack = {}, onStart = {}) }
}
