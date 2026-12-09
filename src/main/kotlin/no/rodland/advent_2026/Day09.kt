package no.rodland.advent_2026

import no.rodland.advent.Day
import no.rodland.advent_2025.Grid

// template generated: 09/12/2026
// Fredrik Rødland 2026

// microseconds to print a tile, before it is multiplied by the position factor of the tile
private val PRINT_TIME = mapOf(
    '|' to 2L,
    '-' to 3L,
    'F' to 5L,
    '7' to 7L,
    'L' to 11L,
    'J' to 13L,
)

// position factor of a tile = START_FACTOR + (tiles from the top edge) * ROW_FACTOR + (tiles from the left edge) * COLUMN_FACTOR
private const val START_FACTOR = 1L
private const val ROW_FACTOR = 1L
private const val COLUMN_FACTOR = 1000L

class Day09(val input: List<String>) : Day<Long, Long, Grid> {

    private val grid = input.parse()

    override fun partOne(): Long {
        return 0L
    }

    override fun partTwo(): Long {
        return 0L
    }

    override fun List<String>.parse(): Grid {
        return map { row -> row.toCharArray() }.toTypedArray()
    }

    override val day = "09".toInt()
}
