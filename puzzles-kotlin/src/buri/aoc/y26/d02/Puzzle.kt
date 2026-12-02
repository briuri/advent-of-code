package buri.aoc.y26.d02

import buri.aoc.common.BasePuzzle
import buri.aoc.common.Part
import org.junit.Test
import kotlin.math.max

/**
 * Entry point for a daily puzzle
 *
 * @author Brian Uri!
 */
class Puzzle : BasePuzzle() {
    @Test
    fun runPart1() {
        assertRun(16, 1)
        assertRun(3315, 0, true)
    }

    @Test
    fun runPart2() {
        assertRun(32, 2)
        assertRun(5407, 0, true)
    }

    val waypoints = "roygbv"
    
    /**
     * Executes a part of the puzzle using the specified input file.
     */
    override fun run(part: Part, input: List<String>): Number {
        if (part.isOne()) {
            return getDistance(input[0].toList())
        }

        // Part 2
        var maxD = Int.MIN_VALUE
        val stepCounts = waypoints.associateWith { 0 }.toMutableMap()
        for (step in input[0]) {
            stepCounts[step] = stepCounts[step]!! + 1
        }
        for (path in generatePermutations(waypoints.toList())) {
            maxD = max(maxD, getDistance(path, stepCounts))
        }
        return maxD
    }

    fun getDistance(path: List<Char>, stepCounts: Map<Char, Int>? = null): Int {
        var distance = 0
        var current = 0
        for (step in path) {
            val repeats = if (stepCounts == null) {
                1
            } else {
                stepCounts[step]!!
            }
            repeat(repeats) {
                val next = waypoints.indexOf(step)
                distance += if (next <= current) {
                    (waypoints.length - current) + next
                } else {
                    (next - current)
                }
                current = next
            }
        }
        return distance
    }
}