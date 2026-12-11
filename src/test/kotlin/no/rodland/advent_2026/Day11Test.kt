package no.rodland.advent_2026

import no.rodland.advent.*
import org.assertj.core.api.Assertions.assertThat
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

    private val resultTestOne = 3545L
    private val resultTestTwo = 0L
    private val resultOne = 309390566L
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

    private fun parse(line: String): AccInstruction = with(Day11(emptyList())) { listOf(line).parse().single() }

    @Nested
    inner class Parse {
        @Test
        fun add() {
            assertThat(parse("acc = acc + 1890786932")).isEqualTo(AccInstruction.Add(1890786932))
        }

        @Test
        fun `add a negative number, if greater than`() {
            assertThat(parse("acc = acc + -8 if acc > 1554")).isEqualTo(AccInstruction.Add(-8, AccCondition.Gt(1554)))
        }

        @Test
        fun `add, if less than`() {
            assertThat(parse("acc = acc + 48 if acc < 460")).isEqualTo(AccInstruction.Add(48, AccCondition.Lt(460)))
        }

        @Test
        fun `subtract from a number`() {
            assertThat(parse("acc = 1538 - acc")).isEqualTo(AccInstruction.Sub(1538))
        }

        @Test
        fun `subtract with big numbers and a negative limit`() {
            assertThat(parse("acc = 9944583803748 - acc if acc > -97382741377903"))
                .isEqualTo(AccInstruction.Sub(9944583803748, AccCondition.Gt(-97382741377903)))
        }

        @Test
        fun `every line of both inputs parses`() {
            assertThat(Day11(test11).input).hasSize(12)
            assertThat(Day11(data11).input).hasSize(176)
        }
    }

    @Nested
    inner class Apply {
        @Test
        fun add() {
            assertThat(AccInstruction.Add(48).apply(100)).isEqualTo(148)
        }

        @Test
        fun `subtract from`() {
            assertThat(AccInstruction.Sub(1538).apply(100)).isEqualTo(1438)
        }

        @Test
        fun `only when the condition holds`() {
            val instruction = AccInstruction.Add(48, AccCondition.Lt(460))
            assertThat(instruction.apply(100)).isEqualTo(148)   // 100 < 460
            assertThat(instruction.apply(460)).isEqualTo(460)   // not less than: unchanged
            assertThat(instruction.apply(500)).isEqualTo(500)
        }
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
