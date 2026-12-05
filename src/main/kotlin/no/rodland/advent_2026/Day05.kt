package no.rodland.advent_2026

import no.rodland.advent.Day

// template generated: 05/12/2026
// Fredrik Rødland 2026

class Day05(val input: List<String>) : Day<Long, Long, List<Button>> {

    private val parsed = input.parse()

    override fun partOne(): Long = reachable(fourDigitLimit = false, maxPresses = 3).sum().toLong()

    override fun partTwo(): Long = reachable(fourDigitLimit = true).sum().toLong()

    // layer by layer: each round only expands the numbers that were new in the previous round.
    // stops when nothing new turns up, or when maxPresses rounds have been done.
    private fun reachable(fourDigitLimit: Boolean, maxPresses: Int = Int.MAX_VALUE): Set<Int> {
        val seen = mutableSetOf(0)
        var frontier = setOf(0)
        var presses = 0
        while (frontier.isNotEmpty() && presses < maxPresses) {
            frontier = frontier.flatMap { n ->
                parsed.map { if (fourDigitLimit) it.applyWithGuard(n) else it.apply(n) }
            }.toSet() - seen
            seen += frontier
            presses++
        }
        return seen
    }

    override fun List<String>.parse(): List<Button> {
        return this.first().split(" ").map { Button.fromString(it) }
    }

    override val day = "05".toInt()
}

sealed class Button() {
    abstract fun apply(previous: Int): Int
    fun applyWithGuard(previous: Int): Int {
        val result = apply(previous)
        if (result >= 10000) return previous
        return result
    }

    abstract fun print(): String
    override fun toString(): String {
        return print()
    }

    companion object {
        fun fromString(input: String): Button {
            val str = input.drop(1).dropLast(1)
            return when {
                str == "oct" -> Oct
                str == "bksp" -> Bksp
                "^[0-9]->[0-9]$".toRegex().matches(str) -> {
                    val (from, to) = str.split("->").map { it.toInt() }
                    Replace(from, to)
                }

                "^/[0-9]$".toRegex().matches(str) -> {
                    val num = str.substringAfter("/").toInt()
                    Divide(num)
                }

                "^\\*[0-9]$".toRegex().matches(str) -> {
                    val num = str.substringAfter("*").toInt()
                    Multiply(num)
                }

                "^[0-9]$".toRegex().matches(str) -> {
                    Add(str.toInt())
                }

                else -> error("Ivalid button str: $str")
            }
        }
    }
}

class Replace(val from: Int, val to: Int) : Button() {
    override fun apply(previous: Int): Int = previous.toString().replace(from.toString(), to.toString()).toInt()

    override fun print() = "REPLACE[$from->$to]"
}

class Add(val addend: Int) : Button() {
    override fun apply(previous: Int): Int {
        if (previous == 0) return addend
        return "$previous$addend".toInt()
    }

    override fun print() = "ADD[$addend]"
}

class Multiply(val factor: Int) : Button() {
    override fun apply(previous: Int): Int = previous * factor
    override fun print() = "MULTIPLY[$factor]"
}

class Divide(val divisor: Int) : Button() {
    override fun apply(previous: Int): Int = previous / divisor
    override fun print() = "DIVIDE[$divisor]"
}

data object Bksp : Button() {
    override fun apply(previous: Int): Int {
        if (previous < 10) return 0
        return previous.toString().dropLast(1).toInt()
    }

    override fun print() = "BKSP"
}

data object Oct : Button() {
    override fun apply(previous: Int): Int = previous.toString(8).toInt()

    override fun print() = "OCT"
}
