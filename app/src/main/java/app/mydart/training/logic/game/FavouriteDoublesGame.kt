package app.mydart.training.logic.game

import kotlin.random.Random

/** Stand von C5: eigene Liste von Doppeln in fester Reihenfolge, je drei Darts pro Doppel. */
data class FavouriteDoublesState(
    val doubles: List<Int>,
    val index: Int = 0,
    val dartsThrown: Int = 0,
    val totalHits: Int = 0,
) {
    val finished: Boolean get() = index >= doubles.size
    val currentTarget: Int get() = doubles[index.coerceAtMost(doubles.lastIndex)]
}

/**
 * C5 Lieblingsdoppel: eine eigene Liste von Doppeln in fester Reihenfolge, je drei Darts pro
 * Doppel, gezählt werden Trefferzahl und Quote je Doppel (docs/TRAINING_GAMES.md, C5).
 *
 * Vorschlag: Die Liste kommt noch nicht aus dem Profil ([app.mydart.training.logic.PreferredDoubles]
 * speichert sie dort bereits für eine spätere Version), sondern aus einer festen Voreinstellung;
 * das Profil sortiert seine Liste außerdem aufsteigend, während diese Übung eine feste Reihenfolge
 * verlangt. Über [GameSettings.extras] (Schlüssel "doubles", kommagetrennt) lässt sich die Liste
 * schon jetzt überschreiben, siehe docs/architecture.md, "0.4.4 · Kategorie C".
 */
class FavouriteDoublesGame : TrainingGame<FavouriteDoublesState> {
    override val id: String = "C5"
    override val inputKind: InputKind = InputKind.HitCount
    override val resultUnit: String = UNIT_HITS

    override fun start(settings: GameSettings, random: Random): FavouriteDoublesState {
        val doubles = settings.extra(DOUBLES_KEY)
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.takeIf { it.isNotEmpty() }
            ?: DEFAULT_DOUBLES
        return FavouriteDoublesState(doubles = doubles)
    }

    override fun targets(state: FavouriteDoublesState): List<String> = listOf(state.currentTarget.toString())

    override fun dartsInNextVisit(state: FavouriteDoublesState): Int = if (state.finished) 0 else DARTS_PER_VISIT

    override fun apply(state: FavouriteDoublesState, input: VisitInput): GameStep<FavouriteDoublesState> {
        require(input is VisitInput.Hits) { "C5 erwartet eine Trefferzahl, nicht $input" }
        require(!state.finished) { "Die Übung ist bereits beendet" }
        require(input.count in 0..DARTS_PER_VISIT) { "Höchstens $DARTS_PER_VISIT Treffer möglich: ${input.count}" }

        val target = state.currentTarget
        val next = state.copy(
            index = state.index + 1,
            dartsThrown = state.dartsThrown + input.darts,
            totalHits = state.totalHits + input.count,
        )
        val visit = RecordedVisit(
            value = input.count,
            dartsThrown = input.darts,
            dartsCounted = input.darts,
            targets = target.toString(),
        )
        return GameStep(next, visit)
    }

    override fun isFinished(state: FavouriteDoublesState): Boolean = state.finished

    override fun progress(state: FavouriteDoublesState) = GameProgress(
        value = state.totalHits,
        dartsThrown = state.dartsThrown,
        plannedDarts = state.doubles.size * DARTS_PER_VISIT,
    )

    override fun resultValue(state: FavouriteDoublesState): Int = state.totalHits

    companion object {
        const val UNIT_HITS = "hits"
        const val DOUBLES_KEY = "doubles"
        private const val DARTS_PER_VISIT = 3

        /** Vorschlag: gängige Einsteiger-Doppel, bis das Profil seine eigene Liste liefert. */
        val DEFAULT_DOUBLES = listOf(20, 16, 8, 10, 4)
    }
}
