package no.rodland.advent_2026

import no.rodland.advent.Day

// template generated: 03/12/2026
// Fredrik Rødland 2026

class Day02(val input: List<String>) : Day<Long, Long, String> {

    private val start = "r"
    private val program = input.parse()

    private val values = mapOf('r' to 1, 'o' to 2, 'y' to 3, 'g' to 4, 'b' to 5, 'v' to 6)
    private val steps = values.map { (from, fromPos) -> from to values.map { (to, toPos) -> to to ((toPos + 6 - fromPos) % 6) }.toMap() + (from to 6) }.toMap()

    override fun partOne(): Long {
        return distance(program)
    }

    private fun distance(program: String): Long = (program).zipWithNext { a, b -> steps[a]!![b]!! }.sum().toLong()

    override fun partTwo(): Long {
        val counts = program.groupBy { it }
        // rearrange  first all r, then all v etc
        val prog = "rvbgyo".map { counts[it]?.joinToString("") ?: "" }.joinToString("")
        return distance(prog)
    }

    override fun List<String>.parse(): String {
        return start + first()
    }

    override val day = "02".toInt()
}
