package fr.proms196.echronoplaks196

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.proms196.echronoplaks196.game.ElapsedRealtimeClock
import fr.proms196.echronoplaks196.game.GameViewModel
import fr.proms196.echronoplaks196.game.rememberGameFeedback
import fr.proms196.echronoplaks196.ui.screens.GameApp
import fr.proms196.echronoplaks196.ui.theme.ChronoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChronoTheme {
                val viewModel: GameViewModel = viewModel(factory = GameViewModel.factory(ElapsedRealtimeClock))
                GameApp(viewModel = viewModel, feedback = rememberGameFeedback())
            }
        }
    }
}
