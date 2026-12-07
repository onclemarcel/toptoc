package fr.proms196.echronoplaks196.game

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Retours sonores et vibrants de la partie. Règle de silence : aucun appel entre GO et l'arrêt du chrono,
 * et le son comme la vibration du GO doivent être finis avant que le micro écoute.
 * Remplaçable par une version factice dans les tests.
 */
interface GameFeedback {
    /** Bip à chaque seconde du compte à rebours. */
    fun countdownTick(secondsLeft: Int)

    /** Son aigu + vibration longue au GO. */
    fun go()

    /** Fin de partie (fanfare provisoire) + vibration courte. */
    fun result(isNewRecord: Boolean)

    /** Buzzer + double vibration du faux départ. */
    fun falseStart()
}

/**
 * Version provisoire : bips du générateur de tons Android (les vrais sons arrivent en P6) et vibreur
 * (permission normale VIBRATE, sans demande à l'utilisateur).
 */
class AndroidGameFeedback(context: Context) : GameFeedback {

    // Certains appareils refusent de créer un ToneGenerator : on joue alors sans son.
    private val tones: ToneGenerator? = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 80) }.getOrNull()

    private val vibrator: Vibrator? = (
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Vibrator::class.java)
        }
        )?.takeIf { it.hasVibrator() }

    override fun countdownTick(secondsLeft: Int) {
        tones?.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
    }

    override fun go() {
        tones?.startTone(ToneGenerator.TONE_PROP_BEEP2, GO_DURATION_MS)
        vibrate(VibrationEffect.createOneShot(GO_DURATION_MS.toLong(), VibrationEffect.DEFAULT_AMPLITUDE))
    }

    override fun result(isNewRecord: Boolean) {
        tones?.startTone(if (isNewRecord) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_PROMPT, 400)
        vibrate(VibrationEffect.createOneShot(150, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    override fun falseStart() {
        tones?.startTone(ToneGenerator.TONE_SUP_ERROR, 500)
        vibrate(VibrationEffect.createWaveform(longArrayOf(0, 180, 120, 180), -1))
    }

    private fun vibrate(effect: VibrationEffect) {
        vibrator?.vibrate(effect)
    }

    fun release() {
        tones?.release()
        vibrator?.cancel()
    }

    companion object {
        /** Durée du son et de la vibration du GO ; le micro ne devra écouter qu'après (P2). */
        const val GO_DURATION_MS = 400
    }
}

@Composable
fun rememberGameFeedback(): GameFeedback {
    val context = LocalContext.current
    val feedback = remember(context) { AndroidGameFeedback(context) }
    DisposableEffect(feedback) { onDispose { feedback.release() } }
    return feedback
}
