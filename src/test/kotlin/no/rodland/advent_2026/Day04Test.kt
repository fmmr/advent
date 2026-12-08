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
internal class Day04Test {
    private val data04 = "2026/input_04.txt".readFile()
    private val test04 = "2026/input_04_test.txt".readFile()

    private val resultTestOne = 16L
    private val resultTestTwo = 29L
    private val resultOne = 7924L
    private val resultTwo = 1872L

    val test = defaultTestSuiteParseOnInit(
        Day04(data04),
        Day04(test04),
        resultTestOne,
        resultOne,
        resultTestTwo,
        resultTwo,
    )

    // how to call a specific function from the main class
    @Test
    fun `04,-,example`() {
        report(AOCTest({ "123".toInt() }, Unit, 123, 5, "04".toInt(), Part.TWO, false, "example"))
    }

    @Nested
    inner class `Part 1` {
        @Test
        fun `04,1,test`() {
            report(test.testPart1)
        }

        @Test
        fun `04,1,live,1`() {
            report(test.livePart1)
        }
    }

    @Nested
    inner class `Part 2` {
        @Test
        fun `04,2,test`() {
            report(test.testPart2)
        }

        @Test
        @Slow(300)
        fun `04,2,live,1`() {
            report(test.livePart2)
        }
    }
}
