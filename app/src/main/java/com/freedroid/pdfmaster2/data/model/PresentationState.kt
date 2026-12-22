package com.freedroid.pdfmaster2.data.model

import android.graphics.Bitmap
import android.net.Uri

enum class ReaderMode {
    SINGLE_PAGE,
    CONTINUOUS_VERTICAL
}

enum class LaserColor(val label: String, val colorLong: Long) {
    EMERALD("Emerald Green", 0xFF00E676),
    CRIMSON("Ruby Red", 0xFFFF1744),
    CYAN("Electric Cyan", 0xFF00E5FF)
}

data class PresentationState(
    val uri: Uri? = null,
    val fileName: String = "",
    val pageCount: Int = 0,
    val currentPage: Int = 0,
    val isLoaded: Boolean = false,
    val isLoading: Boolean = false,
    val currentBitmap: Bitmap? = null,
    val nextBitmap: Bitmap? = null,
    val prevBitmap: Bitmap? = null,
    val isBlackout: Boolean = false,
    val isWhiteout: Boolean = false,
    val isInverted: Boolean = false,
    val isLaserActive: Boolean = false,
    val laserX: Float = 0f,
    val laserY: Float = 0f,
    val areControlsVisible: Boolean = true,
    val sessionElapsedSeconds: Long = 0L,
    val error: String? = null
)
