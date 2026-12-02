package no.rodland.advent_2025

import no.rodland.advent.Day

// template generated: 11/12/2025
// Fredrik Rødland 2025

class Day11(val input: List<String>) : Day<Long, Long, Map<String, Set<String>>> {

    private val graph = input.parse()
    private val countMemo = mutableMapOf<String, Long>()
    private val pathsMemo = mutableMapOf<String, List<List<String>>>()

    override fun partOne(): Long {
        return countPaths("you", "out")
    }

    override fun partTwo(): Long {
        val start = "svr" // Ensure this matches your input (svr vs srv)
        val target1 = "dac"
        val target2 = "fft"
        val end = "out"

        // Calculate counts for segments.
        // We use a fresh cache for each segment because the 'target' changes.

        // Path: Start -> Target1 -> Target2 -> End
        val path1 = countPaths(start, target1) *
            countPaths(target1, target2) *
            countPaths(target2, end)

        // Path: Start -> Target2 -> Target1 -> End
        val path2 = countPaths(start, target2) *
            countPaths(target2, target1) *
            countPaths(target1, end)

        return path1 + path2
    }

    // Generalized counting function: Counts paths from 'current' to 'target'
    private fun countPaths(current: String, target: String, memo: MutableMap<String, Long> = mutableMapOf()): Long {
        if (current == target) return 1L
        if (current in memo) return memo[current]!!

        val neighbors = graph[current] ?: emptySet()
        val totalPaths = neighbors.sumOf { neighbor ->
            countPaths(neighbor, target, memo)
        }

        memo[current] = totalPaths
        return totalPaths
    }

    override fun List<String>.parse(): Map<String, Set<String>> {
        return associate { line ->
            val device = line.substringBefore(": ")
            val connections = line.substringAfter(": ").split(" ").toSet()
            device to connections
        }
    }

    override val day = "11".toInt()
}
