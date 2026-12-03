package no.rodland.advent_2026

import no.rodland.advent.Day
import no.rodland.advent.Pos
import no.rodland.advent_2025.Grid

// template generated: 03/12/2026
// Fredrik Rødland 2026

class Day03(val input: List<String>) : Day<Long, Long, Grid> {

    private val grid = input.parse()

    override fun partOne(): Long {
        return squares(this@Day03.grid)
    }

    override fun partTwo(): Long {
        val trees = grid.flatMapIndexed { y, chars -> chars.mapIndexed { x, ch -> if (ch == '#') Pos(x, y) else null } }.filterNotNull()
        val count = trees.sumOf { a ->
            trees.count { b -> a != b && isSquare(a, b) }
        }
        return count / 4L
    }

    // a -> b is one edge. the other two corners are b and a moved by perp(b - a) = (-dy, dx)
    private fun isSquare(a: Pos, b: Pos): Boolean {
        val dx = b.x - a.x
        val dy = b.y - a.y
        return grid.isTree(b.x - dy, b.y + dx) && grid.isTree(a.x - dy, a.y + dx)
    }

    private fun Grid.isTree(x: Int, y: Int): Boolean = y in indices && x in this[y].indices && this[y][x] == '#'


    private fun squares(arrays: Grid): Long = arrays.mapIndexed { row, line ->
        line.mapIndexed { x, c ->
            val pos = Pos(x, row)
            if (c == '#') {
                val restOfRow = line.drop(x + 1)
                restOfRow.mapIndexed { index, ch ->
                    if (ch == '#') {
                        val nextPos = Pos(x + index + 1, row)
                        if (arrays.isSquare(pos, nextPos.x - pos.x)) {
                            1
                        } else 0
                    } else 0
                }.sum()
            } else 0
        }.sum()
    }.sum().toLong()


    fun Grid.isSquare(pos: Pos, length: Int): Boolean {
        if (pos.x + length >= this[0].size || pos.y + length >= this.size) return false
        return this[pos.y + length][pos.x] == '#' && this[pos.y + length][pos.x + length] == '#'
    }


    override fun List<String>.parse(): Grid {
        return map { row -> row.toCharArray() }.toTypedArray()
    }

    override val day = "03".toInt()
}

