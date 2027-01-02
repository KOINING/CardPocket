package com.koining.cardpocket.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ClassicSolitaireEngineTest {

    @Test
    fun newGame_dealsStandardKlondikeLayout() {
        val state = ClassicSolitaireEngine.newGame(drawCount = 3, random = Random(42))
        assertEquals(7, state.tableau.size)
        assertEquals(4, state.foundations.size)
        assertEquals(3, state.drawCount)
        assertEquals(24, state.stock.size)
        assertEquals(52, state.tableau.flatten().size + state.stock.size + state.waste.size)
        state.tableau.forEachIndexed { idx, col ->
            assertEquals(idx + 1, col.size)
            assertTrue(col.last().faceUp)
            assertTrue(col.dropLast(1).all { !it.faceUp })
        }
    }

    @Test
    fun drawAndRecycle_preserveCardOrder() {
        val s0 = ClassicSolitaireEngine.newGame(drawCount = 3, random = Random(7))
        var cur = s0
        repeat(8) { cur = ClassicSolitaireEngine.draw(cur) }
        assertTrue(cur.stock.isEmpty())
        assertEquals(24, cur.waste.size)

        val recycled = ClassicSolitaireEngine.draw(cur)
        assertEquals(24, recycled.stock.size)
        assertTrue(recycled.waste.isEmpty())
    }

    @Test
    fun foundationAndTableauRules_enforceKlondikeConstraints() {
        val aceSpades = SolitaireRoguelikeEngine.Card(1, 1, SolitaireRoguelikeEngine.Suit.SPADES)
        val twoSpades = SolitaireRoguelikeEngine.Card(2, 2, SolitaireRoguelikeEngine.Suit.SPADES)
        val sevenHearts = SolitaireRoguelikeEngine.Card(3, 7, SolitaireRoguelikeEngine.Suit.HEARTS)
        val kingClubs = SolitaireRoguelikeEngine.Card(4, 13, SolitaireRoguelikeEngine.Suit.CLUBS)
        val hiddenCard = SolitaireRoguelikeEngine.Card(5, 9, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = false)

        val state = ClassicSolitaireEngine.State(
            tableau = listOf(
                listOf(hiddenCard, aceSpades),
                listOf(twoSpades),
                listOf(sevenHearts),
                emptyList(),
                emptyList(),
                emptyList(),
                listOf(kingClubs)
            )
        )

        // Cannot place 7 on empty column; only K
        assertNull(
            ClassicSolitaireEngine.moveToTableau(state, ClassicSolitaireEngine.Selection(colIndex = 2, startRow = 0), 3)
        )
        val kingMoved = ClassicSolitaireEngine.moveToTableau(
            state,
            ClassicSolitaireEngine.Selection(colIndex = 6, startRow = 0),
            3
        )
        assertNotNull(kingMoved)
        assertEquals(kingClubs.id, kingMoved!!.tableau[3].single().id)

        // Move Ace to Spades foundation (index 0) and reveal hidden card
        val afterAce = ClassicSolitaireEngine.moveToFoundation(
            state,
            ClassicSolitaireEngine.Selection(colIndex = 0, startRow = 1),
            0
        )
        assertNotNull(afterAce)
        assertEquals(1, afterAce!!.foundations[0].size)
        assertTrue(afterAce.tableau[0].single().faceUp)
        assertEquals(15, afterAce.score)

        // Cannot move 2♠ to ♥ foundation (index 1), can move to ♠ (index 0)
        assertNull(
            ClassicSolitaireEngine.moveToFoundation(afterAce, ClassicSolitaireEngine.Selection(colIndex = 1, startRow = 0), 1)
        )
        val afterTwo = ClassicSolitaireEngine.moveToFoundation(
            afterAce,
            ClassicSolitaireEngine.Selection(colIndex = 1, startRow = 0),
            0
        )
        assertNotNull(afterTwo)
        assertEquals(2, afterTwo!!.foundations[0].size)

        // Can pull card back from foundation onto valid tableau target (2♠ -> 3♥)
        val threeHearts = SolitaireRoguelikeEngine.Card(6, 3, SolitaireRoguelikeEngine.Suit.HEARTS)
        val withThree = afterTwo.copy(
            tableau = afterTwo.tableau.toMutableList().apply { set(4, listOf(threeHearts)) }
        )
        val pulledBack = ClassicSolitaireEngine.moveToTableau(
            withThree,
            ClassicSolitaireEngine.Selection(fromFoundation = 0),
            4
        )
        assertNotNull(pulledBack)
        assertEquals(1, pulledBack!!.foundations[0].size)
        assertEquals(2, pulledBack.tableau[4].size)
    }

    @Test
    fun hintAutoCompleteStatsAndSerialization_workCorrectly() {
        val aceSpades = SolitaireRoguelikeEngine.Card(1, 1, SolitaireRoguelikeEngine.Suit.SPADES)
        val state = ClassicSolitaireEngine.State(
            tableau = listOf(listOf(aceSpades), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
            elapsedSec = 95,
            moves = 42,
            drawCount = 3
        )
        val hint = ClassicSolitaireEngine.findHint(state)
        assertNotNull(hint)
        assertEquals(0, hint!!.toFoundation)
        assertTrue(ClassicSolitaireEngine.isAutoCompletable(state))

        val stepped = ClassicSolitaireEngine.autoCompleteStep(state)
        assertNotNull(stepped)
        assertEquals(1, stepped!!.foundations[0].size)
        assertFalse(ClassicSolitaireEngine.isAutoCompletable(stepped.copy(won = true)))

        val stats = ClassicSolitaireEngine.recordWin(ClassicSolitaireEngine.Stats(), state)
        assertEquals(1, stats.wins)
        assertEquals(95, stats.bestTimeSec)
        assertEquals(42, stats.fewestMoves)
        assertEquals(1, stats.draw3Wins)
        assertEquals(1, stats.currentStreak)

        val decoded = ClassicSolitaireEngine.decodeState(ClassicSolitaireEngine.encodeState(stepped))
        assertEquals(stepped, decoded)
        val decodedStats = ClassicSolitaireEngine.decodeStats(ClassicSolitaireEngine.encodeStats(stats))
        assertEquals(stats, decodedStats)
    }

    @Test
    fun deadEndDetectionHandlesBlockedTableauAndStockCycle() {
        val kingSpades = SolitaireRoguelikeEngine.Card(1, 13, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val queenHearts = SolitaireRoguelikeEngine.Card(2, 12, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val twoClubs = SolitaireRoguelikeEngine.Card(3, 2, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = false)
        val blocked = ClassicSolitaireEngine.State(
            tableau = listOf(
                listOf(kingSpades),
                listOf(queenHearts),
                emptyList(),
                emptyList(),
                emptyList(),
                emptyList(),
                emptyList()
            ),
            stock = listOf(twoClubs),
            drawCount = 1
        )
        // Queen of Hearts can stack on King of Spades -> valid move exists
        assertTrue(ClassicSolitaireEngine.hasAnyValidMove(blocked))

        val trulyBlocked = ClassicSolitaireEngine.State(
            tableau = listOf(
                listOf(SolitaireRoguelikeEngine.Card(10, 8, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)),
                listOf(SolitaireRoguelikeEngine.Card(11, 8, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true)),
                listOf(SolitaireRoguelikeEngine.Card(12, 8, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)),
                listOf(SolitaireRoguelikeEngine.Card(13, 8, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = true)),
                listOf(SolitaireRoguelikeEngine.Card(14, 10, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)),
                listOf(SolitaireRoguelikeEngine.Card(15, 10, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true)),
                listOf(SolitaireRoguelikeEngine.Card(16, 10, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true))
            ),
            stock = listOf(SolitaireRoguelikeEngine.Card(17, 5, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = false)),
            drawCount = 1
        )
        assertFalse(ClassicSolitaireEngine.hasAnyValidMove(trulyBlocked))
    }

    @Test
    fun findHint_skipsUselessPingPongBetweenEquivalentParents() {
        val state = ClassicSolitaireEngine.State(
            tableau = listOf(
                listOf(
                    SolitaireRoguelikeEngine.Card(1, 7, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
                    SolitaireRoguelikeEngine.Card(2, 6, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
                ),
                listOf(
                    SolitaireRoguelikeEngine.Card(3, 7, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true)
                ),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            ),
            stock = emptyList(),
            waste = emptyList()
        )
        assertNull(ClassicSolitaireEngine.findHint(state))
    }

    @Test
    fun standardKlondikeScoring_appliesFoundationPullbackAndRecyclePenalties() {
        val aceSpades = SolitaireRoguelikeEngine.Card(1, 1, SolitaireRoguelikeEngine.Suit.SPADES)
        val twoSpades = SolitaireRoguelikeEngine.Card(2, 2, SolitaireRoguelikeEngine.Suit.SPADES)
        val threeHearts = SolitaireRoguelikeEngine.Card(3, 3, SolitaireRoguelikeEngine.Suit.HEARTS)
        val base = ClassicSolitaireEngine.State(
            tableau = listOf(listOf(threeHearts), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
            foundations = listOf(listOf(aceSpades, twoSpades), emptyList(), emptyList(), emptyList()),
            score = 50
        )
        // Foundation -> Tableau deducts 15 points
        val pulled = ClassicSolitaireEngine.moveToTableau(base, ClassicSolitaireEngine.Selection(fromFoundation = 0), 0)
        assertNotNull(pulled)
        assertEquals(35, pulled!!.score)

        // Draw-1 recycle deducts 100 points (floored at 0)
        val draw1Done = ClassicSolitaireEngine.State(
            drawCount = 1,
            stock = emptyList(),
            waste = listOf(aceSpades, twoSpades),
            score = 120
        )
        val draw1Recycled = ClassicSolitaireEngine.draw(draw1Done)
        assertEquals(20, draw1Recycled.score)
        assertEquals(1, draw1Recycled.recycleCount)

        // Draw-3 recycle is free for first 3 recycles, -20 from 4th recycle onward
        var draw3 = ClassicSolitaireEngine.State(
            drawCount = 3,
            stock = emptyList(),
            waste = listOf(aceSpades),
            score = 100
        )
        repeat(3) {
            draw3 = ClassicSolitaireEngine.draw(draw3) // recycle -> stock
            draw3 = ClassicSolitaireEngine.draw(draw3) // draw -> waste
        }
        assertEquals(100, draw3.score)
        assertEquals(3, draw3.recycleCount)
        val fourthRecycle = ClassicSolitaireEngine.draw(draw3)
        assertEquals(80, fourthRecycle.score)
        assertEquals(4, fourthRecycle.recycleCount)
    }

    @Test
    fun draw1AutoComplete_clearsRemainingStockAndWasteWhileDraw3RequiresEmptyStock() {
        val aceSpades = SolitaireRoguelikeEngine.Card(1, 1, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val twoSpades = SolitaireRoguelikeEngine.Card(2, 2, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val threeSpades = SolitaireRoguelikeEngine.Card(3, 3, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = false)

        val draw1State = ClassicSolitaireEngine.State(
            tableau = listOf(listOf(twoSpades), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
            stock = listOf(threeSpades),
            waste = listOf(aceSpades),
            drawCount = 1
        )
        assertTrue(ClassicSolitaireEngine.isAutoCompletable(draw1State))

        // Draw-3 with cards still in stock should NOT be auto-completable
        assertFalse(ClassicSolitaireEngine.isAutoCompletable(draw1State.copy(drawCount = 3)))

        // Step Draw-1 auto-complete until all 3 cards reach Spades foundation
        var cur: ClassicSolitaireEngine.State? = draw1State
        var steps = 0
        while (cur != null && steps < 10) {
            val next = ClassicSolitaireEngine.autoCompleteStep(cur) ?: break
            cur = next
            steps++
        }
        assertNotNull(cur)
        assertEquals(3, cur!!.foundations[0].size)
        assertTrue(cur.stock.isEmpty())
        assertTrue(cur.waste.isEmpty())
        assertTrue(cur.tableau.flatten().isEmpty())

        // Draw-1 auto-complete recycling waste must NOT deduct the -100 manual recycle penalty
        val recycleState = ClassicSolitaireEngine.State(
            tableau = List(7) { emptyList() },
            stock = emptyList(),
            waste = listOf(aceSpades, twoSpades),
            drawCount = 1,
            score = 200
        )
        val afterAutoRecycle = ClassicSolitaireEngine.autoCompleteStep(recycleState)
        assertNotNull(afterAutoRecycle)
        assertEquals(200, afterAutoRecycle!!.score)
    }
}
