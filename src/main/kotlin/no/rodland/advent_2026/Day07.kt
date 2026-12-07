package no.rodland.advent_2026

import no.rodland.advent.Day
import no.rodland.advent.Pos
import kotlin.math.abs
import kotlin.math.roundToInt

// template generated: 07/12/2026
// Fredrik Rødland 2026

class Day07(val input: List<String>) : Day<String, String, Map<String, List<Instruction>>> {

    private val parsed = input.parse()

    override fun partOne(): String {
        val byName = parsed.mapValues { (_, instructions) -> instructions.last() }
        return byName.getValue("SHOVEL").pos(byName).let { "${it.x},${it.y}" }
    }

    // part 2: let Claude help me along the way. my idea: the duplicates are not conflicts, just more information.
    // Claude's idea: write all three instructions on the same form (terms()) and solve it as a linear system.
    // Claude explained the method step by step, and I wrote toTable, normalize and coordinates myself (with Claude reviewing).
    //
    // every line is an equation, and they are all true at the same time - a duplicate is just one more equation.
    // so: write them all in a table of numbers, solve the table, and read off X.
    override fun partTwo(): String {
        val instructions = parsed.values.flatten()
        val names = instructions.flatMap { listOf(it.name) + it.references() }.distinct()

        val table = toTable(instructions, names)
        val columnToRow = normalize(table, names.size)

        return coordinates("X", names, table, columnToRow).let{ "${it.x},${it.y}" }
    }

    // one row per equation, one column per point, and then two more columns for the number on the right side
    // (x and y have the same coefficients, so one table solves both)
    private fun toTable(instructions: List<Instruction>, names: List<String>): List<DoubleArray> {
        return instructions.map { instr ->
            val terms = instr.terms()
            val row = DoubleArray(names.size + 2)
            terms.coefficients.forEach { (name, coefficient) ->
                row[names.indexOf(name)] = coefficient.toDouble()
            }
            row[names.size] = terms.value.x.toDouble()
            row[names.size + 1] = terms.value.y.toDouble()
            row
        }
    }

    // for each column, find a row to "own" it, scale that row so the column has a 1 in it, and subtract
    // it from all other rows so they get a 0 in that column. an owning row then reads: point = number.
    // returns which row owns which column.
    private fun normalize(table: List<DoubleArray>, columns: Int): ColumnToRow {
        val owner = mutableMapOf<Int, Int>()
        val claimed = mutableSetOf<Int>()
        for (col in 0 until columns) {
            val unclaimed = table.indices.filter { it !in claimed }
            val best = unclaimed.maxByOrNull { abs(table[it][col]) } ?: break
            if (abs(table[best][col]) < 1e-9) continue   // nobody can own this column
            owner[col] = best
            claimed.add(best)
            val scale = table[best][col]
            table[best].indices.forEach { table[best][it] /= scale }

            for (row in table.indices) {
                if (row == best) continue
                val factor = table[row][col]
                if (factor == 0.0) continue
                table[row].indices.forEach { table[row][it] -= factor * table[best][it] }
            }

        }
        return owner
    }

    // find the row that owns the point and read the answer off it. but only if it is really pinned down:
    // the row must not mention any point that nothing owns, and the numbers must be whole.
    @Suppress("SameParameterValue")
    private fun coordinates(point: String, names: List<String>, table: List<DoubleArray>, columnToRow: ColumnToRow): Pos {
        names.indexOf(point).let { col ->
            val row = columnToRow[col] ?: error("no row owns $point")
            val rowData = table[row]
            val x = rowData[names.size]
            val y = rowData[names.size + 1]

            check(rowData[col] == 1.0) { "row $row does not own column $col" }
            check(names.indices.filter { it != col }.all { abs(rowData[it]) < 1e-9 }) { "hm - some values are non-zero in owned row: $row" }
            check(abs(x - x.roundToInt()) < 1e-6) { "$point is not pinned down (x): it is at $x,$y" }
            check(abs(y - y.roundToInt()) < 1e-6) { "$point is not pinned down (y): it is at $x,$y" }

            return Pos(x.roundToInt(),y.roundToInt())
        }
    }

    // NB: the live input defines some names more than once (with different definitions), so each name maps to a list
    // of all its definitions, in input order. most names have exactly one.
    override fun List<String>.parse(): Map<String, List<Instruction>> = groupBy(
        keySelector = { line -> line.substringBefore(" is ") },
        valueTransform = { line -> line.substringAfter(" is ").toInstruction(line.substringBefore(" is ")) }
    )

    private fun String.toInstruction(name: String): Instruction = when {
        // "at 123,456"
        startsWith("at ") -> Instruction.At(name, removePrefix("at ").toPos())
        // "between X and Y"
        startsWith("between ") -> removePrefix("between ").split(" and ").let { (a, b) -> Instruction.Between(name, a, b) }
        // "-2,+8 from X"
        else -> Instruction.Offset(name, from = substringAfter(" from "), delta = substringBefore(" from ").toPos())
    }

    // "+17,-161" -> Pos(17, -161)
    private fun String.toPos(): Pos = split(",").let { (x, y) -> Pos(x.toInt(), y.toInt()) }

    override val day = "07".toInt()
}

/** column number -> the number of the row that owns that column (the row that reads: point = number) */
private typealias ColumnToRow = Map<Int, Int>

/** sum(coefficient * point) = value - an equation over the points (the value is an x,y pair) */
data class Terms(val coefficients: Map<String, Int>, val value: Pos)

// 2 * a - b - b => {a: 2, b: -2}
private fun terms(value: Pos, vararg weights: Pair<String, Int>) =
    Terms(weights.groupBy({ it.first }, { it.second }).mapValues { (_, w) -> w.sum() }, value)

sealed class Instruction {
    // the point this instruction is about: the "X" in "X is at 123,456"
    abstract val name: String

    // the other names this instruction mentions
    fun references(): List<String> = when (this) {
        is At -> emptyList()
        is Offset -> listOf(from)
        is Between -> listOf(a, b)
    }

    abstract fun pos(map: Map<String, Instruction>): Pos

    abstract fun terms(): Terms

    /** X is at 123,456 */
    data class At(override val name: String, val pos: Pos) : Instruction() {
        override fun pos(map: Map<String, Instruction>): Pos = pos

        // name = pos
        override fun terms() = terms(pos, name to 1)
    }

    /** Y is -2,+8 from X */
    data class Offset(override val name: String, val from: String, val delta: Pos) : Instruction() {
        override fun pos(map: Map<String, Instruction>): Pos = map.getValue(from).pos(map) + delta

        // name = from + delta  =>  name - from = delta
        override fun terms() = terms(delta, name to 1, from to -1)
    }

    /** Z is between X and Y */
    data class Between(override val name: String, val a: String, val b: String) : Instruction() {
        override fun pos(map: Map<String, Instruction>): Pos =
            (map.getValue(a).pos(map) + map.getValue(b).pos(map)).let { Pos(it.x / 2, it.y / 2) }

        // name = (a + b) / 2  =>  2 * name - a - b = (0,0)
        override fun terms() = terms(Pos(0, 0), name to 2, a to -1, b to -1)
    }
}
