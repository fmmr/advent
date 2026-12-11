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
    private val resultTestTwo = 40L
    private val resultOne = 309390566L
    private val resultTwo = 235077761236140L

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

    // every value that could have come before an instruction, given the values after it
    @Nested
    inner class Undo {
        private val addIfLessThan = AccInstruction.Add(48, AccCondition.Lt(460))

        private fun AccInstruction.undo(after: Long) = undo(after..after)

        @Test
        fun `it ran or it was skipped - two possible values`() {
            // ran: 500 - 48 = 452, and 452 < 460 holds. skipped: still 500, and 500 < 460 is false
            assertThat(addIfLessThan.undo(500)).containsExactlyInAnyOrder(452L..452L, 500L..500L)
        }

        @Test
        fun `it can not have been skipped - one possible value`() {
            // ran: 100 - 48 = 52, and 52 < 460 holds. skipped: still 100, but 100 < 460 holds, so it would have run
            assertThat(addIfLessThan.undo(100)).containsExactly(52L..52L)
        }

        @Test
        fun `it can not have run - one possible value`() {
            // ran: 600 - 48 = 552, but 552 < 460 is false, so it would not have run. skipped: still 600, and 600 < 460 is false
            assertThat(addIfLessThan.undo(600)).containsExactly(600L..600L)
        }

        @Test
        fun `no condition - always one value`() {
            assertThat(AccInstruction.Add(48).undo(100)).containsExactly(52L..52L)
            assertThat(AccInstruction.Sub(1538).undo(100)).containsExactly(1438L..1438L)
        }

        @Test
        fun `a whole range at once`() {
            // ran: 400..600 - 48 = 352..552, only the part below 460 is possible: 352..459
            // skipped: 400..600, only the part from 460 and up is possible: 460..600
            assertThat(addIfLessThan.undo(400L..600L)).containsExactlyInAnyOrder(352L..459L, 460L..600L)
        }

        @Test
        fun `subtracting from turns the range around`() {
            // 1538 - acc: 100..200 comes from 1338..1438
            assertThat(AccInstruction.Sub(1538).undo(100L..200L)).containsExactly(1338L..1438L)
        }

        @Test
        fun `undo is the opposite of apply`() {
            val instruction = AccInstruction.Sub(2109, AccCondition.Gt(1055))
            listOf(-5L, 0L, 1055L, 1056L, 4000L).forEach { before ->
                assertThat(instruction.undo(instruction.apply(before)).any { before in it }).isTrue()
            }
        }
    }

    @Nested
    inner class Merged {
        @Test
        fun `ranges that overlap or touch become one`() {
            assertThat(listOf(5L..7L, 1L..3L, 4L..4L).merged()).containsExactly(1L..7L)
        }

        @Test
        fun `ranges with a gap stay apart`() {
            assertThat(listOf(5L..6L, 1L..3L).merged()).containsExactly(1L..3L, 5L..6L)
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
