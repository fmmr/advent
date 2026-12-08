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
internal class Day06Test {
    private val data06 = "2026/input_06.txt".readFile()
    private val test06 = "2026/input_06_test.txt".readFile()

    private val resultTestOne = 6L
    private val resultTestTwo = ""
    private val resultOne = 1365L
    private val resultTwo = "35,51"

    val test = defaultTestSuiteParseOnInit(
        Day06(data06),
        Day06(test06),
        resultTestOne,
        resultOne,
        resultTestTwo,
        resultTwo,
    )

    // how to call a specific function from the main class
    @Test
    fun `06,-,example`() {
        report(AOCTest({ "123".toInt() }, Unit, 123, 5, "06".toInt(), Part.TWO, false, "example"))
    }

    @Nested
    inner class `Part 1` {
        @Test
        fun `06,1,test`() {
            report(test.testPart1)
        }

        @Test
        fun `06,1,live,1`() {
            report(test.livePart1)
        }
    }

    @Nested
    inner class `Part 2` {
//        @Test
//        fun `06,2,test`() {
//            report(test.testPart2)
//        }

        @Test
        fun `06,2,live,1`() {
            report(test.livePart2)
        }
    }
}
