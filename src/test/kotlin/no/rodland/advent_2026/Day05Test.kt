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
internal class Day05Test {
    private val data05 = "2026/input_05.txt".readFile()
    private val test05 = "2026/input_05_test.txt".readFile()

    private val resultTestOne = 4268L
    private val resultTestTwo = 35332647L
    private val resultOne = 28566L
    private val resultTwo = 40567454L

    val test = defaultTestSuiteParseOnInit(
        Day05(data05),
        Day05(test05),
        resultTestOne,
        resultOne,
        resultTestTwo,
        resultTwo,
    )

    // how to call a specific function from the main class
    @Test
    fun `05,-,example`() {
        report(AOCTest({ "123".toInt() }, Unit, 123, 5, "05".toInt(), Part.TWO, false, "example"))
    }

    @Nested
    inner class `Part 1` {
        @Test
        fun `05,1,test`() {
            report(test.testPart1)
        }

        @Test
        fun `05,1,live,1`() {
            report(test.livePart1)
        }
    }

    @Nested
    inner class `Part 2` {
        @Test
        fun `05,2,test`() {
            report(test.testPart2)
        }

        @Test
        fun `05,2,live,1`() {
            report(test.livePart2)
        }
    }
}
