package com.multiplywise.app.domain

import kotlin.random.Random

/**
 * Transparent priority order: due reviews, never-seen facts, then the least accurate
 * non-mastered facts. A seeded Random keeps the planner deterministic in tests.
 */
object PracticePlanner {
    fun nextFact(
        candidates: List<Fact>,
        progress: Map<String, FactProgress>,
        nowMillis: Long,
        seenFactKeys: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): Fact {
        require(candidates.isNotEmpty()) { "At least one fact is required" }
        val unique = candidates.map(Fact::canonical).distinctBy(Fact::key)
        val remaining = unique.filterNot { it.key in seenFactKeys }.ifEmpty { unique }

        val due = remaining.filter { candidate ->
            val record = progress[candidate.key]
            record != null && record.attempts > 0 && record.dueAtMillis <= nowMillis
        }.sortedWith(compareBy<Fact> { progress[it.key]?.dueAtMillis ?: Long.MAX_VALUE }
            .thenBy { progress[it.key]?.accuracy ?: 1.0 })
        if (due.isNotEmpty()) return due[random.nextInt(due.size)]

        val newFacts = remaining.filter { (progress[it.key]?.attempts ?: 0) == 0 }
        if (newFacts.isNotEmpty()) return newFacts[random.nextInt(newFacts.size)]

        val struggling = remaining
            .filter { progress[it.key]?.isMastered != true }
            .sortedWith(compareBy<Fact> { progress[it.key]?.accuracy ?: 1.0 }
                .thenByDescending { progress[it.key]?.incorrect ?: 0 })
        if (struggling.isNotEmpty()) {
            val candidatePool = struggling.take(minOf(4, struggling.size))
            return candidatePool[random.nextInt(candidatePool.size)]
        }

        return remaining[random.nextInt(remaining.size)]
    }
}
