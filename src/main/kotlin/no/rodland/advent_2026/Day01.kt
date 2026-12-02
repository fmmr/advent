package no.rodland.advent_2026

import no.rodland.advent.Day

// template generated: 03/12/2026
// Fredrik Rødland 2026

class Day01(val input: List<String>) : Day<Long, Long, List<String>> {

    private val parsed = input.parse()

    override fun partOne(): Long {
        return 2
    }

    override fun partTwo(): Long {
        return 2
    }

    override fun List<String>.parse(): List<String> {
        return map { line ->
            line
        }
    }

    override val day = "01".toInt()
}
