package no.rodland.advent_2025

import no.rodland.advent.Day
import no.rodland.advent.Pos

// template generated: 11/12/2025
// Fredrik Rødland 2025

class Day12(val input: List<String>) : Day<Long, Long, Day12Setup> {

    private val parsed = input.parse()

    override fun partOne(): Long {
        val (boxes, regions) = parsed
        val map = regions.map { region ->
            canPlace(region, boxes)
        }.groupBy { it }

        if (Placement.MAYBE !in map) return map[Placement.POSSIBLE]!!.size.toLong()
        return 2
    }

    enum class  Placement{POSSIBLE, IMPOSSIBLE, MAYBE}

    private fun canPlace(region: Region, boxes: List<Box>): Placement {
        val minRequired = region.boxes.mapIndexed { index, num ->
            num * boxes[index].cellCount
        }.sum()
        if (region.area < minRequired) return Placement.IMPOSSIBLE

        if (region.fitBoxes >= region.sumBoxes) return Placement.POSSIBLE



        // here comes the real test

        return Placement.MAYBE
    }

    override fun partTwo(): Long {
        return 2
    }

    override fun List<String>.parse(): Day12Setup {
        val split = this.joinToString("\n").split("\n\n")
        val boxes = split.dropLast(1).map { Box(it) }
        val regions = split.last().split("\n").map { Region(it) }

        return Day12Setup(boxes, regions)
    }

    override val day = "12".toInt()
}

data class Day12Setup(val boxes: List<Box>, val regions: List<Region>)

data class Box(val id: Int, val pos: Set<Pos>) {
    // "0:\n###\n##.\n.##" -> id 0, and the position of every '#' (first row after the header is y = 0)
    constructor(str: String) : this(
        str.substringBefore(":").toInt(),
        str.lines().drop(1).flatMapIndexed { y, row ->
            row.mapIndexedNotNull { x, c -> if (c == '#') Pos(x, y) else null }
        }.toSet()
    )

    val cellCount = pos.size

    val orientations: Set<Set<Pos>> by lazy {
        val flipped = pos.map { Pos(-it.x, it.y) }.toSet()
        listOf(pos, flipped).flatMap { base ->
            (0..3).map { turns -> base.map { it.rotateRight(turns) }.toSet() }
        }.map { it.normalized() }.toSet()
    }

    private fun Set<Pos>.normalized(): Set<Pos> {
        val minX = minOf { it.x }
        val minY = minOf { it.y }
        return map { Pos(it.x - minX, it.y - minY) }.toSet()
    }

}

data class Region(val width: Int, val length: Int, val boxes: List<Int>) {
    // "12x5: 1 0 1 0 2 2" -> width 12, length 5, boxes [1, 0, 1, 0, 2, 2] (index = box id)
    constructor(str: String) : this(
        str.substringBefore("x").toInt(),
        str.substringAfter("x").substringBefore(":").toInt(),
        str.substringAfter(": ").split(" ").map { it.toInt() }
    )

    val area: Int by lazy { width * length }
    val fitBoxes: Int by lazy { (width / 3) * (length / 3)  }
    val sumBoxes: Int by lazy { boxes.sum() }
}

