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
import fr.proms196.echronoplaks196.core.Trigger.AUTO
import fr.proms196.echronoplaks196.core.Trigger.MANUAL
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

class GameEngineTest {

    private val countdown = 3 * NANOS_PER_SECOND
    private val engine = GameEngine(GameRules(countdownNanos = countdown))

    private fun GameSession.then(vararg events: GameEvent): GameSession =
        events.fold(this) { session, event -> engine.reduce(session, event) }

    private fun readySession(best: Long? = null) =
        GameSession(bestCentis = best).then(StartSetup, StartCountdown(0), CountdownFinished(countdown))

    @Test
    fun `a new session starts on the home screen without record`() {
        assertEquals(GameSession(Home, null), GameSession())
    }

    @Test
    fun `default rules use a 10 second countdown`() {
        val session = GameEngine().reduce(GameSession(Setup), StartCountdown(5))
        assertEquals(Countdown(5 + 10 * NANOS_PER_SECOND), session.state)
    }

    @Test
    fun `full manual game goes from home to result`() {
        var session = GameSession()

        session = session.then(StartSetup)
        assertEquals(Setup, session.state)

        session = session.then(StartCountdown(atNanos = 1_000))
        assertEquals(Countdown(goAtNanos = 1_000 + countdown), session.state)

        session = session.then(CountdownFinished(atNanos = 1_000 + countdown))
        assertEquals(Ready, session.state)

        session = session.then(ManualStart(atNanos = 5 * NANOS_PER_SECOND))
        assertEquals(Running(5 * NANOS_PER_SECOND, MANUAL), session.state)

        session = session.then(ManualStop(atNanos = 13_410_000_000L))
        assertEquals(Finished(GameResult(8_410_000_000L, MANUAL, MANUAL), previousBestCentis = null), session.state)
        assertEquals(841L, session.bestCentis)
    }

    @Test
    fun `automatic game starts on movement and stops on impact`() {
        val session = readySession().then(MovementDetected(10L * NANOS_PER_SECOND), ImpactDetected(12L * NANOS_PER_SECOND))

        val result = (session.state as Finished).result
        assertEquals(GameResult(2 * NANOS_PER_SECOND, AUTO, AUTO), result)
    }

    @Test
    fun `countdown finished late still gives GO`() {
        val session = GameSession(Countdown(goAtNanos = 100)).then(CountdownFinished(atNanos = 150))
        assertEquals(Ready, session.state)
    }

    @Test
    fun `movement during countdown is a false start`() {
        val session = GameSession(Countdown(goAtNanos = 100)).then(MovementDetected(atNanos = 50))
        assertEquals(FalseStart, session.state)
    }

    @Test
    fun `cancelling the countdown goes back to setup`() {
        assertEquals(Setup, GameSession(Countdown(100)).then(CancelCountdown).state)
    }

    @Test
    fun `replay after a result or a false start goes back to setup and keeps the record`() {
        val finished = GameSession(Finished(GameResult(1L, MANUAL, MANUAL), null), bestCentis = 1)
        assertEquals(GameSession(Setup, 1), finished.then(Replay))
        assertEquals(GameSession(Setup, 1), GameSession(FalseStart, 1).then(Replay))
    }

    @Test
    fun `record keeps the best time of the session`() {
        val first = readySession().then(ManualStart(0), ManualStop(9 * NANOS_PER_SECOND))
        assertEquals(900L, first.bestCentis)

        val slower = readySession(first.bestCentis).then(ManualStart(0), ManualStop(10 * NANOS_PER_SECOND))
        assertEquals(Finished(GameResult(10 * NANOS_PER_SECOND, MANUAL, MANUAL), 900L), slower.state)
        assertEquals(900L, slower.bestCentis)

        val faster = readySession(slower.bestCentis).then(ManualStart(0), ManualStop(8 * NANOS_PER_SECOND))
        assertEquals(900L, (faster.state as Finished).previousBestCentis)
        assertEquals(800L, faster.bestCentis)
    }

    @ParameterizedTest(name = "GoHome depuis {0}")
    @MethodSource("allStates")
    fun `going home is always possible and keeps the record`(state: GameState) {
        assertEquals(GameSession(Home, 42), GameSession(state, 42).then(GoHome))
    }

    @ParameterizedTest(name = "{0} ignore {1}")
    @MethodSource("ignoredEvents")
    fun `events that make no sense in the current state are ignored`(state: GameState, event: GameEvent) {
        val session = GameSession(state, bestCentis = 42)
        assertSame(session, engine.reduce(session, event))
    }

    companion object {
        private val running = Running(startNanos = 1_000, start = MANUAL)
        private val finished = Finished(GameResult(1L, MANUAL, MANUAL), null)

        @JvmStatic
        fun allStates(): List<GameState> =
            listOf(Home, Setup, Countdown(100), Ready, running, finished, FalseStart)

        @JvmStatic
        fun ignoredEvents(): List<Arguments> {
            val stops = listOf(ImpactDetected(2_000), ManualStop(2_000))
            val starts = listOf(MovementDetected(2_000), ManualStart(2_000))
            val ignored: Map<GameState, List<GameEvent>> = mapOf(
                Home to listOf(StartCountdown(0), CancelCountdown, CountdownFinished(0), Replay) + starts + stops,
                Setup to listOf(StartSetup, CancelCountdown, CountdownFinished(0), Replay) + starts + stops,
                Countdown(100) to listOf(StartSetup, StartCountdown(0), CountdownFinished(99), ManualStart(50), Replay) + stops,
                Ready to listOf(StartSetup, StartCountdown(0), CancelCountdown, CountdownFinished(0), Replay) + stops,
                running to listOf(
                    StartSetup, StartCountdown(0), CancelCountdown, CountdownFinished(0), Replay,
                    ImpactDetected(999), ManualStop(999),
                ) + starts,
                finished to listOf(StartSetup, StartCountdown(0), CancelCountdown, CountdownFinished(0)) + starts + stops,
                FalseStart to listOf(StartSetup, StartCountdown(0), CancelCountdown, CountdownFinished(0)) + starts + stops,
            )
            return ignored.flatMap { (state, events) -> events.map { Arguments.of(state, it) } }
        }
    }
}
