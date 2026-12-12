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
internal class Day10Test {
    private val data10 = "2026/input_10.txt".readFile()
    private val test10 = "2026/input_10_test.txt".readFile()

    private val resultTestOne = 48384L
    private val resultTestTwo = 11424L
    private val resultOne = 60345040896L
    private val resultTwo = 1081866240L

    val test = defaultTestSuiteParseOnInit(
        Day10(data10),
        Day10(test10),
        resultTestOne,
        resultOne,
        resultTestTwo,
        resultTwo,
    )

    // how to call a specific function from the main class
    @Test
    fun `10,-,example`() {
        report(AOCTest({ "123".toInt() }, Unit, 123, 5, "10".toInt(), Part.TWO, false, "example"))
    }

    private fun parse(lines: List<String>): List<Maze> = with(Day10(emptyList())) { lines.parse() }

    @Nested
    inner class Parse {
        @Test
        fun `the example has three regions with as many shelters as robots`() {
            val mazes = parse(test10)
            assertThat(mazes.map { it.robots.size }).containsExactly(3, 4, 3)
            assertThat(mazes.map { it.shelters.size }).containsExactly(3, 4, 3)
        }

        @Test
        fun `robots and shelters are found by column and row`() {
            val first = parse(test10).first()
            assertThat(first.robots).containsExactly(Pos(1, 1), Pos(7, 1), Pos(13, 1))
            assertThat(first.shelters).containsExactly(Pos(5, 5), Pos(11, 5), Pos(17, 5))
        }

        @Test
        fun `the live input has five regions`() {
            val mazes = parse(data10)
            assertThat(mazes.map { it.robots.size }).containsExactly(4, 12, 5, 3, 2)
            assertThat(mazes.map { it.shelters.size }).containsExactly(4, 12, 5, 3, 2)
        }
    }

    @Nested
    inner class Distances {
        @Test
        fun `from each robot to each shelter, null where it can not get there`() {
            val first = parse(test10).first()
            assertThat(first.distances()).containsExactly(
                listOf(8, null, null),
                listOf(null, 8, null),
                listOf(null, null, 12),
            )
        }

        @Test
        fun `the second and third region`() {
            val (_, second, third) = parse(test10)
            assertThat(second.distances().map { row -> row.filterNotNull() }).containsExactly(listOf(8), listOf(8), listOf(8), listOf(12))
            assertThat(third.distances().map { row -> row.filterNotNull() }).containsExactly(listOf(12), listOf(24), listOf(12))
        }
    }

    @Nested
    inner class Broadcast {
        @Test
        fun `the example regions - 21, 16 and 34 instructions`() {
            assertThat(parse(test10).map { it.fewestBroadcasts() }).containsExactly(21L, 16L, 34L)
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

        @Test
        @Slow(350)
        fun `10,2,live,1`() {
            report(test.livePart2)
        }
    }
}
