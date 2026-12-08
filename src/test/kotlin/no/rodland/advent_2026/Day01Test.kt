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
internal class Day01Test {
    private val data01 = "2026/input_01.txt".readFile()
    private val test01 = "2026/input_01_test.txt".readFile()

    private val resultTestOne = 186276L
    private val resultTestTwo = 193050L
    private val resultOne = 294403265L
    private val resultTwo = 27766011L

    val test = defaultTestSuiteParseOnInit(
        Day01(data01),
        Day01(test01),
        resultTestOne,
        resultOne,
        resultTestTwo,
        resultTwo,
    )

    // how to call a specific function from the main class
    @Test
    fun `01,-,example`() {
        report(AOCTest({ "123".toInt() }, Unit, 123, 5, "01".toInt(), Part.TWO, false, "example"))
    }

    @Nested
    inner class `Part 1` {
        @Test
        fun `01,1,test`() {
            report(test.testPart1)
        }

        @Test
        fun `01,1,live,1`() {
            report(test.livePart1)
        }
    }

    @Nested
    inner class `Part 2` {
        @Test
        fun `01,2,test`() {
            report(test.testPart2)
        }

        @Test
        fun `01,2,live,1`() {
            report(test.livePart2)
        }
    }
}
