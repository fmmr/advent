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
internal class Day09Test {
    private val data09 = "2026/input_09.txt".readFile()
    private val test09 = "2026/input_09_test.txt".readFile()

    private val resultTestOne = 1853455L
    private val resultTestTwo = 2663193L
    private val resultOne = 7949369805L
    private val resultTwo = 8699156735L

    val test = defaultTestSuiteParseOnInit(
        Day09(data09),
        Day09(test09),
        resultTestOne,
        resultOne,
        resultTestTwo,
        resultTwo,
    )

    // how to call a specific function from the main class
    @Test
    fun `09,-,example`() {
        report(AOCTest({ "123".toInt() }, Unit, 123, 5, "09".toInt(), Part.TWO, false, "example"))
    }

    private fun partOneOf(name: String, board: String, expected: Long) =
        report(AOCTest({ Day09(board.lines()).partOne() }, Unit, expected, 1, "09".toInt(), Part.ONE, false, name))

    private fun partTwoOf(name: String, board: String, expected: Long) =
        report(AOCTest({ Day09(board.lines()).partTwo() }, Unit, expected, 1, "09".toInt(), Part.TWO, false, name))

    // the shapes the dot at (x, y) could be, on a board given as text
    private fun candidates(board: String, x: Int, y: Int): List<Char> {
        val lines = board.trimIndent().lines()
        val grid: Grid = lines.map { it.toCharArray() }.toTypedArray()
        return with(Day09(lines)) { grid.candidates(Pos(x, y)) }
    }

    @Nested
    inner class Candidates {
        @Test
        fun `nothing fixed around it - any of the six`() {
            val board = """
                ...
                ...
                ...
            """
            assertThat(candidates(board, 1, 1)).containsExactlyInAnyOrder('|', '-', 'F', '7', 'L', 'J')
        }

        @Test
        fun `a corner can only go down and right`() {
            val board = """
                ..
                ..
            """
            assertThat(candidates(board, 0, 0)).containsExactly('F')
        }

        @Test
        fun `walled in - nothing fits`() {
            val board = """
                .#
                ##
            """
            assertThat(candidates(board, 0, 0)).isEmpty()
        }

        @Test
        fun `a trace that does not point at it is blocked`() {
            // the - above does not reach down, so no L, J or |
            val board = """
                .-.
                ...
                ...
            """
            assertThat(candidates(board, 1, 1)).containsExactlyInAnyOrder('-', '7', 'F')
        }

        @Test
        fun `a link has to be answered`() {
            // the | below points up at the dot, so it must go down, and then left or right
            val board = """
                ...
                .|.
            """
            assertThat(candidates(board, 1, 0)).containsExactlyInAnyOrder('7', 'F')
        }

        @Test
        fun `two links decide it, even with a dot below`() {
            // F points right and 7a points left, both t the dot
            val board = """
                F.7
                ...
            """
            assertThat(candidates(board, 1, 0)).containsExactly('-')
        }

        @Test
        fun `one link and two dots - the 6x6 board after part 1`() {
            // the L on the left points right at (1,1), the - above does not reach it. the solved board has a 7 there
            val board = """
                F-7#F7
                L.....
                F..JF.
                L..7..
                F.....
                L-J#LJ
            """
            assertThat(candidates(board, 1, 1)).containsExactlyInAnyOrder('-', '7')
        }
    }

    private fun dots(board: String): List<Pos> = board.trimIndent().lines().flatMapIndexed { y, row ->
        row.indices.filter { row[it] == '.' }.map { x -> Pos(x, y) }
    }

    // all the fillings of a group of dots (default: every dot on the board), one string per filling, like "F--7L--J"
    private fun fillings(board: String, group: List<Pos> = dots(board)): List<String> {
        val lines = board.trimIndent().lines()
        val grid: Grid = lines.map { it.toCharArray() }.toTypedArray()
        return with(Day09(lines)) { grid.fillings(group) }.map { it.joinToString("") }
    }

