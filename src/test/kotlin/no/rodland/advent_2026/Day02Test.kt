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
internal class Day02Test {
    private val data02 = "2026/input_02.txt".readFile()
    private val test02 = "2026/input_02_test.txt".readFile()

    private val resultTestOne = 16L
    private val resultTestTwo = 2L
    private val resultOne = 3268L
    private val resultTwo = 5575L

    val test = defaultTestSuiteParseOnInit(
        Day02(data02),
        Day02(test02),
        resultTestOne,
        resultOne,
        resultTestTwo,
        resultTwo,
    )

    // how to call a specific function from the main class
    @Test
    fun `02,-,example`() {
        report(AOCTest({ "123".toInt() }, Unit, 123, 5, "02".toInt(), Part.TWO, false, "example"))
    }

    @Nested
    inner class `Part 1` {
        @Test
        fun `02,1,test`() {
            report(test.testPart1)
        }

        @Test
        fun `02,1,live,1`() {
            report(test.livePart1)
        }
    }

    @Nested
    inner class `Part 2` {
//        @Test
//        fun `02,2,test`() {
//            report(test.testPart2)
//        }

        @Test
        fun `02,2,live,1`() {
            report(test.livePart2)
        }
    }
}
