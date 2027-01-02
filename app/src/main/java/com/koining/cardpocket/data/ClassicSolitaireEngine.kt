package com.koining.cardpocket.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.random.Random

/**
 * Pure Kotlin engine for the standalone Classic Klondike Solitaire mode
 * (7 tableau columns, stock/waste draw-1 or draw-3, 4 suit A→K foundations,
 * undo support, smart hints, auto-complete, and persistent stats).
 */
object ClassicSolitaireEngine {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val foundationSuits: List<SolitaireRoguelikeEngine.Suit> = listOf(
        SolitaireRoguelikeEngine.Suit.SPADES,
        SolitaireRoguelikeEngine.Suit.HEARTS,
        SolitaireRoguelikeEngine.Suit.DIAMONDS,
        SolitaireRoguelikeEngine.Suit.CLUBS
    )

    @Serializable
    data class Selection(
        val fromWaste: Boolean = false,
        val fromFoundation: Int = -1,
        val colIndex: Int = -1,
        val startRow: Int = -1
    )

    @Serializable
    data class Hint(
        val selection: Selection? = null,
        val toFoundation: Int = -1,
        val toTableau: Int = -1,
        val drawStock: Boolean = false,
        val message: String
    )

    @Serializable
    data class State(
        val tableau: List<List<SolitaireRoguelikeEngine.Card>> = List(7) { emptyList() },
        val stock: List<SolitaireRoguelikeEngine.Card> = emptyList(),
        val waste: List<SolitaireRoguelikeEngine.Card> = emptyList(),
        val foundations: List<List<SolitaireRoguelikeEngine.Card>> = List(4) { emptyList() },
        val drawCount: Int = 1,
        val moves: Int = 0,
        val score: Int = 0,
        val elapsedSec: Int = 0,
        val won: Boolean = false,
        val recycleCount: Int = 0
    ) {
        val foundationCount: Int get() = foundations.sumOf { it.size }
    }

    @Serializable
    data class Stats(
        val gamesPlayed: Int = 0,
        val wins: Int = 0,
        val bestTimeSec: Int = 0,
        val fewestMoves: Int = 0,
        val currentStreak: Int = 0,
        val bestStreak: Int = 0,
        val draw3Wins: Int = 0
    )

    fun newGame(
        drawCount: Int = 1,
        random: Random = Random.Default
    ): State {
        val clampedDraw = if (drawCount == 3) 3 else 1
        var nextId = 1
        val deck = mutableListOf<SolitaireRoguelikeEngine.Card>()
        for (suit in SolitaireRoguelikeEngine.Suit.entries) {
            for (rank in 1..13) {
                deck.add(
                    SolitaireRoguelikeEngine.Card(
                        id = nextId++,
                        rank = rank,
                        suit = suit,
                        faceUp = false
                    )
                )
            }
        }
        deck.shuffle(random)

        var cursor = 0
        val tableau = List(7) { col ->
            val count = col + 1
            List(count) { row ->
                val card = deck[cursor++]
                card.copy(faceUp = row == count - 1)
            }
        }
        val stock = deck.subList(cursor, deck.size).map { it.copy(faceUp = false) }
        return State(
            tableau = tableau,
            stock = stock,
            waste = emptyList(),
            foundations = List(4) { emptyList() },
            drawCount = clampedDraw,
            moves = 0,
            score = 0,
            elapsedSec = 0,
            won = false
        )
    }

    fun canMoveToTableau(
        card: SolitaireRoguelikeEngine.Card,
        destTop: SolitaireRoguelikeEngine.Card?
    ): Boolean {
        if (destTop == null) return card.rank == 13
        return destTop.faceUp &&
            card.isRed != destTop.isRed &&
            card.rank == destTop.rank - 1
    }

    fun isMovableStack(
        column: List<SolitaireRoguelikeEngine.Card>,
        startRow: Int
    ): Boolean {
        if (startRow !in column.indices || !column[startRow].faceUp) return false
        for (i in startRow until column.lastIndex) {
            if (!canMoveToTableau(column[i + 1], column[i])) return false
        }
        return true
    }

    fun canMoveToFoundation(
        card: SolitaireRoguelikeEngine.Card,
        foundationIndex: Int,
        foundations: List<List<SolitaireRoguelikeEngine.Card>>
    ): Boolean {
        if (foundationIndex !in 0..3) return false
        val expectedSuit = foundationSuits[foundationIndex]
        if (card.suit != expectedSuit) return false
        val pile = foundations[foundationIndex]
        return if (pile.isEmpty()) card.rank == 1 else card.rank == pile.last().rank + 1
    }

