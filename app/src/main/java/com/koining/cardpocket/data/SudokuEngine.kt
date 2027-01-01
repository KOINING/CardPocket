package com.koining.cardpocket.data

import java.time.LocalDate
import kotlin.random.Random

/**
 * Pure Kotlin Sudoku engine supporting:
 * - 6x6 (2x3 box) starter mode and 9x9 (3x3 box) Easy / Medium / Daily challenge
 * - Deterministic daily seed (offline global same puzzle per date)
 * - Uniqueness-checked hole carving with bounded fast backtracking
 * - Candidate notes (auto-clearing peer notes on placement), conflict detection, undo, and persistence
 */
object SudokuEngine {

    enum class Mode(
        val label: String,
        val size: Int,
        val boxRows: Int,
        val boxCols: Int,
        val holes: Int,
        val isDaily: Boolean = false
    ) {
        MINI_6("6×6 入门", 6, 2, 3, 18),
        EASY_9("9×9 简单", 9, 3, 3, 38),
        MEDIUM_9("9×9 中等", 9, 3, 3, 46),
        DAILY("今日一题", 9, 3, 3, 44, isDaily = true);

        companion object {
            fun fromName(raw: String?): Mode =
                entries.firstOrNull { it.name == raw } ?: EASY_9
        }
    }

    data class Snapshot(
        val values: List<Int>,
        val notes: List<Set<Int>>,
        val mistakes: Int
    )

    data class SudokuState(
        val mode: Mode,
        val puzzle: List<Int>,
        val solution: List<Int>,
        val values: List<Int>,
        val notes: List<Set<Int>>,
        val mistakes: Int = 0,
        val maxMistakes: Int = 3,
        val hintsLeft: Int = 3,
        val elapsedMs: Long = 0L,
        val isCompleted: Boolean = false,
        val isFailed: Boolean = false,
        val dateKey: String = "",
        val undoStack: List<Snapshot> = emptyList()
    ) {
        val size: Int get() = mode.size

        fun isGiven(index: Int): Boolean = puzzle.getOrNull(index) != 0

        fun remainingCount(digit: Int): Int {
            val placedCorrectly = values.indices.count { i ->
                values[i] == digit && values[i] == solution[i]
            }
            return (size - placedCorrectly).coerceAtLeast(0)
        }
    }

    fun todayKey(date: LocalDate = LocalDate.now()): String =
        String.format(java.util.Locale.US, "%04d%02d%02d", date.year, date.monthValue, date.dayOfMonth)

    fun newGame(
        mode: Mode,
        date: LocalDate = LocalDate.now(),
        random: Random? = null
    ): SudokuState {
        val key = if (mode.isDaily) todayKey(date) else ""
        val rng = random ?: if (mode.isDaily) {
            Random(key.toLongOrNull() ?: 20261229L)
        } else {
            Random.Default
        }
        val solution = generateFullSolution(mode, rng)
        val puzzle = carveUniquePuzzle(solution, mode, rng)
        return SudokuState(
            mode = mode,
            puzzle = puzzle,
            solution = solution,
            values = puzzle.toList(),
            notes = List(mode.size * mode.size) { emptySet() },
            dateKey = key
        )
    }

    fun placeDigit(state: SudokuState, index: Int, digit: Int): Pair<SudokuState, Boolean> {
        if (state.isCompleted || state.isFailed || index !in state.values.indices) return state to false
        if (state.isGiven(index) || digit !in 1..state.size) return state to false
        if (state.values[index] == digit) return state to (state.solution[index] == digit)

        val snapshot = Snapshot(state.values, state.notes, state.mistakes)
        val nextValues = state.values.toMutableList()
        val nextNotes = state.notes.map { it.toMutableSet() }.toMutableList()
        val isCorrect = state.solution[index] == digit

        nextValues[index] = digit
        nextNotes[index].clear()

        if (isCorrect) {
            for (peer in peerIndices(index, state.mode)) {
                nextNotes[peer].remove(digit)
            }
        }

        val nextMistakes = if (isCorrect) state.mistakes else state.mistakes + 1
        val failed = nextMistakes >= state.maxMistakes
        val completed = !failed && nextValues == state.solution

        return state.copy(
            values = nextValues,
            notes = nextNotes.map { it.toSet() },
            mistakes = nextMistakes,
            isCompleted = completed,
            isFailed = failed,
            undoStack = (state.undoStack + snapshot).takeLast(12)
        ) to isCorrect
    }

