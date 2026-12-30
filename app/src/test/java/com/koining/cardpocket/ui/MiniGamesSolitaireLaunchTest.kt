package com.koining.cardpocket.ui

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.koining.cardpocket.data.ClassicSolitaireEngine
import com.koining.cardpocket.data.SolitaireRoguelikeEngine
import com.koining.cardpocket.ui.screens.KEY_CLASSIC_SOLITAIRE_STATE
import com.koining.cardpocket.ui.screens.KEY_CLASSIC_SOLITAIRE_STATS
import com.koining.cardpocket.ui.screens.KEY_SOLITAIRE_META
import com.koining.cardpocket.ui.screens.KEY_SOLITAIRE_RUN
import com.koining.cardpocket.ui.screens.MiniGamesScreen
import com.koining.cardpocket.ui.theme.CardPocketTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MiniGamesSolitaireLaunchTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun clickingSolitaireCard_freshState_doesNotCrash() {
        composeRule.setContent {
            CardPocketTheme {
                MiniGamesScreen(onBack = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("接龙奇旅").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun clickingSolitaireCard_withSavedStage5Run_doesNotCrash() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ctx.getSharedPreferences("cardpocket_mini_games_prefs", Context.MODE_PRIVATE)
        val meta = SolitaireRoguelikeEngine.MetaProgress(
            metaCoins = 25,
            bestStage = 5,
            bestSingleScore = 1280.0,
            bestChainLength = 6,
            discoveredPerks = setOf(
                SolitaireRoguelikeEngine.PerkId.RED_BOOST,
                SolitaireRoguelikeEngine.PerkId.SEVEN_CROWN,
                SolitaireRoguelikeEngine.PerkId.SEVEN_GOLD
            )
        )
        val run = SolitaireRoguelikeEngine.newRun(meta = meta).copy(
            stage = 5,
            coins = 12,
            phase = SolitaireRoguelikeEngine.Phase.PLAYING
        )
        val classicState = ClassicSolitaireEngine.newGame(drawCount = 1)
        val classicStats = ClassicSolitaireEngine.Stats(gamesPlayed = 2, wins = 1, bestTimeSec = 140, fewestMoves = 95)
        prefs.edit()
            .putString(KEY_SOLITAIRE_META, SolitaireRoguelikeEngine.encodeMeta(meta))
            .putString(KEY_SOLITAIRE_RUN, SolitaireRoguelikeEngine.encodeRun(run))
            .putString(KEY_CLASSIC_SOLITAIRE_STATE, ClassicSolitaireEngine.encodeState(classicState))
            .putString(KEY_CLASSIC_SOLITAIRE_STATS, ClassicSolitaireEngine.encodeStats(classicStats))
            .commit()

        composeRule.setContent {
            CardPocketTheme {
                MiniGamesScreen(onBack = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("接龙奇旅").performClick()
        composeRule.waitForIdle()
    }
}
