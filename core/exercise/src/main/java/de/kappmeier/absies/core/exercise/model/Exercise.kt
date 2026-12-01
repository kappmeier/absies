package de.kappmeier.absies.core.exercise.model

/**
 * One task on a worksheet. Each subject provides its own implementation,
 * e.g. [de.kappmeier.absies.feature.math.MathExercise] for column arithmetic.
 */
interface Exercise

/**
 * An ordered list of exercises the child works through one after another.
 */
data class Worksheet(val exercises: List<Exercise>)

/**
 * A set of worksheets, for example all worksheets of a school book.
 * Only generated in memory for now; file based collections come later.
 */
data class Collection(val worksheets: List<Worksheet>)

/**
 * What a cell in the exercise grid is for: a printed operand digit, a helper
 * cell for carries, or a result field the child writes into.
 */
enum class CellRole {
    OPERAND_DIGIT,
    HELPER,
    RESULT_FIELD,
}

/**
 * Identifies a cell. Unique within one exercise so that ink stored per cell
 * never bleeds from one exercise into the next.
 */
@JvmInline
value class CellId(val value: String)

/**
 * One cell of the exercise grid, in logical coordinates (see
 * ExerciseViewModel.LOGICAL_WIDTH/HEIGHT). [label] carries the printed digit
 * for [CellRole.OPERAND_DIGIT] cells and is empty otherwise.
 */
data class Cell(
    val id: CellId,
    val role: CellRole,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val label: String = "",
)
