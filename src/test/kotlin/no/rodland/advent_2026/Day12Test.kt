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
internal class Day12Test {
    private val data12 = "2026/input_12.txt".readFile()
    private val test12 = "2026/input_12_test.txt".readFile()

    private val resultTestOne = 0L
    private val resultTestTwo = 0L
    private val resultOne = 0L
    private val resultTwo = 0L

    val test = defaultTestSuiteParseOnInit(
        Day12(data12),
        Day12(test12),
        resultTestOne,
        resultOne,
        resultTestTwo,
        resultTwo,
    )

    // how to call a specific function from the main class
    @Test
    fun `12,-,example`() {
        report(AOCTest({ "123".toInt() }, Unit, 123, 5, "12".toInt(), Part.TWO, false, "example"))
    }

    @Nested
    inner class `Part 1` {
        @Test
        fun `12,1,test`() {
            report(test.testPart1)
        }

        @Test
        fun `12,1,live,1`() {
            report(test.livePart1)
        }
    }

    @Nested
    inner class `Part 2` {
        @Test
        fun `12,2,test`() {
            report(test.testPart2)
        }

        @Test
        fun `12,2,live,1`() {
            report(test.livePart2)
        }
    }
}
