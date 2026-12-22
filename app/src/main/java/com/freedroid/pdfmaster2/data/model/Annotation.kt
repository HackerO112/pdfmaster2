package com.freedroid.pdfmaster2.data.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

data class AnnotationStroke(
    val points: List<Offset>,
    val color: Color,
    val strokeWidth: Float,
    val isHighlighter: Boolean = false
)
