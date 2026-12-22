package com.freedroid.pdfmaster2.data.model

import java.io.File

sealed class ToolkitOperationState {
    object Idle : ToolkitOperationState()
    data class Processing(val progress: Float, val statusMessage: String) : ToolkitOperationState()
    data class Success(val resultFile: File, val message: String) : ToolkitOperationState()
    data class Error(val errorMessage: String) : ToolkitOperationState()
}

enum class CompressionLevel(val label: String, val dpi: Int, val quality: Int) {
    HIGH("High Quality (Light)", 150, 85),
    BALANCED("Balanced (Recommended)", 120, 70),
    MAXIMUM("Maximum Compression (Smallest)", 90, 50)
}
