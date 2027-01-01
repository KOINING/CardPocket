package com.koining.cardpocket.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MinesEngineTest {

    @Test
    fun firstClick_isAlwaysSafeWithSafeNeighbors() {
        val state = MinesEngine.newGame(MinesEngine.Difficulty.STANDARD, shieldEnabled = true)
        val firstIndex = 3 * 8 + 4
        val next = MinesEngine.revealCell(state, firstIndex, Random(42))

        assertEquals(MinesEngine.GameStatus.PLAYING, next.status)
        assertFalse(next.cells[firstIndex].isMine)
        assertTrue(next.cells[firstIndex].isRevealed)
        assertEquals(0, next.cells[firstIndex].adjacentMines)
        assertEquals(MinesEngine.Difficulty.STANDARD.mineCount, next.cells.count { it.isMine })
        MinesEngine.neighborIndices(firstIndex, 8).forEach { idx ->
            assertFalse("Neighbor $idx should not be a mine on first click", next.cells[idx].isMine)
        }
    }

    @Test
    fun shieldAbsorbsFirstMineAndAutoFlags() {
        val cells = List(36) { idx ->
            MinesEngine.Cell(isMine = idx == 0, adjacentMines = if (idx in listOf(1, 6, 7)) 1 else 0)
        }
        val state = MinesEngine.MinesState(
            difficulty = MinesEngine.Difficulty.EASY,
            cells = cells,
            status = MinesEngine.GameStatus.PLAYING,
            shieldEnabled = true,
            shieldAvailable = true
        )
        val after = MinesEngine.revealCell(state, 0)
        assertEquals(MinesEngine.GameStatus.PLAYING, after.status)
        assertFalse(after.shieldAvailable)
        assertTrue(after.lastShieldTriggered)
        assertTrue(after.cells[0].isFlagged)
        assertFalse(after.cells[0].isRevealed)
    }

    @Test
    fun hittingMineWithoutShield_losesAndRevealsAllMines() {
        val cells = List(36) { idx ->
            MinesEngine.Cell(isMine = idx == 0 || idx == 5, adjacentMines = 0)
        }
        val state = MinesEngine.MinesState(
            difficulty = MinesEngine.Difficulty.EASY,
            cells = cells,
            status = MinesEngine.GameStatus.PLAYING,
            shieldEnabled = false,
            shieldAvailable = false
        )
        val after = MinesEngine.revealCell(state, 0)
        assertEquals(MinesEngine.GameStatus.LOST, after.status)
        assertEquals(0, after.explodedIndex)
        assertTrue(after.cells[0].isRevealed)
        assertTrue(after.cells[5].isRevealed)
    }

    @Test
    fun chordClear_revealsUnflaggedNeighborsWhenFlagsMatch() {
        val cells = MutableList(36) { MinesEngine.Cell() }
        cells[0] = MinesEngine.Cell(isMine = true, isFlagged = true)
        cells[1] = MinesEngine.Cell(isRevealed = true, adjacentMines = 1)
        val state = MinesEngine.MinesState(
            difficulty = MinesEngine.Difficulty.EASY,
            cells = cells,
            status = MinesEngine.GameStatus.PLAYING,
            shieldEnabled = true,
            shieldAvailable = true
        )
        val after = MinesEngine.revealCell(state, 1)
        assertTrue(after.cells[2].isRevealed)
        assertTrue(after.cells[6].isRevealed)
        assertTrue(after.cells[7].isRevealed)
        assertEquals(MinesEngine.GameStatus.WON, after.status)
    }

    @Test
    fun encodeDecode_roundTripsAndRejectsCorruptData() {
        val initial = MinesEngine.newGame(MinesEngine.Difficulty.EASY, shieldEnabled = true)
        val playing = MinesEngine.revealCell(initial, 14, Random(7)).copy(elapsedMs = 12340L)
        val decoded = MinesEngine.decodeState(MinesEngine.encodeState(playing))
        assertNotNull(decoded)
        assertEquals(playing.difficulty, decoded!!.difficulty)
        assertEquals(playing.status, decoded.status)
        assertEquals(playing.shieldEnabled, decoded.shieldEnabled)
        assertEquals(playing.shieldAvailable, decoded.shieldAvailable)
        assertEquals(playing.elapsedMs, decoded.elapsedMs)
        assertEquals(playing.cells, decoded.cells)

        assertNull(MinesEngine.decodeState(null))
        assertNull(MinesEngine.decodeState("corrupt|data"))
    }

    @Test
    fun revealFlaggedCellInReadyState_isNoOp_andFirstRevealPreservesOtherFlags() {
        val initial = MinesEngine.newGame(MinesEngine.Difficulty.EASY)
        val flagged = MinesEngine.toggleFlag(initial, 0)
        assertTrue(flagged.cells[0].isFlagged)
        val afterTapFlagged = MinesEngine.revealCell(flagged, 0, kotlin.random.Random(7))
        assertEquals(MinesEngine.GameStatus.READY, afterTapFlagged.status)
        assertTrue(afterTapFlagged.cells[0].isFlagged)

        val afterFirstReveal = MinesEngine.revealCell(flagged, 35, kotlin.random.Random(7))
        assertEquals(MinesEngine.GameStatus.PLAYING, afterFirstReveal.status)
        assertTrue(afterFirstReveal.cells[0].isFlagged)
    }
}
