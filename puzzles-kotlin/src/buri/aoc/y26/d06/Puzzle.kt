package buri.aoc.y26.d06

import buri.aoc.common.*
import buri.aoc.common.position.Grid
import buri.aoc.common.position.Orientation
import buri.aoc.common.position.Point2D
import org.junit.Test
import kotlin.math.sqrt

/**
 * Entry point for a daily puzzle
 *
 * @author Brian Uri!
 */
class Puzzle : BasePuzzle() {
    @Test
    fun runPart1() {
        assertRun("6", 1)
        assertRun("1625", 0, true)
    }

    @Test
    fun runPart2() {
        assertRun("12,22", 1)
        assertRun("27,54", 0, true)
    }

    /**
     * Executes a part of the puzzle using the specified input file.
     */
    override fun run(part: Part, input: List<String>): String {
        val allWires = mutableMapOf<Int, MutableList<Int>>()
        for (line in input) {
            val numbers = line.extractInts(false)
            allWires.putIfAbsent(numbers[0], mutableListOf())
            allWires[numbers[0]]!!.addAll(numbers.drop(1))
            numbers.drop(1).forEach {
                allWires.putIfAbsent(it, mutableListOf())
                allWires[it]!!.add(numbers[0])
            }
        }
        if (part.isOne()) {
            while (allWires.size > 1) {
                allWires.removeOuterEdge()
            }
            return allWires.keys.first().toString()
        }

        // Build a grid by drawing edges from outside-to-center.
        val gridSize = sqrt(allWires.keys.size.toDouble()).toInt()
        val grid = Grid(gridSize, gridSize, 0)
        var nw = Point2D(0, 0)
        var prevStartId: Int? = null
        val currentWires = allWires.toMutableMap()
        while (true) {
            val edges = currentWires.getEdges(allWires, nw, prevStartId)
            prevStartId = edges.entries.first().value
            edges.forEach { grid[it.key] = it.value }
            if (currentWires.size == 1) {
                break
            }
            currentWires.removeOuterEdge()
            nw = Point2D(nw.x + 1, nw.y + 1)
        }

        // Initialize the values that change between the example and the real data.
        val isExample = input.size < 10
        val pos1 = if (isExample) {
            Point2D(11, 20)
        } else {
            Point2D(47, 30)
        }
        val pos2 = if (isExample) {
            Point2D(10, 22)
        } else {
            Point2D(29, 59)
        }
        val pos3 = if (isExample) {
            Point2D(12, 20)
        } else {
            Point2D(56, 35)
        }
        val target = if (isExample) {
            7
        } else {
            2026
        }
        val wantedSpots = listOf(pos1, pos2, pos3).sorted()

        // Store all the permutations of the grid (including flips).
        val grids = mutableListOf<Grid<Int>>()
        val gridH = grid.copy(Orientation.MIRROR_H)
        grids.addAll(
            listOf(
                grid,
                grid.copy(Orientation.CLOCKWISE_90),
                grid.copy(Orientation.CLOCKWISE_180),
                grid.copy(Orientation.CLOCKWISE_270),
                gridH,
                gridH.copy(Orientation.CLOCKWISE_90),
                gridH.copy(Orientation.CLOCKWISE_180),
                gridH.copy(Orientation.CLOCKWISE_270)
            )
        )

        for (testGrid in grids) {
            val testSpots = testGrid.filter { it in listOf(1, 2, 3) }.sorted()
            val offsets = mutableSetOf<Point2D<Int>>()
            for (i in testSpots.indices) {
                offsets.add(Point2D(testSpots[i].x - wantedSpots[i].x, testSpots[i].y - wantedSpots[i].y))
            }
            // Found a grid where the 3 points are exactly offset by the same amount.
            if (offsets.size == 1) {
                val targetSpot = testGrid.filter { it == target }.first()
                return (Point2D(targetSpot.x - offsets.first().x, targetSpot.y - offsets.first().y).toString())
            }
        }
        throw Exception("No grid permutations matched.")
    }

    fun MutableMap<Int, MutableList<Int>>.removeOuterEdge() {
        this.entries.removeIf { it.value.size == 2 || it.value.size == 3 }
        for (value in this.values) {
            value.removeIf { it !in this.keys }
        }
    }

    fun MutableMap<Int, MutableList<Int>>.getEdges(
        allWires: Map<Int, List<Int>>,
        start: Point2D<Int>,
        prevStartId: Int?
    ): Map<Point2D<Int>, Int> {
        if (this.size == 1) {
            return mapOf(start to this.keys.first())
        }

        // Find the corners. Start with an arbitrary one.
        val allCorners = this.filter { it.value.size == 2 }.keys.sorted()
        val nw = if (prevStartId == null) {
            allCorners.first()
        } else {
            val pathfinderPrev = Pathfinder<Int> { current ->
                allWires[current]!!
            }
            val cameFromPrev = pathfinderPrev.exploreFrom(prevStartId)
            val steps = allCorners.associateWith { cameFromPrev.countSteps(prevStartId, it) }
            steps.minBy { it.value }.key
        }

        val pathfinder = Pathfinder<Int> { current ->
            this[current]!!.filter { next -> this[next]!!.size != 4 }
        }
        val cameFromNW = pathfinder.exploreFrom(nw)
        val otherCorners = allCorners - nw
        val se = otherCorners.associateWith { cameFromNW.countSteps(nw, it) }.maxBy { it.value }.key
        val ne = (otherCorners - se).first()
        val sw = (otherCorners - se).last()
        val cameFromNE = pathfinder.exploreFrom(ne)
        val cameFromSE = pathfinder.exploreFrom(se)
        val cameFromSW = pathfinder.exploreFrom(sw)

        val pointsToIds = mutableMapOf<Point2D<Int>, Int>()
        val sideSize = cameFromNW.countSteps(nw, ne)

        // Trace the square.
        for ((i, step) in cameFromNW.getPath(nw, ne).withIndex()) {
            pointsToIds[Point2D(start.x + i, start.y)] = step
        }
        for ((i, step) in cameFromNE.getPath(ne, se).withIndex()) {
            pointsToIds[Point2D(start.x + sideSize, start.y + i)] = step
        }
        for ((i, step) in cameFromSE.getPath(se, sw).withIndex()) {
            pointsToIds[Point2D(start.x + sideSize - i, start.y + sideSize)] = step
        }
        for ((i, step) in cameFromSW.getPath(sw, nw).withIndex()) {
            pointsToIds[Point2D(start.x, start.y + sideSize - i)] = step
        }
        return pointsToIds
    }

    fun Map<Int, Int?>.getPath(start: Int, end: Int): List<Int> {
        if (start == end) {
            return emptyList()
        }
        val path = mutableListOf<Int>()
        var current: Int? = end
        while (current != null) {
            path.add(current)
            current = this[current]
            if (current == start) {
                path.add(current)
                return path.reversed()
            }
        }
        throw Exception("No path available.")
    }
}