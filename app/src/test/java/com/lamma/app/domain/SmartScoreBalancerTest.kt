package com.lamma.app.domain

import com.lamma.app.domain.engine.SlotState
import com.lamma.app.domain.engine.SmartScoreBalancer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartScoreBalancerTest {

    @Test
    fun complexExample_mohammadShadiMahmoud_autoFillsSajedMinus375() {
        var state = SmartScoreBalancer.initial(slotCount = 4, targetSum = -500)
        // Mohammad = -50, Shadi = -100, Mahmoud = +25
        state = SmartScoreBalancer.setManualValue(state, 0, -50)
        state = SmartScoreBalancer.setManualValue(state, 1, -100)
        state = SmartScoreBalancer.setManualValue(state, 2, 25)

        assertTrue(state.isBalanced)
        assertEquals(SlotState.AUTO, state.slots[3].state)
        assertEquals(-375, state.slots[3].value)
        assertEquals(listOf(-50, -100, 25, -375), state.values())
    }

    @Test
    fun editingManualSlot_updatesAutoFilledFourthPlayerLive() {
        var state = SmartScoreBalancer.initial(slotCount = 4, targetSum = -500)
        state = SmartScoreBalancer.setManualValue(state, 0, -50)
        state = SmartScoreBalancer.setManualValue(state, 1, -100)
        state = SmartScoreBalancer.setManualValue(state, 2, 25)
        assertEquals(-375, state.slots[3].value)

        // User corrects Mohammad from -50 to -75 -> Sajed must update to -350
        state = SmartScoreBalancer.setManualValue(state, 0, -75)
        assertEquals(-350, state.slots[3].value)
        assertEquals(SlotState.AUTO, state.slots[3].state)
    }

    @Test
    fun selfDoublingTargetChange_recalculatesAutoSlot() {
        var state = SmartScoreBalancer.initial(slotCount = 4, targetSum = -500)
        state = SmartScoreBalancer.setManualValue(state, 0, -100)
        state = SmartScoreBalancer.setManualValue(state, 1, -100)
        state = SmartScoreBalancer.setManualValue(state, 2, -100)
        assertEquals(-200, state.slots[3].value)

        // Self-doubled King of Hearts => total becomes -575
        state = SmartScoreBalancer.setTargetSum(state, -575)
        assertEquals(-275, state.slots[3].value)
        assertTrue(state.isBalanced)
    }

    @Test
    fun partnershipComplex_twoTeamsAutoBalance() {
        var state = SmartScoreBalancer.initial(slotCount = 2, targetSum = -500)
        state = SmartScoreBalancer.setManualValue(state, 0, -175)
        assertEquals(-325, state.slots[1].value)
        assertEquals(SlotState.AUTO, state.slots[1].state)
        assertTrue(state.isBalanced)
    }

    @Test
    fun tarneebTricksFourPlayers_autoFillsFourthToSum13() {
        var state = SmartScoreBalancer.initial(slotCount = 4, targetSum = 13)
        state = SmartScoreBalancer.setManualValue(state, 0, 5)
        state = SmartScoreBalancer.setManualValue(state, 1, 3)
        state = SmartScoreBalancer.setManualValue(state, 2, 2)
        assertEquals(3, state.slots[3].value)
        assertTrue(state.isBalanced)
    }

    @Test
    fun keypadDigitAppendingAndSignToggle() {
        var v = SmartScoreBalancer.appendDigit(0, isEmpty = true, digit = 5, defaultNegative = true)
        assertEquals(-5, v)
        v = SmartScoreBalancer.appendDigit(v, isEmpty = false, digit = 0, defaultNegative = true)
        assertEquals(-50, v)
        val back = SmartScoreBalancer.backspaceDigit(v)
        assertEquals(-5, back)
    }
}
