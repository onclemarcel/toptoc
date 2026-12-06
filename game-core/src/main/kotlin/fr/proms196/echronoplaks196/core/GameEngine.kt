package fr.proms196.echronoplaks196.core

import fr.proms196.echronoplaks196.core.GameEvent.CancelCountdown
import fr.proms196.echronoplaks196.core.GameEvent.CountdownFinished
import fr.proms196.echronoplaks196.core.GameEvent.GoHome
import fr.proms196.echronoplaks196.core.GameEvent.ImpactDetected
import fr.proms196.echronoplaks196.core.GameEvent.ManualStart
import fr.proms196.echronoplaks196.core.GameEvent.ManualStop
import fr.proms196.echronoplaks196.core.GameEvent.MovementDetected
import fr.proms196.echronoplaks196.core.GameEvent.Replay
import fr.proms196.echronoplaks196.core.GameEvent.StartCountdown
import fr.proms196.echronoplaks196.core.GameEvent.StartSetup
import fr.proms196.echronoplaks196.core.GameState.Countdown
import fr.proms196.echronoplaks196.core.GameState.FalseStart
import fr.proms196.echronoplaks196.core.GameState.Finished
import fr.proms196.echronoplaks196.core.GameState.Home
import fr.proms196.echronoplaks196.core.GameState.Ready
import fr.proms196.echronoplaks196.core.GameState.Running
import fr.proms196.echronoplaks196.core.GameState.Setup

/**
 * Machine à états de la partie : fonction pure, sans horloge ni effet de bord.
 * Un événement qui n'a pas de sens dans l'état courant est ignoré (la session est renvoyée telle quelle).
 */
class GameEngine(private val rules: GameRules = GameRules()) {

    fun reduce(session: GameSession, event: GameEvent): GameSession {
        val state = session.state
        val next: GameState = when (event) {
            GoHome -> Home
            StartSetup -> if (state == Home) Setup else state
            Replay -> if (state is Finished || state == FalseStart) Setup else state
            is StartCountdown -> if (state == Setup) Countdown(event.atNanos + rules.countdownNanos) else state
            CancelCountdown -> if (state is Countdown) Setup else state
            is CountdownFinished ->
                if (state is Countdown && event.atNanos >= state.goAtNanos) Ready else state
            is MovementDetected -> when (state) {
                is Countdown -> FalseStart
                Ready -> Running(event.atNanos, Trigger.AUTO)
                else -> state
            }
            is ManualStart -> if (state == Ready) Running(event.atNanos, Trigger.MANUAL) else state
            is ImpactDetected -> return stop(session, event.atNanos, Trigger.AUTO)
            is ManualStop -> return stop(session, event.atNanos, Trigger.MANUAL)
        }
        return if (next === state) session else session.copy(state = next)
    }

    private fun stop(session: GameSession, atNanos: Long, trigger: Trigger): GameSession {
        val state = session.state
        if (state !is Running || atNanos < state.startNanos) return session
        val result = GameResult(ElapsedTime.nanosBetween(state.startNanos, atNanos), state.start, trigger)
        val best = session.bestCentis
        val newBest = if (best == null) result.centiseconds else minOf(best, result.centiseconds)
        return GameSession(state = Finished(result, previousBestCentis = best), bestCentis = newBest)
    }
}
