package de.kappmeier.absies.ui

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import de.kappmeier.absies.core.exercise.model.Cell
import de.kappmeier.absies.core.exercise.model.CellId
import de.kappmeier.absies.core.exercise.model.Worksheet
import de.kappmeier.absies.core.ink.InkLayer
import de.kappmeier.absies.core.ink.InkStore
import de.kappmeier.absies.core.ink.PenAuthor
import de.kappmeier.absies.core.ink.Stroke
import de.kappmeier.absies.feature.math.ColumnLayout
import de.kappmeier.absies.feature.math.MathExercise
import de.kappmeier.absies.feature.math.MathExerciseGenerator
import de.kappmeier.absies.feature.math.Operation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * Everything the exercise screen renders.
 */
data class ExerciseUiState(
    val cells: List<Cell>,
    val layersByCell: Map<CellId, List<InkLayer>>,
    val selectedCellId: CellId?,
    val penAuthor: PenAuthor,
    val exerciseIndex: Int,
    val exerciseCount: Int,
    val operator: String,
)

/**
 * Holds the current worksheet and the UI state of the exercise screen. Cell
 * ids are prefixed with the exercise index, so ink stored under a cell id
 * never shows up in a different exercise.
 */
@HiltViewModel
class ExerciseViewModel @Inject constructor(
    private val inkStore: InkStore,
    generator: MathExerciseGenerator,
) : ViewModel() {

    private val worksheet: Worksheet = generator.worksheet(WORKSHEET_SIZE)
    private val exercises: List<MathExercise> = worksheet.exercises.filterIsInstance<MathExercise>()

    private val _uiState = MutableStateFlow(
        ExerciseUiState(
            cells = layoutOf(exercises.first(), 0),
            layersByCell = emptyMap(),
            selectedCellId = null,
            penAuthor = PenAuthor.CHILD,
            exerciseIndex = 0,
            exerciseCount = exercises.size,
            operator = operatorSymbol(exercises.first()),
        ),
    )
    val uiState: StateFlow<ExerciseUiState> = _uiState.asStateFlow()

    fun onCellTapped(cell: Cell) {
        _uiState.update { it.copy(selectedCellId = cell.id) }
    }

    /**
     * Adds the finished stroke to the selected cell under the current pen
     * author. Does nothing when no cell is selected.
     */
    fun onStrokeFinished(stroke: Stroke) {
        val cellId = _uiState.value.selectedCellId ?: return
        inkStore.addStroke(cellId, _uiState.value.penAuthor, stroke)
        _uiState.update { state ->
            state.copy(layersByCell = state.layersByCell + (cellId to inkStore.layers(cellId)))
        }
    }

    fun onFinished() {
        _uiState.update { it.copy(selectedCellId = null) }
    }

    /**
     * Advances to the next exercise and reloads its cells and ink layers.
     * Does nothing on the last exercise.
     */
    fun onNextExercise() {
        val nextIndex = _uiState.value.exerciseIndex + 1
        if (nextIndex >= exercises.size) return
        val nextExercise = exercises[nextIndex]
        val cells = layoutOf(nextExercise, nextIndex)
        _uiState.update { state ->
            state.copy(
                cells = cells,
                layersByCell = cells.associate { it.id to inkStore.layers(it.id) },
                selectedCellId = null,
                exerciseIndex = nextIndex,
                operator = operatorSymbol(nextExercise),
            )
        }
    }

    fun onPenAuthorSelected(author: PenAuthor) {
        _uiState.update { it.copy(penAuthor = author) }
    }

    /**
     * Clears the current pen author's layer of the selected cell, leaving other
     * authors' layers untouched. Does nothing when no cell is selected.
     */
    fun onClearLayer() {
        val cellId = _uiState.value.selectedCellId ?: return
        inkStore.clearLayer(cellId, _uiState.value.penAuthor)
        _uiState.update { state ->
            state.copy(layersByCell = state.layersByCell + (cellId to inkStore.layers(cellId)))
        }
    }

    /**
     * Lays out the exercise and prefixes every cell id with the exercise index,
     * which is what keeps ink of different exercises apart in the store.
     */
    private fun layoutOf(exercise: MathExercise, exerciseIndex: Int): List<Cell> =
        ColumnLayout.layout(exercise, LOGICAL_WIDTH, LOGICAL_HEIGHT).map { cell ->
            cell.copy(id = CellId("ex$exerciseIndex-${cell.id.value}"))
        }

    private fun operatorSymbol(exercise: MathExercise): String = when (exercise.operation) {
        Operation.ADDITION -> "+"
        Operation.SUBTRACTION -> "-"
        Operation.MULTIPLICATION -> "×"
    }

    companion object {
        /** Logical canvas width the layout is computed in; the screen scales it to the device. */
        const val LOGICAL_WIDTH = 1080f

        /** Logical canvas height the layout is computed in; the screen scales it to the device. */
        const val LOGICAL_HEIGHT = 1600f

        /** How many exercises one worksheet holds. */
        const val WORKSHEET_SIZE = 10
    }
}
