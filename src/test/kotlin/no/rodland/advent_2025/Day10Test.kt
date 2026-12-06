package no.rodland.advent_2025

import no.rodland.advent.*
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import readFile

//
//  run: download_aoc_input.sh to download input
//

@Suppress("ClassName")
@DisableSlow
internal class Day10Test {
    private val data10 = "2025/input_10.txt".readFile()
    private val test10 = "2025/input_10_test.txt".readFile()

    private val resultTestOne = 7L
    private val resultTestTwo = 33L
    private val resultOne = 522L
    private val resultTwo = 18105L

    val test = defaultTestSuiteParseOnInit(
        Day10(data10),
        Day10(test10),
        resultTestOne,
        resultOne,
        resultTestTwo,
        resultTwo,
        { Day10(data10) },
        { Day10(test10) },
        numTestPart2 = 5,
        numInitLive = 1
    )

    @Nested
    inner class Init {
        @Test
        fun `10,-,example,1`() {
            report(AOCTest({ "123".toInt() }, Unit, 123, 5, "10".toInt(), Part.TWO, false, "example"))
        }

        @Test
        fun `10,-,example,2`() {
            report(test.initTest.copy())
        }

        @Test
        fun `10,-,test,init`() {
            report(test.initTest)
        }

        @Test
        fun `10,-,live,init`() {
            report(test.initLive)
        }
    }

    @Nested
    inner class `Part 1` {
        @Test
        fun `10,1,test`() {
            report(test.testPart1)
        }

        @Test
        fun `10,1,live,1`() {
            report(test.livePart1)
        }
    }

    @Nested
    inner class `Part 2` {
        @Test
        fun `10,2,test`() {
            report(test.testPart2)
        }

        @Slow(1300)
        @Test
        fun `10,2,live,1`() {
            report(test.livePart2)
        }
    }
}
