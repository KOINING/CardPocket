package com.koining.cardpocket.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SolitaireRoguelikeEngineTest {

    @Test
    fun canStackOn_enforcesAlternatingColorAndDescendingRank() {
        val red8 = SolitaireRoguelikeEngine.Card(1, 8, SolitaireRoguelikeEngine.Suit.HEARTS)
        val black7 = SolitaireRoguelikeEngine.Card(2, 7, SolitaireRoguelikeEngine.Suit.SPADES)
        val red7 = SolitaireRoguelikeEngine.Card(3, 7, SolitaireRoguelikeEngine.Suit.DIAMONDS)
        val king = SolitaireRoguelikeEngine.Card(4, 13, SolitaireRoguelikeEngine.Suit.CLUBS)
        val ace = SolitaireRoguelikeEngine.Card(5, 1, SolitaireRoguelikeEngine.Suit.HEARTS)

        assertTrue(SolitaireRoguelikeEngine.canStackOn(black7, red8, emptyList()))
        assertFalse(SolitaireRoguelikeEngine.canStackOn(red7, red8, emptyList()))
        assertTrue(SolitaireRoguelikeEngine.canStackOn(king, null, emptyList()))
        assertFalse(SolitaireRoguelikeEngine.canStackOn(red7, null, emptyList()))
        assertTrue(SolitaireRoguelikeEngine.canStackOn(red7, null, listOf(SolitaireRoguelikeEngine.PerkId.ANY_ON_EMPTY)))
        assertTrue(SolitaireRoguelikeEngine.canStackOn(ace, king, listOf(SolitaireRoguelikeEngine.PerkId.ACE_WRAP)))
    }

    @Test
    fun scorePreview_appliesPerksAndKingChallenges() {
        val chain = listOf(
            SolitaireRoguelikeEngine.Card(1, 9, SolitaireRoguelikeEngine.Suit.SPADES),
            SolitaireRoguelikeEngine.Card(2, 8, SolitaireRoguelikeEngine.Suit.HEARTS),
            SolitaireRoguelikeEngine.Card(3, 7, SolitaireRoguelikeEngine.Suit.CLUBS)
        )
        val baseState = SolitaireRoguelikeEngine.RunState(
            tableau = listOf(chain, emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
            perks = listOf(SolitaireRoguelikeEngine.PerkId.RAINBOW_MULT)
        )
        val preview = SolitaireRoguelikeEngine.calculateScorePreview(baseState)
        assertTrue(preview.totalScore > 0.0)
        assertEquals(1, preview.chainCount)
        assertEquals(3, preview.maxChainLength)
        assertTrue(SolitaireRoguelikeEngine.PerkId.RAINBOW_MULT in preview.triggeredPerks)

        val taxed = baseState.copy(kingChallenge = SolitaireRoguelikeEngine.KingChallenge.SHORT_CHAIN_TAX)
        val taxedPreview = SolitaireRoguelikeEngine.calculateScorePreview(taxed)
        assertEquals(0.0, taxedPreview.totalScore, 0.001)

        val sameColorChain = listOf(
            SolitaireRoguelikeEngine.Card(4, 9, SolitaireRoguelikeEngine.Suit.SPADES),
            SolitaireRoguelikeEngine.Card(5, 8, SolitaireRoguelikeEngine.Suit.CLUBS),
            SolitaireRoguelikeEngine.Card(6, 7, SolitaireRoguelikeEngine.Suit.SPADES)
        )
        val sameColorState = SolitaireRoguelikeEngine.RunState(
            tableau = listOf(sameColorChain, emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
            perks = listOf(SolitaireRoguelikeEngine.PerkId.RAINBOW_MULT),
            kingChallenge = SolitaireRoguelikeEngine.KingChallenge.SAME_COLOR_OATH
        )
        val sameColorPreview = SolitaireRoguelikeEngine.calculateScorePreview(sameColorState)
        assertTrue(SolitaireRoguelikeEngine.PerkId.RAINBOW_MULT in sameColorPreview.triggeredPerks)
    }

    @Test
    fun colorFlipItem_turnsInvalidMatchIntoValidStack() {
        val state = SolitaireRoguelikeEngine.RunState(
            tableau = listOf(
                listOf(SolitaireRoguelikeEngine.Card(1, 8, SolitaireRoguelikeEngine.Suit.HEARTS)),
                listOf(SolitaireRoguelikeEngine.Card(2, 7, SolitaireRoguelikeEngine.Suit.DIAMONDS)),
                emptyList(), emptyList(), emptyList(), emptyList()
            ),
            items = mapOf(SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP to 1)
        )
        // Red 7 on Red 8 should fail before color flip
        assertNull(
            SolitaireRoguelikeEngine.moveSelection(
                state,
                SolitaireRoguelikeEngine.Selection(colIndex = 1, startRow = 0),
                targetCol = 0
            )
        )
        val flipped = SolitaireRoguelikeEngine.useItemOnCard(
            state,
            SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP,
            SolitaireRoguelikeEngine.Selection(colIndex = 1, startRow = 0)
        )
        assertNotNull(flipped)
        val moved = SolitaireRoguelikeEngine.moveSelection(
            flipped!!,
            SolitaireRoguelikeEngine.Selection(colIndex = 1, startRow = 0),
            targetCol = 0
        )
        assertNotNull(moved)
        assertEquals(2, moved!!.tableau[0].size)
    }

    @Test
    fun submitScoreHand_reachesShopAndAwardsMetaCoins() {
        val state = SolitaireRoguelikeEngine.RunState(
            stage = 1,
            targetScore = 40.0,
            handsLeft = 3,
            coins = 5,
            tableau = listOf(
                listOf(
                    SolitaireRoguelikeEngine.Card(1, 13, SolitaireRoguelikeEngine.Suit.SPADES),
                    SolitaireRoguelikeEngine.Card(2, 12, SolitaireRoguelikeEngine.Suit.HEARTS),
                    SolitaireRoguelikeEngine.Card(3, 11, SolitaireRoguelikeEngine.Suit.CLUBS)
                ),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            )
        )
        val (next, preview, meta) = SolitaireRoguelikeEngine.submitScoreHand(
            state,
            SolitaireRoguelikeEngine.MetaProgress(),
            Random(7)
        )
        assertTrue(preview.totalScore >= 40.0)
        assertEquals(SolitaireRoguelikeEngine.Phase.SHOP, next.phase)
        assertTrue(next.shopOffers.isNotEmpty())
        assertTrue(meta.metaCoins > 0)
    }

    @Test
    fun encodeDecode_roundTripsRunAndMeta() {
        val run = SolitaireRoguelikeEngine.newRun(
            meta = SolitaireRoguelikeEngine.MetaProgress(metaCoins = 12),
            random = Random(42)
        )
        val decoded = SolitaireRoguelikeEngine.decodeRun(SolitaireRoguelikeEngine.encodeRun(run))
        assertNotNull(decoded)
        assertEquals(run.stage, decoded!!.stage)
        assertEquals(run.tableau, decoded.tableau)
        assertEquals(run.items, decoded.items)

        val meta = SolitaireRoguelikeEngine.MetaProgress(metaCoins = 55, extraPerkSlotLevel = 1, bestStage = 4)
        val decodedMeta = SolitaireRoguelikeEngine.decodeMeta(SolitaireRoguelikeEngine.encodeMeta(meta))
        assertEquals(meta, decodedMeta)
    }

    @Test
    fun stage2And3_featuresWorkCorrectly() {
        // 130+ perks available in pool
        assertTrue(SolitaireRoguelikeEngine.PerkId.entries.size >= 130)

        // Starter decks
        val alchemist = SolitaireRoguelikeEngine.newRun(deck = SolitaireRoguelikeEngine.StarterDeck.ALCHEMIST, random = Random(1))
        assertEquals(12, alchemist.coins)
        val trickster = SolitaireRoguelikeEngine.newRun(deck = SolitaireRoguelikeEngine.StarterDeck.TRICKSTER, random = Random(1))
        assertTrue(SolitaireRoguelikeEngine.PerkId.FLIP_MASTER in trickster.perks)
        assertTrue((trickster.items[SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP] ?: 0) >= 3)

        // Daily seed determinism
        val d1 = java.time.LocalDate.of(2026, 12, 29)
        val dailyA = SolitaireRoguelikeEngine.newRun(isDaily = true, dailyDate = d1)
        val dailyB = SolitaireRoguelikeEngine.newRun(isDaily = true, dailyDate = d1)
        assertEquals(dailyA.tableau, dailyB.tableau)
        assertEquals(dailyA.stock, dailyB.stock)

        // Glass totem boosts score multiplier
        val plain = SolitaireRoguelikeEngine.RunState(
            tableau = listOf(
                listOf(
                    SolitaireRoguelikeEngine.Card(1, 9, SolitaireRoguelikeEngine.Suit.SPADES),
                    SolitaireRoguelikeEngine.Card(2, 8, SolitaireRoguelikeEngine.Suit.HEARTS)
                ),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            )
        )
        val withGlass = plain.copy(
            tableau = listOf(
                listOf(
                    SolitaireRoguelikeEngine.Card(1, 9, SolitaireRoguelikeEngine.Suit.SPADES, totem = SolitaireRoguelikeEngine.Totem.GLASS),
                    SolitaireRoguelikeEngine.Card(2, 8, SolitaireRoguelikeEngine.Suit.HEARTS)
                ),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            )
        )
        assertTrue(
            SolitaireRoguelikeEngine.calculateScorePreview(withGlass).totalScore >
                SolitaireRoguelikeEngine.calculateScorePreview(plain).totalScore
        )

        // Locked column rejects moves
        val lockedState = plain.copy(lockedColumnIndex = 5)
        assertNull(
            SolitaireRoguelikeEngine.moveSelection(
                lockedState,
                SolitaireRoguelikeEngine.Selection(colIndex = 0, startRow = 1),
                targetCol = 5
            )
        )
    }

    @Test
    fun sellPerkAndRedraw_workCleanly() {
        val withPerk = SolitaireRoguelikeEngine.RunState(
            stage = 2,
            coins = 4,
            handsLeft = 2,
            maxHands = 4,
            perks = listOf(SolitaireRoguelikeEngine.PerkId.EXTRA_HAND, SolitaireRoguelikeEngine.PerkId.RED_BOOST),
            items = mapOf(
                SolitaireRoguelikeEngine.PowerItemType.TOTEM_ECHO to 1,
                SolitaireRoguelikeEngine.PowerItemType.TOTEM_IRON to 1
            ),
            tableau = listOf(
                listOf(SolitaireRoguelikeEngine.Card(1, 5, SolitaireRoguelikeEngine.Suit.SPADES)),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            ),
            stock = List(12) { idx ->
                SolitaireRoguelikeEngine.Card(10 + idx, (idx % 13) + 1, SolitaireRoguelikeEngine.Suit.HEARTS)
            }
        )
        val afterSell = SolitaireRoguelikeEngine.sellPerk(withPerk, SolitaireRoguelikeEngine.PerkId.EXTRA_HAND)
        assertNotNull(afterSell)
        assertFalse(SolitaireRoguelikeEngine.PerkId.EXTRA_HAND in afterSell!!.perks)
        assertEquals(3, afterSell.maxHands)
        assertTrue(afterSell.coins > withPerk.coins)

        val echoed = SolitaireRoguelikeEngine.useItemOnCard(
            afterSell,
            SolitaireRoguelikeEngine.PowerItemType.TOTEM_ECHO,
            SolitaireRoguelikeEngine.Selection(colIndex = 0, startRow = 0)
        )
        assertEquals(SolitaireRoguelikeEngine.Totem.ECHO, echoed?.tableau?.get(0)?.get(0)?.totem)

        val (redrawn, _) = SolitaireRoguelikeEngine.redrawBoardOnZeroScore(
            echoed!!,
            SolitaireRoguelikeEngine.MetaProgress(),
            Random(5)
        )
        assertEquals(1, redrawn.handsLeft)
        assertTrue(redrawn.tableau.any { it.isNotEmpty() })
    }

    @Test
    fun shopLock_escalatesCostPersistsAcrossRerollAndClearsOnBuy() {
        val offers = listOf(
            SolitaireRoguelikeEngine.ShopOffer(id = "o1", perk = SolitaireRoguelikeEngine.PerkId.RED_BOOST, cost = 4),
            SolitaireRoguelikeEngine.ShopOffer(id = "o2", perk = SolitaireRoguelikeEngine.PerkId.BLACK_BOOST, cost = 4),
            SolitaireRoguelikeEngine.ShopOffer(id = "o3", item = SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP, cost = 2),
            SolitaireRoguelikeEngine.ShopOffer(id = "o4", item = SolitaireRoguelikeEngine.PowerItemType.RANK_UP, cost = 2)
        )
        var state = SolitaireRoguelikeEngine.RunState(
            stage = 1,
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 10,
            rerollCost = 2,
            shopOffers = offers
        )
        assertEquals(1, SolitaireRoguelikeEngine.lockCostFor(state))

        // First lock costs 1 coin -> 9 left, next lock costs 2
        state = SolitaireRoguelikeEngine.toggleLockOffer(state, "o1")!!
        assertEquals(9, state.coins)
        assertTrue(state.shopOffers.first { it.id == "o1" }.locked)
        assertEquals(2, SolitaireRoguelikeEngine.lockCostFor(state))

        // Second lock costs 2 coins -> 7 left, next lock costs 3
        state = SolitaireRoguelikeEngine.toggleLockOffer(state, "o2")!!
        assertEquals(7, state.coins)
        assertTrue(state.shopOffers.first { it.id == "o2" }.locked)
        assertEquals(3, SolitaireRoguelikeEngine.lockCostFor(state))

        // Insufficient coins blocks locking
        val broke = state.copy(coins = 2)
        assertNull(SolitaireRoguelikeEngine.toggleLockOffer(broke, "o3"))

        // Unlock is free and does not refund coins
        val unlocked = SolitaireRoguelikeEngine.toggleLockOffer(state, "o2")!!
        assertEquals(7, unlocked.coins)
        assertFalse(unlocked.shopOffers.first { it.id == "o2" }.locked)
        assertEquals(2, SolitaireRoguelikeEngine.lockCostFor(unlocked))

        // Locked unpurchased offer survives rerollShop
        val rerolled = SolitaireRoguelikeEngine.rerollShop(unlocked, Random(11))!!
        assertTrue(rerolled.shopOffers.any { it.id == "o1" && it.locked })

        // Buying a locked offer clears locked = false
        val bought = SolitaireRoguelikeEngine.buyOffer(rerolled, "o1")!!
        assertTrue(SolitaireRoguelikeEngine.PerkId.RED_BOOST in bought.perks)
        assertFalse(bought.shopOffers.first { it.id == "o1" }.locked)
    }

    @Test
    fun hasAnyValidMove_detectsDeadlockAndAvailableMoves() {
        val stuck = SolitaireRoguelikeEngine.RunState(
            tableau = listOf(
                listOf(SolitaireRoguelikeEngine.Card(1, 2, SolitaireRoguelikeEngine.Suit.SPADES)),
                listOf(SolitaireRoguelikeEngine.Card(2, 2, SolitaireRoguelikeEngine.Suit.HEARTS)),
                listOf(SolitaireRoguelikeEngine.Card(3, 5, SolitaireRoguelikeEngine.Suit.CLUBS)),
                listOf(SolitaireRoguelikeEngine.Card(4, 5, SolitaireRoguelikeEngine.Suit.DIAMONDS)),
                listOf(SolitaireRoguelikeEngine.Card(5, 9, SolitaireRoguelikeEngine.Suit.SPADES)),
                listOf(SolitaireRoguelikeEngine.Card(6, 9, SolitaireRoguelikeEngine.Suit.HEARTS))
            ),
            stock = emptyList(),
            waste = emptyList()
        )
        assertFalse(SolitaireRoguelikeEngine.hasAnyValidMove(stuck))

        val withStock = stuck.copy(
            stock = listOf(SolitaireRoguelikeEngine.Card(99, 7, SolitaireRoguelikeEngine.Suit.SPADES))
        )
        assertTrue(SolitaireRoguelikeEngine.hasAnyValidMove(withStock))

        val withMove = stuck.copy(
            tableau = listOf(
                listOf(SolitaireRoguelikeEngine.Card(1, 8, SolitaireRoguelikeEngine.Suit.HEARTS)),
                listOf(SolitaireRoguelikeEngine.Card(2, 7, SolitaireRoguelikeEngine.Suit.SPADES)),
                listOf(SolitaireRoguelikeEngine.Card(3, 5, SolitaireRoguelikeEngine.Suit.CLUBS)),
                listOf(SolitaireRoguelikeEngine.Card(4, 5, SolitaireRoguelikeEngine.Suit.DIAMONDS)),
                listOf(SolitaireRoguelikeEngine.Card(5, 9, SolitaireRoguelikeEngine.Suit.SPADES)),
                listOf(SolitaireRoguelikeEngine.Card(6, 9, SolitaireRoguelikeEngine.Suit.HEARTS))
            )
        )
        assertTrue(SolitaireRoguelikeEngine.hasAnyValidMove(withMove))
    }

    @Test
    fun newStarterDecksAndAchievements_workCorrectly() {
        val gambler = SolitaireRoguelikeEngine.newRun(deck = SolitaireRoguelikeEngine.StarterDeck.GAMBLER, random = Random(3))
        assertTrue(gambler.maxHands >= 4)
        val royal = SolitaireRoguelikeEngine.newRun(deck = SolitaireRoguelikeEngine.StarterDeck.ROYAL, random = Random(3))
        assertTrue(SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN in royal.perks)
        val echo = SolitaireRoguelikeEngine.newRun(deck = SolitaireRoguelikeEngine.StarterDeck.ECHO, random = Random(3))
        assertTrue((echo.items[SolitaireRoguelikeEngine.PowerItemType.TOTEM_ECHO] ?: 0) >= 1)

        val highRun = SolitaireRoguelikeEngine.RunState(
            stage = 5,
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 30,
            bestChainLength = 10,
            bestSingleHandScore = 3200.0,
            bossesDefeated = 3,
            perks = SolitaireRoguelikeEngine.PerkId.entries.take(10),
            shopOffers = listOf(
                SolitaireRoguelikeEngine.ShopOffer("a", perk = SolitaireRoguelikeEngine.PerkId.RED_BOOST, cost = 4, locked = true),
                SolitaireRoguelikeEngine.ShopOffer("b", perk = SolitaireRoguelikeEngine.PerkId.BLACK_BOOST, cost = 4, locked = true)
            )
        )
        val unlocked = SolitaireRoguelikeEngine.evaluateAchievements(highRun, SolitaireRoguelikeEngine.MetaProgress())
        assertTrue("FIRST_STAGE" in unlocked)
        assertTrue("STAGE_5" in unlocked)
        assertTrue("CHAIN_6" in unlocked)
        assertTrue("CHAIN_8" in unlocked)
        assertTrue("CHAIN_10" in unlocked)
        assertTrue("SCORE_1000" in unlocked)
        assertTrue("SCORE_3000" in unlocked)
        assertTrue("BOSS_1" in unlocked)
        assertTrue("BOSS_3" in unlocked)
        assertTrue("PERKS_10" in unlocked)
        assertTrue("RICH_25" in unlocked)
        assertTrue("FULL_LOCK" in unlocked)

        var meta = SolitaireRoguelikeEngine.MetaProgress(metaCoins = 100)
        meta = SolitaireRoguelikeEngine.upgradeMeta(meta, "hand")!!
        meta = SolitaireRoguelikeEngine.upgradeMeta(meta, "reroll")!!
        meta = SolitaireRoguelikeEngine.upgradeMeta(meta, "rankup")!!
        val upgradedRun = SolitaireRoguelikeEngine.newRun(meta = meta, random = Random(7))
        assertEquals(4, upgradedRun.maxHands)
        assertEquals(1, upgradedRun.rerollCost)
        assertEquals(2, upgradedRun.items[SolitaireRoguelikeEngine.PowerItemType.RANK_UP])
    }

    @Test
    fun hintRewardsStreakAndHistory_workCorrectly() {
        // Smart hint prefers valid move
        val state = SolitaireRoguelikeEngine.RunState(
            tableau = listOf(
                listOf(SolitaireRoguelikeEngine.Card(1, 8, SolitaireRoguelikeEngine.Suit.HEARTS)),
                listOf(SolitaireRoguelikeEngine.Card(2, 7, SolitaireRoguelikeEngine.Suit.SPADES)),
                emptyList(), emptyList(), emptyList(), emptyList()
            ),
            stock = emptyList(),
            waste = emptyList()
        )
        val hint = SolitaireRoguelikeEngine.findHintMove(state)
        assertNotNull(hint)
        assertEquals(1, hint!!.selection.colIndex)
        assertEquals(0, hint.targetCol)

        // Achievement reward grants meta coins once
        val baseMeta = SolitaireRoguelikeEngine.MetaProgress(metaCoins = 0)
        val clearedRun = state.copy(stage = 1, phase = SolitaireRoguelikeEngine.Phase.SHOP)
        val (rewarded, newlyUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(clearedRun, baseMeta)
        assertTrue("FIRST_STAGE" in newlyUnlocked)
        assertEquals(3, rewarded.metaCoins)
        val (secondPass, secondUnlocked) = SolitaireRoguelikeEngine.applyAchievementRewards(clearedRun, rewarded)
        assertTrue(secondUnlocked.isEmpty())
        assertEquals(3, secondPass.metaCoins)

        // Daily streak increments on consecutive days and keeps max 7 entries
        val day1 = SolitaireRoguelikeEngine.updateDailyStreak(baseMeta, "20261228", 500.0, 3)
        assertEquals(1, day1.dailyStreak)
        val day2 = SolitaireRoguelikeEngine.updateDailyStreak(day1, "20261229", 800.0, 4)
        assertEquals(2, day2.dailyStreak)
        assertEquals(800.0, day2.dailyBestScore, 0.001)
        assertEquals(2, day2.dailyHistory.size)

        // Recent runs capped at 10
        var histMeta = baseMeta
        repeat(12) { idx ->
            histMeta = SolitaireRoguelikeEngine.recordRunHistory(
                state.copy(stage = idx + 1, bestSingleHandScore = 100.0 * (idx + 1)),
                histMeta,
                dateKey = "20261229"
            )
        }
        assertEquals(10, histMeta.recentRuns.size)
        assertEquals(12, histMeta.recentRuns.first().stage)
    }

    @Test
    fun paidTableActions_spendCoinsAndMutateBoard() {
        val base = SolitaireRoguelikeEngine.RunState(
            coins = 6,
            tableau = listOf(
                listOf(SolitaireRoguelikeEngine.Card(1, 8, SolitaireRoguelikeEngine.Suit.HEARTS)),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            ),
            stock = emptyList(),
            waste = emptyList()
        )
        val sel = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = 0, startRow = 0)

        // RANK_UP increments 8 -> 9 and deducts 2 coins
        val up = SolitaireRoguelikeEngine.usePaidTableAction(base, SolitaireRoguelikeEngine.PaidTableAction.RANK_UP, sel)
        assertNotNull(up)
        assertEquals(4, up!!.coins)
        assertEquals(9, up.tableau[0][0].rank)

        // COLOR_FLIP toggles red/black and deducts 2 coins
        val flipped = SolitaireRoguelikeEngine.usePaidTableAction(up, SolitaireRoguelikeEngine.PaidTableAction.COLOR_FLIP, sel)
        assertNotNull(flipped)
        assertEquals(2, flipped!!.coins)
        assertTrue(flipped.tableau[0][0].colorFlipped)

        // RANK_DOWN decrements 9 -> 8 and deducts 2 coins
        val down = SolitaireRoguelikeEngine.usePaidTableAction(flipped, SolitaireRoguelikeEngine.PaidTableAction.RANK_DOWN, sel)
        assertNotNull(down)
        assertEquals(0, down!!.coins)
        assertEquals(8, down.tableau[0][0].rank)

        // Insufficient coins returns null
        assertNull(SolitaireRoguelikeEngine.usePaidTableAction(down, SolitaireRoguelikeEngine.PaidTableAction.RANK_UP, sel))
    }

    @Test
    fun ruleBendingCards_workCorrectly() {
        val aceHearts = SolitaireRoguelikeEngine.Card(1, 1, SolitaireRoguelikeEngine.Suit.HEARTS)
        val aceSpades = SolitaireRoguelikeEngine.Card(2, 1, SolitaireRoguelikeEngine.Suit.SPADES)
        val fiveClubs = SolitaireRoguelikeEngine.Card(3, 5, SolitaireRoguelikeEngine.Suit.CLUBS)
        val fourHearts = SolitaireRoguelikeEngine.Card(4, 4, SolitaireRoguelikeEngine.Suit.HEARTS)

        // SWEET_TREAT allows Ace on Ace
        assertFalse(SolitaireRoguelikeEngine.canStackOn(aceSpades, aceHearts, emptyList()))
        assertTrue(SolitaireRoguelikeEngine.canStackOn(aceSpades, aceHearts, listOf(SolitaireRoguelikeEngine.PerkId.SWEET_TREAT)))

        // WILD_CARD transforms selected card into wild connector
        val state = SolitaireRoguelikeEngine.RunState(
            tableau = listOf(
                listOf(fiveClubs, fourHearts),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            ),
            stock = emptyList(),
            waste = emptyList(),
            items = mapOf(
                SolitaireRoguelikeEngine.PowerItemType.WILD_CARD to 1,
                SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK to 1
            )
        )
        val wildState = SolitaireRoguelikeEngine.useItemOnCard(
            state,
            SolitaireRoguelikeEngine.PowerItemType.WILD_CARD,
            SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = 0, startRow = 1)
        )
        assertNotNull(wildState)
        assertTrue(wildState!!.tableau[0][1].wild)

        // DUPLICATE_STACK clones movable tail stack into stock
        val dupState = SolitaireRoguelikeEngine.useItemOnCard(
            wildState,
            SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK,
            SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = 0, startRow = 0)
        )
        assertNotNull(dupState)
        assertEquals(2, dupState!!.stock.size)
        assertTrue(dupState.stock.all { !it.faceUp })
    }

    @Test
    fun bossPreviewRarityAndSkipStage_workCorrectly() {
        val (bossStage, bossChallenge) = SolitaireRoguelikeEngine.nextKingChallengePreview(1)
        assertEquals(3, bossStage)
        assertEquals(bossChallenge, SolitaireRoguelikeEngine.kingChallengeForStage(3))

        assertEquals(SolitaireRoguelikeEngine.PerkRarity.COMMON, SolitaireRoguelikeEngine.perkRarity(SolitaireRoguelikeEngine.PerkId.RED_BOOST))
        assertEquals(SolitaireRoguelikeEngine.PerkRarity.RARE, SolitaireRoguelikeEngine.perkRarity(SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN))
        assertEquals(SolitaireRoguelikeEngine.PerkRarity.LEGENDARY, SolitaireRoguelikeEngine.perkRarity(SolitaireRoguelikeEngine.PerkId.SWEET_TREAT))

        // Can skip non-boss stage (stage 1 -> skip stage 2 -> enter stage 3 with +4 coins)
        val stage1Shop = SolitaireRoguelikeEngine.RunState(stage = 1, coins = 5, phase = SolitaireRoguelikeEngine.Phase.SHOP)
        val skipped = SolitaireRoguelikeEngine.skipToNextStage(stage1Shop)
        assertNotNull(skipped)
        assertEquals(3, skipped!!.stage)
        assertEquals(9, skipped.coins)
        assertEquals(SolitaireRoguelikeEngine.Phase.PLAYING, skipped.phase)

        // Cannot skip boss stage (stage 2 -> stage 3 is boss)
        val stage2Shop = SolitaireRoguelikeEngine.RunState(stage = 2, coins = 5, phase = SolitaireRoguelikeEngine.Phase.SHOP)
        assertNull(SolitaireRoguelikeEngine.skipToNextStage(stage2Shop))
    }

    @Test
    fun highStageTargetScore_remainsFiniteWithoutOverflow() {
        val s18 = SolitaireRoguelikeEngine.targetScoreForStage(18)
        val s60 = SolitaireRoguelikeEngine.targetScoreForStage(60)
        val s150 = SolitaireRoguelikeEngine.targetScoreForStage(150)
        assertTrue(s18.isFinite() && s18 > 100_000.0)
        assertTrue(s60.isFinite() && s60 <= SolitaireRoguelikeEngine.MAX_FINITE_SCORE)
        assertTrue(s150.isFinite() && s150 == SolitaireRoguelikeEngine.MAX_FINITE_SCORE)
    }

    @Test
    fun stage18Victory_setsHonorClearedAndSupportsEndlessOrHonorFinish() {
        val chain = listOf(
            SolitaireRoguelikeEngine.Card(id = 1, rank = 8, suit = SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(id = 2, rank = 7, suit = SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        )
        val stage18State = SolitaireRoguelikeEngine.RunState(
            stage = 18,
            targetScore = 10.0,
            currentScore = 0.0,
            handsLeft = 2,
            maxHands = 3,
            tableau = listOf(chain) + List(5) { emptyList() },
            perks = listOf(SolitaireRoguelikeEngine.PerkId.SEVEN_CROWN, SolitaireRoguelikeEngine.PerkId.SEVEN_GOLD),
            phase = SolitaireRoguelikeEngine.Phase.PLAYING
        )
        val (cleared, breakdown, metaAfter) = SolitaireRoguelikeEngine.submitScoreHand(
            stage18State,
            SolitaireRoguelikeEngine.MetaProgress(),
            Random(1)
        )
        assertEquals(SolitaireRoguelikeEngine.Phase.SHOP, cleared.phase)
        assertTrue(cleared.honorCleared18)
        assertFalse(cleared.isEndless)
        assertTrue(breakdown.xMult >= 1.35)
        assertTrue(breakdown.bonusCoins >= 1)
        assertTrue(SolitaireRoguelikeEngine.PerkId.SEVEN_CROWN in breakdown.triggeredPerks)
        assertTrue(SolitaireRoguelikeEngine.PerkId.SEVEN_GOLD in breakdown.triggeredPerks)

        val endless = SolitaireRoguelikeEngine.continueEndless(cleared)
        assertTrue(endless.isEndless)

        val (finished, finishMeta) = SolitaireRoguelikeEngine.finishHonorRun(cleared, metaAfter)
        assertEquals(SolitaireRoguelikeEngine.Phase.GAME_OVER, finished.phase)
        assertTrue(finishMeta.metaCoins >= metaAfter.metaCoins + 15)
    }

    @Test
    fun holdSlot_moveFromWasteAndRetrieveToValidColumn() {
        val kingBlack = SolitaireRoguelikeEngine.Card(id = 1, rank = 13, suit = SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val queenRed = SolitaireRoguelikeEngine.Card(id = 2, rank = 12, suit = SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val base = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            waste = listOf(queenRed),
            tableau = listOf(listOf(kingBlack), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
            holdCards = emptyList(),
            maxHoldSlots = 1
        )
        val stashed = SolitaireRoguelikeEngine.moveToHold(base, SolitaireRoguelikeEngine.Selection(fromWaste = true))
        assertNotNull(stashed)
        assertTrue(stashed!!.waste.isEmpty())
        assertEquals(listOf(queenRed), stashed.holdCards)
        // Cannot exceed maxHoldSlots
        assertFalse(SolitaireRoguelikeEngine.canMoveToHold(stashed, SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = 0, startRow = 0)))
        // Retrieve onto valid column (red Q on black K)
        val retrieved = SolitaireRoguelikeEngine.retrieveFromHold(stashed, 0, 0)
        assertNotNull(retrieved)
        assertTrue(retrieved!!.holdCards.isEmpty())
        assertEquals(2, retrieved.tableau[0].size)
        assertEquals(queenRed.id, retrieved.tableau[0].last().id)
    }

    @Test
    fun holdSlot_flipsUncoveredTableauCardAndRecyclesOnRedraw() {
        val hidden = SolitaireRoguelikeEngine.Card(id = 10, rank = 4, suit = SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = false)
        val top = SolitaireRoguelikeEngine.Card(id = 11, rank = 9, suit = SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = true)
        val base = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            handsLeft = 2,
            tableau = listOf(listOf(hidden, top), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
            stock = listOf(SolitaireRoguelikeEngine.Card(id = 12, rank = 3, suit = SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = false))
        )
        val stashed = SolitaireRoguelikeEngine.moveToHold(
            base,
            SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = 0, startRow = 1)
        )
        assertNotNull(stashed)
        assertEquals(1, stashed!!.tableau[0].size)
        assertTrue(stashed.tableau[0].first().faceUp)
        assertEquals(1, stashed.holdCards.size)
        val (redrawn, _) = SolitaireRoguelikeEngine.redrawBoardOnZeroScore(
            stashed,
            SolitaireRoguelikeEngine.MetaProgress(),
            kotlin.random.Random(42)
        )
        assertTrue(redrawn.holdCards.isEmpty())
        val totalCards = redrawn.stock.size + redrawn.waste.size + redrawn.tableau.flatten().size
        assertEquals(3, totalCards)
    }


    @Test
    fun dailyGoalsUseTodayProgressAndAwardOncePerDay() {
        val day1 = "2026-12-31"
        val day2 = "2027-01-01"
        val veteranMeta = SolitaireRoguelikeEngine.MetaProgress(
            metaCoins = 10,
            bestChainLength = 12,
            bestSingleScore = 999.0
        )
        // Lifetime records must NOT auto-complete today's daily goals
        val before = SolitaireRoguelikeEngine.dailyGoalsForDate(day1, run = null, meta = veteranMeta)
        assertEquals(3, before.size)
        assertTrue(before.none { it.isCompleted })

        // Completing a daily run reaching stage 4, 8-chain, 200 score, 3 perks, 1 boss completes all 3 goals
        val strongDailyRun = SolitaireRoguelikeEngine.RunState(
            isDaily = true,
            dailySeedKey = day1,
            stage = 4,
            bestChainLength = 8,
            bestSingleHandScore = 200.0,
            bossesDefeated = 1,
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.FLIP_MASTER,
                SolitaireRoguelikeEngine.PerkId.THREE_CHAIN_MULT,
                SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN
            )
        )
        val (afterClaim, claimed) = SolitaireRoguelikeEngine.applyDailyGoalRewards(strongDailyRun, veteranMeta, day1)
        assertEquals(3, claimed.size)
        assertEquals(10 + claimed.sumOf { it.rewardCoins }, afterClaim.metaCoins)

        // Calling again on the same day must NOT double-award
        val (afterRepeat, repeated) = SolitaireRoguelikeEngine.applyDailyGoalRewards(strongDailyRun, afterClaim, day1)
        assertTrue(repeated.isEmpty())
        assertEquals(afterClaim.metaCoins, afterRepeat.metaCoins)

        // Rolling to the next day resets daily goal progress
        val nextDayGoals = SolitaireRoguelikeEngine.dailyGoalsForDate(day2, run = null, meta = afterClaim)
        assertTrue(nextDayGoals.none { it.isCompleted })
    }

    @Test
    fun boosterExtraHandAndSellExtraPerkSlotKeepLimitsSymmetric() {
        val base = SolitaireRoguelikeEngine.newRun(deck = SolitaireRoguelikeEngine.StarterDeck.CLASSIC, random = kotlin.random.Random(7L))
            .copy(phase = SolitaireRoguelikeEngine.Phase.SHOP)
        val extraHandChoice = SolitaireRoguelikeEngine.BoosterChoice(id = "c_hand", perk = SolitaireRoguelikeEngine.PerkId.EXTRA_HAND)
        val afterBoosterHand = SolitaireRoguelikeEngine.claimBoosterChoice(base, extraHandChoice)
        assertNotNull(afterBoosterHand)
        assertEquals(base.maxHands + 1, afterBoosterHand!!.maxHands)

        val afterSellHand = SolitaireRoguelikeEngine.sellPerk(afterBoosterHand, SolitaireRoguelikeEngine.PerkId.EXTRA_HAND)
        assertNotNull(afterSellHand)
        assertEquals(base.maxHands, afterSellHand!!.maxHands)

        val extraSlotChoice = SolitaireRoguelikeEngine.BoosterChoice(id = "c_slot", perk = SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT)
        val afterBoosterSlot = SolitaireRoguelikeEngine.claimBoosterChoice(base, extraSlotChoice)
        assertNotNull(afterBoosterSlot)
        assertEquals(base.maxPerkSlots + 1, afterBoosterSlot!!.maxPerkSlots)

        val afterSellSlot = SolitaireRoguelikeEngine.sellPerk(afterBoosterSlot, SolitaireRoguelikeEngine.PerkId.EXTRA_PERK_SLOT)
        assertNotNull(afterSellSlot)
        assertEquals(base.maxPerkSlots, afterSellSlot!!.maxPerkSlots)

        val fullShopRun = base.copy(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 50,
            maxPerkSlots = 2,
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.FLIP_MASTER,
                SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN
            )
        )
        assertNull(
            SolitaireRoguelikeEngine.openBoosterPack(
                fullShopRun,
                SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK
            )
        )

        val lockedDupOffer = SolitaireRoguelikeEngine.ShopOffer(
            id = "dup_offer",
            perk = SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN,
            cost = 5,
            locked = true
        )
        val dupRun = base.copy(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 50,
            perks = listOf(SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN),
            shopOffers = listOf(lockedDupOffer)
        )
        assertNull(SolitaireRoguelikeEngine.buyOffer(dupRun, "dup_offer"))
        val refreshed = SolitaireRoguelikeEngine.generateShopOffers(
            ownedPerks = dupRun.perks,
            random = kotlin.random.Random(9L),
            preserved = dupRun.shopOffers
        )
        assertTrue(refreshed.none { it.perk == SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN })
    }

    @Test
    fun nonClearingHand_preservesCloneTotemAndRetriggerGrowth_andShopKeepsRerollDiscount() {
        val meta = SolitaireRoguelikeEngine.MetaProgress(starterRerollDiscountLevel = 1)
        val c1 = SolitaireRoguelikeEngine.Card(
            id = 101, suit = SolitaireRoguelikeEngine.Suit.SPADES, rank = 8, faceUp = true
        )
        val c2 = SolitaireRoguelikeEngine.Card(
            id = 102, suit = SolitaireRoguelikeEngine.Suit.HEARTS, rank = 7, faceUp = true,
            totem = SolitaireRoguelikeEngine.Totem.CLONE
        )
        val base = SolitaireRoguelikeEngine.newRun(meta = meta, random = kotlin.random.Random(11L)).copy(
            targetScore = 100000.0,
            handsLeft = 3,
            stock = emptyList(),
            waste = emptyList(),
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.SEVEN_WONDERS,
                SolitaireRoguelikeEngine.PerkId.SEVEN_RETRIGGER
            ),
            tableau = listOf(listOf(c1, c2), emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        val (afterNonClear, _, _) = SolitaireRoguelikeEngine.submitScoreHand(base, meta, kotlin.random.Random(11L))
        assertEquals(SolitaireRoguelikeEngine.Phase.PLAYING, afterNonClear.phase)
        // Retriggered 7 with SEVEN_WONDERS (+0.15 * 2 = +0.30)
        assertEquals(0.30, afterNonClear.sevenGrowthBonus, 1e-6)
        // CLONE totem added cloned card to stock (or refilled an empty column from stock)
        val allIds = (afterNonClear.stock + afterNonClear.tableau.flatten()).map { it.id }
        assertTrue(allIds.any { it >= base.nextCardId })

        // Clearing a stage preserves starterRerollDiscount (3 - 1 = 2)
        val clearRun = base.copy(targetScore = 1.0, perks = emptyList())
        val (shopRun, _, _) = SolitaireRoguelikeEngine.submitScoreHand(clearRun, meta, kotlin.random.Random(11L))
        assertEquals(SolitaireRoguelikeEngine.Phase.SHOP, shopRun.phase)
        assertEquals(2, shopRun.rerollCost)

        // Buying CHEAP_REROLL immediately decrements rerollCost in current shop
        val cheapOffer = SolitaireRoguelikeEngine.ShopOffer(
            id = "cheap_offer", perk = SolitaireRoguelikeEngine.PerkId.CHEAP_REROLL, cost = 4
        )
        val boughtCheap = SolitaireRoguelikeEngine.buyOffer(
            shopRun.copy(coins = 20, shopOffers = listOf(cheapOffer)),
            "cheap_offer"
        )
        assertNotNull(boughtCheap)
        assertEquals(1, boughtCheap!!.rerollCost)

        // hasAnyValidMove checks holdCards
        val holdCard = SolitaireRoguelikeEngine.Card(
            id = 201, suit = SolitaireRoguelikeEngine.Suit.HEARTS, rank = 6, faceUp = true
        )
        val colTop = SolitaireRoguelikeEngine.Card(
            id = 202, suit = SolitaireRoguelikeEngine.Suit.SPADES, rank = 7, faceUp = true
        )
        val holdOnlyRun = base.copy(
            stock = emptyList(),
            waste = emptyList(),
            holdCards = listOf(holdCard),
            tableau = listOf(listOf(colTop), emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        assertTrue(SolitaireRoguelikeEngine.hasAnyValidMove(holdOnlyRun))
    }

    @Test
    fun cheapReroll_boosterClaimAppliesDiscountAndSellRestoresInShop() {
        val metaDiscount1 = SolitaireRoguelikeEngine.MetaProgress(starterRerollDiscountLevel = 1)
        val shopState = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 20,
            rerollCost = 2,
            perks = emptyList(),
            maxPerkSlots = 5
        )
        val choice = SolitaireRoguelikeEngine.BoosterChoice(
            id = "bp_perk_0_CHEAP_REROLL",
            perk = SolitaireRoguelikeEngine.PerkId.CHEAP_REROLL
        )
        val claimed = SolitaireRoguelikeEngine.claimBoosterChoice(shopState, choice)
        assertNotNull(claimed)
        assertEquals(1, claimed!!.rerollCost)

        val sold = SolitaireRoguelikeEngine.sellPerk(claimed, SolitaireRoguelikeEngine.PerkId.CHEAP_REROLL, metaDiscount1)
        assertNotNull(sold)
        assertEquals(2, sold!!.rerollCost)

        // Non-shop phase guard on claimBoosterChoice
        val playingState = shopState.copy(phase = SolitaireRoguelikeEngine.Phase.PLAYING)
        assertNull(SolitaireRoguelikeEngine.claimBoosterChoice(playingState, choice))
    }

    @Test
    fun skipBoosterPack_incrementsTotalCoinsEarned() {
        val state = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 10,
            totalCoinsEarned = 10
        )
        val skipped = SolitaireRoguelikeEngine.skipBoosterPack(state, SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK)
        assertEquals(10 + SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK.skipRefund, skipped.coins)
        assertEquals(10 + SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK.skipRefund, skipped.totalCoinsEarned)
    }

    @Test
    fun dailyBestStage_persistsAfterTenNormalRuns() {
        var meta = SolitaireRoguelikeEngine.MetaProgress()
        val dailyRun = SolitaireRoguelikeEngine.RunState(stage = 7, isDaily = true)
        meta = SolitaireRoguelikeEngine.recordRunHistory(dailyRun, meta, dateKey = "20261230")
        assertEquals(7, meta.dailyBestStage)

        repeat(12) { idx ->
            val normalRun = SolitaireRoguelikeEngine.RunState(stage = 2, isDaily = false)
            meta = SolitaireRoguelikeEngine.recordRunHistory(normalRun, meta, dateKey = "20261231")
        }
        assertTrue(meta.recentRuns.none { it.isDaily })
        assertEquals(7, meta.dailyBestStage)
    }
}
