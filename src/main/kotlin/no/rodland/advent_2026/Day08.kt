package no.rodland.advent_2026

import no.rodland.advent.Day

// template generated: 08/12/2026
// Fredrik Rødland 2026

class Day08(val input: List<String>) : Day<String, String, Parameters> {

    private val parsed = input.parse()

    override fun partOne(): String {
        val string = getPassword(parsed.seed, 1, parsed.start + parsed.length -1)
        return string.substring(parsed.start - 1, parsed.start - 1 + parsed.length)
    }

    private fun getPassword(previous: String, i: Int, length: Int): String {
        if (previous.length >= length) return previous
        val strToReverse = previous.substring(i-1, (2*i)-1).reversed()
        return getPassword(previous + strToReverse, i + 1, length)
    }

    override fun partTwo(): String {
        return "0"
    }

    // "Seed: abcde", "Password start: 60", "Password length: 8"
    override fun List<String>.parse(): Parameters = Parameters(
        seed = this[0].substringAfter(": "),
        start = this[1].substringAfter(": ").toInt() ,
        length = this[2].substringAfter(": ").toInt(),
    )

    override val day = "08".toInt()
}

/** start is 1-based, like in the puzzle text ("starting at 60th letter") */
data class Parameters(val seed: String, val start: Int, val length: Int)
