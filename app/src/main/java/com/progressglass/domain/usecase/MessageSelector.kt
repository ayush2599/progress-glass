package com.progressglass.domain.usecase

import com.progressglass.domain.model.ProgressLevel
import com.progressglass.domain.model.ProgressMessage
import javax.inject.Inject

interface RandomSource { fun nextInt(bound: Int): Int }

class KotlinRandomSource @Inject constructor() : RandomSource {
    override fun nextInt(bound: Int): Int = kotlin.random.Random.Default.nextInt(bound)
}

data class MessageSelection(val messageId: String?, val text: String, val usedFallback: Boolean)

/** Weighted selection is intentionally domain-only and deterministic when supplied a fake random source. */
class MessageSelector @Inject constructor(private val random: RandomSource) {
    fun select(level: ProgressLevel, messages: List<ProgressMessage>, recentIds: Collection<String>): MessageSelection {
        val enabled = messages.filter { it.enabled && it.level == level }
        if (enabled.isEmpty()) return MessageSelection(null, level.fallbackMessage, true)
        val nonRecent = enabled.filterNot { it.id in recentIds }
        val candidates = nonRecent.ifEmpty { enabled }
        val totalWeight = candidates.sumOf { it.weight.toLong() }
        val pick = random.nextInt(totalWeight.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
        var cursor = pick
        val chosen = candidates.first { message ->
            cursor -= message.weight
            cursor < 0
        }
        return MessageSelection(chosen.id, chosen.text, false)
    }
}
