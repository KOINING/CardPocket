package com.koining.cardpocket.data

import kotlin.random.Random

/**
 * Pure Kotlin game engine for Luminous Mines (offline Minesweeper with first-click safety,
 * flood reveal, chord clearing, optional 1-time shield, and state persistence).
 */
object MinesEngine {

    enum class Difficulty(val label: String, val size: Int, val mineCount: Int) {
        EASY("6×6 入门", 6, 6),
        STANDARD("8×8 标准", 8, 10),
        HARD("10×10 进阶", 10, 18);

        companion object {
            fun fromName(raw: String?): Difficulty =
                entries.firstOrNull { it.name == raw } ?: STANDARD
        }
    }

    enum class GameStatus {
        READY, PLAYING, WON, LOST
    }

    data class Cell(
        val isMine: Boolean = false,
        val isRevealed: Boolean = false,
        val isFlagged: Boolean = false,
        val adjacentMines: Int = 0
    )

    data class MinesState(
        val difficulty: Difficulty = Difficulty.STANDARD,
        val cells: List<Cell> = List(Difficulty.STANDARD.size * Difficulty.STANDARD.size) { Cell() },
        val status: GameStatus = GameStatus.READY,
        val shieldEnabled: Boolean = true,
        val shieldAvailable: Boolean = true,
        val explodedIndex: Int = -1,
        val elapsedMs: Long = 0L,
        val lastShieldTriggered: Boolean = false,
        val lastRevealWave: Map<Int, Int> = emptyMap()
    ) {
        val size: Int get() = difficulty.size
        val totalMines: Int get() = difficulty.mineCount
        val flaggedCount: Int get() = cells.count { it.isFlagged }
        val remainingMines: Int get() = (totalMines - flaggedCount).coerceAtLeast(0)
        val isFinished: Boolean get() = status == GameStatus.WON || status == GameStatus.LOST
    }

    fun newGame(
        difficulty: Difficulty = Difficulty.STANDARD,
        shieldEnabled: Boolean = true
    ): MinesState = MinesState(
        difficulty = difficulty,
        cells = List(difficulty.size * difficulty.size) { Cell() },
        status = GameStatus.READY,
        shieldEnabled = shieldEnabled,
        shieldAvailable = shieldEnabled
    )

    fun toggleFlag(state: MinesState, index: Int): MinesState {
        if (state.isFinished || index !in state.cells.indices) return state
        val cell = state.cells[index]
        if (cell.isRevealed) return state
        val updated = state.cells.toMutableList()
        updated[index] = cell.copy(isFlagged = !cell.isFlagged)
        return state.copy(cells = updated, lastShieldTriggered = false, lastRevealWave = emptyMap())
    }

    fun revealCell(
        state: MinesState,
        index: Int,
        random: Random = Random.Default
    ): MinesState {
        if (state.isFinished || index !in state.cells.indices) return state
        if (state.cells[index].isFlagged) return state
        val baseState = if (state.status == GameStatus.READY) {
            placeMinesSafely(state, index, random)
        } else {
            state
        }

        val target = baseState.cells[index]
        if (target.isFlagged) return baseState

        // Chord clear when tapping an already-revealed numbered cell whose surrounding flags match
        if (target.isRevealed) {
            if (target.adjacentMines <= 0) return baseState
            val neighbors = neighborIndices(index, baseState.size)
            val flaggedNeighbors = neighbors.count { baseState.cells[it].isFlagged }
            if (flaggedNeighbors != target.adjacentMines) return baseState
            val unrevealedSafeCandidates = neighbors.filter {
                !baseState.cells[it].isRevealed && !baseState.cells[it].isFlagged
            }
            if (unrevealedSafeCandidates.isEmpty()) return baseState
            return revealBatch(baseState, unrevealedSafeCandidates, originIndex = index)
        }

        return revealBatch(baseState, listOf(index), originIndex = index)
    }

