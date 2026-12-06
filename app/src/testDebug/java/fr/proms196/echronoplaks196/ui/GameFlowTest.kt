package fr.proms196.echronoplaks196.ui

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.proms196.echronoplaks196.R
import fr.proms196.echronoplaks196.core.GameEvent
import fr.proms196.echronoplaks196.core.GameRules
import fr.proms196.echronoplaks196.core.GameState
import fr.proms196.echronoplaks196.core.MonotonicClock
import fr.proms196.echronoplaks196.core.NANOS_PER_SECOND
import fr.proms196.echronoplaks196.core.Trigger
import fr.proms196.echronoplaks196.game.GameFeedback
import fr.proms196.echronoplaks196.game.GameViewModel
import fr.proms196.echronoplaks196.ui.screens.GameApp
import fr.proms196.echronoplaks196.ui.theme.ChronoTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * Parcours complet sur la JVM (Robolectric). L'horloge du jeu suit l'horloge virtuelle du test :
 * le compte à rebours et le chrono avancent uniquement quand le test le décide.
 *
 * EX-06 : prêt puis GO signalés par l'image, le son et la vibration.
 * EX-09 : l'écran résultat propose « Rejouer » et « Accueil ».
 * EX-11 : départ et arrêt manuels.
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class GameFlowTest {

    @get:Rule
    val rule = createComposeRule()

    private val feedback = RecordingFeedback()
    private val clock = MonotonicClock { rule.mainClock.currentTime * 1_000_000 }
    private lateinit var viewModel: GameViewModel

    private fun text(@StringRes id: Int): String =
        ApplicationProvider.getApplicationContext<Context>().getString(id)

    private fun button(@StringRes id: Int) = rule.onNodeWithText(text(id).uppercase())

    @Before
    fun setUp() {
        viewModel = GameViewModel(clock, GameRules(countdownNanos = 10 * NANOS_PER_SECOND))
        rule.setContent { ChronoTheme { GameApp(viewModel, feedback) } }
    }

    private fun goToCountdown() {
        button(R.string.home_new_game).performClick()
        rule.onNodeWithText(text(R.string.setup_title)).assertIsDisplayed()
        button(R.string.setup_start).performClick()
        rule.onNodeWithText(text(R.string.countdown_title)).assertIsDisplayed()
    }

    private fun runCountdownToGo() {
        repeat(10) { rule.mainClock.advanceTimeBy(1_000) }
        rule.mainClock.advanceTimeBy(100)
        rule.onNodeWithContentDescription(text(R.string.go_title_a11y)).assertIsDisplayed()
    }

    /** Départ manuel, attente de [holdMillis], arrêt manuel par appui sur l'écran. */
    private fun playManually(holdMillis: Long) {
        // Le chrono redessine chaque image : on pilote l'horloge à la main pendant qu'il tourne.
        rule.mainClock.autoAdvance = false
        button(R.string.go_manual_start).performClick()
        rule.mainClock.advanceTimeByFrame()
        rule.onNodeWithContentDescription(text(R.string.running_stop_a11y)).assertIsDisplayed()
        rule.mainClock.advanceTimeBy(holdMillis)
        rule.onNodeWithContentDescription(text(R.string.running_stop_a11y)).performClick()
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.autoAdvance = true
        rule.onNodeWithText(text(R.string.result_replay).uppercase()).assertIsDisplayed()
    }

    private fun finished() = viewModel.session.value.state as GameState.Finished

    @Test
    fun manualGameGoesFromHomeToResultWithCountdownSignals() {
        goToCountdown()
        rule.onNodeWithContentDescription("10 secondes").assertIsDisplayed()
        rule.mainClock.advanceTimeBy(1_000)
        rule.onNodeWithContentDescription("9 secondes").assertIsDisplayed()

        repeat(9) { rule.mainClock.advanceTimeBy(1_000) }
        rule.mainClock.advanceTimeBy(100)

        // EX-06 : un bip par seconde, puis GO à l'image, au son et en vibration
        rule.onNodeWithContentDescription(text(R.string.go_title_a11y)).assertIsDisplayed()
        assertEquals((10 downTo 1).map { "tick:$it" } + "go", feedback.events)

        // EX-11 : départ et arrêt manuels
        playManually(holdMillis = 1_234)
        val result = finished().result
        assertTrue("temps mesuré : ${result.elapsedNanos} ns", result.elapsedNanos in 1_234_000_000L..1_400_000_000L)
        assertEquals(Trigger.MANUAL, result.start)
        assertEquals(Trigger.MANUAL, result.stop)

        // Règle de silence : rien entre GO et l'arrêt, puis le son du résultat
        assertEquals(listOf("go", "result:true"), feedback.events.takeLast(2))

        rule.onNodeWithText(text(R.string.result_new_record)).assertIsDisplayed()
        rule.onNodeWithText(text(R.string.result_manual)).assertIsDisplayed()
    }

    @Test
    fun resultOffersReplayAndHome() {
        goToCountdown()
        runCountdownToGo()
        playManually(holdMillis = 2_000)

        // EX-09 : Rejouer ramène à l'installation
        button(R.string.result_replay).performClick()
        rule.onNodeWithText(text(R.string.setup_title)).assertIsDisplayed()

        // Deuxième partie plus lente : pas de record
        button(R.string.setup_start).performClick()
        runCountdownToGo()
        playManually(holdMillis = 3_000)
        rule.onNodeWithText(text(R.string.result_new_record)).assertDoesNotExist()
        assertEquals(feedback.events.last(), "result:false")

        // EX-09 : Accueil, où le record de la session est affiché
        rule.onNodeWithText(text(R.string.home)).performClick()
        rule.onNodeWithText(text(R.string.home_new_game).uppercase()).assertIsDisplayed()
        rule.onNodeWithContentDescription(text(R.string.home_record), substring = true).assertIsDisplayed()
    }

    @Test
    fun longPressCancelsTheCountdown() {
        goToCountdown()
        rule.onNodeWithText(text(R.string.countdown_cancel)).performTouchInput { longClick() }
        rule.onNodeWithText(text(R.string.setup_title)).assertIsDisplayed()
        assertTrue("go" !in feedback.events)
    }

    @Test
    fun movementDuringCountdownShowsFalseStartThenRetry() {
        goToCountdown()
        rule.runOnIdle { viewModel.send(GameEvent.MovementDetected(clock.nowNanos())) }

        rule.onNodeWithText(text(R.string.false_start_title)).assertIsDisplayed()
        rule.onNodeWithText(text(R.string.false_start_card)).assertIsDisplayed()
        assertEquals("falseStart", feedback.events.last())

        button(R.string.false_start_retry).performClick()
        rule.onNodeWithText(text(R.string.setup_title)).assertIsDisplayed()
    }

    private class RecordingFeedback : GameFeedback {
        val events = mutableListOf<String>()
        override fun countdownTick(secondsLeft: Int) { events += "tick:$secondsLeft" }
        override fun go() { events += "go" }
        override fun result(isNewRecord: Boolean) { events += "result:$isNewRecord" }
        override fun falseStart() { events += "falseStart" }
    }
}
