package com.koining.cardpocket.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MiniGamesEngineTest {

    @Test
    fun new2048Game_spawnsExactlyTwoNonZeroTiles() {
        val state = MiniGamesEngine.new2048Game(Random(42))
        val nonZero = state.board.flatten().filter { it != 0 }
        assertEquals(2, nonZero.size)
        assertTrue(nonZero.all { it == 2 || it == 4 })
        assertEquals(0, state.score)
        assertFalse(state.isGameOver)
    }

    @Test
    fun move2048_leftMergesPairsOncePerMoveAndAddsScore() {
        val initial = MiniGamesEngine.Game2048State(
            board = listOf(
                listOf(2, 2, 2, 2),
                listOf(0, 4, 4, 0),
                listOf(0, 0, 0, 0),
                listOf(0, 0, 0, 0)
            )
        )
        val after = MiniGamesEngine.move2048(initial, MiniGamesEngine.MoveDirection.LEFT, Random(7))
        // Row 0 -> [4, 4, 0, 0] (+8), Row 1 -> [8, 0, 0, 0] (+8)
        assertEquals(16, after.score)
        assertTrue(after.lastMerged)
        assertEquals(4, after.board[0][0])
        assertEquals(4, after.board[0][1])
        assertEquals(8, after.board[1][0])
    }

    @Test
    fun move2048_upDetectsWinAt2048() {
        val initial = MiniGamesEngine.Game2048State(
            board = listOf(
                listOf(1024, 0, 0, 0),
                listOf(1024, 0, 0, 0),
                listOf(0, 0, 0, 0),
                listOf(0, 0, 0, 0)
            )
        )
        val after = MiniGamesEngine.move2048(initial, MiniGamesEngine.MoveDirection.UP, Random(1))
        assertTrue(after.hasWon)
        assertEquals(2048, after.score)
        assertEquals(2048, after.board[0][0])
    }

    @Test
    fun canMove2048_returnsFalseOnlyWhenBoardFullWithNoAdjacentMatches() {
        val lockedBoard = listOf(
            listOf(2, 4, 2, 4),
            listOf(4, 2, 4, 2),
            listOf(2, 4, 2, 4),
            listOf(4, 2, 4, 2)
        )
        assertFalse(MiniGamesEngine.canMove2048(lockedBoard))

        val mergeableBoard = listOf(
            listOf(2, 4, 2, 4),
            listOf(4, 2, 4, 2),
            listOf(2, 4, 2, 4),
            listOf(4, 2, 4, 4)
        )
        assertTrue(MiniGamesEngine.canMove2048(mergeableBoard))
    }

    @Test
    fun generateSchulteBoard_containsAllNumbersOnce() {
        val board4 = MiniGamesEngine.generateSchulteBoard(4, Random(3))
        assertEquals(16, board4.size)
        assertEquals((1..16).toSet(), board4.toSet())

        val board5 = MiniGamesEngine.generateSchulteBoard(5, Random(9))
        assertEquals(25, board5.size)
        assertEquals((1..25).toSet(), board5.toSet())
    }

    @Test
    fun formatElapsedSeconds_formatsShortAndMinuteValues() {
        assertEquals("0.0s", MiniGamesEngine.formatElapsedSeconds(0L))
        assertEquals("12.3s", MiniGamesEngine.formatElapsedSeconds(12_340L))
        assertEquals("1:05.7", MiniGamesEngine.formatElapsedSeconds(65_780L))
    }

    @Test
    fun encodeDecode2048State_roundTripsAndRejectsCorruptData() {
        val original = MiniGamesEngine.Game2048State(
            board = listOf(
                listOf(2, 4, 8, 16),
                listOf(32, 64, 128, 256),
                listOf(512, 1024, 2048, 0),
                listOf(0, 0, 2, 4)
            ),
            score = 12340,
            hasWon = true,
            isGameOver = false
        )
        val encoded = MiniGamesEngine.encode2048State(original)
        val decoded = MiniGamesEngine.decode2048State(encoded)
        assertEquals(original.board, decoded?.board)
        assertEquals(original.score, decoded?.score)
        assertEquals(original.hasWon, decoded?.hasWon)
        assertEquals(original.isGameOver, decoded?.isGameOver)

        assertEquals(null, MiniGamesEngine.decode2048State(null))
        assertEquals(null, MiniGamesEngine.decode2048State("corrupt|data"))
    }

    @Test
    fun move2048_tracksTileOriginsMergesAndSpawnedCell() {
        val initial = MiniGamesEngine.Game2048State(
            board = listOf(
                listOf(0, 2, 0, 2),
                listOf(0, 0, 0, 4),
                listOf(0, 0, 0, 0),
                listOf(0, 0, 0, 0)
            )
        )
        val after = MiniGamesEngine.move2048(initial, MiniGamesEngine.MoveDirection.LEFT, Random(11))
        assertEquals(1, after.lastMoveId)
        val row0Move = after.lastTileMoves.firstOrNull { it.toRow == 0 && it.toCol == 0 }
        val row1Move = after.lastTileMoves.firstOrNull { it.toRow == 1 && it.toCol == 0 }
        assertTrue(row0Move != null && row0Move.fromCol == 1 && row0Move.merged)
        assertTrue(row1Move != null && row1Move.fromCol == 3 && !row1Move.merged)
        assertTrue(after.lastSpawnedCell != null)
        val (sr, sc) = after.lastSpawnedCell!!
        assertTrue(after.board[sr][sc] == 2 || after.board[sr][sc] == 4)
    }
}
