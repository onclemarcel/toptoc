package fr.proms196.echronoplaks196.game

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/**
 * Retours sonores et haptiques de la partie. Règle de silence : aucun appel entre GO et l'arrêt du chrono.
 * Remplaçable par une version factice dans les tests.
 */
interface GameFeedback {
    /** Bip à chaque seconde du compte à rebours. */
    fun countdownTick(secondsLeft: Int)

    /** Son aigu + vibration au GO. */
    fun go()

    /** Fin de partie (fanfare provisoire). */
    fun result(isNewRecord: Boolean)

    /** Buzzer du faux départ. */
    fun falseStart()
}

/**
 * Version provisoire : bips du générateur de tons Android (les vrais sons arrivent en P6) et retour haptique
 * de la vue, qui ne demande aucune permission (CLAUDE.md : seules CAMERA et RECORD_AUDIO).
 */
class AndroidGameFeedback(private val view: View) : GameFeedback {

    // Certains appareils refusent de créer un ToneGenerator : on joue alors sans son.
    private val tones: ToneGenerator? = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 80) }.getOrNull()

    override fun countdownTick(secondsLeft: Int) {
        tones?.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
    }

    override fun go() {
        tones?.startTone(ToneGenerator.TONE_PROP_BEEP2, 300)
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }

    override fun result(isNewRecord: Boolean) {
        tones?.startTone(if (isNewRecord) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_PROMPT, 400)
        view.performHapticFeedback(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM
            else HapticFeedbackConstants.LONG_PRESS,
        )
    }

    override fun falseStart() {
        tones?.startTone(ToneGenerator.TONE_SUP_ERROR, 500)
        view.performHapticFeedback(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.REJECT
            else HapticFeedbackConstants.LONG_PRESS,
        )
    }

    fun release() {
        tones?.release()
    }
}

@Composable
fun rememberGameFeedback(): GameFeedback {
    val view = LocalView.current
    val feedback = remember(view) { AndroidGameFeedback(view) }
    DisposableEffect(feedback) { onDispose { feedback.release() } }
    return feedback
}
