package buri.aoc.y26.d08

import buri.aoc.common.BasePuzzle
import buri.aoc.common.Part
import buri.aoc.common.extractLongs
import org.junit.Test
import kotlin.math.round
import kotlin.math.sqrt

/**
 * Entry point for a daily puzzle
 *
 * @author Brian Uri!
 */
class Puzzle : BasePuzzle() {
    @Test
    fun runPart1() {
        assertRun("dceacbed", 1)
        assertRun("vtrkcgftvskcvtrk", 0, true)
    }

    @Test
    fun runPart2() {
        assertRun("edebcaac", 1)
        assertRun("trcksvgfttvcksvg", 0, true)
    }

    /**
     * Executes a part of the puzzle using the specified input file.
     */
    override fun run(part: Part, input: List<String>): String {
        val seed = input[0].split(" ").last()
        var start = input[1].extractLongs().first()
        if (part.isTwo()) {
            start += 100_000_000_000_000
        }
        val length = input[2].extractLongs().first()

        val password = mutableListOf<Char>()
        for (i in start..<start + length) {
            password.add(charAt(seed, i))
        }
        return password.joinToString("")
    }

    fun charAt(seed: String, realIndex: Long): Char {
        var reducedIndex = realIndex
        // 01234 5 67 890
        // 01234 0 21 432
        // 1=+1, 2=+1+2, 3=+1+2+3, 4=+1+2+3+4
        // Inverse Triangular Formula with approximation for large numbers 
        // (simplify sqrt(8*tri + 1) to 2*round(sqrt(2* tri))
        while (reducedIndex > seed.length) {
            val tri = reducedIndex - seed.length
            val n = round(sqrt(tri * 2.0)).toLong()
            reducedIndex = n + ((n * (n + 1)) / 2) - tri
        }
        return seed[reducedIndex.toInt() - 1]
    }
}