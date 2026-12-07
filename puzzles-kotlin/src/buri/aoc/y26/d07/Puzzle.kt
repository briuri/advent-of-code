package buri.aoc.y26.d07

import buri.aoc.common.BasePuzzle
import buri.aoc.common.Part
import buri.aoc.common.extractInts
import com.microsoft.z3.Context
import com.microsoft.z3.RealExpr
import com.microsoft.z3.Status
import org.junit.Test

/**
 * Entry point for a daily puzzle
 *
 * @author Brian Uri!
 */
class Puzzle : BasePuzzle() {
    @Test
    fun runPart1() {
        assertRun("10185,13797", 1)
        assertRun("10473,16877", 0, true)
    }

    @Test
    fun runPart2() {
        assertRun("12939,11091", 0, true)
    }

    /**
     * Executes a part of the puzzle using the specified input file.
     */
    override fun run(part: Part, input: List<String>): String {
        val target = if (part.isOne()) {
            "SHOVEL"
        } else {
            "X"
        }
        with(Context()) {
            val solver = mkSolver()
            val cache = mutableMapOf<String, Pair<RealExpr, RealExpr>>()

            fun getCached(name: String): Pair<RealExpr, RealExpr> {
                cache.putIfAbsent(name, mkRealConst("${name}_x") to mkRealConst("${name}_y"))
                return cache[name]!!
            }

            for (line in input) {
                val a = line.split(" ").first()
                if (line.contains("is at")) {
                    val numbers = line.extractInts()
                    val (ax, ay) = getCached(a)
                    // DIrect set of a's position.
                    solver.add(mkEq(ax, mkInt(numbers[0])))
                    solver.add(mkEq(ay, mkInt(numbers[1])))
                } else if (line.contains("from")) {
                    val numbers = line.extractInts()
                    val b = line.split(" ").last()
                    val (ax, ay) = getCached(a)
                    val (bx, by) = getCached(b)
                    // Set a's position based on offset from b.
                    solver.add(mkEq(ax, mkAdd(bx, mkInt(numbers[0]))))
                    solver.add(mkEq(ay, mkAdd(by, mkInt(numbers[1]))))
                } else {
                    val pair = line.split("between ")[1].split(" and ")
                    val b = pair.first()
                    val c = pair.last()
                    val (ax, ay) = getCached(a)
                    val (bx, by) = getCached(b)
                    val (cx, cy) = getCached(c)
                    // Set a's position halfway between b and c.
                    val two = mkInt(2)
                    solver.add(mkEq(mkMul(ax, two), mkAdd(bx, cx)))
                    solver.add(mkEq(mkMul(ay, two), mkAdd(by, cy)))
                }
            }
            if (solver.check() == Status.SATISFIABLE) {
                val (targetX, targetY) = getCached(target)
                val x = solver.model.evaluate(targetX, false).toString()
                val y = solver.model.evaluate(targetY, false).toString()
                return "$x,$y"
            }
        }
        throw Exception("Could not solve for result.")
    }
}