package fr.proms196.echronoplaks196.core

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
}
