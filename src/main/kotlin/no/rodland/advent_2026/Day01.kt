package no.rodland.advent_2026

import no.rodland.advent.Day
import product

// template generated: 03/12/2026
// Fredrik Rødland 2026

class Day01(val input: List<String>) : Day<Long, Long, List<Int>> {

    private val parsed = input.parse()

    override fun partOne(): Long {
        return parsed.groupBy { it }.entries.sortedByDescending { it.value.size }.take(3).map { it.key }.product()
    }

    override fun partTwo(): Long {
        return parsed.groupBy { it }.entries.sortedBy { it.value.size }.take(3).map { it.key }.product()
    }

    override fun List<String>.parse(): List<Int> {
        return map { line ->
            line.toInt()
        }
    }

    override val day = "01".toInt()
}
