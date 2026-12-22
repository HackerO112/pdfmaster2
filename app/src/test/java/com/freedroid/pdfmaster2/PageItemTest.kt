package com.freedroid.pdfmaster2

import com.freedroid.pdfmaster2.data.model.PageItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PageItemTest {

    @Test
    fun `rotateClockwise rotates in 90 degree increments and loops at 360`() {
        val initial = PageItem(pageIndex = 0, rotationDegrees = 0)
        val rotated90 = initial.rotateClockwise()
        assertEquals(90, rotated90.rotationDegrees)

        val rotated180 = rotated90.rotateClockwise()
        assertEquals(180, rotated180.rotationDegrees)

        val rotated270 = rotated180.rotateClockwise()
        assertEquals(270, rotated270.rotationDegrees)

        val rotated360 = rotated270.rotateClockwise()
        assertEquals(0, rotated360.rotationDegrees)
    }

    @Test
    fun `toggleExcluded accurately inverts excluded flag`() {
        val initial = PageItem(pageIndex = 2, isExcluded = false)
        val excluded = initial.toggleExcluded()
        assertTrue(excluded.isExcluded)

        val reIncluded = excluded.toggleExcluded()
        assertFalse(reIncluded.isExcluded)
    }
}
