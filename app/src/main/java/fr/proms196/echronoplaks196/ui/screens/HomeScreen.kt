package fr.proms196.echronoplaks196.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fr.proms196.echronoplaks196.R
import fr.proms196.echronoplaks196.ui.components.ChunkyButton
import fr.proms196.echronoplaks196.ui.components.GameScreen
import fr.proms196.echronoplaks196.ui.components.Mascot
import fr.proms196.echronoplaks196.ui.components.MascotMood
import fr.proms196.echronoplaks196.ui.components.Pill
import fr.proms196.echronoplaks196.ui.components.SpeechBubble
import fr.proms196.echronoplaks196.ui.components.timeA11y
import fr.proms196.echronoplaks196.ui.components.timeText
import fr.proms196.echronoplaks196.ui.theme.ChronoColors
import fr.proms196.echronoplaks196.ui.theme.ChronoTheme
import fr.proms196.echronoplaks196.ui.theme.fixedSize

@Composable
fun HomeScreen(bestCentis: Long?, onNewGame: () -> Unit) {
    GameScreen(
        paneTitle = stringResource(R.string.pane_home),
        buttons = { ChunkyButton(stringResource(R.string.home_new_game), onNewGame) },
    ) {
        HomeTitle()
        SpeechBubble(stringResource(R.string.home_bubble))
        Mascot(MascotMood.Idle, Modifier.size(width = 180.dp, height = 189.dp))
        if (bestCentis != null) RecordCard(bestCentis)
    }
}

/** Logo texte de l'édition (exempté d'agrandissement : nom de marque). */
@Composable
private fun HomeTitle() {
    val line1 = stringResource(R.string.home_title_line1)
    val line2 = stringResource(R.string.home_title_line2)
    val badge = stringResource(R.string.home_title_badge)
    val titleStyle = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = fixedSize(52.dp), lineHeight = fixedSize(56.dp))
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clearAndSetSemantics {
            heading()
            contentDescription = listOf(line1, line2, badge).filter { it.isNotEmpty() }.joinToString(" ")
        },
    ) {
        Text(line1, style = titleStyle, color = ChronoColors.Text)
        Text(line2, style = titleStyle, color = ChronoColors.TitleGreen)
        if (badge.isNotEmpty()) {
            Pill(badge, ChronoColors.Info, ChronoColors.OnDark, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun RecordCard(bestCentis: Long) {
    val label = stringResource(R.string.home_record)
    val spoken = timeA11y(bestCentis)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, ChronoColors.Outline, RoundedCornerShape(20.dp))
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .clearAndSetSemantics { contentDescription = "$label : $spoken" },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("🏆", style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.bodyLarge, color = ChronoColors.Text, modifier = Modifier.weight(1f))
        Text(
            timeText(bestCentis),
            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
            color = ChronoColors.Info,
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    ChronoTheme { HomeScreen(bestCentis = 892, onNewGame = {}) }
}
