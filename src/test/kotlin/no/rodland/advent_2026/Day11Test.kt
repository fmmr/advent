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
internal class Day11Test {
    private val data11 = "2026/input_11.txt".readFile()
    private val test11 = "2026/input_11_test.txt".readFile()

    private val resultTestOne = 0L
    private val resultTestTwo = 0L
    private val resultOne = 0L
    private val resultTwo = 0L

    val test = defaultTestSuiteParseOnInit(
        Day11(data11),
        Day11(test11),
        resultTestOne,
        resultOne,
        resultTestTwo,
        resultTwo,
    )

    // how to call a specific function from the main class
    @Test
    fun `11,-,example`() {
        report(AOCTest({ "123".toInt() }, Unit, 123, 5, "11".toInt(), Part.TWO, false, "example"))
    }

    @Nested
    inner class `Part 1` {
        @Test
        fun `11,1,test`() {
            report(test.testPart1)
        }

        @Test
        fun `11,1,live,1`() {
            report(test.livePart1)
        }
    }

    @Nested
    inner class `Part 2` {
        @Test
        fun `11,2,test`() {
            report(test.testPart2)
        }

        @Test
        fun `11,2,live,1`() {
            report(test.livePart2)
        }
    }
}