    private fun revealBatch(
        state: MinesState,
        seeds: List<Int>,
        originIndex: Int
    ): MinesState {
        val cells = state.cells.toMutableList()
        var shieldAvailable = state.shieldAvailable
        var shieldTriggered = false
        var hitMineIndex = -1
        val wave = mutableMapOf<Int, Int>()
        val queue = ArrayDeque<Pair<Int, Int>>()

        val size = state.size
        val originR = originIndex / size
        val originC = originIndex % size

        for (seed in seeds) {
            val cell = cells[seed]
            if (cell.isRevealed || cell.isFlagged) continue
            if (cell.isMine) {
                if (state.shieldEnabled && shieldAvailable) {
                    shieldAvailable = false
                    shieldTriggered = true
                    cells[seed] = cell.copy(isFlagged = true)
                    continue
                } else {
                    hitMineIndex = seed
                    break
                }
            }
            val dist = kotlin.math.abs(seed / size - originR) + kotlin.math.abs(seed % size - originC)
            queue.addLast(seed to dist)
        }

        if (hitMineIndex >= 0) {
            for (i in cells.indices) {
                if (cells[i].isMine) {
                    cells[i] = cells[i].copy(isRevealed = true)
                }
            }
            return state.copy(
                cells = cells,
                status = GameStatus.LOST,
                shieldAvailable = shieldAvailable,
                explodedIndex = hitMineIndex,
                lastShieldTriggered = shieldTriggered,
                lastRevealWave = emptyMap()
            )
        }

        while (queue.isNotEmpty()) {
            val (idx, dist) = queue.removeFirst()
            val cur = cells[idx]
            if (cur.isRevealed || cur.isFlagged || cur.isMine) continue
            cells[idx] = cur.copy(isRevealed = true)
            wave[idx] = dist
            if (cur.adjacentMines == 0) {
                for (n in neighborIndices(idx, size)) {
                    val nc = cells[n]
                    if (!nc.isRevealed && !nc.isFlagged && !nc.isMine) {
                        queue.addLast(n to (dist + 1))
                    }
                }
            }
        }

        val won = cells.all { it.isMine || it.isRevealed }
        val finalCells = if (won) {
            cells.map { if (it.isMine) it.copy(isFlagged = true) else it }
        } else {
            cells
        }

        return state.copy(
            cells = finalCells,
            status = if (won) GameStatus.WON else GameStatus.PLAYING,
            shieldAvailable = shieldAvailable,
            lastShieldTriggered = shieldTriggered,
            lastRevealWave = wave
        )
    }

    private fun placeMinesSafely(
        state: MinesState,
        safeIndex: Int,
        random: Random
    ): MinesState {
        val size = state.size
        val total = size * size
        val excluded = mutableSetOf(safeIndex)
        excluded.addAll(neighborIndices(safeIndex, size))

        val candidates = (0 until total).filter { it !in excluded }.shuffled(random)
        val fallback = (0 until total).filter { it != safeIndex && it !in candidates }.shuffled(random)
        val mineSet = (candidates + fallback).take(state.totalMines.coerceAtMost(total - 1)).toSet()

        val cells = List(total) { idx ->
            val isMine = idx in mineSet
            val adj = if (isMine) 0 else neighborIndices(idx, size).count { it in mineSet }
            Cell(isMine = isMine, isFlagged = state.cells[idx].isFlagged, adjacentMines = adj)
        }

        return state.copy(cells = cells, status = GameStatus.PLAYING)
    }

    fun neighborIndices(index: Int, size: Int): List<Int> {
        val r = index / size
        val c = index % size
        val out = ArrayList<Int>(8)
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = r + dr
                val nc = c + dc
                if (nr in 0 until size && nc in 0 until size) {
                    out.add(nr * size + nc)
                }
            }
        }
        return out
    }

    fun encodeState(state: MinesState): String {
        val cellEncoded = state.cells.joinToString("") { c ->
            var mask = 0
            if (c.isMine) mask = mask or 1
            if (c.isRevealed) mask = mask or 2
            if (c.isFlagged) mask = mask or 4
            // Encode mask (0..7) and adjacentMines (0..8) cleanly as two hex digits or comma-sep
            "${mask}:${c.adjacentMines},"
        }.removeSuffix(",")
        return listOf(
            state.difficulty.name,
            state.status.name,
            if (state.shieldEnabled) "1" else "0",
            if (state.shieldAvailable) "1" else "0",
            state.explodedIndex.toString(),
            state.elapsedMs.coerceAtLeast(0L).toString(),
            cellEncoded
        ).joinToString("|")
    }

    fun decodeState(raw: String?): MinesState? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val parts = raw.split("|")
            if (parts.size != 7) return null
            val difficulty = Difficulty.fromName(parts[0])
            val status = GameStatus.entries.firstOrNull { it.name == parts[1] } ?: return null
            val shieldEnabled = parts[2] == "1"
            val shieldAvailable = parts[3] == "1"
            val explodedIndex = parts[4].toInt()
            val elapsedMs = parts[5].toLong().coerceAtLeast(0L)
            val expectedCount = difficulty.size * difficulty.size
            val cellTokens = parts[6].split(",")
            if (cellTokens.size != expectedCount) return null
            val cells = cellTokens.map { tok ->
                val pair = tok.split(":")
                if (pair.size != 2) return null
                val mask = pair[0].toInt()
                val adj = pair[1].toInt().coerceIn(0, 8)
                Cell(
                    isMine = (mask and 1) != 0,
                    isRevealed = (mask and 2) != 0,
                    isFlagged = (mask and 4) != 0,
                    adjacentMines = adj
                )
            }
            MinesState(
                difficulty = difficulty,
                cells = cells,
                status = status,
                shieldEnabled = shieldEnabled,
                shieldAvailable = shieldAvailable,
                explodedIndex = explodedIndex,
                elapsedMs = elapsedMs
            )
        }.getOrNull()
    }
}
