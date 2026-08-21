package com.progressglass.domain.usecase

import com.progressglass.domain.model.ProgressLevel
import com.progressglass.domain.model.ProgressMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageSelectorTest {
    private class FixedRandom(private val choice: Int) : RandomSource { override fun nextInt(bound: Int) = choice.coerceIn(0, bound - 1) }
    private val level = ProgressLevel.GREAT
    @Test fun `recent candidates are excluded when alternatives exist`() {
        val selection = MessageSelector(FixedRandom(0)).select(level, listOf(message("a"), message("b")), listOf("a"))
        assertEquals("b", selection.messageId)
    }
    @Test fun `history is relaxed after candidates are exhausted`() {
        val selection = MessageSelector(FixedRandom(0)).select(level, listOf(message("a")), listOf("a"))
        assertEquals("a", selection.messageId)
    }
    @Test fun `weight controls weighted range`() {
        val selection = MessageSelector(FixedRandom(1)).select(level, listOf(message("a", weight = 1), message("b", weight = 2)), emptySet())
        assertEquals("b", selection.messageId)
    }
    @Test fun `fallback is available with no cached message`() {
        val selection = MessageSelector(FixedRandom(0)).select(level, emptyList(), emptySet())
        assertTrue(selection.usedFallback); assertEquals(level.fallbackMessage, selection.text)
    }
    private fun message(id: String, weight: Int = 1) = ProgressMessage(id, level, id, weight = weight)
}
