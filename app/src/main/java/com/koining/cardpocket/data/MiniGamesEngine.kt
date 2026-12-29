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

    data class Game2048State(
        val board: List<List<Int>>,
        val score: Int = 0,
        val hasWon: Boolean = false,
        val isGameOver: Boolean = false,
        val lastMerged: Boolean = false
    )

    fun new2048Game(random: Random = Random.Default): Game2048State {
        var board = List(4) { List(4) { 0 } }
        board = spawnRandomTile(board, random)
        board = spawnRandomTile(board, random)
        return Game2048State(board = board, score = 0, hasWon = false, isGameOver = false)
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

        fun processLine(line: List<Int>): List<Int> {
            val nonZero = line.filter { it != 0 }.toMutableList()
            val merged = mutableListOf<Int>()
            var i = 0
            while (i < nonZero.size) {
                if (i + 1 < nonZero.size && nonZero[i] == nonZero[i + 1]) {
                    val value = nonZero[i] * 2
                    merged.add(value)
                    totalGain += value
                    anyMerged = true
                    i += 2
                } else {
                    merged.add(nonZero[i])
                    i += 1
                }
            }
            while (merged.size < size) {
                merged.add(0)
            }
            return merged
        }

        when (direction) {
            MoveDirection.LEFT -> {
                for (r in 0 until size) {
                    val out = processLine(state.board[r])
                    for (c in 0 until size) newBoard[r][c] = out[c]
                }
            }
            MoveDirection.RIGHT -> {
                for (r in 0 until size) {
                    val out = processLine(state.board[r].reversed()).reversed()
                    for (c in 0 until size) newBoard[r][c] = out[c]
                }
            }
            MoveDirection.UP -> {
                for (c in 0 until size) {
                    val col = (0 until size).map { r -> state.board[r][c] }
                    val out = processLine(col)
                    for (r in 0 until size) newBoard[r][c] = out[r]
                }
            }
            MoveDirection.DOWN -> {
                for (c in 0 until size) {
                    val col = (0 until size).map { r -> state.board[r][c] }.reversed()
                    val out = processLine(col).reversed()
                    for (r in 0 until size) newBoard[r][c] = out[r]
                }
            }
        }

        val movedBoard = newBoard.map { it.toList() }
        if (movedBoard == state.board) {
            return state.copy(lastMerged = false)
        }

        val withNewTile = spawnRandomTile(movedBoard, random)
        val wonNow = state.hasWon || withNewTile.any { row -> row.any { it >= 2048 } }
        val gameOver = !canMove2048(withNewTile)

        return Game2048State(
            board = withNewTile,
            score = state.score + totalGain,
            hasWon = wonNow,
            isGameOver = gameOver,
            lastMerged = anyMerged
        )
    }

    fun spawnRandomTile(board: List<List<Int>>, random: Random = Random.Default): List<List<Int>> {
        val emptyCells = mutableListOf<Pair<Int, Int>>()
        for (r in board.indices) {
            for (c in board[r].indices) {
                if (board[r][c] == 0) emptyCells.add(r to c)
            }
        }
        if (emptyCells.isEmpty()) return board
        val (tr, tc) = emptyCells[random.nextInt(emptyCells.size)]
        val value = if (random.nextFloat() < 0.9f) 2 else 4
        return board.mapIndexed { r, row ->
            if (r == tr) row.mapIndexed { c, cell -> if (c == tc) value else cell }
            else row
        }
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
