package no.rodland.advent_2026

import no.rodland.advent.Day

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

    // part 2: let Claude help me along the way. i expected part 1's string building to blow up (10^14 letters), and
    // the general idea was clear: ask "what letter is at position p?" and walk the position back, through the steps,
    // until it lands in the seed. what Claude helped with was working out the steps to implement it (length after a
    // step, which step made a position, the mirror), one at a time. I wrote the code myself.
    override fun partTwo(): String {
        val paramsPart2 = params.copy(start = params.start + 100000000000000L)

        val password = (0..<paramsPart2.length).map {
            getLetterForPos(paramsPart2, paramsPart2.start + it)
        }.joinToString("")
        return password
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
        val step = getStepForPos(position, parameters.seed)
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
    override fun List<String>.parse(): Parameters = Parameters(
        seed = this[0].substringAfter(": "),
        start = this[1].substringAfter(": ").toLong() - 1,
        length = this[2].substringAfter(": ").toInt(),
    )

    override val day = "08".toInt()
}

/** start is 0-based (the puzzle text is 1-based: "starting at 60th letter" is start = 59) */
data class Parameters(val seed: String, val start: Long, val length: Int)
