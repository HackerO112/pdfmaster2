package com.freedroid.pdfmaster2

import com.freedroid.pdfmaster2.ui.screens.parsePageRangeString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolkitLogicTest {

    @Test
    fun `parsePageRangeString parses comma separated single pages and ranges correctly`() {
        val input = "1, 3, 5-7"
        val result = parsePageRangeString(input)
        assertEquals(listOf(0, 2, 4, 5, 6), result)
    }

    @Test
    fun `parsePageRangeString handles inverted or single page ranges cleanly`() {
        val input = "5-2"
        val result = parsePageRangeString(input)
        assertEquals(listOf(1, 2, 3, 4), result)
    }

    @Test
    fun `parsePageRangeString ignores malformed text tokens without throwing exceptions`() {
        val input = "1, abc, -5, 4--, 2"
        val result = parsePageRangeString(input)
        assertEquals(listOf(0, 1), result)
    }
}
