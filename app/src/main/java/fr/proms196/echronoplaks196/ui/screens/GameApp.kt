package fr.proms196.echronoplaks196.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.proms196.echronoplaks196.core.GameState
import fr.proms196.echronoplaks196.game.GameFeedback
import fr.proms196.echronoplaks196.game.GameViewModel

/**
 * Racine de l'appli : l'écran affiché découle de l'état de la partie (pas de bibliothèque de navigation
 * pour le parcours de jeu). Retour : annule le compte à rebours, sinon ramène à l'accueil.
 */
@Composable
fun GameApp(viewModel: GameViewModel, feedback: GameFeedback) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val state = session.state

    KeepScreenOn(enabled = state != GameState.Home)
    BackHandler(enabled = state != GameState.Home) {
        if (state is GameState.Countdown) viewModel.cancelCountdown() else viewModel.goHome()
    }

    when (state) {
        GameState.Home -> HomeScreen(bestCentis = session.bestCentis, onNewGame = viewModel::startSetup)
        GameState.Setup -> SetupScreen(onBack = viewModel::goHome, onStart = viewModel::startCountdown)
        is GameState.Countdown -> CountdownScreen(
            goAtNanos = state.goAtNanos,
            totalNanos = viewModel.rules.countdownNanos,
            clock = viewModel.clock,
            feedback = feedback,
            onFinished = viewModel::countdownFinished,
            onCancel = viewModel::cancelCountdown,
        )
        GameState.Ready -> GoScreen(feedback = feedback, onManualStart = viewModel::manualStart)
        is GameState.Running -> RunningScreen(
            startNanos = state.startNanos,
            clock = viewModel.clock,
            onStop = viewModel::manualStop,
        )
        is GameState.Finished -> ResultScreen(
            state = state,
            feedback = feedback,
            onReplay = viewModel::replay,
            onHome = viewModel::goHome,
        )
        GameState.FalseStart -> FalseStartScreen(
            feedback = feedback,
            onRetry = viewModel::replay,
            onHome = viewModel::goHome,
        )
    }
}

/** Écran maintenu allumé pendant la partie (le téléphone est posé, personne ne le touche). */
@Composable
private fun KeepScreenOn(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, enabled) {
        view.keepScreenOn = enabled
        onDispose { view.keepScreenOn = false }
    }
}