    fun draw(state: State, waiveRecyclePenalty: Boolean = false): State {
        if (state.won) return state
        return if (state.stock.isNotEmpty()) {
            val takeCount = minOf(state.drawCount, state.stock.size)
            val drawn = state.stock.takeLast(takeCount).reversed().map { it.copy(faceUp = true) }
            state.copy(
                stock = state.stock.dropLast(takeCount),
                waste = state.waste + drawn,
                moves = state.moves + 1
            )
        } else if (state.waste.isNotEmpty()) {
            val nextRecycle = state.recycleCount + 1
            val recyclePenalty = if (waiveRecyclePenalty) {
                0
            } else if (state.drawCount <= 1) {
                100
            } else if (nextRecycle >= 4) {
                20
            } else {
                0
            }
            state.copy(
                stock = state.waste.reversed().map { it.copy(faceUp = false) },
                waste = emptyList(),
                moves = state.moves + 1,
                score = (state.score - recyclePenalty).coerceAtLeast(0),
                recycleCount = nextRecycle
            )
        } else {
            state
        }
    }

    private fun revealTopIfNeeded(
        col: MutableList<SolitaireRoguelikeEngine.Card>
    ): Boolean {
        if (col.isNotEmpty() && !col.last().faceUp) {
            col[col.lastIndex] = col.last().copy(faceUp = true)
            return true
        }
        return false
    }

    fun moveToFoundation(
        state: State,
        selection: Selection,
        targetFoundation: Int
    ): State? {
        if (state.won || targetFoundation !in 0..3) return null
        val card: SolitaireRoguelikeEngine.Card
        var nextWaste = state.waste
        val nextTableau = state.tableau.map { it.toMutableList() }
        var scoreGain = 10

        when {
            selection.fromWaste -> {
                card = state.waste.lastOrNull() ?: return null
                if (!canMoveToFoundation(card, targetFoundation, state.foundations)) return null
                nextWaste = state.waste.dropLast(1)
            }
            selection.colIndex in state.tableau.indices -> {
                val col = nextTableau[selection.colIndex]
                if (selection.startRow != col.lastIndex || col.isEmpty()) return null
                card = col.last()
                if (!card.faceUp || !canMoveToFoundation(card, targetFoundation, state.foundations)) return null
                col.removeAt(col.lastIndex)
                if (revealTopIfNeeded(col)) scoreGain += 5
            }
            else -> return null
        }

        val nextFoundations = state.foundations.map { it.toMutableList() }
        nextFoundations[targetFoundation].add(card.copy(faceUp = true))
        val won = nextFoundations.sumOf { it.size } == 52
        return state.copy(
            tableau = nextTableau,
            waste = nextWaste,
            foundations = nextFoundations,
            moves = state.moves + 1,
            score = state.score + scoreGain + (if (won) 100 else 0),
            won = won
        )
    }

    fun moveToTableau(
        state: State,
        selection: Selection,
        targetCol: Int
    ): State? {
        if (state.won || targetCol !in state.tableau.indices) return null
        val nextTableau = state.tableau.map { it.toMutableList() }
        val nextFoundations = state.foundations.map { it.toMutableList() }
        var nextWaste = state.waste
        val dest = nextTableau[targetCol]
        val destTop = dest.lastOrNull()
        var scoreGain = 0

        when {
            selection.fromWaste -> {
                val card = state.waste.lastOrNull() ?: return null
                if (!canMoveToTableau(card, destTop)) return null
                nextWaste = state.waste.dropLast(1)
                dest.add(card.copy(faceUp = true))
                scoreGain = 5
            }
            selection.fromFoundation in 0..3 -> {
                val pile = nextFoundations[selection.fromFoundation]
                val card = pile.lastOrNull() ?: return null
                if (!canMoveToTableau(card, destTop)) return null
                pile.removeAt(pile.lastIndex)
                dest.add(card.copy(faceUp = true))
                scoreGain = -15
            }
            selection.colIndex in state.tableau.indices -> {
                if (selection.colIndex == targetCol) return null
                val src = nextTableau[selection.colIndex]
                if (!isMovableStack(src, selection.startRow)) return null
                val moving = src.subList(selection.startRow, src.size).toList()
                if (!canMoveToTableau(moving.first(), destTop)) return null
                repeat(moving.size) { src.removeAt(src.lastIndex) }
                dest.addAll(moving)
                if (revealTopIfNeeded(src)) scoreGain += 5
            }
            else -> return null
        }

        return state.copy(
            tableau = nextTableau,
            waste = nextWaste,
            foundations = nextFoundations,
            moves = state.moves + 1,
            score = (state.score + scoreGain).coerceAtLeast(0)
        )
    }

