package no.rodland.advent_2025

import cartesianPairs
import no.rodland.advent.Day
import no.rodland.advent.Pos
import kotlin.math.abs

// template generated: 09/12/2025
// Fredrik Rødland 2025

class Day09(val input: List<String>) : Day<Long, Long, Pair<List<Pos>, List<Pair<Pos, Pos>>>> {

    private val parsed = input.parse()

    override fun partOne(): Long {
        val greatest = parsed.second.maxBy { (p, q) -> area(p, q) }
        return area(greatest.first, greatest.second)
    }


    fun area(p: Pos, q: Pos): Long = (abs(q.x - p.x).toLong() + 1) * (abs(q.y - p.y).toLong() + 1)

    // part 2 was missing from 2025. looked at it again in 2026 and let Claude help me along the way - Claude wrote this one
    // (and changed parse() to keep the red tiles in input order).
    override fun partTwo(): Long {
        val (points, pairs) = parsed

        // step 2: compress the coordinates. every distinct x (and y) gets cell 2*i+1,
        // the even cells are the gaps between them (and the outer border), so thin gaps keep a cell of their own
        val xs = points.map { it.x }.distinct().sorted()
        val ys = points.map { it.y }.distinct().sorted()
        val cx = xs.withIndex().associate { (i, x) -> x to 2 * i + 1 }
        val cy = ys.withIndex().associate { (i, y) -> y to 2 * i + 1 }
        val w = 2 * xs.size + 1
        val h = 2 * ys.size + 1

        // step 3a: mark the loop itself (consecutive red tiles, the last one connects back to the first)
        val wall = Array(h) { BooleanArray(w) }
        points.zip(points.drop(1) + points.first()).forEach { (a, b) ->
            for (y in minOf(cy.getValue(a.y), cy.getValue(b.y))..maxOf(cy.getValue(a.y), cy.getValue(b.y))) {
                for (x in minOf(cx.getValue(a.x), cx.getValue(b.x))..maxOf(cx.getValue(a.x), cx.getValue(b.x))) {
                    wall[y][x] = true
                }
            }
        }

        // step 3b: flood fill from the corner (always outside). what is not reached is red or green
        val outside = Array(h) { BooleanArray(w) }
        val queue = ArrayDeque<Int>()
        outside[0][0] = true
        queue.add(0)
        while (queue.isNotEmpty()) {
            val cell = queue.removeFirst()
            val y = cell / w
            val x = cell % w
            for ((ny, nx) in listOf(y - 1 to x, y + 1 to x, y to x - 1, y to x + 1)) {
                if (ny in 0 until h && nx in 0 until w && !wall[ny][nx] && !outside[ny][nx]) {
                    outside[ny][nx] = true
                    queue.add(ny * w + nx)
                }
            }
        }

        // step 4a: prefix sums of "not red/green", so a whole rectangle can be checked in one go
        val bad = Array(h + 1) { IntArray(w + 1) }
        for (y in 0 until h) {
            for (x in 0 until w) {
                bad[y + 1][x + 1] = bad[y][x + 1] + bad[y + 1][x] - bad[y][x] + (if (outside[y][x]) 1 else 0)
            }
        }

        fun onlyRedAndGreen(p: Pos, q: Pos): Boolean {
            val x1 = minOf(cx.getValue(p.x), cx.getValue(q.x))
            val x2 = maxOf(cx.getValue(p.x), cx.getValue(q.x))
            val y1 = minOf(cy.getValue(p.y), cy.getValue(q.y))
            val y2 = maxOf(cy.getValue(p.y), cy.getValue(q.y))
            return bad[y2 + 1][x2 + 1] - bad[y1][x2 + 1] - bad[y2 + 1][x1] + bad[y1][x1] == 0
        }

        // step 4b: biggest first - the first rectangle that only has red/green tiles is the answer
        val best = pairs.sortedByDescending { (p, q) -> area(p, q) }.first { (p, q) -> onlyRedAndGreen(p, q) }
        return area(best.first, best.second)
    }

    // step 1: keep the red tiles in input order (they are the loop), and all pairs of them as rectangle corners
    override fun List<String>.parse(): Pair<List<Pos>, List<Pair<Pos, Pos>>> {
        val points = map { line ->
            line.split(",").map { it.toInt() }.let { (x, y) -> Pos(x, y) }
        }
        return points to points.cartesianPairs()
    }

    override val day = "09".toInt()
}
