package no.rodland.advent_2026

import no.rodland.advent.Day
import kotlin.math.sqrt

// template generated: 08/12/2026
// Fredrik Rødland 2026

@Suppress("unused")
class Day08(val input: List<String>) : Day<String, String, Parameters> {

    private val params = input.parse()

    override fun partOne(): String {
        val string = getPassword(params.seed, 1, params.start + params.length)
        return string.substring(params.start.toInt(), params.start.toInt() + params.length)
    }

    private fun getPassword(previous: String, i: Int, length: Long): String {
        if (previous.length >= length) return previous
        val strToReverse = previous.substring(i - 1, (2 * i) - 1).reversed()
        return getPassword(previous + strToReverse, i + 1, length)
    }

    // part 2: I expected part 1's string building to blow up (10^14 letters), and the general idea was clear:
    // ask "what letter is at position p?" and walk the position back, through the steps,
    // until it lands in the seed. let Claude help me work out the steps to implement it (length after a
    // step, which step made a position, the mirror), one at a time. I wrote it myself.
    override fun partTwo(): String {
        val paramsPart2 = params.copy(start = params.start + 100000000000000L)
        return (0..<paramsPart2.length).joinToString("") {
            getLetterForPos(paramsPart2, paramsPart2.start + it)
        }
    }

    private fun debug(paramsPart2: Parameters) {
        debugGetLength(paramsPart2)
        println()
        println()
        debugGetStep(paramsPart2)
        println()
        println()
        debugGetLetter(paramsPart2)
    }

    private fun debugGetLetter(paramsPart2: Parameters) {
        listOf(9L, 40L, 60L, 100000L).forEach {
            val letter = getLetterForPos(paramsPart2, it)
            println("pos $it: letter: $letter")
        }
    }

    private fun getLetterForPos(parameters: Parameters, position: Long): String {
        if (position < parameters.seed.length) return parameters.seed[position.toInt()].toString()
        val step = getStepForPosOptimized(position, parameters.seed)
        val blockStart = getLengthAfter(parameters.seed, step - 1)
        val lastPositionOfSlice = 2 * (step - 1)
        val pairSum = blockStart + lastPositionOfSlice
        val sourcePosition = pairSum - position
        return getLetterForPos(parameters, sourcePosition)
    }

    private fun debugGetStep(parameters: Parameters) {
        listOf(5, 7, 9, 14, 100000).forEach {
            val l = getStepForPos(it.toLong(), parameters.seed)
            println("pos $it: step: $l")
        }
    }

    private fun getStepForPos(position: Long, seed: String): Long = generateSequence(0L) { it + 1 }.first { getLengthAfter(seed, it) > position }

    // the above I wrote is pretty slow.  I asked claude to optimtize it.
    // instead of trying every step: n(n+1)/2 = q has the solution n = (sqrt(1 + 8q) - 1) / 2. that is a very good
    // guess (it is a double, so it can be off by one), and then we nudge it into place.
    private fun getStepForPosOptimized(position: Long, seed: String): Long {
        val q = (position - seed.length).coerceAtLeast(0)
        var step = ((sqrt(1.0 + 8 * q) - 1) / 2).toLong()
        while (step > 0 && getLengthAfter(seed, step - 1) > position) step--   // guessed too high
        while (getLengthAfter(seed, step) <= position) step++                  // guessed too low
        return step
    }

    private fun debugGetLength(parameters: Parameters) {
        (0..5).forEach {
            val l = getLengthAfter(parameters.seed, it.toLong())
            println("step $it: length after = $l")
        }
    }

    private fun getLengthAfter(seed: String, step: Long, seedLength: Long = seed.length.toLong()): Long {
        return seedLength + (step * (step + 1) / 2)
    }

    // "Seed: abcde", "Password start: 60", "Password length: 8"
    override fun List<String>.parse() = Parameters(this[0].substringAfter(": "), this[1].substringAfter(": ").toLong() - 1, this[2].substringAfter(": ").toInt())

    override val day = "08".toInt()
}

data class Parameters(val seed: String, val start: Long, val length: Int)