    /**
     * Smart single-tap move: prefers moving a single top card to its Foundation pile,
     * otherwise moves onto the first matching non-empty Tableau column (or empty column for K).
     */
    fun autoMoveSelection(state: State, selection: Selection): State? {
        if (state.won) return null
        val card = when {
            selection.fromWaste -> state.waste.lastOrNull()
            selection.fromFoundation in 0..3 -> state.foundations[selection.fromFoundation].lastOrNull()
            selection.colIndex in state.tableau.indices -> {
                val col = state.tableau[selection.colIndex]
                if (isMovableStack(col, selection.startRow)) col[selection.startRow] else null
            }
            else -> null
        } ?: return null

        val isSingleTop = selection.fromWaste ||
            (selection.colIndex in state.tableau.indices && selection.startRow == state.tableau[selection.colIndex].lastIndex)
        if (isSingleTop) {
            for (f in 0..3) {
                if (canMoveToFoundation(card, f, state.foundations)) {
                    moveToFoundation(state, selection, f)?.let { return it }
                }
            }
        }

        val nonEmptyTargets = state.tableau.indices.filter {
            it != selection.colIndex && state.tableau[it].isNotEmpty()
        }
        for (dst in nonEmptyTargets) {
            if (canMoveToTableau(card, state.tableau[dst].lastOrNull())) {
                moveToTableau(state, selection, dst)?.let { return it }
            }
        }

        // Only move K into an empty column if it isn't already sitting alone at the base of a column
        val alreadyAtEmptyBase = selection.colIndex in state.tableau.indices && selection.startRow == 0
        if (!alreadyAtEmptyBase) {
            for (dst in state.tableau.indices) {
                if (dst != selection.colIndex && state.tableau[dst].isEmpty() && canMoveToTableau(card, null)) {
                    moveToTableau(state, selection, dst)?.let { return it }
                }
            }
        }
        return null
    }

    private fun cardLabel(card: SolitaireRoguelikeEngine.Card): String =
        "${card.suit.symbol}${card.rankLabel}"

    fun findHint(state: State): Hint? {
        if (state.won) return null
        // 1. Tableau top card -> Foundation
        for (c in state.tableau.indices) {
            val col = state.tableau[c]
            val top = col.lastOrNull() ?: continue
            if (!top.faceUp) continue
            for (f in 0..3) {
                if (canMoveToFoundation(top, f, state.foundations)) {
                    return Hint(
                        selection = Selection(colIndex = c, startRow = col.lastIndex),
                        toFoundation = f,
                        message = "可将第 ${c + 1} 列 ${cardLabel(top)} 收至基础堆 ${foundationSuits[f].symbol}"
                    )
                }
            }
        }
        // 2. Waste top -> Foundation
        state.waste.lastOrNull()?.let { w ->
            for (f in 0..3) {
                if (canMoveToFoundation(w, f, state.foundations)) {
                    return Hint(
                        selection = Selection(fromWaste = true),
                        toFoundation = f,
                        message = "可将翻牌区 ${cardLabel(w)} 收至基础堆 ${foundationSuits[f].symbol}"
                    )
                }
            }
        }
        // 3. Tableau stack -> Tableau (prioritize revealing face-down cards)
        for (c in state.tableau.indices) {
            val col = state.tableau[c]
            for (r in col.indices) {
                if (!col[r].faceUp || !isMovableStack(col, r)) continue
                val card = col[r]
                val revealsHidden = r > 0 && !col[r - 1].faceUp
                val isBaseKing = r == 0 && card.rank == 13
                if (!revealsHidden && isBaseKing) continue
                for (dst in state.tableau.indices) {
                    if (dst == c) continue
                    val dstTop = state.tableau[dst].lastOrNull()
                    if (dstTop == null && r == 0) continue
                    val exposesFoundationMove = r > 0 && col[r - 1].faceUp &&
                        (0..3).any { f -> canMoveToFoundation(col[r - 1], f, state.foundations) }
                    if (!revealsHidden && !exposesFoundationMove && dstTop != null && r > 0 &&
                        col[r - 1].rank == dstTop.rank && col[r - 1].isRed == dstTop.isRed
                    ) continue
                    if (canMoveToTableau(card, dstTop) && (revealsHidden || dstTop != null)) {
                        return Hint(
                            selection = Selection(colIndex = c, startRow = r),
                            toTableau = dst,
                            message = "可将第 ${c + 1} 列 ${cardLabel(card)} 移至第 ${dst + 1} 列"
                        )
                    }
                }
            }
        }
        // 4. Waste -> Tableau
        state.waste.lastOrNull()?.let { w ->
            for (dst in state.tableau.indices) {
                if (canMoveToTableau(w, state.tableau[dst].lastOrNull())) {
                    return Hint(
                        selection = Selection(fromWaste = true),
                        toTableau = dst,
                        message = "可将翻牌区 ${cardLabel(w)} 移至第 ${dst + 1} 列"
                    )
                }
            }
        }
        // 5. Draw stock or recycle
        if (state.stock.isNotEmpty() || state.waste.isNotEmpty()) {
            return Hint(
                drawStock = true,
                message = if (state.stock.isNotEmpty()) "点击左上牌库抽牌" else "点击左上牌库回收废牌"
            )
        }
        return null
    }

