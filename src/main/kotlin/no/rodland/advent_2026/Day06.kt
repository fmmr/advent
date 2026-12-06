package no.rodland.advent_2026

import no.rodland.advent.Day
import no.rodland.advent.Pos

// template generated: 06/12/2026
// Fredrik Rødland 2026

class Day06(val input: List<String>) : Day<Long, String, Map<Int, Light>> {

    private val parsed = input.parse()

    override fun partOne(): Long {
        val rows = grid()
        return rows[rows.size / 2][rows.size / 2].id.toLong()
    }

    override fun partTwo(): String {
        val rows = grid()
        val position = rows.flatMapIndexed { y, row -> row.mapIndexed { x, light -> light.id to Pos(x, y) } }.toMap()
        val first = position[1]!!
        val second = position[2]!!
        val third = position[3]!!
        val twentyTwentySix = position[2026]!!

        val points = listOf(first, second, third)
        //The light with ID 1 goes at coordinates 47,30.
        //The light with ID 2 goes at coordinates 29,59.
        //The light with ID 3 goes at coordinates 56,35.
        val check = listOf(Pos(47, 30), Pos(29, 59), Pos(56, 35))

        val result = listOf(
            { p: Pos -> p },
            { p: Pos -> p.rotateRight(1) },
            { p: Pos -> p.rotateRight(2) },
            { p: Pos -> p.rotateRight(3) },
            { p: Pos -> p.flip() },
            { p: Pos -> p.flip().rotateRight(1) },
            { p: Pos -> p.flip().rotateRight(2) },
            { p: Pos -> p.flip().rotateRight(3) }
        ).firstNotNullOfOrNull { function ->
            checkOrientation(points, check, twentyTwentySix, function)
        } ?: error("no orientation worked")
        return "${result.x},${result.y}"
    }

    // if this orientation moves all three lights onto their required coordinates by the same shift, return where
    // light 2026 ends up (oriented and shifted). otherwise null.
    private fun checkOrientation(
        points: List<Pos>,
        check: List<Pos>,
        twentyTwentySix: Pos,
        function: (Pos) -> Pos
    ): Pos? {
        // how far is each light from where it should be, once oriented? (required - oriented)
        val offsets = points.zip(check) { point, required -> required - function(point) }
        return if (offsets.distinct().size == 1) function(twentyTwentySix) + offsets.first() else null
    }


    private fun grid(): List<List<Light>> {
        // pick a corner
        val start = parsed.values.first { it.connections.size == 2 }
        // pick a direction
        val firstRow = mutableListOf(start)
        while (firstRow.size == 1 || firstRow.last().connections.size == 3) {
            val neighbors = firstRow.last().connections.map { parsed[it]!! }
            firstRow.add(neighbors.filter { it.connections.size < 4 }.first { it !in firstRow })
        }

        // the grid is square: as many rows as the first row is long
        val rows = mutableListOf<List<Light>>(firstRow)
        while (rows.size < firstRow.size) {
            val placed = rows.flatten().map { it.id }.toSet()
            rows.add(nextRow(rows.last(), placed))
        }
        return rows
    }

    // each light in the row has exactly one neighbour that is not placed yet (not in this row, nor in any row above):
    // the light right below it. so the next row is simply "the one new neighbour" of every light in this row.
    private fun nextRow(row: List<Light>, placed: Set<Int>): List<Light> =
        row.map { light -> parsed.getValue(light.connections.single { it !in placed }) }


    override fun List<String>.parse(): Map<Int, Light> {
        // "5-7,6,2" -> (5,7) (7,5) (5,6) (6,5) (5,2) (2,5): every wire both ways, so lights that only
        // appear on the right-hand side of a line get their connections too
        return flatMap { line ->
            val id = line.substringBefore("-").toInt()
            line.substringAfter("-").split(",").map { it.toInt() }.flatMap { other -> listOf(id to other, other to id) }
        }
            .groupBy({ (from, _) -> from }, { (_, to) -> to })
            .mapValues { (id, connections) -> Light(id, connections.toSet()) }
    }

    override val day = "06".toInt()
}

private fun Pos.flip() = Pos(-x, y)

data class Light(val id: Int, val connections: Set<Int>)