package no.rodland.advent_2026

import no.rodland.advent.*
import no.rodland.advent_2025.Grid
import org.assertj.core.api.Assertions.assertThat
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

    private val resultTestOne = 19472200L
    private val resultTestTwo = 0L
    private val resultOne = 882507599436548L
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

    private fun parse(lines: List<String>): Map<Char, Room> = with(Day12(emptyList())) { lines.parse() }

    private fun Grid.rows(): List<String> = map { String(it) }

    @Nested
    inner class Parse {
        @Test
        fun `the example has four rooms`() {
            assertThat(parse(test12).keys).containsExactlyInAnyOrder('T', 't', '9', '2')
        }

        @Test
        fun `a room has a recursive map of names and a mundane map of walls and floor`() {
            val t = parse(test12).getValue('T')
            assertThat(t.recursive.rows()).containsExactly("92tt9", "2929t", "TTt2T", "ttt29", "99t9t")
            assertThat(t.mundane.rows()).containsExactly("##.##", "##..#", "..#..", "#...#", "##.##")
        }

        @Test
        fun `the last room is read too`() {
            val last = parse(test12).getValue('2')
            assertThat(last.mundane.rows()).containsExactly("##.##", "#..##", "..#..", "##..#", "##.##")
        }

        @Test
        fun `the live input has 36 rooms, all 19 by 19`() {
            val rooms = parse(data12)
            assertThat(rooms).hasSize(36).containsKey('T')
            rooms.values.forEach { room ->
                assertThat(room.recursive.rows()).hasSize(19).allSatisfy { assertThat(it).hasSize(19) }
                assertThat(room.mundane.rows()).hasSize(19).allSatisfy { assertThat(it).hasSize(19) }
            }
        }
    }

    // the outside of a room: its doors and how far it is between them. NORTH is the top, WEST the left
    @Nested
    inner class Compact {
        private val top = Door(Direction.NORTH, 2)
        private val bottom = Door(Direction.SOUTH, 2)
        private val left = Door(Direction.WEST, 2)
        private val right = Door(Direction.EAST, 2)

        private fun compact(room: Char): Block = parse(test12).getValue(room).mundane.compact()

        @Test
        fun `a room where all four doors connect`() {
            val t = compact('T')
            assertThat(t.size).isEqualTo(5L)
            assertThat(t.doors).containsExactlyInAnyOrder(top, bottom, left, right)
            assertThat(t.distance(bottom, left)).isEqualTo(4L)
            assertThat(t.distance(bottom, right)).isEqualTo(4L)
            assertThat(t.distance(right, top)).isEqualTo(4L)
            assertThat(t.distance(bottom, top)).isEqualTo(6L)
            assertThat(t.distance(left, right)).isEqualTo(6L)
            assertThat(t.distance(left, top)).isEqualTo(8L)
        }

        @Test
        fun `the distance is the same both ways`() {
            val t = compact('T')
            assertThat(t.distance(left, top)).isEqualTo(t.distance(top, left))
        }

        @Test
        fun `a room with two separate lanes`() {
            val two = compact('2')
            assertThat(two.distances).hasSize(2)
            assertThat(two.distance(bottom, right)).isEqualTo(4L)
            assertThat(two.distance(left, top)).isEqualTo(4L)
            assertThat(two.distance(left, right)).isNull()
        }

        @Test
        fun `a room where no door connects to another has no doors`() {
            val nine = compact('9')
            assertThat(nine.doors).isEmpty()
            assertThat(nine.distances).isEmpty()
        }

        @Test
        fun `in the live input the doors are in the middle, and J N and h have none`() {
            val blocks = parse(data12).mapValues { (_, room) -> room.mundane.compact() }
            assertThat(blocks.values.flatMap { it.doors }).allSatisfy { assertThat(it.offset).isEqualTo(9L) }
            assertThat(blocks.filterValues { it.doors.isEmpty() }.keys).containsExactlyInAnyOrder('J', 'N', 'h')
        }
    }

    // the fewest steps from the left to the right of room T, after some recursive expansions
    @Nested
    inner class Crossing {
        private fun crossing(expansions: Int) = shortestCrossing(parse(test12), expansions)

        @Test
        fun `no expansions - the 25 by 25 map`() {
            assertThat(crossing(0)).isEqualTo(40L)
        }

        @Test
        fun `one expansion`() {
            assertThat(crossing(1)).isEqualTo(222L)
        }

        @Test
        fun `two and three expansions`() {
            assertThat(crossing(2)).isEqualTo(1168L)
            assertThat(crossing(3)).isEqualTo(6006L)
        }

        @Test
        fun `eight expansions - the 9765625 by 9765625 map`() {
            assertThat(crossing(8)).isEqualTo(19472200L)
        }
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
