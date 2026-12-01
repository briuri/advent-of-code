package buri.aoc.y26.d01

import buri.aoc.common.BasePuzzle
import buri.aoc.common.Part
import org.junit.Test

/**
 * Entry point for a daily puzzle
 *
 * @author Brian Uri!
 */
class Puzzle : BasePuzzle() {
    @Test
    fun runPart1() {
        assertRun(186276, 1)
        assertRun(71020800, 0, true)
    }

    @Test
    fun runPart2() {
        assertRun(193050, 1)
        assertRun(31507434, 0, true)
    }

    /**
     * Executes a part of the puzzle using the specified input file.
     */
    override fun run(part: Part, input: List<String>): Number {
        val numbers = input.map { it.toInt() }
        val map = mutableMapOf<Int, Int>()
        for (num in numbers) {
            map.putIfAbsent(num, 0)
            map[num] = map[num]!! + 1
        }
        if (part.isOne()) {
            val sorted = map.entries.sortedByDescending { it.value }
            return (sorted[0].key * sorted[1].key * sorted[2].key)
        }
        val sorted = map.entries.sortedBy { it.value }
        return (sorted[0].key * sorted[1].key * sorted[2].key)
    }
}