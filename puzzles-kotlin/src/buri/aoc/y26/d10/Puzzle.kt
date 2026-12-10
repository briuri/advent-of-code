package buri.aoc.y26.d10

import buri.aoc.common.BasePuzzle
import buri.aoc.common.Part
import buri.aoc.common.Pathfinder
import buri.aoc.common.countSteps
import buri.aoc.common.position.Direction
import buri.aoc.common.position.Direction.*
import buri.aoc.common.position.Grid
import buri.aoc.common.position.Point2D
import org.junit.Test
import java.util.*
import kotlin.math.min

/**
 * Entry point for a daily puzzle
 *
 * @author Brian Uri!
 */
class Puzzle : BasePuzzle() {
    @Test
    fun runPart1() {
        assertRun(48384, 1)
        assertRun(34741923840, 0, true)
    }

    @Test
    fun runPart2() {
        assertRun(11424, 1)
        assertRun(801472512, 0, true)
    }

    /**
     * Executes a part of the puzzle using the specified input file.
     */
    override fun run(part: Part, input: List<String>): Number {
        val mazes = mutableSetOf<Maze>()
        var lines = input
        var separator = lines.indexOf("")
        while (true) {
            val subset = lines.subList(0, separator)
            mazes.add(Maze(subset))
            lines = lines.drop(subset.size + 1)
            separator = lines.indexOf("")
            if (separator == -1) {
                separator = lines.size
            }
            if (lines.isEmpty()) {
                break
            }
        }

        var product = 1L
        if (part.isOne()) {
            for (maze in mazes) {
                product *= maze.robotStarts.sumOf { maze.distances[it]!! }
            }
        } else {
            for (maze in mazes) {
                var bestEnd = Long.MAX_VALUE
                val bestStepsSoFar = mutableMapOf<String, Int>()
                val frontier = PriorityQueue<State>(compareBy { it.score })
                frontier.add(State(maze.robotStarts, 0, SOUTH, maze.getFurthest(maze.robotStarts)))
                while (frontier.isNotEmpty()) {
                    val current = frontier.poll()
                    // Been here before but earlier.
                    if (current.key in bestStepsSoFar.keys && bestStepsSoFar[current.key]!! <= current.stepsSoFar) {
                        continue
                    }
                    bestStepsSoFar[current.key] = current.stepsSoFar
                    // Reached the end.
                    if (maze.positionsOverlap(current.robots, maze.shelters)) {
                        bestEnd = min(bestEnd, current.stepsSoFar.toLong())
                        break
                    }
                    // Set up next moves.
                    for (nextDirection in Direction.entries) {
                        val nextRobots = maze.getNextMoves(current.robots, nextDirection)
                        val nextSteps = current.stepsSoFar + 1
                        val nextScore = current.stepsSoFar + maze.getFurthest(nextRobots)
                        if (!maze.positionsOverlap(current.robots, nextRobots)) {
                            frontier.add(State(nextRobots, nextSteps, nextDirection, nextScore))
                        }
                    }
                }
                product *= bestEnd
            }
        }
        return product
    }
}

class Maze(input: List<String>) {
    val grid = Grid.fromCharInput(input)
    val robotStarts = grid.filter { it == '@' }
    val shelters = grid.filter { it == 'S' }
    val pathfinder = Pathfinder<Point2D<Int>> { current ->
        grid.getNeighbors(current).filter { grid[it] != '#' }
    }
    val distances = mutableMapOf<Point2D<Int>, Int>()

    init {
        for (shelter in shelters) {
            val cameFrom = pathfinder.exploreFrom(shelter)
            for (position in cameFrom.keys) {
                distances[position] = cameFrom.countSteps(shelter, position)
            }
        }
    }

    fun getFurthest(robots: List<Point2D<Int>>): Int {
        return robots.maxOf { distances[it]!! }
    }

    fun getNextMoves(robots: List<Point2D<Int>>, direction: Direction): List<Point2D<Int>> {
        val nextRobots = mutableListOf<Point2D<Int>>()
        for (robot in robots) {
            val nextPos = when (direction) {
                NORTH -> robot.copy(y = robot.y - 1)
                EAST -> robot.copy(x = robot.x + 1)
                SOUTH -> robot.copy(y = robot.y + 1)
                WEST -> robot.copy(x = robot.x - 1)
            }
            if (grid.isInBounds(nextPos) && grid[nextPos] != '#') {
                nextRobots.add(nextPos)
            } else {
                nextRobots.add(robot)
            }
        }
        return nextRobots
    }

    fun positionsOverlap(robots: List<Point2D<Int>>, positions: List<Point2D<Int>>): Boolean {
        return robots.intersect(positions.toSet()).size == robots.size
    }
}

class State(rawRobots: List<Point2D<Int>>, val stepsSoFar: Int, val direction: Direction, val score: Int) {
    val robots = rawRobots.sorted()
    val key = "$robots$direction"
    override fun toString() = "[$robots dir=$direction steps=$stepsSoFar]"
}