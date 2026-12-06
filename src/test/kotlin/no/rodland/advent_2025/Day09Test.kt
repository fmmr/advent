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
internal class Day09Test {
    private val data09 = "2025/input_09.txt".readFile()
    private val test09 = "2025/input_09_test.txt".readFile()

    private val resultTestOne = 50L
    private val resultTestTwo = 24L
    private val resultOne = 4758598740L
    private val resultTwo = 1474699155L

    val test = defaultTestSuiteParseOnInit(
        Day09(data09),
        Day09(test09),
        resultTestOne,
        resultOne,
        resultTestTwo,
        resultTwo,
        { Day09(data09) },
        { Day09(test09) },
        numTestPart2 = 2
    )

    @Nested
    inner class Init {
        @Test
        fun `09,-,example,1`() {
            report(AOCTest({ "123".toInt() }, Unit, 123, 5, "09".toInt(), Part.TWO, false, "example"))
        }

        @Test
        fun `09,-,example,2`() {
            report(test.initTest.copy())
        }

        @Test
        fun `09,-,test,init`() {
            report(test.initTest)
        }

        @Test
        fun `09,-,live,init`() {
            report(test.initLive)
        }
    }

    @Nested
    inner class `Part 1` {
        @Test
        fun `09,1,test`() {
            report(test.testPart1)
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