    // a filling is every dot of the group given a shape, so that all the tiles agree with each other.
    @Nested
    inner class Fillings {
        @Test
        fun `a 2x2 block of dots can only be one small loop`() {
            val board = """
                ..
                ..
            """
            // F7
            // LJ
            assertThat(fillings(board)).containsExactly("F7LJ")
        }

        @Test
        fun `a 2x4 block - the filling with two small loops is dropped`() {
            val board = """
                ....
                ....
            """
            // F--7  is kept,  F7F7  is not: it closes a small loop with dots left
            // L--J            LJLJ
            assertThat(fillings(board)).containsExactly("F--7L--J")
        }

        @Test
        fun `outside links alone do not settle it - the loop rule does`() {
            // the F7 on top and the LJ at the bottom point into the dots: four links from the outside
            val board = """
                F7
                ..
                ..
                LJ
            """
            // || over || is one loop. LJ over F7 would close up as two small loops, so it is dropped
            assertThat(fillings(board)).containsExactly("||||")
        }

        @Test
        fun `no filling when a dot is walled in`() {
            val board = """
                .#
                ##
            """
            assertThat(fillings(board)).isEmpty()
        }

        @Test
        fun `the 6x6 board after part 1 - only the solved board is left`() {
            val board = """
                F-7#F7
                L.....
                F..JF.
                L..7..
                F.....
                L-J#LJ
            """
            // the dots of the solved board in the puzzle text, row by row: 7|FJ| JLJ 7FL7 J|L7|
            assertThat(fillings(board)).containsExactly("7|FJ|JLJ7FL7J|L7|")
        }

        @Test
        fun `the 10x10 board after part 1 - two groups of dots`() {
            val board = """
                F7F-.....7
                |||F..|L..
                ..||FJL-..
                ...LJF-..J
                L..7#L..-7
                F..JF-.F7|
                |F7#L..|||
                |||F...JLJ
                ||||..---7
                LJLJL----J
            """
            // the small group on the left
            val b = listOf(Pos(0, 2), Pos(1, 2), Pos(0, 3), Pos(1, 3), Pos(2, 3), Pos(1, 4), Pos(2, 4), Pos(1, 5), Pos(2, 5))
            val a = dots(board) - b.toSet()
            assertThat(a).hasSize(23)
            // the other group is still dots, so a filling that closes a loop is dropped: one filling each
            assertThat(fillings(board, a)).hasSize(1)
            assertThat(fillings(board, b)).hasSize(1)
        }
    }

    @Nested
    inner class `Part 1` {
        @Test
        fun `09,1,test`() {
            report(test.testPart1)
        }

        // already complete: nothing to deduce, just the print times and the position factors
        @Test
        fun `09,1,test,tiny`() {
            partOneOf(
                "tiny", """
                F-7
                |#|
                L-J
                """.trimIndent(), 50104L
            )
        }

        // lots of dots with only one possible shape each, and some that can't be deduced (they cost nothing)
        @Test
        fun `09,1,test,6x6`() {
            partOneOf(
                "6x6", """
                ...#..
                ......
                F...F.
                L..7..
                ......
                ...#..
                """.trimIndent(), 290521L
            )
        }

        @Test
        fun `09,1,live,1`() {
            report(test.livePart1)
        }
    }

    @Nested
    inner class `Part 2` {
        // the 10x10 board: two groups of dots after part 1 (23 and 9), the puzzle text gives the resolved board
        @Test
        fun `09,2,test`() {
            report(test.testPart2)
        }

        // the 6x6 board: one group of 17 dots after part 1
        @Test
        fun `09,2,test,tiny`() {
            partTwoOf(
                "tiny", """
                F-7
                |#|
                L-J
                """.trimIndent(), 50104L
            )
        }

        @Test
        fun `09,2,test,6x6`() {
            partTwoOf(
                "6x6", """
                ...#..
                ......
                F...F.
                L..7..
                ......
                ...#..
                """.trimIndent(), 662985L
            )
        }

        @Test
        fun `09,2,live,1`() {
            report(test.livePart2)
        }
    }
}
