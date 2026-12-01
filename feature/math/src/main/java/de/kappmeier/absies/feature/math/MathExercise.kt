package de.kappmeier.absies.feature.math

import de.kappmeier.absies.core.exercise.model.Exercise

/**
 * The arithmetic operations the app can generate. MULTIPLICATION is
 * implemented but not enabled in the first drop.
 */
enum class Operation {
    ADDITION,
    SUBTRACTION,
    MULTIPLICATION,
}

/**
 * A column arithmetic task. [result] is derived from the operands, so an
 * exercise can never disagree with its own answer.
 */
data class MathExercise(val operation: Operation, val operands: List<Int>) : Exercise {

    val result: Int = when (operation) {
        Operation.ADDITION -> operands.sum()
        Operation.SUBTRACTION -> operands.first() - operands.drop(1).sum()
        Operation.MULTIPLICATION -> operands.fold(1) { acc, operand -> acc * operand }
    }
}
