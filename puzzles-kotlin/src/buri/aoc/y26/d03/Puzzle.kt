package buri.aoc.y26.d03

import buri.aoc.common.BasePuzzle
import buri.aoc.common.Part
import buri.aoc.common.position.Grid
import buri.aoc.common.position.Point2D
import org.junit.Test
import kotlin.math.min

/**
 * Entry point for a daily puzzle
 *
 * @author Brian Uri!
 */
class Puzzle : BasePuzzle() {
    @Test
    fun runPart1() {
        assertRun(5, 1)
        assertRun(30, 2)
        assertRun(392, 0, true)
    }

    @Test
    fun runPart2() {
        assertRun(5, 3)
        assertRun(196, 4)
        assertRun(1976, 0, true)
    }

    /**
     * Executes a part of the puzzle using the specified input file.
     */
    override fun run(part: Part, input: List<String>): Number {
        val grid = Grid.fromCharInput(input)
        val squares = mutableSetOf<List<Point2D<Int>>>()
        for (y in grid.yRange.first..<grid.yRange.last) {
            for (x in grid.xRange.first..<grid.xRange.last) {
                val maxSquareWidth = min(grid.yRange.last - y, grid.xRange.last - x)
                for (squareWidth in 1..maxSquareWidth) {
                    val numRotations = if (part.isOne()) {
                        0
                    } else {
                        squareWidth
                    }
                    for (rotation in 0..numRotations) {
                        val testSquare = listOf(
                            Point2D(x + rotation, y),
                            Point2D(x + squareWidth, y + rotation),
                            Point2D(x + squareWidth - rotation, y + squareWidth),
                            Point2D(x, y + squareWidth - rotation)
                        )
                        if (testSquare.all { grid[it] == '#' }) {
                            squares.add(testSquare.sorted())
                        }
                    }
                }
            }
        }
        return squares.size
    }
}