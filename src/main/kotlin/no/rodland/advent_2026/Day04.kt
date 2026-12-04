package no.rodland.advent_2026

import no.rodland.advent.Day

// template generated: 04/12/2026
// Fredrik Rødland 2026

class Day04(val input: List<String>) : Day<Long, Long, List<BarCode>> {

    private val parsed = input.parse()

    override fun partOne(): Long {
        return parsed.sumOf { it.minimumInstructions() }.toLong()
    }

    override fun partTwo(): Long {
        return BarCode(parsed.joinToString("") { it.s }).minimumInstructions().toLong()
    }

    override fun List<String>.parse(): List<BarCode> {
        return this.map { BarCode(it) }
    }

    override val day = "04".toInt()

}

data class BarCode(val s: String) {
    val length = s.length
    val mapped = s.indices.filter { s[it] != '?' }.groupBy { s[it] }

    fun minimumInstructions(): Int {
        return (1..length).asSequence().map { n ->
            val mods = mapped.flatMap { (_, list) ->
                list.map { it % n }.toSet()
            }
            (mods.size to mods.toSet().size) to n
        }.first { it.first.first == it.first.second }.second
    }
}
