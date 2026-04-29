package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.ui.editor.EditorHistory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorHistoryTest {
    @Test
    fun commitGesture_recordsSingleUndoEntryForWholeStroke() {
        val initial = listOf(-1, -1, -1, -1)
        val afterStroke = listOf(0, 0, -1, -1)

        val history = EditorHistory()
            .beginGesture(initial)
            .commitGesture(afterStroke)

        assertTrue(history.canUndo)
        assertFalse(history.canRedo)
        assertEquals(listOf(initial), history.undoStack)
    }

    @Test
    fun undoAndRedo_restoreExpectedCells() {
        val initial = listOf(-1, -1, -1, -1)
        val painted = listOf(0, -1, -1, -1)
        val history = EditorHistory()
            .beginGesture(initial)
            .commitGesture(painted)

        val undoResult = history.undo(painted)
        assertNotNull(undoResult)
        assertEquals(initial, undoResult?.cells)
        assertTrue(undoResult?.history?.canRedo == true)

        val redoResult = undoResult?.history?.redo(initial)
        assertNotNull(redoResult)
        assertEquals(painted, redoResult?.cells)
    }
}
