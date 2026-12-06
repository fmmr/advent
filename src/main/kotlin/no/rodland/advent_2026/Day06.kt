package no.rodland.advent_2026

import no.rodland.advent.Day

// template generated: 06/12/2026
// Fredrik Rødland 2026

class Day06(val input: List<String>) : Day<Long, Long, Map<Int, Light>> {

    private val parsed = input.parse()

    override fun partOne(): Long {
        val corners = parsed.values.filter { it.connections.size == 2 }.associateBy { it.id }
        val edges = parsed.values.filter { it.connections.size == 3 }.associateBy { it.id }
        val middle = parsed.values.filter { it.connections.size == 4 }.associateBy { it.id }

        // pick a corner
        val start = corners.values.first()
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

        return rows[rows.size/2][rows.size/2].id.toLong()
    }

    // each light in the row has exactly one neighbour that is not placed yet (not in this row, nor in any row above):
    // the light right below it. so the next row is simply "the one new neighbour" of every light in this row.
    private fun nextRow(row: List<Light>, placed: Set<Int>): List<Light> =
        row.map { light -> parsed.getValue(light.connections.single { it !in placed }) }

    override fun partTwo(): Long {
        return 0L
    }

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

data class Light(val id: Int, val connections: Set<Int>)