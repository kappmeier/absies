package de.kappmeier.absies.feature.math

import de.kappmeier.absies.core.exercise.model.Worksheet
import kotlin.math.pow
import kotlin.random.Random

/**
 * Generates random column arithmetic exercises. The first drop only produces
 * addition and subtraction; multiplication is implemented but off by default.
 *
 * @param digitRange how many digits the operands have
 * @param maxResult upper bound for multiplication results
 * @param operations the operations to draw from
 * @param random random source, injectable so tests are deterministic
 */
class MathExerciseGenerator(
    private val digitRange: IntRange = 2..3,
    private val maxResult: Int = 9999,
    private val operations: List<Operation> = listOf(Operation.ADDITION, Operation.SUBTRACTION),
    private val random: Random = Random.Default,
) {

    /**
     * Draws one exercise. For subtraction the second operand is at most the
     * first, so the result never goes negative. For multiplication the second
     * operand is capped so the result stays within [maxResult].
     */
    fun nextExercise(): MathExercise {
        val operation = operations.random(random)
        val digits = random.nextInt(digitRange.first, digitRange.last + 1)
        val min = 10.0.pow(digits - 1).toInt()
        val max = 10.0.pow(digits).toInt() - 1
        val first = random.nextInt(min, max + 1)
        return when (operation) {
            Operation.ADDITION -> MathExercise(operation, listOf(first, random.nextInt(min, max + 1)))
            Operation.SUBTRACTION -> MathExercise(operation, listOf(first, random.nextInt(min, first + 1)))
            Operation.MULTIPLICATION -> {
                val second = random.nextInt(1, maxOf(1, maxResult / first) + 1)
                MathExercise(operation, listOf(first, second))
            }
        }
    }

    /**
     * Builds a worksheet with [count] exercises.
     */
    fun worksheet(count: Int): Worksheet = Worksheet(List(count) { nextExercise() })
}
