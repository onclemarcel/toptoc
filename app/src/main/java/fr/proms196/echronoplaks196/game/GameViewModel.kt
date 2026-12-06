package fr.proms196.echronoplaks196.game

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.proms196.echronoplaks196.core.GameEngine
import fr.proms196.echronoplaks196.core.GameEvent
import fr.proms196.echronoplaks196.core.GameRules
import fr.proms196.echronoplaks196.core.GameSession
import fr.proms196.echronoplaks196.core.MonotonicClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Horloge unique de l'appli (règle 1 de CLAUDE.md) : base des horodatages caméra, micro et appuis. */
val ElapsedRealtimeClock = MonotonicClock { SystemClock.elapsedRealtimeNanos() }

/**
 * Tient la session de jeu et date chaque événement sur [clock] au moment où il est reçu.
 * Toute la logique est dans [GameEngine] (game-core).
 */
class GameViewModel(
    val clock: MonotonicClock,
    val rules: GameRules = GameRules(),
) : ViewModel() {

    private val engine = GameEngine(rules)
    private val _session = MutableStateFlow(GameSession())
    val session: StateFlow<GameSession> = _session.asStateFlow()

    /** Point d'entrée générique, utilisé aussi par les détecteurs (P2, P3). */
    fun send(event: GameEvent) {
        _session.update { engine.reduce(it, event) }
    }

    fun startSetup() = send(GameEvent.StartSetup)
    fun startCountdown() = send(GameEvent.StartCountdown(clock.nowNanos()))
    fun cancelCountdown() = send(GameEvent.CancelCountdown)
    fun countdownFinished() = send(GameEvent.CountdownFinished(clock.nowNanos()))
    fun manualStart() = send(GameEvent.ManualStart(clock.nowNanos()))
    fun manualStop() = send(GameEvent.ManualStop(clock.nowNanos()))
    fun replay() = send(GameEvent.Replay)
    fun goHome() = send(GameEvent.GoHome)

    companion object {
        fun factory(clock: MonotonicClock, rules: GameRules = GameRules()) = viewModelFactory {
            initializer { GameViewModel(clock, rules) }
        }
    }
}
