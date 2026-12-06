package fr.proms196.echronoplaks196.core

/** Origine d'un départ ou d'un arrêt du chrono. */
enum class Trigger {
    /** Détecteur : mouvement caméra (départ) ou impact sonore (arrêt). */
    AUTO,

    /** Bouton de secours ; le résultat porte alors la mention « manuel ». */
    MANUAL,
}

/** Règles de la partie. */
data class GameRules(val countdownNanos: Long = 10 * NANOS_PER_SECOND) {
    init {
        require(countdownNanos > 0) { "Le compte à rebours doit durer plus de 0 ns" }
    }
}

/** Résultat d'une partie terminée. */
data class GameResult(
    val elapsedNanos: Long,
    val start: Trigger,
    val stop: Trigger,
) {
    /** Temps officiel affiché, en centièmes arrondis au supérieur. */
    val centiseconds: Long get() = ElapsedTime.centisRoundedUp(elapsedNanos)

    /** Vrai si le départ ou l'arrêt a été donné à la main. */
    val isManual: Boolean get() = start == Trigger.MANUAL || stop == Trigger.MANUAL
}

/** États de la partie. Tous les horodatages sont dans la base de [MonotonicClock]. */
sealed interface GameState {
    data object Home : GameState

    data object Setup : GameState

    /** Compte à rebours en cours ; le GO est prévu à [goAtNanos]. */
    data class Countdown(val goAtNanos: Long) : GameState

    /** GO affiché : on attend le premier mouvement (ou le départ manuel). */
    data object Ready : GameState

    data class Running(val startNanos: Long, val start: Trigger) : GameState

    /**
     * Partie terminée. [previousBestCentis] est le record avant cette partie (null s'il n'y en avait pas).
     * Les résultats manuels comptent pour le record.
     */
    data class Finished(val result: GameResult, val previousBestCentis: Long?) : GameState {
        val isNewRecord: Boolean
            get() = previousBestCentis == null || result.centiseconds < previousBestCentis

        /** Gain en centièmes sur l'ancien record, ou null si pas de record battu. */
        val improvementCentis: Long?
            get() = if (previousBestCentis != null && isNewRecord) previousBestCentis - result.centiseconds else null
    }

    /** Mouvement détecté pendant le compte à rebours. */
    data object FalseStart : GameState
}

/** Événements qui font avancer la partie. Chaque horodatage vient de [MonotonicClock]. */
sealed interface GameEvent {
    data object StartSetup : GameEvent

    data class StartCountdown(val atNanos: Long) : GameEvent

    data object CancelCountdown : GameEvent

    data class CountdownFinished(val atNanos: Long) : GameEvent

    data class MovementDetected(val atNanos: Long) : GameEvent

    data class ManualStart(val atNanos: Long) : GameEvent

    data class ImpactDetected(val atNanos: Long) : GameEvent

    data class ManualStop(val atNanos: Long) : GameEvent

    /** Rejouer après un résultat ou un faux départ : retour à l'installation. */
    data object Replay : GameEvent

    data object GoHome : GameEvent
}

/** État courant et record de la session. */
data class GameSession(
    val state: GameState = GameState.Home,
    val bestCentis: Long? = null,
)
