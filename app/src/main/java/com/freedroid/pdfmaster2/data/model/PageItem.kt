package com.freedroid.pdfmaster2.data.model

import android.graphics.Bitmap

data class PageItem(
    val pageIndex: Int,
    val displayPageNumber: Int = pageIndex + 1,
    val rotationDegrees: Int = 0,
    val isExcluded: Boolean = false,
    val thumbnail: Bitmap? = null
) {
    fun rotateClockwise(): PageItem =
        copy(rotationDegrees = (rotationDegrees + 90) % 360)

    fun toggleExcluded(): PageItem =
        copy(isExcluded = !isExcluded)
}
