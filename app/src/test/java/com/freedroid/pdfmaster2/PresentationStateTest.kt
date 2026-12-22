package com.freedroid.pdfmaster2

import com.freedroid.pdfmaster2.data.model.PresentationState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PresentationStateTest {

    @Test
    fun `default presentation state is uninitialized and ready`() {
        val state = PresentationState()
        assertNull(state.uri)
        assertEquals(0, state.pageCount)
        assertEquals(0, state.currentPage)
        assertFalse(state.isLoaded)
        assertFalse(state.isLoading)
        assertFalse(state.isBlackout)
        assertFalse(state.isWhiteout)
        assertFalse(state.isInverted)
        assertFalse(state.isLaserActive)
        assertTrue(state.areControlsVisible)
        assertEquals(0L, state.sessionElapsedSeconds)
    }

    @Test
    fun `updating page and timer produces expected immutable copies`() {
        val state = PresentationState(pageCount = 10, currentPage = 0)
        val advanced = state.copy(currentPage = 3, sessionElapsedSeconds = 45L)
        assertEquals(3, advanced.currentPage)
        assertEquals(45L, advanced.sessionElapsedSeconds)
        assertEquals(0, state.currentPage)
    }
}
