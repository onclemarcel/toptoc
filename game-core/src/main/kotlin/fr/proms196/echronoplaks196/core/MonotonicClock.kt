package fr.proms196.echronoplaks196.core

/**
 * Horloge unique du jeu, en nanosecondes, monotone.
 *
 * Sur Android, l'implémentation est `SystemClock::elapsedRealtimeNanos` ; les horodatages caméra
 * et micro doivent être exprimés dans la même base. Les tests injectent une horloge factice.
 */
fun interface MonotonicClock {
    fun nowNanos(): Long
}