    fun toggleNote(state: SudokuState, index: Int, digit: Int): SudokuState {
        if (state.isCompleted || state.isFailed || index !in state.values.indices) return state
        if (state.isGiven(index) || state.values[index] != 0 || digit !in 1..state.size) return state

        val snapshot = Snapshot(state.values, state.notes, state.mistakes)
        val nextNotes = state.notes.toMutableList()
        val cur = nextNotes[index].toMutableSet()
        if (!cur.add(digit)) cur.remove(digit)
        nextNotes[index] = cur.toSet()
        return state.copy(
            notes = nextNotes,
            undoStack = (state.undoStack + snapshot).takeLast(12)
        )
    }

    fun eraseCell(state: SudokuState, index: Int): SudokuState {
        if (state.isCompleted || state.isFailed || index !in state.values.indices) return state
        if (state.isGiven(index)) return state
        if (state.values[index] == 0 && state.notes[index].isEmpty()) return state

        val snapshot = Snapshot(state.values, state.notes, state.mistakes)
        val nextValues = state.values.toMutableList()
        val nextNotes = state.notes.toMutableList()
        nextValues[index] = 0
        nextNotes[index] = emptySet()
        return state.copy(
            values = nextValues,
            notes = nextNotes,
            undoStack = (state.undoStack + snapshot).takeLast(12)
        )
    }

    fun applyHint(state: SudokuState, preferredIndex: Int?): Pair<SudokuState, Int?> {
        if (state.isCompleted || state.isFailed || state.hintsLeft <= 0) return state to null
        val target = when {
            preferredIndex != null && preferredIndex in state.values.indices &&
                !state.isGiven(preferredIndex) && state.values[preferredIndex] != state.solution[preferredIndex] -> preferredIndex
            else -> state.values.indices.firstOrNull { i ->
                !state.isGiven(i) && state.values[i] != state.solution[i]
            }
        } ?: return state to null

        val answer = state.solution[target]
        val (updated, _) = placeDigit(state.copy(hintsLeft = state.hintsLeft - 1), target, answer)
        return updated to target
    }

    fun undo(state: SudokuState): SudokuState {
        if (state.isCompleted || state.isFailed || state.undoStack.isEmpty()) return state
        val prev = state.undoStack.last()
        return state.copy(
            values = prev.values,
            notes = prev.notes,
            undoStack = state.undoStack.dropLast(1)
        )
    }

    fun restartCurrentPuzzle(state: SudokuState): SudokuState =
        state.copy(
            values = state.puzzle.toList(),
            notes = List(state.size * state.size) { emptySet() },
            mistakes = 0,
            hintsLeft = 3,
            elapsedMs = 0L,
            isCompleted = false,
            isFailed = false,
            undoStack = emptyList()
        )

    fun conflictIndices(state: SudokuState): Set<Int> {
        val conflicts = mutableSetOf<Int>()
        val n = state.size
        for (i in state.values.indices) {
            val v = state.values[i]
            if (v == 0) continue
            for (peer in peerIndices(i, state.mode)) {
                if (state.values[peer] == v) {
                    conflicts.add(i)
                    conflicts.add(peer)
                }
            }
        }
        return conflicts
    }

    fun wrongIndices(state: SudokuState): Set<Int> {
        val wrong = mutableSetOf<Int>()
        for (i in state.values.indices) {
            val v = state.values[i]
            if (v != 0 && !state.isGiven(i) && v != state.solution[i]) {
                wrong.add(i)
            }
        }
        return wrong
    }

