package fr.proms196.echronoplaks196.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.proms196.echronoplaks196.R
import fr.proms196.echronoplaks196.ui.theme.ChronoColors
import fr.proms196.echronoplaks196.ui.theme.fixedSize
import fr.proms196.echronoplaks196.ui.theme.timerDigits

/** Temps affiché « 8,41 s » à partir de centièmes. */
@Composable
fun timeText(centis: Long): String = stringResource(R.string.time_seconds, centis / 100, centis % 100)

/** Temps lu par TalkBack : « 8 virgule 41 secondes ». */
@Composable
fun timeA11y(centis: Long): String = stringResource(R.string.time_a11y, centis / 100, centis % 100)

/** Chiffres géants du chrono, sur une seule ligne : la taille diminue si le temps est trop long. */
@Composable
fun BigTime(text: String, color: Color, maxSize: Dp, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        modifier = modifier,
        style = timerDigits(maxSize).copy(color = color, textAlign = TextAlign.Center),
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = 24.sp, maxFontSize = fixedSize(maxSize)),
    )
}

/** Bouton retour 56 dp (chevron dessiné, sans dépendance d'icônes). */
@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.back)
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier
            .size(56.dp)
            .clip(shape)
            .border(2.dp, ChronoColors.Outline, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(20.dp)) {
            val stroke = 3.dp.toPx()
            val tip = Offset(size.width * 0.3f, size.height / 2)
            drawLine(ChronoColors.Text, Offset(size.width * 0.7f, 0f), tip, stroke, StrokeCap.Round)
            drawLine(ChronoColors.Text, tip, Offset(size.width * 0.7f, size.height), stroke, StrokeCap.Round)
        }
    }
}
