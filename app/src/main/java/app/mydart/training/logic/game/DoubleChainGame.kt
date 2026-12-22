package app.mydart.training.logic.game

import app.mydart.training.logic.FinishRule
import app.mydart.training.logic.ScoreRules
import app.mydart.training.logic.VisitOutcome
import app.mydart.training.logic.X01Rules
import kotlin.random.Random

/** Stand von C9: Kette von Resten, der aktuelle Rest zählt wie bei A6 bis null herunter. */
data class DoubleChainState(
    val chain: List<Int>,
    val roundIndex: Int = 0,
    val rest: Int = chain.firstOrNull() ?: 0,
    val dartsThrown: Int = 0,
) {
    val finished: Boolean get() = roundIndex >= chain.size
}

/**
 * C9 Doppelketten: 15 Durchgänge mit sinkenden Resten, voreingestellt 40, 36, 32, 28, 24, 16
 * wiederholt (docs/TRAINING_GAMES.md, C9). Erfasst werden die tatsächlichen Treffer, der Rest wird
 * daraus neu berechnet (wie bei A10 oder D8, [InputKind.FieldPerDart]); Double Out gilt wie im
 * echten Leg. Ein Bust setzt nur die Aufnahme zurück, der Rest bleibt wie vor der Aufnahme
 * (Vorschlag der Spezifikation, bereits das Verhalten von [X01Rules.evaluateDarts]). Ein Durchgang
 * läuft über beliebig viele Aufnahmen, bis er mit einem Doppel beendet wird; danach beginnt der
 * nächste Rest der Kette.
 *
 * Vorschlag: Die Kette kommt aus [GameSettings.extras] (Schlüssel "chain", kommagetrennt), sonst
 * aus der Voreinstellung. Bleiben nach einem Finish noch Darts der Aufnahme übrig, sollen sie laut
 * Spezifikation separat auf Bull gezählt werden; das ist in dieser Version noch nicht gebaut –
 * überzählige Darts bitte als Fehlwurf eingeben (docs/architecture.md, "0.4.4 · Kategorie C").
 */
class DoubleChainGame : TrainingGame<DoubleChainState> {
    override val id: String = "C9"
    override val inputKind: InputKind = InputKind.FieldPerDart
    override val resultUnit: String = UNIT_DARTS
    override val lowerIsBetter: Boolean = true

    override fun start(settings: GameSettings, random: Random): DoubleChainState {
        val chain = settings.extra(CHAIN_KEY)
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.takeIf { it.isNotEmpty() }
            ?: defaultChain()
        return DoubleChainState(chain = chain, rest = chain.firstOrNull() ?: 0)
    }

    override fun targets(state: DoubleChainState): List<String> = emptyList()

    override fun dartsInNextVisit(state: DoubleChainState): Int =
        if (state.finished) 0 else ScoreRules.DARTS_PER_VISIT

    override fun apply(state: DoubleChainState, input: VisitInput): GameStep<DoubleChainState> {
        require(input is VisitInput.Fields) { "C9 erwartet Felder pro Dart, nicht $input" }
        require(!state.finished) { "Die Übung ist bereits beendet" }
        val thrown = input.values.filterNotNull()
        require(thrown.isNotEmpty()) { "Mindestens ein Dart wird erwartet" }

        val visit = X01Rules.evaluateDarts(state.rest, thrown, FinishRule.DoubleOut)
        val roundDone = visit.outcome == VisitOutcome.Checkout
        val nextRoundIndex = if (roundDone) state.roundIndex + 1 else state.roundIndex
        val usedDarts = visit.darts?.size ?: 0
        val next = state.copy(
            roundIndex = nextRoundIndex,
            rest = if (roundDone) state.chain.getOrNull(nextRoundIndex) ?: 0 else visit.restAfter,
            dartsThrown = state.dartsThrown + usedDarts,
        )
        val recordedVisit = RecordedVisit(
            value = visit.score,
            dartsThrown = usedDarts,
            dartsCounted = usedDarts,
            targets = state.rest.toString(),
            restBefore = visit.restBefore,
            restAfter = visit.restAfter,
            bust = visit.outcome == VisitOutcome.Bust,
            darts = (visit.darts ?: emptyList()).mapIndexed { index, dart ->
                RecordedDart(
                    position = index,
                    category = if (dart.isDouble) HitCategory.Hit else HitCategory.OtherMiss,
                    hitSegment = dart.segment,
                    hitMultiplier = dart.multiplier,
                )
            },
        )
        return GameStep(next, recordedVisit)
    }

    override fun isFinished(state: DoubleChainState): Boolean = state.finished

    override fun progress(state: DoubleChainState) = GameProgress(
        value = state.dartsThrown,
        dartsThrown = state.dartsThrown,
        rest = state.rest,
        extra = "Durchgang ${(state.roundIndex + 1).coerceAtMost(state.chain.size)} von ${state.chain.size}",
    )

    override fun resultValue(state: DoubleChainState): Int = state.dartsThrown

    companion object {
        const val UNIT_DARTS = "darts"
        const val CHAIN_KEY = "chain"
        const val ROUNDS = 15

        /** Vorschlag aus der Spezifikation, zyklisch auf 15 Durchgänge verlängert. */
        val DEFAULT_RESTS = listOf(40, 36, 32, 28, 24, 16)

        fun defaultChain(): List<Int> = List(ROUNDS) { DEFAULT_RESTS[it % DEFAULT_RESTS.size] }
    }
}
