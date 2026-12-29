package com.koining.cardpocket.data

import kotlin.random.Random

/**
 * Pure Kotlin game logic for the offline MiniGames hub:
 * - 2048 sliding/merging puzzle (4x4 board, score, win/game-over checks, deterministic RNG for tests)
 * - Schulte Grid (NxN sequential focus challenge)
 */
object MiniGamesEngine {

    enum class MoveDirection {
        LEFT, RIGHT, UP, DOWN
    }

    data class TileMove(
        val fromRow: Int,
        val fromCol: Int,
        val toRow: Int,
        val toCol: Int,
        val merged: Boolean = false
    )

    data class Game2048State(
        val board: List<List<Int>>,
        val score: Int = 0,
        val hasWon: Boolean = false,
        val isGameOver: Boolean = false,
        val lastMerged: Boolean = false,
        val lastMoveId: Int = 0,
        val lastTileMoves: List<TileMove> = emptyList(),
        val lastSpawnedCell: Pair<Int, Int>? = null
    )

    fun new2048Game(random: Random = Random.Default): Game2048State {
        var board = List(4) { List(4) { 0 } }
        board = spawnRandomTile(board, random).first
        val (finalBoard, spawned) = spawnRandomTile(board, random)
        return Game2048State(
            board = finalBoard,
            score = 0,
            hasWon = false,
            isGameOver = false,
            lastMoveId = 0,
            lastSpawnedCell = spawned
        )
    }

    fun move2048(
        state: Game2048State,
        direction: MoveDirection,
        random: Random = Random.Default
    ): Game2048State {
        if (state.isGameOver) return state

        val size = 4
        var totalGain = 0
        var anyMerged = false
        val newBoard = Array(size) { IntArray(size) }
        val moves = mutableListOf<TileMove>()

        fun processLineWithCoords(coords: List<Pair<Int, Int>>) {
            val nonZero = coords.mapNotNull { (r, c) ->
                val v = state.board[r][c]
                if (v != 0) Triple(r, c, v) else null
            }
            var targetPos = 0
            var i = 0
            while (i < nonZero.size) {
                val (r1, c1, v1) = nonZero[i]
                val (tr, tc) = coords[targetPos]
                if (i + 1 < nonZero.size && nonZero[i + 1].third == v1) {
                    val value = v1 * 2
                    newBoard[tr][tc] = value
                    totalGain += value
                    anyMerged = true
                    moves.add(TileMove(r1, c1, tr, tc, merged = true))
                    i += 2
                } else {
                    newBoard[tr][tc] = v1
                    moves.add(TileMove(r1, c1, tr, tc, merged = false))
                    i += 1
                }
                targetPos += 1
            }
        }

        when (direction) {
            MoveDirection.LEFT -> {
                for (r in 0 until size) {
                    processLineWithCoords((0 until size).map { c -> r to c })
                }
            }
            MoveDirection.RIGHT -> {
                for (r in 0 until size) {
                    processLineWithCoords((size - 1 downTo 0).map { c -> r to c })
                }
            }
            MoveDirection.UP -> {
                for (c in 0 until size) {
                    processLineWithCoords((0 until size).map { r -> r to c })
                }
            }
            MoveDirection.DOWN -> {
                for (c in 0 until size) {
                    processLineWithCoords((size - 1 downTo 0).map { r -> r to c })
                }
            }
        }

        val movedBoard = newBoard.map { it.toList() }
        if (movedBoard == state.board) {
            return state.copy(lastMerged = false)
        }

        val (withNewTile, spawnedCell) = spawnRandomTile(movedBoard, random)
        val wonNow = state.hasWon || withNewTile.any { row -> row.any { it >= 2048 } }
        val gameOver = !canMove2048(withNewTile)

        return Game2048State(
            board = withNewTile,
            score = state.score + totalGain,
            hasWon = wonNow,
            isGameOver = gameOver,
            lastMerged = anyMerged,
            lastMoveId = state.lastMoveId + 1,
            lastTileMoves = moves,
            lastSpawnedCell = spawnedCell
        )
    }

    fun spawnRandomTile(
        board: List<List<Int>>,
        random: Random = Random.Default
    ): Pair<List<List<Int>>, Pair<Int, Int>?> {
        val emptyCells = mutableListOf<Pair<Int, Int>>()
        for (r in board.indices) {
            for (c in board[r].indices) {
                if (board[r][c] == 0) emptyCells.add(r to c)
            }
        }
        if (emptyCells.isEmpty()) return board to null
        val (tr, tc) = emptyCells[random.nextInt(emptyCells.size)]
        val value = if (random.nextFloat() < 0.9f) 2 else 4
        val next = board.mapIndexed { r, row ->
            if (r == tr) row.mapIndexed { c, cell -> if (c == tc) value else cell }
            else row
        }
        return next to (tr to tc)
    }

    fun canMove2048(board: List<List<Int>>): Boolean {
        val size = board.size
        for (r in 0 until size) {
            for (c in 0 until size) {
                val v = board[r][c]
                if (v == 0) return true
                if (c + 1 < size && board[r][c + 1] == v) return true
                if (r + 1 < size && board[r + 1][c] == v) return true
            }
        }
        return false
    }

    fun encode2048State(state: Game2048State): String {
        val flat = state.board.flatten().joinToString(",")
        return "$flat|${state.score}|${if (state.hasWon) 1 else 0}|${if (state.isGameOver) 1 else 0}"
    }

    fun decode2048State(raw: String?): Game2048State? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val parts = raw.split("|")
            if (parts.size != 4) return null
            val values = parts[0].split(",").map { it.toInt() }
            if (values.size != 16) return null
            val board = values.chunked(4)
            val score = parts[1].toInt().coerceAtLeast(0)
            val hasWon = parts[2] == "1"
            val isGameOver = parts[3] == "1" || !canMove2048(board)
            Game2048State(
                board = board,
                score = score,
                hasWon = hasWon,
                isGameOver = isGameOver
            )
        }.getOrNull()
    }

    fun generateSchulteBoard(gridSize: Int, random: Random = Random.Default): List<Int> {
        val safeSize = gridSize.coerceIn(3, 6)
        return (1..(safeSize * safeSize)).shuffled(random)
    }

    fun formatElapsedSeconds(elapsedMs: Long): String {
        val clamped = elapsedMs.coerceAtLeast(0L)
        val totalTenths = clamped / 100L
        val seconds = totalTenths / 10L
        val tenths = totalTenths % 10L
        return if (seconds >= 60L) {
            val mins = seconds / 60L
            val secs = seconds % 60L
            String.format(java.util.Locale.US, "%d:%02d.%d", mins, secs, tenths)
        } else {
            String.format(java.util.Locale.US, "%d.%ds", seconds, tenths)
        }
    }
}
