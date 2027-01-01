package com.koining.cardpocket.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import kotlin.random.Random

class SudokuEngineTest {

    @Test
    fun generateMini6AndEasy9_produceValidUniqueSolutions() {
        val mini = SudokuEngine.newGame(SudokuEngine.Mode.MINI_6, random = Random(12))
        assertTrue(SudokuEngine.isValidBoard(mini.solution, SudokuEngine.Mode.MINI_6))
        assertTrue(mini.puzzle.count { it == 0 } >= 10)
        assertEquals(1, SudokuEngine.countSolutions(mini.puzzle.toIntArray(), SudokuEngine.Mode.MINI_6, limit = 2))

        val easy = SudokuEngine.newGame(SudokuEngine.Mode.EASY_9, random = Random(99))
        assertTrue(SudokuEngine.isValidBoard(easy.solution, SudokuEngine.Mode.EASY_9))
        assertTrue(easy.puzzle.count { it == 0 } >= 25)
    }

    @Test
    fun dailyPuzzle_isDeterministicPerDate() {
        val d1 = LocalDate.of(2026, 12, 29)
        val d2 = LocalDate.of(2026, 12, 30)
        val p1a = SudokuEngine.newGame(SudokuEngine.Mode.DAILY, date = d1)
        val p1b = SudokuEngine.newGame(SudokuEngine.Mode.DAILY, date = d1)
        val p2 = SudokuEngine.newGame(SudokuEngine.Mode.DAILY, date = d2)

        assertEquals(p1a.puzzle, p1b.puzzle)
        assertEquals(p1a.solution, p1b.solution)
        assertNotEquals(p1a.solution, p2.solution)
    }

    @Test
    fun placeDigit_clearsPeerNotesAndTracksMistakes() {
        val state = SudokuEngine.newGame(SudokuEngine.Mode.MINI_6, random = Random(5))
        val emptyIdx = state.values.indexOfFirst { it == 0 }
        val answer = state.solution[emptyIdx]
        val peerEmpty = SudokuEngine.peerIndices(emptyIdx, state.mode).first { state.values[it] == 0 }

        val withNote = SudokuEngine.toggleNote(state, peerEmpty, answer)
        assertTrue(answer in withNote.notes[peerEmpty])

        val (afterCorrect, ok) = SudokuEngine.placeDigit(withNote, emptyIdx, answer)
        assertTrue(ok)
        assertFalse(answer in afterCorrect.notes[peerEmpty])
        assertEquals(0, afterCorrect.mistakes)

        val wrongDigit = if (answer == 1) 2 else 1
        val anotherEmpty = afterCorrect.values.indexOfFirst { it == 0 }
        val (afterWrong, wrongOk) = SudokuEngine.placeDigit(afterCorrect, anotherEmpty, if (afterCorrect.solution[anotherEmpty] == wrongDigit) ((wrongDigit % 6) + 1) else wrongDigit)
        assertFalse(wrongOk)
        assertEquals(1, afterWrong.mistakes)
    }

    @Test
    fun encodeDecode_roundTripsAndRejectsCorruptData() {
        var state = SudokuEngine.newGame(SudokuEngine.Mode.MINI_6, random = Random(21))
        val emptyIdx = state.values.indexOfFirst { it == 0 }
        state = SudokuEngine.toggleNote(state, emptyIdx, 3)
        state = state.copy(elapsedMs = 45600L)

        val decoded = SudokuEngine.decodeState(SudokuEngine.encodeState(state))
        assertNotNull(decoded)
        assertEquals(state.mode, decoded!!.mode)
        assertEquals(state.puzzle, decoded.puzzle)
        assertEquals(state.solution, decoded.solution)
        assertEquals(state.values, decoded.values)
        assertEquals(state.notes, decoded.notes)
        assertEquals(state.elapsedMs, decoded.elapsedMs)

        assertNull(SudokuEngine.decodeState(null))
        assertNull(SudokuEngine.decodeState("bad|raw"))
    }

    @Test
    fun wrongIndices_flagsIncorrectEntryEvenWithoutVisibleDuplicate() {
        val state = SudokuEngine.newGame(SudokuEngine.Mode.MINI_6, random = Random(11))
        val emptyIdx = state.values.indexOfFirst { it == 0 }
        val answer = state.solution[emptyIdx]
        val wrongDigit = (answer % 6) + 1
        val (after, isCorrect) = SudokuEngine.placeDigit(state, emptyIdx, wrongDigit)
        assertFalse(isCorrect)
        assertTrue(emptyIdx in SudokuEngine.wrongIndices(after))
    }

    @Test
    fun placeDigit_repeatingWrongDigitReturnsFalse() {
        val state = SudokuEngine.newGame(SudokuEngine.Mode.MINI_6, random = kotlin.random.Random(42))
        val emptyIdx = state.values.indexOfFirst { it == 0 }
        val answer = state.solution[emptyIdx]
        val wrongDigit = if (answer == 1) 2 else 1
        val (afterWrong, firstCorrect) = SudokuEngine.placeDigit(state, emptyIdx, wrongDigit)
        assertFalse(firstCorrect)
        val (_, repeatCorrect) = SudokuEngine.placeDigit(afterWrong, emptyIdx, wrongDigit)
        assertFalse(repeatCorrect)
    }
}