    fun peerIndices(index: Int, mode: Mode): Set<Int> {
        val n = mode.size
        val r = index / n
        val c = index % n
        val br = (r / mode.boxRows) * mode.boxRows
        val bc = (c / mode.boxCols) * mode.boxCols
        val peers = mutableSetOf<Int>()
        for (i in 0 until n) {
            peers.add(r * n + i)
            peers.add(i * n + c)
        }
        for (dr in 0 until mode.boxRows) {
            for (dc in 0 until mode.boxCols) {
                peers.add((br + dr) * n + (bc + dc))
            }
        }
        peers.remove(index)
        return peers
    }

    fun completedGroupsAfterMove(state: SudokuState, index: Int): Set<Int> {
        if (index !in state.values.indices) return emptySet()
        val mode = state.mode
        val n = mode.size
        val r = index / n
        val c = index % n
        val result = mutableSetOf<Int>()

        val row = (0 until n).map { r * n + it }
        if (row.all { state.values[it] == state.solution[it] }) result.addAll(row)

        val col = (0 until n).map { it * n + c }
        if (col.all { state.values[it] == state.solution[it] }) result.addAll(col)

        val br = (r / mode.boxRows) * mode.boxRows
        val bc = (c / mode.boxCols) * mode.boxCols
        val box = buildList {
            for (dr in 0 until mode.boxRows) {
                for (dc in 0 until mode.boxCols) {
                    add((br + dr) * n + (bc + dc))
                }
            }
        }
        if (box.all { state.values[it] == state.solution[it] }) result.addAll(box)

        return result
    }

    fun isValidBoard(board: List<Int>, mode: Mode): Boolean {
        val n = mode.size
        if (board.size != n * n) return false
        val expected = (1..n).toSet()
        for (r in 0 until n) {
            if ((0 until n).map { board[r * n + it] }.toSet() != expected) return false
        }
        for (c in 0 until n) {
            if ((0 until n).map { board[it * n + c] }.toSet() != expected) return false
        }
        for (br in 0 until n step mode.boxRows) {
            for (bc in 0 until n step mode.boxCols) {
                val boxVals = mutableSetOf<Int>()
                for (dr in 0 until mode.boxRows) {
                    for (dc in 0 until mode.boxCols) {
                        boxVals.add(board[(br + dr) * n + (bc + dc)])
                    }
                }
                if (boxVals != expected) return false
            }
        }
        return true
    }

    private fun generateFullSolution(mode: Mode, random: Random): List<Int> {
        val n = mode.size
        val board = IntArray(n * n)

        fun isSafe(pos: Int, num: Int): Boolean {
            val r = pos / n
            val c = pos % n
            for (i in 0 until n) {
                if (board[r * n + i] == num || board[i * n + c] == num) return false
            }
            val br = (r / mode.boxRows) * mode.boxRows
            val bc = (c / mode.boxCols) * mode.boxCols
            for (dr in 0 until mode.boxRows) {
                for (dc in 0 until mode.boxCols) {
                    if (board[(br + dr) * n + (bc + dc)] == num) return false
                }
            }
            return true
        }

        fun fill(pos: Int): Boolean {
            if (pos == n * n) return true
            val digits = (1..n).shuffled(random)
            for (d in digits) {
                if (isSafe(pos, d)) {
                    board[pos] = d
                    if (fill(pos + 1)) return true
                    board[pos] = 0
                }
            }
            return false
        }

        fill(0)
        return board.toList()
    }

