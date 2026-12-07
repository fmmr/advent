package no.rodland.advent_2026

import no.rodland.advent.Day
import no.rodland.advent.Pos

// template generated: 07/12/2026
// Fredrik Rødland 2026

// the answer is a coordinate pair, so part 1 returns a String like "10185,13797"
class Day07(val input: List<String>) : Day<String, Long, Map<String, Instruction>> {

    private val parsed = input.parse()

    override fun partOne(): String {
        return parsed["SHOVEL"]!!.pos(parsed).let { "${it.x},${it.y}" }
    }

    override fun partTwo(): Long {
        return 0L
    }

    // NB: the live input defines some names more than once (with different definitions). associate keeps the last
    // one - none of the names SHOVEL depends on are duplicated, so it does not matter for the shovel.
    override fun List<String>.parse(): Map<String, Instruction> = associate { line ->
        val id = line.substringBefore(" is ")
        val rest = line.substringAfter(" is ")
        id to when {
            // "X is at 123,456"
            rest.startsWith("at ") -> Instruction.At(rest.removePrefix("at ").toPos())
            // "Z is between X and Y"
            rest.startsWith("between ") -> rest.removePrefix("between ").split(" and ").let { (a, b) -> Instruction.Between(a, b) }
            // "Y is -2,+8 from X"
            else -> Instruction.Offset(from = rest.substringAfter(" from "), delta = rest.substringBefore(" from ").toPos())
        }
    }

    // "+17,-161" -> Pos(17, -161)
    private fun String.toPos(): Pos = split(",").let { (x, y) -> Pos(x.toInt(), y.toInt()) }

    override val day = "07".toInt()
}

sealed class Instruction {

    abstract fun pos(map: Map<String, Instruction>): Pos

    /** X is at 123,456 */
    data class At(val pos: Pos) : Instruction() {
        override fun pos(map: Map<String, Instruction>): Pos = pos
    }

    /** Y is -2,+8 from X */
    data class Offset(val from: String, val delta: Pos) : Instruction() {
        override fun pos(map: Map<String, Instruction>): Pos {
            map[from]!!.pos(map).let { return it + delta }
        }
    }

    /** Z is between X and Y */
    data class Between(val a: String, val b: String) : Instruction() {
        override fun pos(map: Map<String, Instruction>): Pos {
            val dbl = map[a]!!.pos(map) + map[b]!!.pos(map)
            check(dbl.x % 2 == 0 && dbl.y % 2 == 0)
            return Pos(dbl.x / 2, dbl.y / 2)
        }
    }
}