    fun hasAnyValidMove(state: State): Boolean {
        if (state.won) return true
        // 1. Tableau top -> Foundation
        for (c in state.tableau.indices) {
            val top = state.tableau[c].lastOrNull() ?: continue
            if (!top.faceUp) continue
            for (f in 0..3) {
                if (canMoveToFoundation(top, f, state.foundations)) return true
            }
        }
        // 2. Meaningful Tableau -> Tableau (reveals face-down or stacks onto non-empty column)
        for (c in state.tableau.indices) {
            val col = state.tableau[c]
            for (r in col.indices) {
                if (!col[r].faceUp || !isMovableStack(col, r)) continue
                val card = col[r]
                val revealsHidden = r > 0 && !col[r - 1].faceUp
                val isBaseKing = r == 0 && card.rank == 13
                if (!revealsHidden && isBaseKing) continue
                for (dst in state.tableau.indices) {
                    if (dst == c) continue
                    val dstTop = state.tableau[dst].lastOrNull()
                    if (dstTop == null && r == 0) continue
                    val exposesFoundationMove = r > 0 && col[r - 1].faceUp &&
                        (0..3).any { f -> canMoveToFoundation(col[r - 1], f, state.foundations) }
                    if (!revealsHidden && !exposesFoundationMove && dstTop != null && r > 0 &&
                        col[r - 1].rank == dstTop.rank && col[r - 1].isRed == dstTop.isRed
                    ) continue
                    if (canMoveToTableau(card, dstTop) && (revealsHidden || dstTop != null)) {
                        return true
                    }
                }
            }
        }
        // 3. Any reachable waste top card across stock/waste cycling (respecting drawCount)
        val reachableWasteTops = LinkedHashSet<SolitaireRoguelikeEngine.Card>()
        state.waste.lastOrNull()?.let { reachableWasteTops.add(it) }
        if (state.stock.isNotEmpty() || state.waste.isNotEmpty()) {
            if (state.drawCount <= 1) {
                reachableWasteTops.addAll(state.stock)
                reachableWasteTops.addAll(state.waste)
            } else {
                var simStock = state.stock
                var simWaste = state.waste
                val seen = HashSet<Pair<Int, Int>>()
                var steps = 0
                while (steps < 60) {
                    val key = simStock.size to (simWaste.lastOrNull()?.id ?: -1)
                    if (!seen.add(key)) break
                    if (simStock.isNotEmpty()) {
                        val take = minOf(state.drawCount, simStock.size)
                        val drawn = simStock.takeLast(take).reversed().map { it.copy(faceUp = true) }
                        simStock = simStock.dropLast(take)
                        simWaste = simWaste + drawn
                        simWaste.lastOrNull()?.let { reachableWasteTops.add(it) }
                    } else if (simWaste.isNotEmpty()) {
                        simStock = simWaste.reversed().map { it.copy(faceUp = false) }
                        simWaste = emptyList()
                    } else {
                        break
                    }
                    steps++
                }
            }
        }
        for (card in reachableWasteTops) {
            for (f in 0..3) {
                if (canMoveToFoundation(card, f, state.foundations)) return true
            }
            for (dst in state.tableau.indices) {
                if (canMoveToTableau(card, state.tableau[dst].lastOrNull())) return true
            }
        }
        // 4. Foundation top -> Tableau bridge move (if it enables another tableau/waste card to stack onto it)
        for (f in 0..3) {
            val fTop = state.foundations[f].lastOrNull() ?: continue
            if (fTop.rank <= 2) continue
            for (dst in state.tableau.indices) {
                if (!canMoveToTableau(fTop, state.tableau[dst].lastOrNull())) continue
                val unlocksTableau = state.tableau.indices.any { src ->
                    src != dst && state.tableau[src].any { c -> c.faceUp && canMoveToTableau(c, fTop) }
                }
                val unlocksWaste = reachableWasteTops.any { w -> canMoveToTableau(w, fTop) }
                if (unlocksTableau || unlocksWaste) return true
            }
        }
        return false
    }

