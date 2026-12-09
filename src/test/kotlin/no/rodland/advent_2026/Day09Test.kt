package no.rodland.advent_2026

import no.rodland.advent.*
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import readFile

//
//  run: download_aoc_input.sh to download input
//

@Suppress("ClassName")
@DisableSlow
internal class Day09Test {
    private val data09 = "2026/input_09.txt".readFile()
    private val test09 = "2026/input_09_test.txt".readFile()

    private val resultTestOne = 1853455L
    private val resultTestTwo = 0L
    private val resultOne = 0L
    private val resultTwo = 0L

    val test = defaultTestSuiteParseOnInit(
        Day09(data09),
        Day09(test09),
        resultTestOne,
        resultOne,
        resultTestTwo,
        resultTwo,
    )

    // how to call a specific function from the main class
    @Test
    fun `09,-,example`() {
        report(AOCTest({ "123".toInt() }, Unit, 123, 5, "09".toInt(), Part.TWO, false, "example"))
    }

    private fun partOneOf(name: String, board: String, expected: Long) =
        report(AOCTest({ Day09(board.lines()).partOne() }, Unit, expected, 1, "09".toInt(), Part.ONE, false, name))

    @Nested
    inner class `Part 1` {
        @Test
        fun `09,1,test`() {
            report(test.testPart1)
        }

        // already complete: nothing to deduce, just the print times and the position factors
        @Test
        fun `09,1,test,tiny`() {
            partOneOf(
                "tiny", """
                F-7
                |#|
                L-J
                """.trimIndent(), 50104L
            )
        }

        // lots of dots with only one possible shape each, and some that can't be deduced (they cost nothing)
        @Test
        fun `09,1,test,6x6`() {
            partOneOf(
                "6x6", """
                ...#..
                ......
                F...F.
                L..7..
                ......
                ...#..
                """.trimIndent(), 290521L
            )
        }

        @Test
        fun `09,1,live,1`() {
            report(test.livePart1)
        }
    }

    @Nested
    inner class `Part 2` {
        @Test
        fun `09,2,test`() {
            report(test.testPart2)
        }

        @Test
        fun `09,2,live,1`() {
            report(test.livePart2)
        }
    }
}
