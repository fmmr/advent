package no.rodland.advent_2025

import com.microsoft.z3.Context
import com.microsoft.z3.Status
import combinations
import no.rodland.advent.Day

// template generated: 10/12/2025
// Fredrik Rødland 2025

class Day10(val input: List<String>) : Day<Long, Long, List<Machine>> {

    private val machines = input.parse()

    override fun partOne(): Long {
        return machines.sumOf { machine -> machine.validCombos.minOf { it.size } }.toLong()
    }


    // part 2 was missing from 2025. looked at it again in 2026 and let Claude help me along the way - Claude wrote this one (with Z3).
    override fun partTwo(): Long = Context().use { ctx -> machines.sumOf { fewestPresses(ctx, it) } }

    // an integer linear program: how many times is each button pressed, so that every counter hits its target?
    private fun fewestPresses(ctx: Context, machine: Machine): Long {
        val opt = ctx.mkOptimize()

        // step 1: one variable per button = number of presses, never negative
        val presses = machine.buttons.indices.map { ctx.mkIntConst("button$it") }
        presses.forEach { opt.Add(ctx.mkGe(it, ctx.mkInt(0))) }

        // step 2: one equation per counter - the presses of every button touching it must add up to the target
        machine.joltages.forEachIndexed { counter, target ->
            val touching = presses.filterIndexed { j, _ -> counter in machine.counters(machine.buttons[j]) }
            opt.Add(ctx.mkEq(ctx.mkAdd(ctx.mkInt(0), *touching.toTypedArray()), ctx.mkInt(target)))
        }

        // step 3: of all the ways to do that, take the one with the fewest presses in total
        val handle = opt.MkMinimize(ctx.mkAdd(ctx.mkInt(0), *presses.toTypedArray()))
        check(opt.Check() == Status.SATISFIABLE) { "no way to reach the joltages of $machine" }
        return handle.value.toString().toLong()
    }

    override fun List<String>.parse(): List<Machine> {
        return map { line ->
            // [..#.] (0,1,2) (0) (0,2) (1,3) (0,3) {41,34,21,24}
            // [..#.]
            val goal = line.substringBefore("]").substringAfter("[").reversed().map {
                when (it) {
                    '#' -> 1
                    else -> 0
                }
            }.joinToString("").toInt(2)
            //(0,1,2) (0) (0,2) (1,3) (0,3)
            val buttons = line.substringAfter("] ").substringBefore(" {").split(" ").map { group ->
                group.replace("[() ]".toRegex(), "").split(",").map { it.toInt() }.map { 1 shl it }.fold(0) { acc, i -> acc or i }
            }
            // {41,34,21,24}
            val joltages = line.substringAfter(" {").substringBefore("}").split(",").map { it.toInt() }
            Machine(goal,  buttons, joltages)
        }
    }

    override val day = "10".toInt()
}

data class Machine(val goal: Int,  val buttons: List<Int>, val joltages: List<Int>) {
    val combos = buttons.combinations()
    val validCombos = combos.filter { valid(it) }
    fun valid(combo: List<Int>) = combo.fold(0) { acc, x -> acc xor x } == goal

    // part 2: the buttons are bitmasks (bit i = counter i) - which counters does this button touch?
    fun counters(button: Int): List<Int> = joltages.indices.filter { (button shr it) and 1 == 1 }
}