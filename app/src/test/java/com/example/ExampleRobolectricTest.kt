package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.game.ArenaConfig
import com.example.game.FightEngine
import com.example.game.FighterInput
import com.example.game.MatchPhase
import com.example.game.PlayerId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Stick Brawl`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Stick Brawl", appName)
    }

    @Test
    fun `punch reduces opponent health and block mitigates damage`() {
        var state = FightEngine.startNewMatch(isSoundEnabled = false).copy(
            phase = MatchPhase.FIGHTING,
            phaseTimer = 0f,
            bannerText = ""
        )
        // Place fighters within punch range
        state = state.copy(
            p1 = state.p1.copy(x = 500f),
            p2 = state.p2.copy(x = 580f)
        )

        // Unblocked punch
        state = FightEngine.step(state, FighterInput(punch = true), FighterInput(), 0.016f) {}
        repeat(6) {
            state = FightEngine.step(state, FighterInput(), FighterInput(), 0.016f) {}
        }
        assertEquals(ArenaConfig.MAX_HP - ArenaConfig.PUNCH_DAMAGE, state.p2.hp, 0.1f)

        // Wait for attack & hitstun recovery, reset spacing, then test blocked kick
        repeat(25) {
            state = FightEngine.step(state, FighterInput(), FighterInput(), 0.016f) {}
        }
        state = state.copy(
            p1 = state.p1.copy(x = 500f),
            p2 = state.p2.copy(x = 590f)
        )
        val hpBeforeBlockedKick = state.p2.hp
        state = FightEngine.step(state, FighterInput(kick = true), FighterInput(block = true), 0.016f) {}
        repeat(8) {
            state = FightEngine.step(state, FighterInput(), FighterInput(block = true), 0.016f) {}
        }
        val expectedDamage = ArenaConfig.KICK_DAMAGE * ArenaConfig.BLOCK_DAMAGE_MULTIPLIER
        assertEquals(hpBeforeBlockedKick - expectedDamage, state.p2.hp, 0.1f)
    }

    @Test
    fun `knockout triggers round over and best of 3 declares match winner`() {
        var state = FightEngine.startNewMatch(isSoundEnabled = false).copy(
            phase = MatchPhase.FIGHTING,
            p1 = FightEngine.startNewMatch(false).p1.copy(x = 500f, roundWins = 1),
            p2 = FightEngine.startNewMatch(false).p2.copy(x = 580f, hp = 8f)
        )

        state = FightEngine.step(state, FighterInput(punch = true), FighterInput(), 0.016f) {}
        repeat(10) {
            state = FightEngine.step(state, FighterInput(), FighterInput(), 0.016f) {}
        }
        assertEquals(MatchPhase.ROUND_OVER, state.phase)
        assertEquals("K.O.!", state.bannerText)
        assertEquals(2, state.p1.roundWins)

        // Advance past round over celebration into match over
        repeat(60) {
            state = FightEngine.step(state, FighterInput(), FighterInput(), 0.05f) {}
        }
        assertEquals(MatchPhase.MATCH_OVER, state.phase)
        assertEquals(PlayerId.P1, state.matchWinner)
        assertTrue(state.p1.hitsLanded >= 1)
    }
}
