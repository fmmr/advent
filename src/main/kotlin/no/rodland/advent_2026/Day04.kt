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
        return BarCode(parsed.joinToString("") { it.s }).minimumInstructionsOptimized().toLong()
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
    // the above I wrote is slow for the giant barcode of part 2 (~250 ms).
    // keep one color per slot, and give up on n at the first clash instead of building all the sets.
    // wrong values of n are then rejected after a few positions, and only the right one looks at them all.
    fun minimumInstructionsOptimized(): Int {
        for (n in 1..length) {
            val slot = CharArray(n)   // slot[r] = the color that has claimed slot r, '\u0000' = nobody yet
            var ok = true
            for (i in s.indices) {
                val c = s[i]
                if (c == '?') continue
                if (slot[i % n] == '\u0000') {
                    slot[i % n] = c
                } else if (slot[i % n] != c) {
                    ok = false
                    break
                }
            }
            if (ok) return n
        }
        return length
    }
}
