package no.rodland.advent_2026

import no.rodland.advent.Day

// template generated: 11/12/2026
// Fredrik Rødland 2026

class Day11(val input: List<String>) : Day<Long, Long, List<AccInstruction>> {

    private val parsed = input.parse()

    override fun partOne(): Long {
        val fold = parsed.fold<AccInstruction, Long>(2026) { acc, instruction -> instruction.apply(acc) }
        return fold
    }

    override fun partTwo(): Long {
        return 0L
    }

    // "acc = acc + 48 if acc < 460", "acc = 1538 - acc"
    override fun List<String>.parse(): List<AccInstruction> = map { it.toInstruction() }

    private fun String.toInstruction(): AccInstruction {
        val operation = removePrefix("acc = ").substringBefore(" if ")
        val condition = substringAfter(" if ", "").takeIf { it.isNotEmpty() }?.toCondition()
        return if (operation.startsWith("acc + ")) {
            AccInstruction.Add(operation.removePrefix("acc + ").toLong(), condition)
        } else {
            AccInstruction.Sub(operation.removeSuffix(" - acc").toLong(), condition)
        }
    }

    // "acc < 460", "acc > -97382741377903"
    private fun String.toCondition(): AccCondition {
        val (_, comparison, limit) = split(" ")
        return when (comparison) {
            "<" -> AccCondition.Lt(limit.toLong())
            ">" -> AccCondition.Gt(limit.toLong())
            else -> error("unknown comparison: $comparison")
        }
    }

    override val day = "11".toInt()
}

/** the "if acc < 460" part of an instruction */
sealed class AccCondition {
    abstract fun holds(acc: Long): Boolean

    data class Lt(val limit: Long) : AccCondition() {
        override fun holds(acc: Long) = acc < limit
    }

    data class Gt(val limit: Long) : AccCondition() {
        override fun holds(acc: Long) = acc > limit
    }
}

/** one line of the input: an operation on acc, done only if the condition (when there is one) holds */
sealed class AccInstruction {
    abstract val condition: AccCondition?
    protected abstract fun operate(acc: Long): Long

    fun apply(acc: Long): Long = if (condition?.holds(acc) != false) operate(acc) else acc

    /** acc = acc + value */
    data class Add(val value: Long, override val condition: AccCondition? = null) : AccInstruction() {
        override fun operate(acc: Long) = acc + value
    }

    /** acc = value - acc */
    data class Sub(val value: Long, override val condition: AccCondition? = null) : AccInstruction() {
        override fun operate(acc: Long) = value - acc
    }
}
