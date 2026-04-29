package com.yiyunchi.beadstudio.ui.editor

data class HistoryResult(
    val history: EditorHistory,
    val cells: List<Int>
)

data class EditorHistory(
    val undoStack: List<List<Int>> = emptyList(),
    val redoStack: List<List<Int>> = emptyList(),
    val activeGestureBaseline: List<Int>? = null
) {
    val canUndo: Boolean
        get() = undoStack.isNotEmpty()

    val canRedo: Boolean
        get() = redoStack.isNotEmpty()

    fun beginGesture(currentCells: List<Int>): EditorHistory {
        return if (activeGestureBaseline == null) {
            copy(activeGestureBaseline = currentCells)
        } else {
            this
        }
    }

    fun commitGesture(
        currentCells: List<Int>,
        maxHistorySize: Int = 20
    ): EditorHistory {
        val baseline = activeGestureBaseline ?: return this
        if (baseline == currentCells) {
            return copy(activeGestureBaseline = null)
        }

        val nextUndoStack = (undoStack + listOf(baseline)).takeLast(maxHistorySize)
        return copy(
            undoStack = nextUndoStack,
            redoStack = emptyList(),
            activeGestureBaseline = null
        )
    }

    fun undo(currentCells: List<Int>): HistoryResult? {
        val previous = undoStack.lastOrNull() ?: return null
        return HistoryResult(
            history = copy(
                undoStack = undoStack.dropLast(1),
                redoStack = redoStack + listOf(currentCells),
                activeGestureBaseline = null
            ),
            cells = previous
        )
    }

    fun redo(currentCells: List<Int>): HistoryResult? {
        val next = redoStack.lastOrNull() ?: return null
        return HistoryResult(
            history = copy(
                undoStack = undoStack + listOf(currentCells),
                redoStack = redoStack.dropLast(1),
                activeGestureBaseline = null
            ),
            cells = next
        )
    }

    fun reset(): EditorHistory = EditorHistory()
}
