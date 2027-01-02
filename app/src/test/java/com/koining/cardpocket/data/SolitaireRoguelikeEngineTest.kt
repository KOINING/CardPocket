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
                    SolitaireRoguelikeEngine.Card(3, 11, SolitaireRoguelikeEngine.Suit.CLUBS),
                    SolitaireRoguelikeEngine.Card(4, 10, SolitaireRoguelikeEngine.Suit.DIAMONDS)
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
            cardsBought = 6,
            perks = SolitaireRoguelikeEngine.PerkId.entries.take(10)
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
        assertTrue("SHOP_BUY_6" in unlocked)

        // Fair-start baseline: legacy numerical stat levels do not inflate newRun stats,
        // and upgradeMeta is a disabled no-op under Royal XP Rank progression.
        val legacyMeta = SolitaireRoguelikeEngine.MetaProgress(
            metaCoins = 100,
            extraPerkSlotLevel = 2,
            starterHandLevel = 2,
            starterRerollDiscountLevel = 2,
            starterRankUpLevel = 2,
            starterCoinLevel = 3
        )
        assertEquals(null, SolitaireRoguelikeEngine.upgradeMeta(legacyMeta, "hand"))
        val fairRun = SolitaireRoguelikeEngine.newRun(meta = legacyMeta, random = Random(7))
        assertEquals(5, fairRun.maxPerkSlots)
        assertEquals(3, fairRun.maxHands)
        assertEquals(3, fairRun.rerollCost)
        assertEquals(6, fairRun.coins)
        assertEquals(1, fairRun.items[SolitaireRoguelikeEngine.PowerItemType.RANK_UP])
        assertEquals(5, legacyMeta.xpRank)
        assertTrue(SolitaireRoguelikeEngine.isDeckUnlocked(SolitaireRoguelikeEngine.StarterDeck.HALF_DECK, legacyMeta))
    }

    @Test
    fun hintRewardsStreakAndHistory_workCorrectly() {
        val state = SolitaireRoguelikeEngine.RunState(
            tableau = listOf(
                listOf(SolitaireRoguelikeEngine.Card(1, 8, SolitaireRoguelikeEngine.Suit.HEARTS)),
                listOf(SolitaireRoguelikeEngine.Card(2, 7, SolitaireRoguelikeEngine.Suit.SPADES)),
                emptyList(), emptyList(), emptyList(), emptyList()
            ),
            stock = emptyList(),
            waste = emptyList()
        )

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
    fun stockedSwitchers_startWithSupplyAndMutateBoard() {
        val freshRun = SolitaireRoguelikeEngine.newRun(SolitaireRoguelikeEngine.MetaProgress(), random = Random(99L))
        assertTrue((freshRun.items[SolitaireRoguelikeEngine.PowerItemType.RANK_UP] ?: 0) >= 1)
        assertTrue((freshRun.items[SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP] ?: 0) >= 1)
        assertTrue((freshRun.items[SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN] ?: 0) >= 1)
        assertEquals(3, SolitaireRoguelikeEngine.PowerItemType.RANK_UP.cost)

        val base = SolitaireRoguelikeEngine.RunState(
            items = mapOf(
                SolitaireRoguelikeEngine.PowerItemType.RANK_UP to 1,
                SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP to 1,
                SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN to 1
            ),
            tableau = listOf(
                listOf(SolitaireRoguelikeEngine.Card(1, 8, SolitaireRoguelikeEngine.Suit.HEARTS)),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            ),
            stock = emptyList(),
            waste = emptyList()
        )
        val sel = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = 0, startRow = 0)

        val up = SolitaireRoguelikeEngine.useItemOnCard(base, SolitaireRoguelikeEngine.PowerItemType.RANK_UP, sel)
        assertNotNull(up)
        assertEquals(0, up!!.items[SolitaireRoguelikeEngine.PowerItemType.RANK_UP] ?: 0)
        assertEquals(9, up.tableau[0][0].rank)

        val flipped = SolitaireRoguelikeEngine.useItemOnCard(up, SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP, sel)
        assertNotNull(flipped)
        assertTrue(flipped!!.tableau[0][0].colorFlipped)

        val down = SolitaireRoguelikeEngine.useItemOnCard(flipped, SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN, sel)
        assertNotNull(down)
        assertEquals(8, down!!.tableau[0][0].rank)

        // Out of stock falls back to coin-paid use (2 coins), and returns null when coins are insufficient
        val coinPaid = SolitaireRoguelikeEngine.useItemOnCard(down, SolitaireRoguelikeEngine.PowerItemType.RANK_UP, sel)
        assertNotNull(coinPaid)
        assertEquals(down.coins - 2, coinPaid!!.coins)
        assertNull(SolitaireRoguelikeEngine.useItemOnCard(down.copy(coins = 0), SolitaireRoguelikeEngine.PowerItemType.RANK_UP, sel))
    }

    @Test
    fun dropCell_discardsTopCardFlipsUnderneathAndExpandsWithPowerCard() {
        val hidden = SolitaireRoguelikeEngine.Card(1, 10, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = false)
        val blocker = SolitaireRoguelikeEngine.Card(2, 4, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val base = SolitaireRoguelikeEngine.RunState(
            maxDropCells = 1,
            dropsUsedThisTurn = 0,
            tableau = listOf(listOf(hidden, blocker), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
            stock = emptyList(),
            waste = emptyList()
        )
        val sel = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = 0, startRow = 1)
        assertTrue(SolitaireRoguelikeEngine.canDropCard(base, sel))

        val after = SolitaireRoguelikeEngine.dropCard(base, sel)
        assertNotNull(after)
        assertEquals(1, after!!.dropsUsedThisTurn)
        assertEquals(0, after.remainingDropsThisTurn)
        assertTrue(after.waste.any { it.id == 2 })
        assertTrue(after.tableau[0].single().faceUp)

        // Cannot exceed maxDropCells in same turn
        val selNext = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = 0, startRow = 0)
        assertFalse(SolitaireRoguelikeEngine.canDropCard(after, selNext))
        assertNull(SolitaireRoguelikeEngine.dropCard(after, selNext))

        // Buying EXTRA_DROP_CELL expands maxDropCells up to 3
        val shop = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 20,
            maxDropCells = 1,
            shopOffers = listOf(
                SolitaireRoguelikeEngine.ShopOffer(id = "drop_card", perk = SolitaireRoguelikeEngine.PerkId.EXTRA_DROP_CELL, cost = 7)
            )
        )
        val bought = SolitaireRoguelikeEngine.buyOffer(shop, "drop_card")!!
        assertEquals(2, bought.maxDropCells)
        assertTrue(SolitaireRoguelikeEngine.PerkId.EXTRA_DROP_CELL in bought.powerCards)
    }

    @Test
    fun newRuleBendingPowerCards_sameRankTwoStepAndSwitcherSupply() {
        val red7 = SolitaireRoguelikeEngine.Card(1, 7, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val black7 = SolitaireRoguelikeEngine.Card(2, 7, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val black9 = SolitaireRoguelikeEngine.Card(3, 9, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true)

        assertFalse(SolitaireRoguelikeEngine.canStackOn(red7, black7, emptyList()))
        assertTrue(SolitaireRoguelikeEngine.canStackOn(red7, black7, listOf(SolitaireRoguelikeEngine.PerkId.SAME_RANK_STACK)))

        assertFalse(SolitaireRoguelikeEngine.canStackOn(red7, black9, emptyList()))
        assertTrue(SolitaireRoguelikeEngine.canStackOn(red7, black9, listOf(SolitaireRoguelikeEngine.PerkId.TWO_STEP_BRIDGE)))

        // SWITCHER_SUPPLY grants +2 Switchers at start of each stage
        val runWithSupply = SolitaireRoguelikeEngine.RunState(
            stage = 2,
            powerCards = listOf(SolitaireRoguelikeEngine.PerkId.SWITCHER_SUPPLY),
            items = emptyMap()
        )
        val dealt = SolitaireRoguelikeEngine.dealStageBoard(runWithSupply, Random(42L))
        val switcherTotal = (dealt.items[SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP] ?: 0) +
            (dealt.items[SolitaireRoguelikeEngine.PowerItemType.RANK_UP] ?: 0) +
            (dealt.items[SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN] ?: 0)
        assertEquals(2, switcherTotal)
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
        val s2000 = SolitaireRoguelikeEngine.targetScoreForStage(2000)
        assertTrue(s18.isFinite() && s18 > 100_000.0)
        assertTrue(s60.isFinite() && s60 <= SolitaireRoguelikeEngine.MAX_FINITE_SCORE)
        assertTrue(s150.isFinite() && s150 <= SolitaireRoguelikeEngine.MAX_FINITE_SCORE)
        assertTrue(s2000.isFinite() && s2000 == SolitaireRoguelikeEngine.MAX_FINITE_SCORE)
    }

    @Test
    fun stage18Victory_setsHonorClearedAndSupportsEndlessOrHonorFinish() {
        val chain = listOf(
            SolitaireRoguelikeEngine.Card(id = 1, rank = 8, suit = SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(id = 2, rank = 7, suit = SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        )
        val stage18State = SolitaireRoguelikeEngine.RunState(
            stage = SolitaireRoguelikeEngine.HONOR_CLEAR_STAGE,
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
        assertTrue(breakdown.bonusMult >= 1.35)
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
            maxHoldSlots = 1,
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
        assertEquals(1, redrawn.holdCards.size)
        assertEquals(top.id, redrawn.holdCards.first().id)
        val totalCards = redrawn.stock.size + redrawn.waste.size + redrawn.holdCards.size + redrawn.tableau.flatten().size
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

        val allPowers = SolitaireRoguelikeEngine.PerkId.entries.filter { SolitaireRoguelikeEngine.isPowerCard(it) }
        val fullShopRun = base.copy(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 50,
            maxPerkSlots = 2,
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.FLIP_MASTER,
                SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN
            ),
            powerCards = allPowers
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
        // Retriggered 7 with SEVEN_WONDERS (1.20 + 0.12 * 2 = 1.44)
        assertEquals(1.44, afterNonClear.perkGrowthMults[SolitaireRoguelikeEngine.PerkId.SEVEN_WONDERS] ?: 0.0, 1e-6)
        // CLONE totem added cloned card to stock (or refilled an empty column from stock)
        val allIds = (afterNonClear.stock + afterNonClear.tableau.flatten()).map { it.id }
        assertTrue(allIds.any { it >= base.nextCardId })

        // Clearing a stage uses fair base shop reroll cost (3)
        val clearRun = base.copy(targetScore = 1.0, perks = emptyList())
        val (shopRun, _, _) = SolitaireRoguelikeEngine.submitScoreHand(clearRun, meta, kotlin.random.Random(11L))
        assertEquals(SolitaireRoguelikeEngine.Phase.SHOP, shopRun.phase)
        assertEquals(3, shopRun.rerollCost)

        // Buying CHEAP_REROLL immediately decrements rerollCost in current shop
        val cheapOffer = SolitaireRoguelikeEngine.ShopOffer(
            id = "cheap_offer", perk = SolitaireRoguelikeEngine.PerkId.CHEAP_REROLL, cost = 4
        )
        val boughtCheap = SolitaireRoguelikeEngine.buyOffer(
            shopRun.copy(coins = 20, shopOffers = listOf(cheapOffer)),
            "cheap_offer"
        )
        assertNotNull(boughtCheap)
        assertEquals(2, boughtCheap!!.rerollCost)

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
            rerollCost = 3,
            perks = emptyList(),
            maxPerkSlots = 5
        )
        val choice = SolitaireRoguelikeEngine.BoosterChoice(
            id = "bp_perk_0_CHEAP_REROLL",
            perk = SolitaireRoguelikeEngine.PerkId.CHEAP_REROLL
        )
        val claimed = SolitaireRoguelikeEngine.claimBoosterChoice(shopState, choice)
        assertNotNull(claimed)
        assertEquals(2, claimed!!.rerollCost)

        val sold = SolitaireRoguelikeEngine.sellPerk(claimed, SolitaireRoguelikeEngine.PerkId.CHEAP_REROLL, metaDiscount1)
        assertNotNull(sold)
        assertEquals(3, sold!!.rerollCost)

        // Non-shop phase guard on claimBoosterChoice
        val playingState = shopState.copy(phase = SolitaireRoguelikeEngine.Phase.PLAYING)
        assertNull(SolitaireRoguelikeEngine.claimBoosterChoice(playingState, choice))
    }

    @Test
    fun skipBoosterPack_incrementsTotalCoinsEarned() {
        val state = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 10,
            totalCoinsEarned = 10,
            pendingPackType = SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK,
            pendingPackChoices = listOf(
                SolitaireRoguelikeEngine.BoosterChoice("c1", perk = SolitaireRoguelikeEngine.PerkId.RED_BOOST)
            )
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

    @Test
    fun halfDeckAndFaceDownDeck_initializeCorrectly() {
        val half = SolitaireRoguelikeEngine.newRun(
            deck = SolitaireRoguelikeEngine.StarterDeck.HALF_DECK,
            random = Random(42)
        )
        val allHalfCards = half.tableau.flatten() + half.stock + half.waste + half.holdCards
        assertEquals(26, allHalfCards.size)
        assertTrue(allHalfCards.all { it.suit == SolitaireRoguelikeEngine.Suit.HEARTS || it.suit == SolitaireRoguelikeEngine.Suit.SPADES })

        val faceDown = SolitaireRoguelikeEngine.newRun(
            deck = SolitaireRoguelikeEngine.StarterDeck.FACE_DOWN,
            random = Random(42)
        )
        assertEquals(4, faceDown.maxHands)
        assertEquals(10, faceDown.coins)
        assertTrue(faceDown.tableau.all { it.size >= 3 })
    }

    @Test
    fun rankForge_permanentlyBoostsAllCardsOfThatRank() {
        val c7a = SolitaireRoguelikeEngine.Card(1, 7, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val c6 = SolitaireRoguelikeEngine.Card(2, 6, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val state = SolitaireRoguelikeEngine.RunState(
            tableau = listOf(listOf(c7a, c6), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
            items = mapOf(SolitaireRoguelikeEngine.PowerItemType.RANK_FORGE to 1)
        )
        val before = SolitaireRoguelikeEngine.calculateScorePreview(state)
        val forged = SolitaireRoguelikeEngine.useItemOnCard(
            state,
            SolitaireRoguelikeEngine.PowerItemType.RANK_FORGE,
            SolitaireRoguelikeEngine.Selection(colIndex = 0, startRow = 0)
        )!!
        assertEquals(6, forged.rankBonusChips[7])
        val after = SolitaireRoguelikeEngine.calculateScorePreview(forged)
        assertEquals(before.baseChips + 6.0, after.baseChips, 0.01)
    }

    @Test
    fun reorderPerk_changesPlaybackOrderWithoutArtificialBonus() {
        val c1 = SolitaireRoguelikeEngine.Card(1, 9, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val c2 = SolitaireRoguelikeEngine.Card(2, 8, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val c3 = SolitaireRoguelikeEngine.Card(3, 7, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val c4 = SolitaireRoguelikeEngine.Card(4, 6, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val stateA = SolitaireRoguelikeEngine.RunState(
            tableau = listOf(
                listOf(c1, c2),
                listOf(c3, c4),
                emptyList(), emptyList(), emptyList(), emptyList()
            ),
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.BIG_TABLE,
                SolitaireRoguelikeEngine.PerkId.PAIR_MULTI
            )
        )
        val breakdownA = SolitaireRoguelikeEngine.calculateScorePreview(stateA)
        val reordered = SolitaireRoguelikeEngine.reorderPerk(stateA, 0, 1)
        assertEquals(
            listOf(SolitaireRoguelikeEngine.PerkId.PAIR_MULTI, SolitaireRoguelikeEngine.PerkId.BIG_TABLE),
            reordered.perks
        )
        val breakdownB = SolitaireRoguelikeEngine.calculateScorePreview(reordered)
        assertEquals(reordered.perks, breakdownB.triggeredPerks)
        assertEquals(breakdownA.totalScore, breakdownB.totalScore, 1e-6)
    }

    @Test
    fun customSeedCode_producesIdenticalBoardAndBossPreviewMatchesActual() {
        val runA = SolitaireRoguelikeEngine.newRun(customSeed = "k7m9-p2xq")
        val runB = SolitaireRoguelikeEngine.newRun(customSeed = "K7M9P2XQ")
        assertEquals("K7M9P2XQ", runA.runSeedCode)
        assertEquals(runA.tableau, runB.tableau)
        assertEquals(runA.bossOrder, runB.bossOrder)

        val shopStage2 = runA.copy(stage = 2, phase = SolitaireRoguelikeEngine.Phase.SHOP)
        val preview = SolitaireRoguelikeEngine.previewNextStage(shopStage2)
        assertEquals(3, preview.stage)
        assertNotNull(preview.kingChallenge)
        val actualStage3 = SolitaireRoguelikeEngine.advanceToNextStage(shopStage2)
        assertEquals(preview.kingChallenge, actualStage3.kingChallenge)
        assertEquals(preview.targetScore, actualStage3.targetScore, 0.001)
    }

    @Test
    fun crownBlessing_offeredOnBossClearAndAppliesPermanentEffect() {
        val bossRun = SolitaireRoguelikeEngine.newRun(random = kotlin.random.Random(7)).copy(
            stage = 3,
            targetScore = 10.0,
            kingChallenge = SolitaireRoguelikeEngine.KingChallenge.RED_TYRANT,
            tableau = listOf(
                listOf(
                    SolitaireRoguelikeEngine.Card(1, 9, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
                    SolitaireRoguelikeEngine.Card(2, 8, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
                ),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            )
        )
        val (cleared, _, _) = SolitaireRoguelikeEngine.submitScoreHand(
            bossRun,
            SolitaireRoguelikeEngine.MetaProgress(),
            kotlin.random.Random(7)
        )
        assertEquals(3, cleared.pendingCrownBlessings.size)
        val chosen = SolitaireRoguelikeEngine.CrownBlessing.CROWN_FORGE
        val withChoice = cleared.copy(pendingCrownBlessings = listOf(chosen))
        val applied = SolitaireRoguelikeEngine.chooseCrownBlessing(withChoice, chosen)
        assertTrue(applied.pendingCrownBlessings.isEmpty())
        assertTrue(chosen in applied.crownBlessings)
        assertEquals(4, applied.rankBonusChips[11])
        assertEquals(4, applied.rankBonusChips[12])
        assertEquals(4, applied.rankBonusChips[13])
    }

    @Test
    fun solitaireishPerStackScoring_appliesStackBonusIndependentlyPerStack() {
        val longChain = listOf(
            SolitaireRoguelikeEngine.Card(1, 10, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(2, 9, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true),
            SolitaireRoguelikeEngine.Card(3, 8, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true),
            SolitaireRoguelikeEngine.Card(4, 7, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = true)
        )
        val shortChain = listOf(
            SolitaireRoguelikeEngine.Card(5, 5, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(6, 4, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        )
        val state = SolitaireRoguelikeEngine.RunState(
            tableau = listOf(longChain, shortChain, emptyList(), emptyList(), emptyList(), emptyList())
        )
        val breakdown = SolitaireRoguelikeEngine.calculateScorePreview(state)
        assertEquals(2, breakdown.stacks.size)
        // 4-card chain: base chips = 12 + 11 + 10 + 9 = 42, stackBonus = 1.0 + 1.2 = 2.2 -> floor(92.4) = 92
        assertEquals(42.0, breakdown.stacks[0].stackPoints, 1e-6)
        assertEquals(2.2, breakdown.stacks[0].stackBonus, 1e-6)
        assertEquals(92.0, breakdown.stacks[0].stackScore, 1e-6)
        // 2-card chain: base chips = 7 + 6 = 13, stackBonus = 1.0 -> 13
        assertEquals(13.0, breakdown.stacks[1].stackPoints, 1e-6)
        assertEquals(1.0, breakdown.stacks[1].stackBonus, 1e-6)
        assertEquals(13.0, breakdown.stacks[1].stackScore, 1e-6)
        assertEquals(105.0, breakdown.totalScore, 1e-6)
    }

    @Test
    fun solitaireishGrowthRetrigger_compoundsAndMatchesPreviewExactly() {
        val c8 = SolitaireRoguelikeEngine.Card(1, 8, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val c7 = SolitaireRoguelikeEngine.Card(2, 7, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val state = SolitaireRoguelikeEngine.RunState(
            targetScore = 100000.0,
            handsLeft = 3,
            tableau = listOf(listOf(c8, c7), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.SEVEN_WONDERS,
                SolitaireRoguelikeEngine.PerkId.SEVEN_RETRIGGER
            )
        )
        val preview = SolitaireRoguelikeEngine.calculateScorePreview(state)
        // 8 gives 10 chips; 7 triggers twice (9 + 9 = 18 chips) -> total 28 chips
        // SEVEN_WONDERS grows twice (1.20 -> 1.32 -> 1.44), then multiplies stack once by 1.44
        assertEquals(28.0, preview.baseChips, 1e-6)
        assertEquals(1.44, preview.stacks.first().stackBonus, 1e-6)
        assertEquals(kotlin.math.floor(28.0 * 1.44), preview.totalScore, 1e-6)
        val (after, submitted, _) = SolitaireRoguelikeEngine.submitScoreHand(state, SolitaireRoguelikeEngine.MetaProgress(), Random(5))
        assertEquals(preview.totalScore, submitted.totalScore, 1e-6)
        assertEquals(1.44, after.perkGrowthMults[SolitaireRoguelikeEngine.PerkId.SEVEN_WONDERS] ?: 0.0, 1e-6)
    }

    @Test
    fun crownBlessingGuard_andScientificScoreFormatting() {
        val pendingShop = SolitaireRoguelikeEngine.RunState(
            stage = 3,
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            pendingCrownBlessings = listOf(SolitaireRoguelikeEngine.CrownBlessing.EXTRA_HOLD)
        )
        assertEquals(3, SolitaireRoguelikeEngine.advanceToNextStage(pendingShop).stage)
        assertNull(SolitaireRoguelikeEngine.skipToNextStage(pendingShop))
        assertEquals("1.25e12", SolitaireRoguelikeEngine.formatScore(1.25e12))
        assertEquals("1.50M", SolitaireRoguelikeEngine.formatScore(1_500_000.0))
        assertEquals("12.50K", SolitaireRoguelikeEngine.formatScore(12_500.0))
    }

    @Test
    fun persistentMasterDeck_retainsTotemsMutationsAndClonesAcrossStages() {
        val start = SolitaireRoguelikeEngine.newRun(random = Random(123L))
        assertEquals(52, start.masterDeck.size)
        val col0 = start.tableau[0]
        val targetCard = col0.last()
        val withItems = start.copy(
            items = mapOf(
                SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD to 1,
                SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP to 1,
                SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK to 1
            )
        )
        val sel = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = 0, startRow = col0.lastIndex)
        val afterTotem = SolitaireRoguelikeEngine.useItemOnCard(withItems, SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD, sel)!!
        val afterFlip = SolitaireRoguelikeEngine.useItemOnCard(afterTotem, SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP, sel)!!
        val afterDup = SolitaireRoguelikeEngine.useItemOnCard(afterFlip, SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK, sel)!!
        assertEquals(53, afterDup.masterDeck.size)

        val nextStage = SolitaireRoguelikeEngine.dealStageBoard(afterDup.copy(stage = 2), Random(456L))
        val allNextCards = nextStage.stock + nextStage.waste + nextStage.holdCards + nextStage.tableau.flatten()
        assertEquals(53, allNextCards.size)
        val persisted = allNextCards.firstOrNull { it.id == targetCard.id }
        assertNotNull(persisted)
        assertEquals(SolitaireRoguelikeEngine.Totem.GOLD, persisted!!.totem)
        assertFalse(persisted.colorFlipped)
    }

    @Test
    fun submitScoreHand_clearsScoredStacksAndRevealsOrRefills() {
        val hiddenUnder = SolitaireRoguelikeEngine.Card(9, 10, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = false)
        val stackCards = listOf(
            hiddenUnder,
            SolitaireRoguelikeEngine.Card(1, 9, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(2, 8, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        )
        val looseCard = SolitaireRoguelikeEngine.Card(3, 5, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true)
        val stockReplacements = listOf(
            SolitaireRoguelikeEngine.Card(8, 2, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = false),
            SolitaireRoguelikeEngine.Card(7, 3, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = false),
            SolitaireRoguelikeEngine.Card(6, 4, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = false),
            SolitaireRoguelikeEngine.Card(5, 6, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = false),
            SolitaireRoguelikeEngine.Card(4, 7, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = false)
        )
        val state = SolitaireRoguelikeEngine.RunState(
            stage = 1,
            targetScore = 9999.0,
            handsLeft = 3,
            maxHands = 3,
            tableau = listOf(stackCards, listOf(looseCard), emptyList(), emptyList(), emptyList(), emptyList()),
            stock = stockReplacements,
            phase = SolitaireRoguelikeEngine.Phase.PLAYING
        )
        val (after, _, _) = SolitaireRoguelikeEngine.submitScoreHand(state, SolitaireRoguelikeEngine.MetaProgress(), Random(7L))
        // Scored stack [1, 2] cleared into waste, and face-down card 9 underneath flipped face-up
        assertTrue(after.waste.any { it.id == 1 } && after.waste.any { it.id == 2 })
        assertEquals(listOf(9), after.tableau[0].map { it.id })
        assertTrue(after.tableau[0].first().faceUp)
        // Unstacked loose card 3 stays on board for the next turn
        assertEquals(listOf(3), after.tableau[1].map { it.id })
        // Cannot repeat-score the cleared stack immediately
        assertEquals(0.0, SolitaireRoguelikeEngine.calculateScorePreview(after).totalScore, 1e-6)
    }

    @Test
    fun powerCards_doNotConsumePerkSlotsAndWorkInShopAndPack() {
        val fullPerks = listOf(
            SolitaireRoguelikeEngine.PerkId.FLIP_MASTER,
            SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN
        )
        val offer = SolitaireRoguelikeEngine.ShopOffer(
            id = "power_sweet",
            perk = SolitaireRoguelikeEngine.PerkId.SWEET_TREAT,
            cost = 8
        )
        val shop = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 30,
            maxPerkSlots = 2,
            perks = fullPerks,
            shopOffers = listOf(offer)
        )
        val bought = SolitaireRoguelikeEngine.buyOffer(shop, "power_sweet")
        assertNotNull(bought)
        assertEquals(2, bought!!.perks.size)
        assertTrue(SolitaireRoguelikeEngine.PerkId.SWEET_TREAT in bought.powerCards)
        // Rule effect works via allPerks
        val ace1 = SolitaireRoguelikeEngine.Card(1, 1, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val ace2 = SolitaireRoguelikeEngine.Card(2, 1, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        assertTrue(SolitaireRoguelikeEngine.canStackOn(ace2, ace1, bought.allPerks, bought.activeChallenges))

        // Opening PERK_PACK when perk slots are full still yields unowned Power Cards
        val packRes = SolitaireRoguelikeEngine.openBoosterPack(bought, SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK, Random(11L))
        assertNotNull(packRes)
        assertTrue(packRes!!.second.all { it.perk != null && SolitaireRoguelikeEngine.isPowerCard(it.perk!!) })
    }

    @Test
    fun kingChallenges_stackMultipleCompatibleRulesInLaterBossStages() {
        val order = SolitaireRoguelikeEngine.KingChallenge.entries
        assertEquals(0, SolitaireRoguelikeEngine.kingChallengesForStage(2, order).size)
        assertEquals(1, SolitaireRoguelikeEngine.kingChallengesForStage(3, order).size)
        assertEquals(1, SolitaireRoguelikeEngine.kingChallengesForStage(6, order).size)
        val stage9 = SolitaireRoguelikeEngine.kingChallengesForStage(9, order)
        assertEquals(2, stage9.size)
        assertEquals(stage9.toSet().size, stage9.size)
        val stage21 = SolitaireRoguelikeEngine.kingChallengesForStage(21, order)
        assertEquals(3, stage21.size)
        assertFalse(
            SolitaireRoguelikeEngine.KingChallenge.RED_TYRANT in stage21 &&
                SolitaireRoguelikeEngine.KingChallenge.BLACK_TYRANT in stage21
        )
    }

    @Test
    fun perkDuplicatorTicket_bypassesSlotCapAndDuplicatePerksStackScoring() {
        val shop = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 25,
            maxPerkSlots = 1,
            perks = listOf(SolitaireRoguelikeEngine.PerkId.SEVEN_WONDERS)
        )
        val res = SolitaireRoguelikeEngine.buyPerkDuplicatorTicket(shop, Random(7L))
        assertNotNull(res)
        val (afterDup, dupPerk) = res!!
        assertEquals(SolitaireRoguelikeEngine.PerkId.SEVEN_WONDERS, dupPerk)
        assertEquals(2, afterDup.perks.size)
        assertEquals(13, afterDup.coins)
        assertTrue(afterDup.duplicatorUsedThisShop)
        // Cannot buy twice in the same shop visit
        assertNull(SolitaireRoguelikeEngine.buyPerkDuplicatorTicket(afterDup, Random(8L)))

        // Duplicate SEVEN_WONDERS should multiply stackBonus twice on a single 7
        val chain = listOf(
            SolitaireRoguelikeEngine.Card(1, 8, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(2, 7, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        )
        val oneCopyState = SolitaireRoguelikeEngine.RunState(
            perks = listOf(SolitaireRoguelikeEngine.PerkId.SEVEN_WONDERS),
            tableau = listOf(chain, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        val twoCopyState = oneCopyState.copy(perks = listOf(SolitaireRoguelikeEngine.PerkId.SEVEN_WONDERS, SolitaireRoguelikeEngine.PerkId.SEVEN_WONDERS))
        val oneScore = SolitaireRoguelikeEngine.calculateScorePreview(oneCopyState).totalScore
        val twoScore = SolitaireRoguelikeEngine.calculateScorePreview(twoCopyState).totalScore
        assertTrue(twoScore > oneScore * 1.3)
    }

    @Test
    fun virtualSevenAndGrowthSpurt_injectVirtualSevensAndExactCloneWithTotem() {
        val chainNo7 = listOf(
            SolitaireRoguelikeEngine.Card(1, 9, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(2, 8, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true, colorFlipped = true, totem = SolitaireRoguelikeEngine.Totem.GOLD)
        )
        val state = SolitaireRoguelikeEngine.RunState(
            stage = 1,
            targetScore = 99999.0,
            handsLeft = 3,
            maxHands = 3,
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.VIRTUAL_SEVEN,
                SolitaireRoguelikeEngine.PerkId.SEVEN_WONDERS,
                SolitaireRoguelikeEngine.PerkId.SEVEN_CROWN,
                SolitaireRoguelikeEngine.PerkId.GROWTH_SPURT
            ),
            tableau = listOf(chainNo7, emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
            masterDeck = chainNo7
        )
        val preview = SolitaireRoguelikeEngine.calculateScorePreview(state)
        assertTrue(SolitaireRoguelikeEngine.PerkId.VIRTUAL_SEVEN in preview.triggeredPerks)
        assertTrue(SolitaireRoguelikeEngine.PerkId.SEVEN_WONDERS in preview.triggeredPerks)
        assertTrue(SolitaireRoguelikeEngine.PerkId.SEVEN_CROWN in preview.triggeredPerks)

        val (afterSubmit, _, _) = SolitaireRoguelikeEngine.submitScoreHand(state, SolitaireRoguelikeEngine.MetaProgress(), Random(12L))
        // GROWTH_SPURT cloned the tail card (rank 8, GOLD totem, colorFlipped) into masterDeck
        assertEquals(3, afterSubmit.masterDeck.size)
        val cloned = afterSubmit.masterDeck.last()
        assertEquals(8, cloned.rank)
        assertEquals(SolitaireRoguelikeEngine.Totem.GOLD, cloned.totem)
        assertTrue(cloned.colorFlipped)
    }

    @Test
    fun royalXpRank_unlocksStarterDecksAndMaintainsFairStart() {
        val fresh = SolitaireRoguelikeEngine.MetaProgress(metaCoins = 0)
        assertEquals(1, fresh.xpRank)
        assertEquals("见习牌手", fresh.xpRankTitle)
        assertEquals(15, fresh.nextRankRequiredXp)
        assertTrue(SolitaireRoguelikeEngine.isDeckUnlocked(SolitaireRoguelikeEngine.StarterDeck.CLASSIC, fresh))
        assertFalse(SolitaireRoguelikeEngine.isDeckUnlocked(SolitaireRoguelikeEngine.StarterDeck.TRICKSTER, fresh))
        assertFalse(SolitaireRoguelikeEngine.isDeckUnlocked(SolitaireRoguelikeEngine.StarterDeck.HALF_DECK, fresh))

        val rank2 = fresh.copy(metaCoins = 15)
        assertEquals(2, rank2.xpRank)
        assertTrue(SolitaireRoguelikeEngine.isDeckUnlocked(SolitaireRoguelikeEngine.StarterDeck.TRICKSTER, rank2))
        assertTrue(SolitaireRoguelikeEngine.isDeckUnlocked(SolitaireRoguelikeEngine.StarterDeck.GAMBLER, rank2))
        assertFalse(SolitaireRoguelikeEngine.isDeckUnlocked(SolitaireRoguelikeEngine.StarterDeck.ROYAL, rank2))

        val rank5 = fresh.copy(metaCoins = 100)
        assertEquals(5, rank5.xpRank)
        assertTrue(SolitaireRoguelikeEngine.isDeckUnlocked(SolitaireRoguelikeEngine.StarterDeck.HALF_DECK, rank5))
        assertTrue(SolitaireRoguelikeEngine.isDeckUnlocked(SolitaireRoguelikeEngine.StarterDeck.FACE_DOWN, rank5))

        val maxRank = fresh.copy(metaCoins = 450)
        assertEquals(10, maxRank.xpRank)
        assertEquals("纸牌之王", maxRank.xpRankTitle)
        assertEquals(null, maxRank.nextRankRequiredXp)

        // Unlock-all profile shortcut also unlocks all starter decks
        val unlockAll = fresh.copy(discoveredPerks = SolitaireRoguelikeEngine.PerkId.entries.toSet())
        assertTrue(SolitaireRoguelikeEngine.StarterDeck.entries.all { SolitaireRoguelikeEngine.isDeckUnlocked(it, unlockAll) })
    }

    @Test
    fun virtualCards_spawnScoreDiscardAndDoNotPolluteMasterDeck() {
        val run = SolitaireRoguelikeEngine.newRun(random = Random(31)).copy(
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.VIRTUAL_DEAL,
                SolitaireRoguelikeEngine.PerkId.VIRTUAL_AMPLIFIER,
                SolitaireRoguelikeEngine.PerkId.VIRTUAL_MIRROR
            ),
            maxHoldSlots = 1,
            items = mapOf(SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP to 2)
        )
        val dealt = SolitaireRoguelikeEngine.dealStageBoard(run, Random(31))
        val virtualOnBoard = dealt.tableau.flatten().filter { it.isVirtual }
        assertEquals(2, virtualOnBoard.size)
        assertTrue(dealt.masterDeck.none { it.isVirtual })

        // Using a Switcher with VIRTUAL_MIRROR spawns a virtual wild card into HOLD
        val colWithCard = dealt.tableau.indexOfFirst { it.isNotEmpty() }
        val sel = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = colWithCard, startRow = dealt.tableau[colWithCard].lastIndex)
        val afterFlip = SolitaireRoguelikeEngine.useItemOnCard(dealt, SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP, sel)
        assertNotNull(afterFlip)
        assertTrue(afterFlip!!.holdCards.any { it.isVirtual && it.wild })

        // Discarding a virtual card via DROP removes it cleanly without adding to waste
        val vCol = dealt.tableau.indexOfFirst { it.lastOrNull()?.isVirtual == true }
        val vSel = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = vCol, startRow = dealt.tableau[vCol].lastIndex)
        val afterDrop = SolitaireRoguelikeEngine.dropCard(dealt, vSel)
        assertNotNull(afterDrop)
        assertEquals(1, afterDrop!!.virtualCardsDiscardedTotal)
        assertTrue(afterDrop.waste.none { it.isVirtual })
    }

    @Test
    fun solitaire13Chain_perfectBoard_andPointCardOffer_workCorrectly() {
        // Build a full 13-card alternating descending stack (K -> A) as the only cards on board
        val full13 = (13 downTo 1).mapIndexed { idx, rank ->
            val suit = if (idx % 2 == 0) SolitaireRoguelikeEngine.Suit.SPADES else SolitaireRoguelikeEngine.Suit.HEARTS
            SolitaireRoguelikeEngine.Card(id = 900 + idx, rank = rank, suit = suit, faceUp = true, isVirtual = (idx == 0))
        }
        val state = SolitaireRoguelikeEngine.RunState(
            stage = 2,
            targetScore = 500000.0,
            tableau = listOf(full13, emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
            rankMultBonuses = mapOf(7 to 0.5)
        )
        val preview = SolitaireRoguelikeEngine.calculateScorePreview(state)
        assertEquals(1, preview.solitaireCount)
        assertTrue(preview.isPerfectBoard)
        assertEquals(1, preview.virtualCardsScored)
        assertTrue(preview.bonusCoins >= 3)

        // Point Card Shop Offer purchase permanently upgrades rankBonusChips / rankMultBonuses
        val offer = SolitaireRoguelikeEngine.PointCardOffer(
            id = "pt_test",
            title = "王牌倍增卡",
            desc = "所有 A 底分 +4，倍率 +0.18×",
            targetRanks = listOf(1),
            bonusPoints = 4,
            bonusMult = 0.18,
            cost = 6
        )
        val shopState = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 10,
            pointCardOffer = offer
        )
        val bought = SolitaireRoguelikeEngine.buyPointCardOffer(shopState)
        assertNotNull(bought)
        assertEquals(4, bought!!.coins)
        assertEquals(4, bought.rankBonusChips[1])
        assertEquals(0.18, bought.rankMultBonuses[1] ?: 0.0, 1e-6)
        assertEquals(1, bought.pointCardsBought)
        assertTrue(bought.pointCardOffer!!.purchased)
        assertEquals(null, SolitaireRoguelikeEngine.buyPointCardOffer(bought))

        // Verify new achievements trigger
        val achState = bought.copy(
            bestChainLength = 13,
            maxSolitairesInHand = 1,
            perfectBoardsCount = 1,
            virtualCardsScoredTotal = 5,
            pointCardsBought = 2
        )
        val unlocked = SolitaireRoguelikeEngine.evaluateAchievements(achState, SolitaireRoguelikeEngine.MetaProgress())
        assertTrue("SOLITAIRE_13" in unlocked)
        assertTrue("PERFECT_BOARD" in unlocked)
        assertTrue("VIRTUAL_MASTER" in unlocked)
        assertTrue("POINT_INVESTOR" in unlocked)
    }

    @Test
    fun bugFixRegression_virtualDealInPowerCards_duplicateGoldStacking_andBurnCard() {
        // 1. VIRTUAL_DEAL is a PowerCard stored in powerCards (not perks) and MUST still spawn 2 virtual cards
        val runWithPower = SolitaireRoguelikeEngine.newRun(random = Random(77)).copy(
            powerCards = listOf(SolitaireRoguelikeEngine.PerkId.VIRTUAL_DEAL),
            perks = emptyList()
        )
        val dealt = SolitaireRoguelikeEngine.dealStageBoard(runWithPower, Random(77))
        assertEquals(2, dealt.tableau.flatten().count { it.isVirtual })

        // 2. Duplicate economy perks stack their gold rewards
        val dupGoldState = SolitaireRoguelikeEngine.RunState(
            perks = listOf(SolitaireRoguelikeEngine.PerkId.SEVEN_GOLD, SolitaireRoguelikeEngine.PerkId.SEVEN_GOLD),
            tableau = listOf(
                listOf(
                    SolitaireRoguelikeEngine.Card(1, 8, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
                    SolitaireRoguelikeEngine.Card(2, 7, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
                ),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            )
        )
        val dupPreview = SolitaireRoguelikeEngine.calculateScorePreview(dupGoldState)
        assertEquals(2, dupPreview.bonusCoins)

        // 3. BURN_CARD permanently removes card from tableau and masterDeck
        val baseRun = SolitaireRoguelikeEngine.newRun(random = Random(88)).copy(
            items = mapOf(SolitaireRoguelikeEngine.PowerItemType.BURN_CARD to 1)
        )
        val targetCol = baseRun.tableau.indexOfFirst { it.isNotEmpty() }
        val targetCard = baseRun.tableau[targetCol].last()
        val masterSizeBefore = baseRun.masterDeck.size
        val burned = SolitaireRoguelikeEngine.useItemOnCard(
            baseRun,
            SolitaireRoguelikeEngine.PowerItemType.BURN_CARD,
            SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = targetCol, startRow = baseRun.tableau[targetCol].lastIndex)
        )
        assertNotNull(burned)
        assertEquals(masterSizeBefore - 1, burned!!.masterDeck.size)
        assertTrue(burned.masterDeck.none { it.id == targetCard.id })
        assertTrue(burned.tableau[targetCol].none { it.id == targetCard.id })
    }

    @Test
    fun secondPassAuditFixesWorkCorrectly() {
        // 1. New achievements have localized titles and tiered XP rewards
        assertEquals("完整接龙", SolitaireRoguelikeEngine.achievementTitle("SOLITAIRE_13"))
        assertEquals("全盘清台", SolitaireRoguelikeEngine.achievementTitle("PERFECT_BOARD"))
        assertEquals("虚影大师", SolitaireRoguelikeEngine.achievementTitle("VIRTUAL_MASTER"))
        assertEquals("点数宗师", SolitaireRoguelikeEngine.achievementTitle("POINT_INVESTOR"))
        assertEquals(8, SolitaireRoguelikeEngine.achievementRewardCoins("SOLITAIRE_13"))
        assertEquals(8, SolitaireRoguelikeEngine.achievementRewardCoins("PERFECT_BOARD"))
        assertEquals(6, SolitaireRoguelikeEngine.achievementRewardCoins("VIRTUAL_MASTER"))
        assertEquals(6, SolitaireRoguelikeEngine.achievementRewardCoins("POINT_INVESTOR"))

        // 2. redrawBoardOnZeroScore resets dropsUsedThisTurn, strips virtual cards, and honors SHADOW_TABLE
        val baseRun = SolitaireRoguelikeEngine.newRun(random = Random(101))
        val virtualCard = SolitaireRoguelikeEngine.Card(
            id = 99999,
            rank = 7,
            suit = SolitaireRoguelikeEngine.Suit.SPADES,
            faceUp = true,
            isVirtual = true
        )
        val boardWithVirtual = baseRun.copy(
            handsLeft = 3,
            dropsUsedThisTurn = 2,
            kingChallenge = SolitaireRoguelikeEngine.KingChallenge.SHADOW_TABLE,
            tableau = baseRun.tableau.mapIndexed { idx, col -> if (idx == 0) col + virtualCard else col }
        )
        val (redrawn, _) = SolitaireRoguelikeEngine.redrawBoardOnZeroScore(
            boardWithVirtual,
            SolitaireRoguelikeEngine.MetaProgress(),
            Random(102)
        )
        assertEquals(0, redrawn.dropsUsedThisTurn)
        assertTrue((redrawn.stock + redrawn.tableau.flatten()).none { it.isVirtual })
        assertEquals(listOf(3, 3, 3, 4, 4, 4), redrawn.tableau.map { it.size })

        // 3. sellPerk(CHEAP_REROLL) respects THRIFT_SHOP crown blessing
        val shopWithThrift = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            perks = listOf(SolitaireRoguelikeEngine.PerkId.CHEAP_REROLL),
            crownBlessings = listOf(SolitaireRoguelikeEngine.CrownBlessing.THRIFT_SHOP),
            rerollCost = 1
        )
        val soldOnce = SolitaireRoguelikeEngine.sellPerk(shopWithThrift, SolitaireRoguelikeEngine.PerkId.CHEAP_REROLL)
        assertNotNull(soldOnce)
        assertEquals(2, soldOnce!!.rerollCost)

        val shopWithTwoThrift = shopWithThrift.copy(
            crownBlessings = listOf(
                SolitaireRoguelikeEngine.CrownBlessing.THRIFT_SHOP,
                SolitaireRoguelikeEngine.CrownBlessing.THRIFT_SHOP
            )
        )
        val soldTwoThrift = SolitaireRoguelikeEngine.sellPerk(shopWithTwoThrift, SolitaireRoguelikeEngine.PerkId.CHEAP_REROLL)
        assertNotNull(soldTwoThrift)
        assertEquals(1, soldTwoThrift!!.rerollCost)

        // 4. skipToNextStage clears pendingPackType, pendingPackChoices, and pointCardOffer
        val shopBeforeSkip = SolitaireRoguelikeEngine.newRun(random = Random(103)).copy(
            stage = 1,
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            pendingPackType = SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK,
            pendingPackChoices = listOf(
                SolitaireRoguelikeEngine.BoosterChoice(
                    id = "c1",
                    perk = SolitaireRoguelikeEngine.PerkId.SEVEN_GOLD
                )
            ),
            pointCardOffer = SolitaireRoguelikeEngine.PointCardOffer(
                id = "pc_test",
                title = "幸运 7 点强化",
                desc = "7 点 +20 分",
                targetRanks = listOf(7),
                bonusPoints = 20,
                bonusMult = 0.5,
                cost = 4
            )
        )
        val skipped = SolitaireRoguelikeEngine.skipToNextStage(shopBeforeSkip, Random(104))
        assertNotNull(skipped)
        assertNull(skipped!!.pendingPackType)
        assertTrue(skipped.pendingPackChoices.isEmpty())
        assertNull(skipped.pointCardOffer)
    }

    @Test
    fun thirdPassAuditFixesWorkCorrectly() {
        // 1. SHOP_DISCOUNT applies to PointCardOffer and pt_ace desc mentions +4 base points
        val normalOffer = SolitaireRoguelikeEngine.generatePointCardOffer(stage = 2, random = Random(7), ownedPerks = emptyList())
        val discountedOffer = SolitaireRoguelikeEngine.generatePointCardOffer(
            stage = 2,
            random = Random(7),
            ownedPerks = listOf(SolitaireRoguelikeEngine.PerkId.SHOP_DISCOUNT)
        )
        assertEquals((normalOffer.cost - 1).coerceAtLeast(2), discountedOffer.cost)
        val aceOffer = (0..50).map { SolitaireRoguelikeEngine.generatePointCardOffer(1, Random(it)) }
            .first { it.id.startsWith("pt_ace_") }
        assertTrue(aceOffer.desc.contains("+4"))

        // 2. Duplicate VIRTUAL_SEVEN spawns multiple physical virtual 7s on stage deal
        val runDupV7 = SolitaireRoguelikeEngine.newRun(random = Random(201)).copy(
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.VIRTUAL_SEVEN,
                SolitaireRoguelikeEngine.PerkId.VIRTUAL_SEVEN
            )
        )
        val dealtDupV7 = SolitaireRoguelikeEngine.dealStageBoard(runDupV7, Random(202))
        assertEquals(2, dealtDupV7.tableau.flatten().count { it.isVirtual && it.rank == 7 })

        // 3. redrawBoardOnZeroScore strips old virtual cards from stock AND respawns VIRTUAL_DEAL virtual cards on tableau
        val runWithVDeal = SolitaireRoguelikeEngine.newRun(random = Random(203)).copy(
            handsLeft = 3,
            powerCards = listOf(SolitaireRoguelikeEngine.PerkId.VIRTUAL_DEAL)
        )
        val oldVirtual = SolitaireRoguelikeEngine.Card(88888, 5, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true, isVirtual = true)
        val withOldVirtual = runWithVDeal.copy(
            tableau = runWithVDeal.tableau.mapIndexed { idx, col -> if (idx == 0) col + oldVirtual else col }
        )
        val (redrawn, _) = SolitaireRoguelikeEngine.redrawBoardOnZeroScore(
            withOldVirtual,
            SolitaireRoguelikeEngine.MetaProgress(),
            Random(204)
        )
        assertTrue(redrawn.stock.none { it.isVirtual })
        assertTrue(redrawn.tableau.flatten().none { it.id == oldVirtual.id })
        assertEquals(2, redrawn.tableau.flatten().count { it.isVirtual })
    }

    @Test
    fun fourthPassAuditFixesWorkCorrectly() {
        // 1. ASCENDING_ORDER allows Ace (rank 1) on an empty column instead of King (rank 13)
        val ace = SolitaireRoguelikeEngine.Card(1, 1, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val king = SolitaireRoguelikeEngine.Card(2, 13, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        assertTrue(
            SolitaireRoguelikeEngine.canStackOn(
                ace,
                null,
                emptyList(),
                listOf(SolitaireRoguelikeEngine.KingChallenge.ASCENDING_ORDER)
            )
        )
        assertFalse(
            SolitaireRoguelikeEngine.canStackOn(
                king,
                null,
                emptyList(),
                listOf(SolitaireRoguelikeEngine.KingChallenge.ASCENDING_ORDER)
            )
        )

        // 2. Buying SHOP_DISCOUNT immediately discounts remaining unpurchased offers and pointCardOffer
        val shopWithDiscountOffer = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 30,
            shopOffers = listOf(
                SolitaireRoguelikeEngine.ShopOffer(id = "o_disc", perk = SolitaireRoguelikeEngine.PerkId.SHOP_DISCOUNT, cost = 8),
                SolitaireRoguelikeEngine.ShopOffer(id = "o_other", perk = SolitaireRoguelikeEngine.PerkId.SEVEN_GOLD, cost = 6)
            ),
            pointCardOffer = SolitaireRoguelikeEngine.PointCardOffer(
                id = "pt_1",
                title = "七星点数卡",
                desc = "7 +8",
                targetRanks = listOf(7),
                bonusPoints = 8,
                cost = 5
            )
        )
        val afterBuyDiscount = SolitaireRoguelikeEngine.buyOffer(shopWithDiscountOffer, "o_disc")
        assertNotNull(afterBuyDiscount)
        assertEquals(5, afterBuyDiscount!!.shopOffers.first { it.id == "o_other" }.cost)
        assertEquals(4, afterBuyDiscount.pointCardOffer!!.cost)

        // 3. Booster packs and Perk Duplicator Ticket respect SHOP_DISCOUNT
        assertEquals(5, SolitaireRoguelikeEngine.boosterPackCostFor(afterBuyDiscount, SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK))
        assertEquals(3, SolitaireRoguelikeEngine.boosterPackCostFor(afterBuyDiscount, SolitaireRoguelikeEngine.BoosterPackType.ITEM_PACK))
        assertEquals(11, SolitaireRoguelikeEngine.perkDuplicatorCostFor(afterBuyDiscount))

        val withRegularPerk = afterBuyDiscount.copy(perks = listOf(SolitaireRoguelikeEngine.PerkId.SEVEN_GOLD), coins = 11)
        val dupRes = SolitaireRoguelikeEngine.buyPerkDuplicatorTicket(withRegularPerk, Random(301))
        assertNotNull(dupRes)
        assertEquals(0, dupRes!!.first.coins)

        val packRes = SolitaireRoguelikeEngine.openBoosterPack(
            afterBuyDiscount.copy(coins = 3),
            SolitaireRoguelikeEngine.BoosterPackType.ITEM_PACK,
            Random(302)
        )
        assertNotNull(packRes)
        assertEquals(0, packRes!!.first.coins)
    }

    @Test
    fun growthPerkRebalance_duplicatePerCardStacking_andTargetCurveWorkCorrectly() {
        // 1. FACE_GROWER grows +0.04 per face card trigger (without double-growth on duplicate)
        //    and multiplies once per copy per stack rather than exponentially per card.
        val chain = listOf(
            SolitaireRoguelikeEngine.Card(1, 12, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true),
            SolitaireRoguelikeEngine.Card(2, 11, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        )
        val state = SolitaireRoguelikeEngine.RunState(
            stage = 6,
            targetScore = 999999.0,
            handsLeft = 3,
            maxHands = 3,
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.FACE_GROWER,
                SolitaireRoguelikeEngine.PerkId.FACE_GROWER,
                SolitaireRoguelikeEngine.PerkId.HEAD_RETRIGGER
            ),
            perkGrowthMults = mapOf(SolitaireRoguelikeEngine.PerkId.FACE_GROWER to 2.00),
            tableau = listOf(chain, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        val preview = SolitaireRoguelikeEngine.calculateScorePreview(state)
        // 3 triggers (J x2 + Q x1) -> +0.12 growth -> 2.12; 2 copies multiply once each -> 2.12 * 2.12 = 4.4944
        assertEquals(2.12, preview.updatedGrowthMults[SolitaireRoguelikeEngine.PerkId.FACE_GROWER] ?: 0.0, 1e-6)
        assertEquals(36.0, preview.baseChips, 1e-6)
        assertEquals(2.12 * 2.12, preview.stacks.first().stackBonus, 1e-4)

        // 2. Duplicated per-card perks (ROYAL_CROWN, FACE_MULT, GOLD_CARD_X) stack with countOf
        val goldChain = listOf(
            SolitaireRoguelikeEngine.Card(10, 12, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true, totem = SolitaireRoguelikeEngine.Totem.GOLD),
            SolitaireRoguelikeEngine.Card(11, 11, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        )
        val onePerCard = SolitaireRoguelikeEngine.RunState(
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN,
                SolitaireRoguelikeEngine.PerkId.FACE_MULT,
                SolitaireRoguelikeEngine.PerkId.GOLD_CARD_X
            ),
            tableau = listOf(goldChain, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        val twoPerCard = onePerCard.copy(perks = onePerCard.perks + onePerCard.perks)
        val p1 = SolitaireRoguelikeEngine.calculateScorePreview(onePerCard)
        val p2 = SolitaireRoguelikeEngine.calculateScorePreview(twoPerCard)
        assertTrue(p2.baseChips > p1.baseChips)
        assertTrue(p2.bonusMult > p1.bonusMult * 1.25)

        // 3. Rebalanced stage target curve with Boss bump
        assertEquals(200.0, SolitaireRoguelikeEngine.targetScoreForStage(1), 1e-6)
        assertEquals(400.0, SolitaireRoguelikeEngine.targetScoreForStage(2), 1e-6)
        assertEquals(850.0, SolitaireRoguelikeEngine.targetScoreForStage(3), 1e-6)
        val s5 = SolitaireRoguelikeEngine.targetScoreForStage(5)
        val s6 = SolitaireRoguelikeEngine.targetScoreForStage(6)
        assertTrue(s6 >= 3400.0)
        assertTrue(s6 / s5 > 1.78) // Boss stage 6 has 1.15x boss bump over 1.60 base ratio
        // 4. Five-tier additive height bonus curve (+1.2/+1.5/+2/+4/+8)
        assertEquals(1.0, SolitaireRoguelikeEngine.stackBonusForLength(3), 1e-6)
        assertEquals(2.2, SolitaireRoguelikeEngine.stackBonusForLength(4), 1e-6)
        assertEquals(3.7, SolitaireRoguelikeEngine.stackBonusForLength(6), 1e-6)
        assertEquals(5.7, SolitaireRoguelikeEngine.stackBonusForLength(8), 1e-6)
        assertEquals(9.7, SolitaireRoguelikeEngine.stackBonusForLength(10), 1e-6)
        assertEquals(17.7, SolitaireRoguelikeEngine.stackBonusForLength(12), 1e-6)
        assertEquals(1.0 + 16.7 * 2.0, SolitaireRoguelikeEngine.stackBonusForLength(12, tierScale = 2.0), 1e-6)
    }

    @Test
    fun pass5AuditFixes_comboGrowerShopDiscountTracesSuitGoldAndHoldHint() {
        // 1. Duplicated COMBO_GROWER grows once (+0.15) per 4+ chain and multiplies twice with pre-growth value
        val chain4 = listOf(
            SolitaireRoguelikeEngine.Card(1, 8, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(2, 7, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true),
            SolitaireRoguelikeEngine.Card(3, 6, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true),
            SolitaireRoguelikeEngine.Card(4, 5, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = true)
        )
        val comboState = SolitaireRoguelikeEngine.RunState(
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.COMBO_GROWER,
                SolitaireRoguelikeEngine.PerkId.COMBO_GROWER
            ),
            perkGrowthMults = mapOf(SolitaireRoguelikeEngine.PerkId.COMBO_GROWER to 2.00),
            tableau = listOf(chain4, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        val comboPreview = SolitaireRoguelikeEngine.calculateScorePreview(comboState)
        assertEquals(2.15, comboPreview.updatedGrowthMults[SolitaireRoguelikeEngine.PerkId.COMBO_GROWER] ?: 0.0, 1e-6)
        // 4-chain base bonus 2.2 * 2.0 * 2.0 = 8.8
        assertEquals(8.8, comboPreview.stacks.first().stackBonus, 1e-4)

        // 2. Selling SHOP_DISCOUNT in SHOP restores unpurchased offer & point card costs by +1
        val discountOffer = SolitaireRoguelikeEngine.ShopOffer(
            id = "o_disc",
            perk = SolitaireRoguelikeEngine.PerkId.SHOP_DISCOUNT,
            cost = SolitaireRoguelikeEngine.PerkId.SHOP_DISCOUNT.cost
        )
        val otherOffer = SolitaireRoguelikeEngine.ShopOffer(
            id = "o_other",
            perk = SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN,
            cost = SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN.cost
        )
        val ptOffer = SolitaireRoguelikeEngine.PointCardOffer(
            id = "pt_1",
            title = "七星点数卡",
            desc = "test",
            targetRanks = listOf(7),
            bonusPoints = 8,
            cost = 5
        )
        val shopStart = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 20,
            shopOffers = listOf(discountOffer, otherOffer),
            pointCardOffer = ptOffer
        )
        val afterBuy = SolitaireRoguelikeEngine.buyOffer(shopStart, "o_disc")!!
        assertEquals(SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN.cost - 1, afterBuy.shopOffers[1].cost)
        assertEquals(4, afterBuy.pointCardOffer!!.cost)
        val afterSell = SolitaireRoguelikeEngine.sellPerk(afterBuy, SolitaireRoguelikeEngine.PerkId.SHOP_DISCOUNT)!!
        assertEquals(SolitaireRoguelikeEngine.PerkId.ROYAL_CROWN.cost, afterSell.shopOffers[1].cost)
        assertEquals(5, afterSell.pointCardOffer!!.cost)

        // 3. Perfect Board & Full Solitaire emit CardTotemEffect trace events, and DIAMOND_SHINE triggers + emits GOLD trace
        val chain13 = (13 downTo 1).mapIndexed { idx, r ->
            val suit = if (idx % 2 == 0) SolitaireRoguelikeEngine.Suit.DIAMONDS else SolitaireRoguelikeEngine.Suit.SPADES
            SolitaireRoguelikeEngine.Card(100 + idx, r, suit, faceUp = true)
        }
        val perfectState = SolitaireRoguelikeEngine.RunState(
            perks = listOf(SolitaireRoguelikeEngine.PerkId.DIAMOND_SHINE),
            tableau = listOf(chain13, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        val (perfectBreakdown, perfectTrace) = SolitaireRoguelikeEngine.evaluateScoreWithTrace(perfectState)
        assertTrue(perfectBreakdown.isPerfectBoard)
        assertEquals(1, perfectBreakdown.solitaireCount)
        assertTrue(SolitaireRoguelikeEngine.PerkId.DIAMOND_SHINE in perfectBreakdown.triggeredPerks)
        assertTrue(perfectTrace.any { it is SolitaireRoguelikeEngine.ScoreTraceEvent.CardTotemEffect && it.label.contains("完整接龙") })
        assertTrue(perfectTrace.any { it is SolitaireRoguelikeEngine.ScoreTraceEvent.CardTotemEffect && it.label.contains("全盘完美") })
        assertTrue(perfectTrace.any { it is SolitaireRoguelikeEngine.ScoreTraceEvent.PerkEffect && it.perk == SolitaireRoguelikeEngine.PerkId.DIAMOND_SHINE && it.kind == SolitaireRoguelikeEngine.TraceKind.GOLD })

    }

    @Test
    fun pass6AuditFixes_singleWasteNoOpRecycle_duplicateStageGrower_andBoosterGuards() {
        // 1. Single card in waste with empty stock must NOT burn reshuffle or coins
        val singleWasteState = SolitaireRoguelikeEngine.RunState(
            stock = emptyList(),
            waste = listOf(SolitaireRoguelikeEngine.Card(1, 5, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)),
            coins = 10,
            limitReshuffles = true,
            reshufflesUsedThisStage = 2
        )
        val afterDraw = SolitaireRoguelikeEngine.drawCard(singleWasteState)
        assertEquals(singleWasteState, afterDraw)
        assertEquals(10, afterDraw.coins)
        assertEquals(2, afterDraw.reshufflesUsedThisStage)

        // 2. Duplicated STAGE_GROWER / BOSS_SLAYER grows once per clear (not * count)
        val clearChain = listOf(
            SolitaireRoguelikeEngine.Card(10, 13, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(11, 12, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true),
            SolitaireRoguelikeEngine.Card(12, 11, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true),
            SolitaireRoguelikeEngine.Card(13, 10, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = true)
        )
        val bossClearState = SolitaireRoguelikeEngine.RunState(
            stage = 3,
            targetScore = 50.0,
            kingChallenge = SolitaireRoguelikeEngine.KingChallenge.SHADOW_TABLE,
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.STAGE_GROWER,
                SolitaireRoguelikeEngine.PerkId.STAGE_GROWER,
                SolitaireRoguelikeEngine.PerkId.BOSS_SLAYER,
                SolitaireRoguelikeEngine.PerkId.BOSS_SLAYER
            ),
            perkGrowthMults = mapOf(
                SolitaireRoguelikeEngine.PerkId.STAGE_GROWER to 2.00,
                SolitaireRoguelikeEngine.PerkId.BOSS_SLAYER to 2.00
            ),
            tableau = listOf(clearChain, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        val (clearedRun, _, _) = SolitaireRoguelikeEngine.submitScoreHand(bossClearState, SolitaireRoguelikeEngine.MetaProgress())
        assertEquals(SolitaireRoguelikeEngine.Phase.SHOP, clearedRun.phase)
        assertEquals(2.15, clearedRun.perkGrowthMults[SolitaireRoguelikeEngine.PerkId.STAGE_GROWER] ?: 0.0, 1e-6)
        assertEquals(2.35, clearedRun.perkGrowthMults[SolitaireRoguelikeEngine.PerkId.BOSS_SLAYER] ?: 0.0, 1e-6)

        // 3. openBoosterPack blocks when pendingPackChoices non-empty, advance/skip blocked, claim increments cardsBought
        val shopState = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            stage = 1,
            coins = 30
        )
        val (opened, choices) = SolitaireRoguelikeEngine.openBoosterPack(shopState, SolitaireRoguelikeEngine.BoosterPackType.ITEM_PACK)!!
        assertNull(SolitaireRoguelikeEngine.openBoosterPack(opened, SolitaireRoguelikeEngine.BoosterPackType.ITEM_PACK))
        val claimed = SolitaireRoguelikeEngine.claimBoosterChoice(opened, choices.first())!!
        assertEquals(1, claimed.cardsBought)
    }

    @Test
    fun eighthPassAuditFixesWorkCorrectly() {
        // 1. dealStageBoard with LOCKED_COLUMN never injects VIRTUAL_SEVEN/VIRTUAL_DEAL into locked column 5
        val lockedBossOrder = listOf(SolitaireRoguelikeEngine.KingChallenge.LOCKED_COLUMN) +
            SolitaireRoguelikeEngine.KingChallenge.entries.filter { it != SolitaireRoguelikeEngine.KingChallenge.LOCKED_COLUMN }
        val baseRun = SolitaireRoguelikeEngine.newRun(
            meta = SolitaireRoguelikeEngine.MetaProgress(),
            deck = SolitaireRoguelikeEngine.StarterDeck.CLASSIC,
            random = Random(42)
        ).copy(
            stage = 3,
            bossOrder = lockedBossOrder,
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.VIRTUAL_SEVEN,
                SolitaireRoguelikeEngine.PerkId.VIRTUAL_DEAL,
                SolitaireRoguelikeEngine.PerkId.VIRTUAL_DEAL
            ),
            nextCardId = 5 // deliberately stale low nextCardId to verify defensive maxMasterId + 1
        )
        val dealt = SolitaireRoguelikeEngine.dealStageBoard(baseRun, Random(99))
        assertEquals(5, dealt.lockedColumnIndex)
        assertTrue(dealt.tableau[5].none { it.isVirtual })
        val allBoardIds = (dealt.stock + dealt.waste + dealt.tableau.flatten()).map { it.id }
        assertEquals(allBoardIds.size, allBoardIds.toSet().size)

        // 2. extractScoringChainsWithCol ignores locked column 5 even when it holds a valid face-up chain
        val lockedChain = listOf(
            SolitaireRoguelikeEngine.Card(901, 9, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(902, 8, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true),
            SolitaireRoguelikeEngine.Card(903, 7, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true)
        )
        val unlockedChain = listOf(
            SolitaireRoguelikeEngine.Card(904, 6, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = true),
            SolitaireRoguelikeEngine.Card(905, 5, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        )
        val lockedEvalState = SolitaireRoguelikeEngine.RunState(
            lockedColumnIndex = 5,
            tableau = listOf(unlockedChain, emptyList(), emptyList(), emptyList(), emptyList(), lockedChain)
        )
        val (lockedPreview, _) = SolitaireRoguelikeEngine.evaluateScoreWithTrace(lockedEvalState)
        assertEquals(1, lockedPreview.chainCount)
        assertEquals(2, lockedPreview.maxChainLength)

        // 3. evaluateScoreWithTrace reports CardScore.addBonus (per-card perks + rankMultBonuses) and VIRTUAL_SEVEN SEVEN_MULT addBonus
        val traceChain = listOf(
            SolitaireRoguelikeEngine.Card(910, 12, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true),
            SolitaireRoguelikeEngine.Card(911, 11, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        )
        val traceState = SolitaireRoguelikeEngine.RunState(
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.FACE_MULT,
                SolitaireRoguelikeEngine.PerkId.HEART_MULT,
                SolitaireRoguelikeEngine.PerkId.VIRTUAL_SEVEN,
                SolitaireRoguelikeEngine.PerkId.SEVEN_MULT
            ),
            rankMultBonuses = mapOf(12 to 0.25),
            tableau = listOf(traceChain, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        val (_, events) = SolitaireRoguelikeEngine.evaluateScoreWithTrace(traceState)
        val queenEvent = events.filterIsInstance<SolitaireRoguelikeEngine.ScoreTraceEvent.CardScore>()
            .first { it.cardId == 910 }
        // Queen of Hearts: FACE_MULT (+0.20) + HEART_MULT (+0.16) + rankMultBonuses[12] (+0.25) = 0.61
        assertEquals(0.61, queenEvent.addBonus, 1e-6)
        val virtualSevenEvent = events.filterIsInstance<SolitaireRoguelikeEngine.ScoreTraceEvent.PerkEffect>()
            .first { it.perk == SolitaireRoguelikeEngine.PerkId.VIRTUAL_SEVEN }
        assertEquals(1.0, virtualSevenEvent.addBonus, 1e-6)

        // 4. finishHonorRun is idempotent on repeated calls (no double metaCoins or duplicate history)
        val honorState = SolitaireRoguelikeEngine.RunState(
            stage = SolitaireRoguelikeEngine.HONOR_CLEAR_STAGE,
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            honorCleared18 = true
        )
        val (finished1, meta1) = SolitaireRoguelikeEngine.finishHonorRun(honorState, SolitaireRoguelikeEngine.MetaProgress())
        val (finished2, meta2) = SolitaireRoguelikeEngine.finishHonorRun(finished1, meta1)
        assertEquals(SolitaireRoguelikeEngine.Phase.GAME_OVER, finished1.phase)
        assertEquals(finished1, finished2)
        assertEquals(meta1.metaCoins, meta2.metaCoins)
        assertEquals(1, meta2.recentRuns.size)
    }

    @Test
    fun solitaireIshExpansionMechanicsWorkCorrectly() {
        // 1. Orthogonal CardCoating coexists with Totem (FOIL +15, HOLO +0.35, ELECTRIC +12/neighbor, SHIFTER rank+1)
        val c1 = SolitaireRoguelikeEngine.Card(101, 8, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true, totem = SolitaireRoguelikeEngine.Totem.GOLD, coating = SolitaireRoguelikeEngine.CardCoating.FOIL)
        val c2 = SolitaireRoguelikeEngine.Card(102, 7, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true, coating = SolitaireRoguelikeEngine.CardCoating.ELECTRIC)
        val c3 = SolitaireRoguelikeEngine.Card(103, 6, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true, coating = SolitaireRoguelikeEngine.CardCoating.HOLO)
        val c4 = SolitaireRoguelikeEngine.Card(104, 5, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = true, coating = SolitaireRoguelikeEngine.CardCoating.SHIFTER)
        val coatState = SolitaireRoguelikeEngine.RunState(
            stage = 1,
            targetScore = 10000.0,
            masterDeck = listOf(c1, c2, c3, c4),
            tableau = listOf(listOf(c1, c2, c3, c4), emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        val (coatPreview, coatEvents) = SolitaireRoguelikeEngine.evaluateScoreWithTrace(coatState)
        assertTrue(coatEvents.filterIsInstance<SolitaireRoguelikeEngine.ScoreTraceEvent.CardTotemEffect>().any { it.label == "箔金 +15" })
        assertTrue(coatEvents.filterIsInstance<SolitaireRoguelikeEngine.ScoreTraceEvent.CardTotemEffect>().any { it.label == "电击 +24" })
        assertTrue(coatEvents.filterIsInstance<SolitaireRoguelikeEngine.ScoreTraceEvent.CardTotemEffect>().any { it.label == "全息 +0.35x" && it.addBonus == 0.35 })
        assertTrue(coatPreview.totalScore > 0.0)
        val (afterShift, _, _) = SolitaireRoguelikeEngine.submitScoreHand(coatState, SolitaireRoguelikeEngine.MetaProgress(), Random(1))
        val shiftedInMaster = afterShift.masterDeck.first { it.id == 104 }
        assertEquals(6, shiftedInMaster.rank)

        // 2. SUIT_STAMP cycles suit & CHAIN_GHOST appends 2 directional virtual cards
        val itemState = SolitaireRoguelikeEngine.RunState(
            items = mapOf(
                SolitaireRoguelikeEngine.PowerItemType.SUIT_STAMP to 1,
                SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST to 1
            ),
            tableau = listOf(
                listOf(SolitaireRoguelikeEngine.Card(201, 9, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            )
        )
        val afterSuit = SolitaireRoguelikeEngine.useItemOnCard(
            itemState,
            SolitaireRoguelikeEngine.PowerItemType.SUIT_STAMP,
            SolitaireRoguelikeEngine.Selection(colIndex = 0, startRow = 0)
        )!!
        assertEquals(SolitaireRoguelikeEngine.Suit.HEARTS, afterSuit.tableau[0][0].suit)
        val afterGhost = SolitaireRoguelikeEngine.useItemOnCard(
            afterSuit,
            SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST,
            SolitaireRoguelikeEngine.Selection(colIndex = 0, startRow = 0)
        )!!
        assertEquals(3, afterGhost.tableau[0].size)
        assertEquals(8, afterGhost.tableau[0][1].rank)
        assertTrue(afterGhost.tableau[0][1].isVirtual)
        assertEquals(7, afterGhost.tableau[0][2].rank)
        assertTrue(afterGhost.tableau[0][2].isVirtual)

        // 3. Totem.REFRESHER refunds reshuffle + flips face-down card; Totem.MYSTERY scores cleanly
        val refState = SolitaireRoguelikeEngine.RunState(
            stage = 1,
            targetScore = 10000.0,
            reshufflesUsedThisStage = 2,
            tableau = listOf(
                listOf(
                    SolitaireRoguelikeEngine.Card(301, 8, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true, totem = SolitaireRoguelikeEngine.Totem.REFRESHER),
                    SolitaireRoguelikeEngine.Card(302, 7, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true, totem = SolitaireRoguelikeEngine.Totem.MYSTERY)
                ),
                listOf(
                    SolitaireRoguelikeEngine.Card(303, 4, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = false),
                    SolitaireRoguelikeEngine.Card(304, 10, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = true)
                ),
                emptyList(), emptyList(), emptyList(), emptyList()
            )
        )
        val (afterRef, _, _) = SolitaireRoguelikeEngine.submitScoreHand(refState, SolitaireRoguelikeEngine.MetaProgress(), Random(7))
        assertEquals(1, afterRef.reshufflesUsedThisStage)
        assertTrue(afterRef.tableau[1][0].faceUp)

        // 4. KingChallenge.BAN_ACES removes all Aces on deal & KingChallenge.SEALED_PERK seals first perk
        val banOrder = listOf(SolitaireRoguelikeEngine.KingChallenge.BAN_ACES) +
            SolitaireRoguelikeEngine.KingChallenge.entries.filter { it != SolitaireRoguelikeEngine.KingChallenge.BAN_ACES }
        val banDeal = SolitaireRoguelikeEngine.dealStageBoard(
            SolitaireRoguelikeEngine.newRun(random = Random(3)).copy(stage = 3, bossOrder = banOrder),
            Random(5)
        )
        val allDealtCards = banDeal.stock + banDeal.tableau.flatten()
        assertTrue(allDealtCards.none { it.rank == 1 })

        val sealedBase = SolitaireRoguelikeEngine.RunState(
            kingChallenge = SolitaireRoguelikeEngine.KingChallenge.SEALED_PERK,
            perks = listOf(SolitaireRoguelikeEngine.PerkId.GOLD_MINER, SolitaireRoguelikeEngine.PerkId.HEART_WARM),
            tableau = listOf(
                listOf(
                    SolitaireRoguelikeEngine.Card(401, 6, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true),
                    SolitaireRoguelikeEngine.Card(402, 5, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
                ),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            )
        )
        val (sealedEval, _) = SolitaireRoguelikeEngine.evaluateScoreWithTrace(sealedBase)
        assertEquals(0, sealedEval.bonusCoins)
        assertTrue(SolitaireRoguelikeEngine.PerkId.HEART_WARM in sealedEval.triggeredPerks)

        // 5. Compact large units formatting & inspectCardBreakdown
        assertEquals("1.25T", SolitaireRoguelikeEngine.formatScore(1.25e12, compactUnits = true))
        assertEquals("2.50B", SolitaireRoguelikeEngine.formatScore(2.5e9, compactUnits = true))
        assertEquals("1.25e12", SolitaireRoguelikeEngine.formatScore(1.25e12, compactUnits = false))
        val info = SolitaireRoguelikeEngine.inspectCardBreakdown(coatState, c1)
        assertEquals(1, info.expectedRepeats)
        assertTrue(info.tags.any { it.contains("箔金") })
    }

    @Test
    fun coinPaidSwitchers_and_multiDeckDropAndHoldCells_workCorrectly() {
        // 1. Coin-paid Switcher starts at 2 coins, escalates +1 per coin-paid use, and blocks when broke
        val targetCard = SolitaireRoguelikeEngine.Card(id = 901, rank = 7, suit = SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val base = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            coins = 5,
            items = emptyMap(),
            tableau = listOf(listOf(targetCard), emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        assertEquals(2, SolitaireRoguelikeEngine.switcherCoinCost(base, SolitaireRoguelikeEngine.PowerItemType.RANK_UP))
        assertTrue(SolitaireRoguelikeEngine.canUseSwitcher(base, SolitaireRoguelikeEngine.PowerItemType.RANK_UP))

        val sel = SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = 0, startRow = 0)
        val after1 = SolitaireRoguelikeEngine.useItemOnCard(base, SolitaireRoguelikeEngine.PowerItemType.RANK_UP, sel)
        assertNotNull(after1)
        assertEquals(3, after1!!.coins)
        assertEquals(8, after1.tableau[0][0].rank)
        assertEquals(3, SolitaireRoguelikeEngine.switcherCoinCost(after1, SolitaireRoguelikeEngine.PowerItemType.RANK_UP))

        val after2 = SolitaireRoguelikeEngine.useItemOnCard(after1, SolitaireRoguelikeEngine.PowerItemType.RANK_UP, sel)
        assertNotNull(after2)
        assertEquals(0, after2!!.coins)
        assertEquals(9, after2.tableau[0][0].rank)
        assertEquals(4, SolitaireRoguelikeEngine.switcherCoinCost(after2, SolitaireRoguelikeEngine.PowerItemType.RANK_UP))
        assertFalse(SolitaireRoguelikeEngine.canUseSwitcher(after2, SolitaireRoguelikeEngine.PowerItemType.RANK_UP))
        assertNull(SolitaireRoguelikeEngine.useItemOnCard(after2, SolitaireRoguelikeEngine.PowerItemType.RANK_UP, sel))

        // 2. Multi-slot Deck Drop cells expose last maxDropCells waste cards and reject buried ones
        val w0 = SolitaireRoguelikeEngine.Card(id = 1, rank = 2, suit = SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true)
        val w1 = SolitaireRoguelikeEngine.Card(id = 2, rank = 7, suit = SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val w2 = SolitaireRoguelikeEngine.Card(id = 3, rank = 5, suit = SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val w3 = SolitaireRoguelikeEngine.Card(id = 4, rank = 9, suit = SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = true)
        val colAnchor = SolitaireRoguelikeEngine.Card(id = 5, rank = 8, suit = SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val dropState = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            maxDropCells = 3,
            waste = listOf(w0, w1, w2, w3),
            tableau = listOf(listOf(colAnchor), emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        assertEquals(listOf(1, 2, 3), SolitaireRoguelikeEngine.visibleDeckDropIndices(dropState))
        assertNull(SolitaireRoguelikeEngine.resolveWasteIndex(dropState, SolitaireRoguelikeEngine.Selection(fromWaste = true, wasteIndex = 0)))
        val movedDrop = SolitaireRoguelikeEngine.moveSelection(dropState, SolitaireRoguelikeEngine.Selection(fromWaste = true, wasteIndex = 1), 0)
        assertNotNull(movedDrop)
        assertEquals(listOf(w0, w2, w3), movedDrop!!.waste)
        assertEquals(w1.id, movedDrop.tableau[0].last().id)

        // 3. newRun starts with 0 Hold slots and EXTRA_HOLD_CELL expands it up to 3
        val fresh = SolitaireRoguelikeEngine.newRun(random = Random(42L))
        assertEquals(0, fresh.maxHoldSlots)
        val shopWithHold = fresh.copy(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 20,
            shopOffers = listOf(SolitaireRoguelikeEngine.ShopOffer(id = "hold_1", perk = SolitaireRoguelikeEngine.PerkId.EXTRA_HOLD_CELL, cost = 7))
        )
        val boughtHold = SolitaireRoguelikeEngine.buyOffer(shopWithHold, "hold_1")
        assertNotNull(boughtHold)
        assertEquals(1, boughtHold!!.maxHoldSlots)
    }


    @Test
    fun shopTotemAndCoating_attachDirectlyToMasterDeckCardAndUpdateDisplayPoints() {
        val ace = SolitaireRoguelikeEngine.Card(101, 1, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val seven = SolitaireRoguelikeEngine.Card(102, 7, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val totemOffer = SolitaireRoguelikeEngine.ShopOffer(
            id = "offer_totem_gold",
            item = SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD,
            cost = 5
        )
        val coatingOffer = SolitaireRoguelikeEngine.ShopOffer(
            id = "offer_coat_foil",
            item = SolitaireRoguelikeEngine.PowerItemType.COATING_FOIL,
            cost = 5
        )
        val shopState = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 12,
            masterDeck = listOf(ace, seven),
            shopOffers = listOf(totemOffer, coatingOffer),
            rankBonusChips = mapOf(1 to 8)
        )

        assertTrue(SolitaireRoguelikeEngine.isDirectDeckAttachItem(totemOffer.item))
        assertTrue(SolitaireRoguelikeEngine.isDirectDeckAttachItem(coatingOffer.item))
        assertFalse(SolitaireRoguelikeEngine.isDirectDeckAttachItem(SolitaireRoguelikeEngine.PowerItemType.RESHUFFLE))

        // Base A = 15 + rankForge 8 = 23
        assertEquals(23, SolitaireRoguelikeEngine.cardDisplayPoints(shopState, ace))

        val afterTotem = SolitaireRoguelikeEngine.buyOfferAndAttachToDeckCard(shopState, "offer_totem_gold", 101)
        assertNotNull(afterTotem)
        assertEquals(7, afterTotem!!.coins)
        assertTrue(afterTotem.shopOffers.first { it.id == "offer_totem_gold" }.purchased)
        val stampedAce = afterTotem.masterDeck.first { it.id == 101 }
        assertEquals(SolitaireRoguelikeEngine.Totem.GOLD, stampedAce.totem)
        assertEquals(33, SolitaireRoguelikeEngine.cardDisplayPoints(afterTotem, stampedAce))

        // Coating stacks orthogonally with Totem
        val afterCoat = SolitaireRoguelikeEngine.buyOfferAndAttachToDeckCard(afterTotem, "offer_coat_foil", 101)
        assertNotNull(afterCoat)
        assertEquals(2, afterCoat!!.coins)
        val dualAce = afterCoat.masterDeck.first { it.id == 101 }
        assertEquals(SolitaireRoguelikeEngine.Totem.GOLD, dualAce.totem)
        assertEquals(SolitaireRoguelikeEngine.CardCoating.FOIL, dualAce.coating)
        assertEquals(48, SolitaireRoguelikeEngine.cardDisplayPoints(afterCoat, dualAce))
    }

    @Test
    fun mysteryActiveCardDraw_escalatesCostAndAddsNonSwitcherItem() {
        val state = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            coins = 7,
            mysteryCardDrawsThisStage = 0
        )
        assertEquals(2, SolitaireRoguelikeEngine.mysteryCardDrawCost(state))
        assertTrue(SolitaireRoguelikeEngine.canDrawMysteryCard(state))

        val first = SolitaireRoguelikeEngine.drawMysteryActiveCard(state, Random(42L))
        assertNotNull(first)
        val (after1, item1) = first!!
        assertFalse(item1 in SolitaireRoguelikeEngine.SWITCHER_TYPES)
        assertEquals(5, after1.coins)
        assertEquals(1, after1.items[item1])
        assertEquals(4, SolitaireRoguelikeEngine.mysteryCardDrawCost(after1))

        val second = SolitaireRoguelikeEngine.drawMysteryActiveCard(after1, Random(43L))
        assertNotNull(second)
        val (after2, _) = second!!
        assertEquals(1, after2.coins)
        assertEquals(6, SolitaireRoguelikeEngine.mysteryCardDrawCost(after2))
        assertFalse(SolitaireRoguelikeEngine.canDrawMysteryCard(after2))
        assertNull(SolitaireRoguelikeEngine.drawMysteryActiveCard(after2, Random(44L)))
    }

    @Test
    fun wildCardStacksUnderSameColorAndAscendingKingChallenges() {
        val wildCard = SolitaireRoguelikeEngine.Card(
            id = 501,
            rank = 7,
            suit = SolitaireRoguelikeEngine.Suit.SPADES,
            faceUp = true,
            wild = true
        )
        val redTen = SolitaireRoguelikeEngine.Card(
            id = 502,
            rank = 10,
            suit = SolitaireRoguelikeEngine.Suit.HEARTS,
            faceUp = true
        )
        val blackThree = SolitaireRoguelikeEngine.Card(
            id = 503,
            rank = 3,
            suit = SolitaireRoguelikeEngine.Suit.CLUBS,
            faceUp = true
        )
        // Wild stacks on any face-up card and empty column even under SAME_COLOR_OATH and ASCENDING_ORDER
        val challenges = listOf(
            SolitaireRoguelikeEngine.KingChallenge.SAME_COLOR_OATH,
            SolitaireRoguelikeEngine.KingChallenge.ASCENDING_ORDER
        )
        assertTrue(SolitaireRoguelikeEngine.canStackOn(wildCard, redTen, emptyList(), challenges))
        assertTrue(SolitaireRoguelikeEngine.canStackOn(blackThree, wildCard, emptyList(), challenges))
        assertTrue(SolitaireRoguelikeEngine.canStackOn(wildCard, null, emptyList(), challenges))
    }

    @Test
    fun virtualCardDiscardDoesNotPolluteMasterDeck() {
        val base = SolitaireRoguelikeEngine.newRun(random = Random(301))
        val masterIdsBefore = base.masterDeck.map { it.id }.toSet()
        val vCard = SolitaireRoguelikeEngine.Card(
            id = 99901,
            rank = 7,
            suit = SolitaireRoguelikeEngine.Suit.HEARTS,
            faceUp = true,
            isVirtual = true
        )
        val withVirtualOnCol0 = base.copy(
            tableau = base.tableau.mapIndexed { idx, col -> if (idx == 0) col + vCard else col }
        )
        val sel = SolitaireRoguelikeEngine.Selection(
            fromWaste = false,
            colIndex = 0,
            startRow = withVirtualOnCol0.tableau[0].lastIndex
        )
        val afterDrop = SolitaireRoguelikeEngine.dropCard(withVirtualOnCol0, sel)
        assertNotNull(afterDrop)
        assertTrue(afterDrop!!.masterDeck.none { it.id == vCard.id || it.isVirtual })
        assertEquals(masterIdsBefore, afterDrop.masterDeck.map { it.id }.toSet())
    }

    @Test
    fun holdSlotsRespectThreeCellCap() {
        val state = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 40,
            maxHoldSlots = 2,
            shopOffers = listOf(
                SolitaireRoguelikeEngine.ShopOffer(id = "o_h1", perk = SolitaireRoguelikeEngine.PerkId.EXTRA_HOLD_CELL, cost = 5),
                SolitaireRoguelikeEngine.ShopOffer(id = "o_h2", perk = SolitaireRoguelikeEngine.PerkId.EXTRA_HOLD_CELL, cost = 5)
            )
        )
        val afterFirst = SolitaireRoguelikeEngine.buyOffer(state, "o_h1")
        assertNotNull(afterFirst)
        assertEquals(3, afterFirst!!.maxHoldSlots)
        // Applying EXTRA_HOLD crown blessing at cap 3 stays capped at 3
        val afterBlessing = SolitaireRoguelikeEngine.chooseCrownBlessing(
            afterFirst.copy(pendingCrownBlessings = listOf(SolitaireRoguelikeEngine.CrownBlessing.EXTRA_HOLD)),
            SolitaireRoguelikeEngine.CrownBlessing.EXTRA_HOLD
        )
        assertEquals(3, afterBlessing.maxHoldSlots)
    }

    @Test
    fun virtualAceSpawnsPhysicalAceAndTriggersAceEnginePerStack() {
        val baseRun = SolitaireRoguelikeEngine.newRun(random = kotlin.random.Random(2027))
        val dealt = SolitaireRoguelikeEngine.dealStageBoard(
            baseRun.copy(
                perks = listOf(
                    SolitaireRoguelikeEngine.PerkId.VIRTUAL_ACE,
                    SolitaireRoguelikeEngine.PerkId.ACE_COLLECTOR,
                    SolitaireRoguelikeEngine.PerkId.ACE_RETRIGGER
                )
            ),
            random = kotlin.random.Random(2027)
        )
        assertTrue(dealt.tableau.flatten().any { it.isVirtual && it.rank == 1 })

        // Stack without any physical Ace still triggers VIRTUAL_ACE + ACE_COLLECTOR + ACE_RETRIGGER
        val col0 = listOf(
            SolitaireRoguelikeEngine.Card(id = 9101, rank = 9, suit = SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(id = 9102, rank = 8, suit = SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        )
        val board = dealt.copy(tableau = listOf(col0, emptyList(), emptyList(), emptyList(), emptyList(), emptyList()))
        val preview = SolitaireRoguelikeEngine.calculateScorePreview(board)
        assertTrue(SolitaireRoguelikeEngine.PerkId.VIRTUAL_ACE in preview.triggeredPerks)
        assertTrue(SolitaireRoguelikeEngine.PerkId.ACE_COLLECTOR in preview.triggeredPerks)
        assertTrue(SolitaireRoguelikeEngine.PerkId.ACE_RETRIGGER in preview.triggeredPerks)
        assertTrue(preview.totalScore > 0.0)
    }

    @Test
    fun auditPassFixes_sealedPerk_dropWasteIndex_holdSellGuard_andUltimatumHighStage() {
        // 1. SEALED_PERK must block slot-0 perks during submitScoreHand (payday, growth, boss slayer)
        val sealedRun = SolitaireRoguelikeEngine.RunState(
            stage = 3,
            targetScore = 10.0,
            coins = 20,
            handsLeft = 3,
            kingChallenge = SolitaireRoguelikeEngine.KingChallenge.SEALED_PERK,
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.STAGE_GROWER,
                SolitaireRoguelikeEngine.PerkId.STAGE_PAYDAY
            ),
            tableau = listOf(
                listOf(
                    SolitaireRoguelikeEngine.Card(1, 9, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
                    SolitaireRoguelikeEngine.Card(2, 8, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
                ),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            ),
            stock = emptyList(),
            waste = emptyList()
        )
        val (clearedSealed, _) = SolitaireRoguelikeEngine.submitScoreHand(sealedRun, SolitaireRoguelikeEngine.MetaProgress())
        assertNull(clearedSealed.perkGrowthMults[SolitaireRoguelikeEngine.PerkId.STAGE_GROWER])
        assertTrue((clearedSealed.lastStageReward?.bonusCoins ?: 0) >= 5)

        // 2. dropCard must drop the specific visible wasteIndex selected when maxDropCells >= 2
        val w0 = SolitaireRoguelikeEngine.Card(10, 4, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true)
        val w1 = SolitaireRoguelikeEngine.Card(11, 9, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val multiDropState = SolitaireRoguelikeEngine.RunState(
            maxDropCells = 2,
            waste = listOf(w0, w1),
            stock = emptyList(),
            tableau = List(6) { emptyList() }
        )
        val droppedFirst = SolitaireRoguelikeEngine.dropCard(
            multiDropState,
            SolitaireRoguelikeEngine.Selection(fromWaste = true, wasteIndex = 0)
        )
        assertNotNull(droppedFirst)
        assertEquals(listOf(w1), droppedFirst!!.waste)
        assertEquals(1, droppedFirst.stock.size)
        assertEquals(w0.id, droppedFirst.stock.first().id)

        // 3. sellPerk must block selling EXTRA_HOLD_CELL when holdCards would exceed nextMaxHolds
        val holdFullState = SolitaireRoguelikeEngine.RunState(
            maxHoldSlots = 1,
            holdCards = listOf(w0),
            perks = listOf(SolitaireRoguelikeEngine.PerkId.EXTRA_HOLD_CELL)
        )
        assertNull(SolitaireRoguelikeEngine.sellPerk(holdFullState, SolitaireRoguelikeEngine.PerkId.EXTRA_HOLD_CELL))

        // 4. HIGH_ULTIMATUM at stage 90 must stay strictly greater than baseTarget (no Long.MAX_VALUE clamp inversion)
        val stage90Base = SolitaireRoguelikeEngine.targetScoreForStage(90)
        val preview90 = SolitaireRoguelikeEngine.previewNextStage(
            SolitaireRoguelikeEngine.RunState(
                stage = 89,
                bossOrder = listOf(SolitaireRoguelikeEngine.KingChallenge.HIGH_ULTIMATUM) +
                    SolitaireRoguelikeEngine.KingChallenge.entries.filter { it != SolitaireRoguelikeEngine.KingChallenge.HIGH_ULTIMATUM }
            )
        )
        if (SolitaireRoguelikeEngine.KingChallenge.HIGH_ULTIMATUM in preview90.activeChallenges) {
            assertTrue(preview90.targetScore > stage90Base)
        }
    }

    @Test
    fun `CHAIN_GHOST does not wrap past Ace without ACE_WRAP and allows wrap with ACE_WRAP`() {
        val aceAnchor = SolitaireRoguelikeEngine.Card(1, 1, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val twoAnchor = SolitaireRoguelikeEngine.Card(2, 2, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val base = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            tableau = listOf(listOf(aceAnchor), listOf(twoAnchor), emptyList(), emptyList(), emptyList(), emptyList()),
            items = mapOf(SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST to 2)
        )
        // On Ace without ACE_WRAP -> rejected (null), item not consumed
        val onAceNoWrap = SolitaireRoguelikeEngine.useItemOnCard(
            base,
            SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST,
            SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = 0, startRow = 0)
        )
        assertNull(onAceNoWrap)

        // On 2 without ACE_WRAP -> adds only 1 legal ghost (Ace), stops before illegal wrap to King
        val onTwoNoWrap = SolitaireRoguelikeEngine.useItemOnCard(
            base,
            SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST,
            SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = 1, startRow = 0)
        )
        assertNotNull(onTwoNoWrap)
        assertEquals(2, onTwoNoWrap!!.tableau[1].size)
        assertEquals(1, onTwoNoWrap.tableau[1].last().rank)

        // On Ace with ACE_WRAP -> wraps cleanly to K, Q (2 ghosts)
        val withWrap = base.copy(powerCards = listOf(SolitaireRoguelikeEngine.PerkId.ACE_WRAP))
        val onAceWrap = SolitaireRoguelikeEngine.useItemOnCard(
            withWrap,
            SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST,
            SolitaireRoguelikeEngine.Selection(fromWaste = false, colIndex = 0, startRow = 0)
        )
        assertNotNull(onAceWrap)
        assertEquals(3, onAceWrap!!.tableau[0].size)
        assertEquals(13, onAceWrap.tableau[0][1].rank)
        assertEquals(12, onAceWrap.tableau[0][2].rank)
    }

    @Test
    fun `skipBoosterPack does not refund coins when no pending pack choices exist`() {
        val shopState = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 10,
            pendingPackChoices = emptyList()
        )
        val after = SolitaireRoguelikeEngine.skipBoosterPack(
            shopState,
            SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK
        )
        assertEquals(10, after.coins)
    }

    @Test
    fun `canAutoStackOn and findAutoTargetForHold exclude wild connections while manual canStackOn still allows them`() {
        val normalSeven = SolitaireRoguelikeEngine.Card(1, 7, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val normalEight = SolitaireRoguelikeEngine.Card(2, 8, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val wildCard = SolitaireRoguelikeEngine.Card(3, 1, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true, wild = true)

        // Manual stacking still permits wild in both directions
        assertTrue(SolitaireRoguelikeEngine.canStackOn(normalSeven, wildCard, emptyList(), emptyList()))
        assertTrue(SolitaireRoguelikeEngine.canStackOn(wildCard, normalEight, emptyList(), emptyList()))

        // Auto-stacking blocks burying or auto-moving a wild card, while keeping normal auto-stack intact
        assertFalse(SolitaireRoguelikeEngine.canAutoStackOn(normalSeven, wildCard, emptyList(), emptyList()))
        assertFalse(SolitaireRoguelikeEngine.canAutoStackOn(wildCard, normalEight, emptyList(), emptyList()))
        assertFalse(SolitaireRoguelikeEngine.canAutoStackOn(wildCard, null, emptyList(), emptyList()))
        assertTrue(SolitaireRoguelikeEngine.canAutoStackOn(normalSeven, normalEight, emptyList(), emptyList()))

        // findAutoTargetForHold skips wild columns in favor of normal targets, and returns null when only wild is available or held card is wild
        val holdWithWildAndNormal = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            holdCards = listOf(normalSeven, wildCard),
            tableau = listOf(
                listOf(wildCard.copy(id = 10)),
                listOf(normalEight),
                emptyList(), emptyList(), emptyList(), emptyList()
            )
        )
        assertEquals(1, SolitaireRoguelikeEngine.findAutoTargetForHold(holdWithWildAndNormal, 0))
        assertNull(SolitaireRoguelikeEngine.findAutoTargetForHold(holdWithWildAndNormal, 1))

        val holdOnlyWildTarget = holdWithWildAndNormal.copy(
            tableau = listOf(
                listOf(wildCard.copy(id = 10)),
                emptyList(), emptyList(), emptyList(), emptyList(), emptyList()
            )
        )
        assertNull(SolitaireRoguelikeEngine.findAutoTargetForHold(holdOnlyWildTarget, 0))
    }

    @Test
    fun `buySwitcherOnTable purchases empty switcher slot with coins and scales next cost`() {
        val state = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            coins = 4,
            items = emptyMap()
        )
        val bought = SolitaireRoguelikeEngine.buySwitcherOnTable(state, SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP)
        assertNotNull(bought)
        assertEquals(2, bought!!.coins)
        assertEquals(1, bought.items[SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP])
        assertEquals(3, SolitaireRoguelikeEngine.switcherCoinCost(bought, SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP))
        // Cannot buy again while slot already holds a card
        assertNull(SolitaireRoguelikeEngine.buySwitcherOnTable(bought, SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP))
        // Cannot buy when coins are insufficient
        val broke = state.copy(coins = 1)
        assertNull(SolitaireRoguelikeEngine.buySwitcherOnTable(broke, SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP))
    }

    @Test
    fun `switcher cost caps at 5, switchers stay temporary per stage, and invalid item targets are rejected`() {
        val cappedState = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            switcherUsesThisStage = mapOf(SolitaireRoguelikeEngine.PowerItemType.RANK_UP to 10)
        )
        assertEquals(5, SolitaireRoguelikeEngine.switcherCoinCost(cappedState, SolitaireRoguelikeEngine.PowerItemType.RANK_UP))

        val wildCard = SolitaireRoguelikeEngine.Card(1, 5, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true, wild = true)
        val virtualCard = SolitaireRoguelikeEngine.Card(2, 7, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true, isVirtual = true)
        val goldFoilCard = SolitaireRoguelikeEngine.Card(3, 9, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true, totem = SolitaireRoguelikeEngine.Totem.GOLD, coating = SolitaireRoguelikeEngine.CardCoating.FOIL)
        val guardState = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            coins = 20,
            items = mapOf(
                SolitaireRoguelikeEngine.PowerItemType.RANK_UP to 1,
                SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD to 1,
                SolitaireRoguelikeEngine.PowerItemType.COATING_FOIL to 1,
                SolitaireRoguelikeEngine.PowerItemType.WILD_CARD to 1
            ),
            tableau = listOf(
                listOf(wildCard),
                listOf(virtualCard),
                listOf(goldFoilCard),
                emptyList(), emptyList(), emptyList()
            )
        )
        // Reject switcher & wild card on already-wild card
        assertNull(SolitaireRoguelikeEngine.useItemOnCard(guardState, SolitaireRoguelikeEngine.PowerItemType.RANK_UP, SolitaireRoguelikeEngine.Selection(colIndex = 0, startRow = 0)))
        assertNull(SolitaireRoguelikeEngine.useItemOnCard(guardState, SolitaireRoguelikeEngine.PowerItemType.WILD_CARD, SolitaireRoguelikeEngine.Selection(colIndex = 0, startRow = 0)))
        // Reject permanent upgrades on virtual card
        assertNull(SolitaireRoguelikeEngine.useItemOnCard(guardState, SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD, SolitaireRoguelikeEngine.Selection(colIndex = 1, startRow = 0)))
        assertNull(SolitaireRoguelikeEngine.useItemOnCard(guardState, SolitaireRoguelikeEngine.PowerItemType.COATING_FOIL, SolitaireRoguelikeEngine.Selection(colIndex = 1, startRow = 0)))
        // Reject duplicate identical totem / coating
        assertNull(SolitaireRoguelikeEngine.useItemOnCard(guardState, SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD, SolitaireRoguelikeEngine.Selection(colIndex = 2, startRow = 0)))
        assertNull(SolitaireRoguelikeEngine.useItemOnCard(guardState, SolitaireRoguelikeEngine.PowerItemType.COATING_FOIL, SolitaireRoguelikeEngine.Selection(colIndex = 2, startRow = 0)))
    }

    @Test
    fun `display points, shop duplicate attach guard, shifter pure rank-up, and forge-burn guards match solitaireish`() {
        val base = SolitaireRoguelikeEngine.RunState(phase = SolitaireRoguelikeEngine.Phase.SHOP, coins = 30)
        // cardDisplayPoints includes MAGIC(+8), CLONE(+10), LUCKY(+6), REFRESHER(+6); SHIFTER adds 0 flat pts
        val cMagic = SolitaireRoguelikeEngine.Card(1, 5, SolitaireRoguelikeEngine.Suit.SPADES, totem = SolitaireRoguelikeEngine.Totem.MAGIC)
        val cClone = SolitaireRoguelikeEngine.Card(2, 5, SolitaireRoguelikeEngine.Suit.SPADES, totem = SolitaireRoguelikeEngine.Totem.CLONE)
        val cLucky = SolitaireRoguelikeEngine.Card(3, 5, SolitaireRoguelikeEngine.Suit.SPADES, totem = SolitaireRoguelikeEngine.Totem.LUCKY)
        val cRef = SolitaireRoguelikeEngine.Card(4, 5, SolitaireRoguelikeEngine.Suit.SPADES, totem = SolitaireRoguelikeEngine.Totem.REFRESHER)
        val cShift = SolitaireRoguelikeEngine.Card(5, 5, SolitaireRoguelikeEngine.Suit.SPADES, coating = SolitaireRoguelikeEngine.CardCoating.SHIFTER)
        assertEquals(15, SolitaireRoguelikeEngine.cardDisplayPoints(base, cMagic))
        assertEquals(17, SolitaireRoguelikeEngine.cardDisplayPoints(base, cClone))
        assertEquals(13, SolitaireRoguelikeEngine.cardDisplayPoints(base, cLucky))
        assertEquals(13, SolitaireRoguelikeEngine.cardDisplayPoints(base, cRef))
        assertEquals(7, SolitaireRoguelikeEngine.cardDisplayPoints(base, cShift))

        // Shop buyOfferAndAttachToDeckCard rejects attaching identical totem or coating
        val alreadyGoldFoil = SolitaireRoguelikeEngine.Card(
            10, 8, SolitaireRoguelikeEngine.Suit.HEARTS,
            totem = SolitaireRoguelikeEngine.Totem.GOLD,
            coating = SolitaireRoguelikeEngine.CardCoating.FOIL
        )
        val shopOffers = listOf(
            SolitaireRoguelikeEngine.ShopOffer(id = "o_gold", item = SolitaireRoguelikeEngine.PowerItemType.TOTEM_GOLD, cost = 5),
            SolitaireRoguelikeEngine.ShopOffer(id = "o_foil", item = SolitaireRoguelikeEngine.PowerItemType.COATING_FOIL, cost = 5),
            SolitaireRoguelikeEngine.ShopOffer(id = "o_iron", item = SolitaireRoguelikeEngine.PowerItemType.TOTEM_IRON, cost = 5)
        )
        val shopState = base.copy(masterDeck = listOf(alreadyGoldFoil), shopOffers = shopOffers)
        assertNull(SolitaireRoguelikeEngine.buyOfferAndAttachToDeckCard(shopState, "o_gold", 10))
        assertNull(SolitaireRoguelikeEngine.buyOfferAndAttachToDeckCard(shopState, "o_foil", 10))
        // Different totem replacement still succeeds
        val replaced = SolitaireRoguelikeEngine.buyOfferAndAttachToDeckCard(shopState, "o_iron", 10)
        assertNotNull(replaced)
        assertEquals(SolitaireRoguelikeEngine.Totem.IRON, replaced!!.masterDeck.first().totem)

        // RANK_FORGE rejects wild card; BURN_CARD rejects virtual card
        val wildCard = SolitaireRoguelikeEngine.Card(20, 6, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true, wild = true)
        val virtualCard = SolitaireRoguelikeEngine.Card(21, 9, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = true, isVirtual = true)
        val playState = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            items = mapOf(
                SolitaireRoguelikeEngine.PowerItemType.RANK_FORGE to 1,
                SolitaireRoguelikeEngine.PowerItemType.BURN_CARD to 1
            ),
            tableau = listOf(listOf(wildCard), listOf(virtualCard), emptyList(), emptyList(), emptyList(), emptyList())
        )
        assertNotNull(SolitaireRoguelikeEngine.itemApplyRejectionReason(SolitaireRoguelikeEngine.PowerItemType.RANK_FORGE, wildCard))
        assertNotNull(SolitaireRoguelikeEngine.itemApplyRejectionReason(SolitaireRoguelikeEngine.PowerItemType.BURN_CARD, virtualCard))
        assertNull(SolitaireRoguelikeEngine.useItemOnCard(playState, SolitaireRoguelikeEngine.PowerItemType.RANK_FORGE, SolitaireRoguelikeEngine.Selection(colIndex = 0, startRow = 0)))
        assertNull(SolitaireRoguelikeEngine.useItemOnCard(playState, SolitaireRoguelikeEngine.PowerItemType.BURN_CARD, SolitaireRoguelikeEngine.Selection(colIndex = 1, startRow = 0)))

        // inspectCardBreakdown includes totem description and unified 镀膜 terminology
        val inspect = SolitaireRoguelikeEngine.inspectCardBreakdown(playState, alreadyGoldFoil)
        assertTrue(inspect.tags.any { it.contains("图腾：金边（") })
        assertTrue(inspect.tags.any { it.contains("镀膜：箔金（") })

        // hasAnyValidMove detects deadlock when no hold slot is unlocked even if face-down card exists
        val deadlockedWithHidden = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            maxHoldSlots = 0,
            maxDropCells = 1,
            dropsUsedThisTurn = 1,
            tableau = listOf(
                listOf(
                    SolitaireRoguelikeEngine.Card(30, 2, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = false),
                    SolitaireRoguelikeEngine.Card(31, 4, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
                ),
                listOf(SolitaireRoguelikeEngine.Card(32, 9, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)),
                listOf(SolitaireRoguelikeEngine.Card(33, 6, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true)),
                listOf(SolitaireRoguelikeEngine.Card(34, 2, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = true)),
                listOf(SolitaireRoguelikeEngine.Card(35, 11, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)),
                listOf(SolitaireRoguelikeEngine.Card(36, 8, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true))
            )
        )
        assertFalse(SolitaireRoguelikeEngine.hasAnyValidMove(deadlockedWithHidden))
        assertTrue(SolitaireRoguelikeEngine.hasAnyValidMove(deadlockedWithHidden.copy(maxHoldSlots = 1)))
    }

    @Test
    fun shopAndBoosterPack_excludeMaxedDropAndHoldExpansionPerks() {
        val allExceptExpansions = SolitaireRoguelikeEngine.PerkId.entries.filter {
            it != SolitaireRoguelikeEngine.PerkId.EXTRA_DROP_CELL &&
                it != SolitaireRoguelikeEngine.PerkId.EXTRA_HOLD_CELL
        }
        val offers = SolitaireRoguelikeEngine.generateShopOffers(
            ownedPerks = allExceptExpansions,
            random = Random(1),
            maxDropCells = 3,
            maxHoldSlots = 3
        )
        assertTrue(offers.none { it.perk == SolitaireRoguelikeEngine.PerkId.EXTRA_DROP_CELL })
        assertTrue(offers.none { it.perk == SolitaireRoguelikeEngine.PerkId.EXTRA_HOLD_CELL })

        val state = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 20,
            perks = allExceptExpansions.filterNot { SolitaireRoguelikeEngine.isPowerCard(it) },
            powerCards = allExceptExpansions.filter { SolitaireRoguelikeEngine.isPowerCard(it) },
            maxDropCells = 3,
            maxHoldSlots = 3
        )
        assertNull(SolitaireRoguelikeEngine.openBoosterPack(state, SolitaireRoguelikeEngine.BoosterPackType.PERK_PACK, Random(1)))
    }

    @Test
    fun sellPerk_clearsGrowthMultOnlyWhenLastCopySold() {
        val sDup = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            perks = listOf(SolitaireRoguelikeEngine.PerkId.STAGE_GROWER, SolitaireRoguelikeEngine.PerkId.STAGE_GROWER),
            perkGrowthMults = mapOf(SolitaireRoguelikeEngine.PerkId.STAGE_GROWER to 2.05)
        )
        val afterFirstSell = SolitaireRoguelikeEngine.sellPerk(sDup, SolitaireRoguelikeEngine.PerkId.STAGE_GROWER)
        assertNotNull(afterFirstSell)
        assertEquals(2.05, afterFirstSell!!.perkGrowthMults[SolitaireRoguelikeEngine.PerkId.STAGE_GROWER]!!, 0.001)

        val afterSecondSell = SolitaireRoguelikeEngine.sellPerk(afterFirstSell, SolitaireRoguelikeEngine.PerkId.STAGE_GROWER)
        assertNotNull(afterSecondSell)
        assertFalse(SolitaireRoguelikeEngine.PerkId.STAGE_GROWER in afterSecondSell!!.perkGrowthMults)
        assertEquals(1.15, SolitaireRoguelikeEngine.currentGrowthMult(afterSecondSell, SolitaireRoguelikeEngine.PerkId.STAGE_GROWER), 0.001)
    }

    @Test
    fun `skipToNextStage awards reward based on skipped stage number`() {
        val shopStage3 = SolitaireRoguelikeEngine.RunState(
            stage = 3,
            phase = SolitaireRoguelikeEngine.Phase.SHOP,
            coins = 10
        )
        val skipped = SolitaireRoguelikeEngine.skipToNextStage(shopStage3, kotlin.random.Random(7))
        assertNotNull(skipped)
        assertEquals(5, skipped!!.stage)
        assertEquals(15, skipped.coins)

        val shopStage6 = shopStage3.copy(stage = 6, coins = 10)
        val skipped7 = SolitaireRoguelikeEngine.skipToNextStage(shopStage6, kotlin.random.Random(7))
        assertNotNull(skipped7)
        assertEquals(8, skipped7!!.stage)
        assertEquals(16, skipped7.coins)
    }

    @Test
    fun `hasAnyValidMove detects drop cell uncovering face down card`() {
        val blockedTableau = listOf(
            listOf(
                SolitaireRoguelikeEngine.Card(1, 5, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = false),
                SolitaireRoguelikeEngine.Card(2, 2, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
            ),
            listOf(SolitaireRoguelikeEngine.Card(3, 9, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true)),
            listOf(SolitaireRoguelikeEngine.Card(4, 9, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)),
            listOf(SolitaireRoguelikeEngine.Card(5, 7, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true)),
            listOf(SolitaireRoguelikeEngine.Card(6, 7, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)),
            listOf(SolitaireRoguelikeEngine.Card(7, 4, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true))
        )
        val withDropAvailable = SolitaireRoguelikeEngine.RunState(
            stage = 1,
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            tableau = blockedTableau,
            stock = emptyList(),
            waste = emptyList(),
            maxDropCells = 1,
            dropsUsedThisTurn = 0,
            maxHoldSlots = 0
        )
        assertTrue(SolitaireRoguelikeEngine.hasAnyValidMove(withDropAvailable))

        val withDropExhausted = withDropAvailable.copy(dropsUsedThisTurn = 1)
        assertFalse(SolitaireRoguelikeEngine.hasAnyValidMove(withDropExhausted))
    }

    @Test
    fun `virtual deal and chain ghost respect boss banned ranks and give clear rejection reasons`() {
        val base = SolitaireRoguelikeEngine.newRun(
            meta = SolitaireRoguelikeEngine.MetaProgress(),
            random = kotlin.random.Random(101L)
        ).copy(
            stage = 3,
            perks = listOf(
                SolitaireRoguelikeEngine.PerkId.VIRTUAL_DEAL,
                SolitaireRoguelikeEngine.PerkId.VIRTUAL_DEAL
            ),
            bossOrder = listOf(SolitaireRoguelikeEngine.KingChallenge.NO_TENS) + SolitaireRoguelikeEngine.KingChallenge.entries.filter { it != SolitaireRoguelikeEngine.KingChallenge.NO_TENS },
            kingChallenge = SolitaireRoguelikeEngine.KingChallenge.NO_TENS
        )
        // dealStageBoard and redrawBoardOnZeroScore with NO_TENS must never spawn rank-10 virtual cards
        val dealt = SolitaireRoguelikeEngine.dealStageBoard(base, kotlin.random.Random(77))
        val spawnedVirtuals = dealt.tableau.flatten().filter { it.isVirtual }
        assertTrue(spawnedVirtuals.isNotEmpty())
        assertTrue(spawnedVirtuals.none { it.rank == 10 })

        val (redrawn, _) = SolitaireRoguelikeEngine.redrawBoardOnZeroScore(
            dealt.copy(handsLeft = 3),
            SolitaireRoguelikeEngine.MetaProgress(),
            kotlin.random.Random(88)
        )
        val redrawnVirtuals = redrawn.tableau.flatten().filter { it.isVirtual }
        assertTrue(redrawnVirtuals.isNotEmpty())
        assertTrue(redrawnVirtuals.none { it.rank == 10 })

        // CHAIN_GHOST stops before banned 10 under NO_TENS and rejects waste / rank boundary
        val jack = SolitaireRoguelikeEngine.Card(100, 11, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val ace = SolitaireRoguelikeEngine.Card(101, 1, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true)
        val wasteCard = SolitaireRoguelikeEngine.Card(102, 7, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true)
        val ghostState = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            kingChallenge = SolitaireRoguelikeEngine.KingChallenge.NO_TENS,
            items = mapOf(SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST to 2),
            tableau = listOf(listOf(jack), listOf(ace), emptyList(), emptyList(), emptyList(), emptyList()),
            waste = listOf(wasteCard)
        )
        val wasteSel = SolitaireRoguelikeEngine.Selection(fromWaste = true)
        assertNotNull(SolitaireRoguelikeEngine.itemSelectionRejectionReason(ghostState, SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST, wasteSel))
        assertNull(SolitaireRoguelikeEngine.useItemOnCard(ghostState, SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST, wasteSel))

        val jackSel = SolitaireRoguelikeEngine.Selection(colIndex = 0, startRow = 0)
        assertNotNull(SolitaireRoguelikeEngine.itemSelectionRejectionReason(ghostState, SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST, jackSel))
        assertNull(SolitaireRoguelikeEngine.useItemOnCard(ghostState, SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST, jackSel))

        val aceSel = SolitaireRoguelikeEngine.Selection(colIndex = 1, startRow = 0)
        assertNotNull(SolitaireRoguelikeEngine.itemSelectionRejectionReason(ghostState, SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST, aceSel))
        assertNull(SolitaireRoguelikeEngine.useItemOnCard(ghostState, SolitaireRoguelikeEngine.PowerItemType.CHAIN_GHOST, aceSel))
    }

    @Test
    fun `duplicating or cloning virtual cards never launders them into permanent masterDeck`() {
        val realCard = SolitaireRoguelikeEngine.Card(1, 9, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true)
        val virtualCard = SolitaireRoguelikeEngine.Card(2, 8, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true, isVirtual = true)
        val state = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            items = mapOf(SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK to 2),
            masterDeck = listOf(realCard),
            tableau = listOf(listOf(realCard, virtualCard), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
            waste = listOf(virtualCard.copy(id = 3))
        )
        // Duplicating virtual waste card adds virtual copy to stock, NOT masterDeck
        val afterWasteDup = SolitaireRoguelikeEngine.useItemOnCard(
            state,
            SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK,
            SolitaireRoguelikeEngine.Selection(fromWaste = true)
        )
        assertNotNull(afterWasteDup)
        assertEquals(1, afterWasteDup!!.masterDeck.size)
        assertTrue(afterWasteDup.stock.last().isVirtual)

        // Duplicating mixed real+virtual stack only persists the real card into masterDeck
        val afterStackDup = SolitaireRoguelikeEngine.useItemOnCard(
            state,
            SolitaireRoguelikeEngine.PowerItemType.DUPLICATE_STACK,
            SolitaireRoguelikeEngine.Selection(colIndex = 0, startRow = 0)
        )
        assertNotNull(afterStackDup)
        assertEquals(2, afterStackDup!!.masterDeck.size)
        assertTrue(afterStackDup.masterDeck.none { it.isVirtual })
        assertEquals(1, afterStackDup.stock.count { it.isVirtual })

        // GROWTH_SPURT anchoring on a virtual chain tail must not add a permanent copy to masterDeck
        val chain = listOf(
            SolitaireRoguelikeEngine.Card(10, 9, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(11, 8, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true),
            SolitaireRoguelikeEngine.Card(12, 7, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true),
            SolitaireRoguelikeEngine.Card(13, 6, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = true, isVirtual = true)
        )
        val growthState = SolitaireRoguelikeEngine.RunState(
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            handsLeft = 3,
            targetScore = 999999.0,
            perks = listOf(SolitaireRoguelikeEngine.PerkId.GROWTH_SPURT),
            masterDeck = chain.filterNot { it.isVirtual },
            tableau = listOf(chain, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        val (afterSubmit, _, _) = SolitaireRoguelikeEngine.submitScoreHand(
            growthState,
            SolitaireRoguelikeEngine.MetaProgress(),
            kotlin.random.Random(9)
        )
        assertEquals(3, afterSubmit.masterDeck.size)
        assertTrue(afterSubmit.masterDeck.none { it.isVirtual })
    }

    @Test
    fun `daily goals avoid duplicate chain targets, stage5 achievement requires clear, and thrift shop caps at 1g`() {
        // 1. Daily goals never include both chain5 and chain6 on the same day
        for (day in 1..30) {
            val goals = SolitaireRoguelikeEngine.dailyGoalsForDate("202701%02d".format(day))
            val ids = goals.map { it.id }.toSet()
            assertEquals(3, ids.size)
            assertFalse("chain5" in ids && "chain6" in ids)
        }

        // 2. STAGE_5 achievement does NOT unlock merely by entering or failing stage 5
        val playingStage5 = SolitaireRoguelikeEngine.RunState(
            stage = 5,
            phase = SolitaireRoguelikeEngine.Phase.PLAYING
        )
        val metaStage5 = SolitaireRoguelikeEngine.MetaProgress(bestStage = 5)
        assertFalse("STAGE_5" in SolitaireRoguelikeEngine.evaluateAchievements(playingStage5, metaStage5))
        assertTrue(
            "STAGE_5" in SolitaireRoguelikeEngine.evaluateAchievements(
                playingStage5.copy(phase = SolitaireRoguelikeEngine.Phase.SHOP),
                metaStage5
            )
        )

        // 3. Boss pendingCrownBlessings excludes THRIFT_SHOP once base reroll is already <= 1
        val chain = listOf(
            SolitaireRoguelikeEngine.Card(1, 13, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(2, 12, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true),
            SolitaireRoguelikeEngine.Card(3, 11, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true),
            SolitaireRoguelikeEngine.Card(4, 10, SolitaireRoguelikeEngine.Suit.DIAMONDS, faceUp = true)
        )
        val bossRun = SolitaireRoguelikeEngine.RunState(
            stage = 3,
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            handsLeft = 3,
            targetScore = 10.0,
            kingChallenge = SolitaireRoguelikeEngine.KingChallenge.RED_TYRANT,
            crownBlessings = listOf(
                SolitaireRoguelikeEngine.CrownBlessing.THRIFT_SHOP,
                SolitaireRoguelikeEngine.CrownBlessing.THRIFT_SHOP
            ),
            tableau = listOf(chain, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        for (seed in 1..15) {
            val (cleared, _, _) = SolitaireRoguelikeEngine.submitScoreHand(
                bossRun,
                SolitaireRoguelikeEngine.MetaProgress(),
                kotlin.random.Random(seed)
            )
            assertEquals(3, cleared.pendingCrownBlessings.size)
            assertFalse(SolitaireRoguelikeEngine.CrownBlessing.THRIFT_SHOP in cleared.pendingCrownBlessings)
        }
    }

    @Test
    fun coatingTracesAndDuplicateSupplyPerksBehaveAccurately() {
        // 1. HOLO trace carries 'x' suffix; SHIFTER trace fires once on retriggered real card and 0 times on virtual card
        val holoCard = SolitaireRoguelikeEngine.Card(
            id = 1, rank = 13, suit = SolitaireRoguelikeEngine.Suit.SPADES,
            faceUp = true, coating = SolitaireRoguelikeEngine.CardCoating.HOLO
        )
        val shifterCard = SolitaireRoguelikeEngine.Card(
            id = 2, rank = 12, suit = SolitaireRoguelikeEngine.Suit.HEARTS,
            faceUp = true, coating = SolitaireRoguelikeEngine.CardCoating.SHIFTER,
            totem = SolitaireRoguelikeEngine.Totem.ECHO
        )
        val virtualShifter = SolitaireRoguelikeEngine.Card(
            id = 3, rank = 11, suit = SolitaireRoguelikeEngine.Suit.CLUBS,
            faceUp = true, isVirtual = true, coating = SolitaireRoguelikeEngine.CardCoating.SHIFTER
        )
        val traceRun = SolitaireRoguelikeEngine.RunState(
            stage = 1,
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            handsLeft = 3,
            targetScore = 1000.0,
            tableau = listOf(listOf(holoCard, shifterCard, virtualShifter), emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        val (_, trace) = SolitaireRoguelikeEngine.evaluateScoreWithTrace(traceRun)
        val totemEvents = trace.filterIsInstance<SolitaireRoguelikeEngine.ScoreTraceEvent.CardTotemEffect>()
        assertTrue(totemEvents.any { it.cardId == holoCard.id && it.label == "全息 +0.35x" })
        assertEquals(1, totemEvents.count { it.cardId == shifterCard.id && it.label == "蜕变 点数+1" })
        assertEquals(0, totemEvents.count { it.cardId == virtualShifter.id && it.label == "蜕变 点数+1" })

        // 2. Duplicate SWITCHER_SUPPLY stacks by count (2 copies -> 4 switchers on dealStageBoard)
        val switcherBase = SolitaireRoguelikeEngine.newRun(
            meta = SolitaireRoguelikeEngine.MetaProgress(),
            random = kotlin.random.Random(7)
        ).copy(
            perks = listOf(SolitaireRoguelikeEngine.PerkId.SWITCHER_SUPPLY, SolitaireRoguelikeEngine.PerkId.SWITCHER_SUPPLY),
            items = emptyMap()
        )
        val dealt = SolitaireRoguelikeEngine.dealStageBoard(switcherBase, kotlin.random.Random(9))
        val switcherTotal = (dealt.items[SolitaireRoguelikeEngine.PowerItemType.COLOR_FLIP] ?: 0) +
            (dealt.items[SolitaireRoguelikeEngine.PowerItemType.RANK_UP] ?: 0) +
            (dealt.items[SolitaireRoguelikeEngine.PowerItemType.RANK_DOWN] ?: 0)
        assertEquals(4, switcherTotal)

        // 3. Duplicate START_FULL_HAND stacks by count (2 copies -> +2 random items on stage clear)
        val chain = listOf(
            SolitaireRoguelikeEngine.Card(10, 13, SolitaireRoguelikeEngine.Suit.SPADES, faceUp = true),
            SolitaireRoguelikeEngine.Card(11, 12, SolitaireRoguelikeEngine.Suit.HEARTS, faceUp = true),
            SolitaireRoguelikeEngine.Card(12, 11, SolitaireRoguelikeEngine.Suit.CLUBS, faceUp = true)
        )
        val fullHandRun = SolitaireRoguelikeEngine.RunState(
            stage = 1,
            phase = SolitaireRoguelikeEngine.Phase.PLAYING,
            handsLeft = 3,
            targetScore = 10.0,
            perks = listOf(SolitaireRoguelikeEngine.PerkId.START_FULL_HAND, SolitaireRoguelikeEngine.PerkId.START_FULL_HAND),
            items = emptyMap(),
            tableau = listOf(chain, emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        )
        val (cleared, _, _) = SolitaireRoguelikeEngine.submitScoreHand(
            fullHandRun,
            SolitaireRoguelikeEngine.MetaProgress(),
            kotlin.random.Random(11)
        )
        assertEquals(SolitaireRoguelikeEngine.Phase.SHOP, cleared.phase)
        assertEquals(2, cleared.items.values.sum())
    }
}