    private fun carveUniquePuzzle(solution: List<Int>, mode: Mode, random: Random): List<Int> {
        val n = mode.size
        val total = n * n
        val puzzle = solution.toIntArray()
        val positions = (0 until total).shuffled(random)
        var removed = 0
        var attempts = 0
        val maxAttempts = if (n == 9) 62 else 36

        for (pos in positions) {
            if (removed >= mode.holes || attempts >= maxAttempts) break
            val saved = puzzle[pos]
            if (saved == 0) continue
            puzzle[pos] = 0
            attempts++
            val budget = intArrayOf(3500)
            if (countSolutions(puzzle, mode, limit = 2, stepBudget = budget) == 1 && budget[0] > 0) {
                removed++
            } else {
                puzzle[pos] = saved
            }
        }
        return puzzle.toList()
    }

    fun countSolutions(
        boardInput: IntArray,
        mode: Mode,
        limit: Int = 2,
        stepBudget: IntArray = intArrayOf(20000)
    ): Int {
        val n = mode.size
        val board = boardInput.copyOf()
        var found = 0

        fun candidates(pos: Int): List<Int> {
            val r = pos / n
            val c = pos % n
            val used = BooleanArray(n + 1)
            for (i in 0 until n) {
                used[board[r * n + i]] = true
                used[board[i * n + c]] = true
            }
            val br = (r / mode.boxRows) * mode.boxRows
            val bc = (c / mode.boxCols) * mode.boxCols
            for (dr in 0 until mode.boxRows) {
                for (dc in 0 until mode.boxCols) {
                    used[board[(br + dr) * n + (bc + dc)]] = true
                }
            }
            return (1..n).filter { !used[it] }
        }

        fun solve() {
            if (found >= limit || stepBudget[0] <= 0) return
            stepBudget[0]--

            var bestPos = -1
            var bestCands: List<Int> = emptyList()
            for (i in board.indices) {
                if (board[i] != 0) continue
                val c = candidates(i)
                if (c.isEmpty()) return
                if (bestPos == -1 || c.size < bestCands.size) {
                    bestPos = i
                    bestCands = c
                    if (c.size == 1) break
                }
            }

            if (bestPos == -1) {
                found++
                return
            }

            for (num in bestCands) {
                board[bestPos] = num
                solve()
                if (found >= limit || stepBudget[0] <= 0) return
            }
            board[bestPos] = 0
        }

        solve()
        return found
    }

    fun encodeState(state: SudokuState): String {
        val notesEncoded = state.notes.joinToString(",") { set ->
            set.sorted().joinToString("")
        }
        return listOf(
            state.mode.name,
            state.puzzle.joinToString(","),
            state.solution.joinToString(","),
            state.values.joinToString(","),
            notesEncoded,
            state.mistakes.toString(),
            state.hintsLeft.toString(),
            state.elapsedMs.coerceAtLeast(0L).toString(),
            if (state.isCompleted) "1" else "0",
            if (state.isFailed) "1" else "0",
            state.dateKey
        ).joinToString("|")
    }

    fun decodeState(raw: String?): SudokuState? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val parts = raw.split("|")
            if (parts.size != 11) return null
            val mode = Mode.fromName(parts[0])
            val expected = mode.size * mode.size
            val puzzle = parts[1].split(",").map { it.toInt() }
            val solution = parts[2].split(",").map { it.toInt() }
            val values = parts[3].split(",").map { it.toInt() }
            if (puzzle.size != expected || solution.size != expected || values.size != expected) return null
            val notesRaw = parts[4].split(",")
            if (notesRaw.size != expected) return null
            val notes = notesRaw.map { tok ->
                tok.mapNotNull { ch -> ch.digitToIntOrNull()?.takeIf { it in 1..mode.size } }.toSet()
            }
            SudokuState(
                mode = mode,
                puzzle = puzzle,
                solution = solution,
                values = values,
                notes = notes,
                mistakes = parts[5].toInt().coerceAtLeast(0),
                hintsLeft = parts[6].toInt().coerceIn(0, 3),
                elapsedMs = parts[7].toLong().coerceAtLeast(0L),
                isCompleted = parts[8] == "1",
                isFailed = parts[9] == "1",
                dateKey = parts[10]
            )
        }.getOrNull()
    }
}
