package fr.proms196.echronoplaks196.core

const val NANOS_PER_SECOND = 1_000_000_000L
private const val NANOS_PER_CENTISECOND = 10_000_000L

/** Calcul du temps mesuré : différence entre deux horodatages de la même [MonotonicClock]. */
object ElapsedTime {

    /**
     * Durée en nanosecondes entre [startNanos] (départ) et [stopNanos] (arrêt).
     *
     * @throws IllegalArgumentException si l'arrêt précède le départ.
     */
    fun nanosBetween(startNanos: Long, stopNanos: Long): Long {
        require(stopNanos >= startNanos) {
            "L'arrêt ($stopNanos ns) précède le départ ($startNanos ns)"
        }
        return stopNanos - startNanos
    }

    /**
     * Temps officiel en centièmes, arrondi au centième supérieur (règle de l'athlétisme) :
     * le temps affiché n'est jamais meilleur que le temps réel.
     */
    fun centisRoundedUp(nanos: Long): Long {
        require(nanos >= 0) { "Durée négative : $nanos ns" }
        return (nanos + NANOS_PER_CENTISECOND - 1) / NANOS_PER_CENTISECOND
    }

    /** Centièmes écoulés, tronqués : pour l'affichage en direct pendant que le chrono tourne. */
    fun centisTruncated(nanos: Long): Long {
        require(nanos >= 0) { "Durée négative : $nanos ns" }
        return nanos / NANOS_PER_CENTISECOND
    }
}