    fun isAutoCompletable(state: State): Boolean {
        if (state.won) return false
        if (!state.tableau.flatten().all { it.faceUp }) return false
        return if (state.drawCount <= 1) {
            true
        } else {
            state.stock.isEmpty() && state.waste.size <= 1
        }
    }

    fun autoCompleteStep(state: State): State? {
        if (!isAutoCompletable(state)) return null
        // Move lowest-rank eligible top card (from waste or tableau) to its foundation
        var bestFromWaste = false
        var bestCol = -1
        var bestFoundation = -1
        var bestRank = 99
        state.waste.lastOrNull()?.let { wasteTop ->
            for (f in 0..3) {
                if (canMoveToFoundation(wasteTop, f, state.foundations) && wasteTop.rank < bestRank) {
                    bestRank = wasteTop.rank
                    bestFromWaste = true
                    bestCol = -1
                    bestFoundation = f
                }
            }
        }
        for (c in state.tableau.indices) {
            val top = state.tableau[c].lastOrNull() ?: continue
            for (f in 0..3) {
                if (canMoveToFoundation(top, f, state.foundations) && top.rank < bestRank) {
                    bestRank = top.rank
                    bestFromWaste = false
                    bestCol = c
                    bestFoundation = f
                }
            }
        }
        if (bestFoundation == -1) {
            // In Draw-1 mode, every stock/waste card is reachable; draw/recycle if an eligible card waits there
            if (state.drawCount <= 1 && (state.stock.isNotEmpty() || state.waste.size > 1)) {
                val hasEligibleHidden = (state.stock + state.waste.dropLast(1)).any { card ->
                    (0..3).any { f -> canMoveToFoundation(card, f, state.foundations) }
                }
                if (hasEligibleHidden) return draw(state, waiveRecyclePenalty = true)
            }
            return null
        }
        return if (bestFromWaste) {
            moveToFoundation(state, Selection(fromWaste = true), bestFoundation)
        } else {
            val row = state.tableau[bestCol].lastIndex
            moveToFoundation(state, Selection(colIndex = bestCol, startRow = row), bestFoundation)
        }
    }

    fun recordWin(stats: Stats, state: State): Stats {
        val nextStreak = stats.currentStreak + 1
        val nextBestTime = when {
            state.elapsedSec <= 0 -> stats.bestTimeSec
            stats.bestTimeSec <= 0 -> state.elapsedSec
            else -> minOf(stats.bestTimeSec, state.elapsedSec)
        }
        val nextFewestMoves = when {
            state.moves <= 0 -> stats.fewestMoves
            stats.fewestMoves <= 0 -> state.moves
            else -> minOf(stats.fewestMoves, state.moves)
        }
        return stats.copy(
            wins = stats.wins + 1,
            bestTimeSec = nextBestTime,
            fewestMoves = nextFewestMoves,
            currentStreak = nextStreak,
            bestStreak = maxOf(stats.bestStreak, nextStreak),
            draw3Wins = stats.draw3Wins + (if (state.drawCount == 3) 1 else 0)
        )
    }

    fun encodeState(state: State): String = json.encodeToString(state)
    fun decodeState(raw: String?): State? =
        if (raw.isNullOrBlank()) null else runCatching { json.decodeFromString<State>(raw) }.getOrNull()

    fun encodeStats(stats: Stats): String = json.encodeToString(stats)
    fun decodeStats(raw: String?): Stats =
        if (raw.isNullOrBlank()) Stats() else runCatching { json.decodeFromString<Stats>(raw) }.getOrDefault(Stats())
}
