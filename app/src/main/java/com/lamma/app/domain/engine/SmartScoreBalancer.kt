package com.lamma.app.domain.engine

enum class SlotState {
    EMPTY,
    MANUAL,
    AUTO
}

data class BalanceSlot(
    val value: Int = 0,
    val state: SlotState = SlotState.EMPTY
)

data class SmartBalanceState(
    val slots: List<BalanceSlot>,
    val targetSum: Int,
    val freeMode: Boolean = false
) {
    val currentSum: Int
        get() = slots.filter { it.state != SlotState.EMPTY }.sumOf { it.value }

    val remaining: Int
        get() = targetSum - currentSum

    val allFilled: Boolean
        get() = slots.all { it.state != SlotState.EMPTY }

    val isBalanced: Boolean
        get() = allFilled && (freeMode || currentSum == targetSum)

    fun values(): List<Int> = slots.map { if (it.state == SlotState.EMPTY) 0 else it.value }
}

object SmartScoreBalancer {

    fun initial(slotCount: Int, targetSum: Int, freeMode: Boolean = false): SmartBalanceState {
        return SmartBalanceState(
            slots = List(slotCount) { BalanceSlot() },
            targetSum = targetSum,
            freeMode = freeMode
        )
    }

    /**
     * Updates a specific slot as MANUAL and automatically recalculates the remaining slot
     * whenever exactly (slotCount - 1) slots are MANUAL and one slot is EMPTY or AUTO.
     */
    fun setManualValue(state: SmartBalanceState, index: Int, value: Int): SmartBalanceState {
        if (index !in state.slots.indices) return state
        val updated = state.slots.toMutableList()
        updated[index] = BalanceSlot(value = value, state = SlotState.MANUAL)
        return rebalance(state.copy(slots = updated))
    }

    fun clearSlot(state: SmartBalanceState, index: Int): SmartBalanceState {
        if (index !in state.slots.indices) return state
        val updated = state.slots.toMutableList()
        updated[index] = BalanceSlot(value = 0, state = SlotState.EMPTY)
        // If another slot was AUTO, clear it too since we no longer have N-1 manual slots
        for (i in updated.indices) {
            if (updated[i].state == SlotState.AUTO) {
                updated[i] = BalanceSlot(value = 0, state = SlotState.EMPTY)
            }
        }
        return rebalance(state.copy(slots = updated))
    }

    fun toggleSign(state: SmartBalanceState, index: Int): SmartBalanceState {
        if (index !in state.slots.indices) return state
        val slot = state.slots[index]
        if (slot.state == SlotState.EMPTY) return state
        return setManualValue(state, index, -slot.value)
    }

    fun setTargetSum(state: SmartBalanceState, newTarget: Int, freeMode: Boolean = false): SmartBalanceState {
        return rebalance(state.copy(targetSum = newTarget, freeMode = freeMode))
    }

    private fun rebalance(state: SmartBalanceState): SmartBalanceState {
        if (state.freeMode) return state
        val slots = state.slots.toMutableList()
        val manualIndices = slots.indices.filter { slots[it].state == SlotState.MANUAL }
        val nonManualIndices = slots.indices.filter { slots[it].state != SlotState.MANUAL }

        if (manualIndices.size == slots.size - 1 && nonManualIndices.size == 1) {
            val autoIdx = nonManualIndices.first()
            val manualSum = manualIndices.sumOf { slots[it].value }
            slots[autoIdx] = BalanceSlot(
                value = state.targetSum - manualSum,
                state = SlotState.AUTO
            )
        }
        return state.copy(slots = slots)
    }

    /**
     * Applies keypad digit input with default negative sign for negative contracts.
     * Example: typing '5' then '0' produces -50. Toggling sign turns -50 into +50.
     */
    fun appendDigit(currentValue: Int, isEmpty: Boolean, digit: Int, defaultNegative: Boolean): Int {
        val d = digit.coerceIn(0, 9)
        if (isEmpty || currentValue == 0) {
            return if (defaultNegative) -d else d
        }
        val sign = if (currentValue < 0) -1 else 1
        val nextAbs = (kotlin.math.abs(currentValue) * 10 + d).coerceAtMost(9999)
        return sign * nextAbs
    }

    fun backspaceDigit(currentValue: Int): Int? {
        val absVal = kotlin.math.abs(currentValue)
        if (absVal < 10) return null // becomes EMPTY
        val sign = if (currentValue < 0) -1 else 1
        return sign * (absVal / 10)
    }
}
