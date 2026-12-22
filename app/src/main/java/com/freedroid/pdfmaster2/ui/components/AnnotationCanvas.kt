package com.freedroid.pdfmaster2.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.freedroid.pdfmaster2.data.model.AnnotationStroke

@Composable
fun AnnotationCanvas(
    strokes: List<AnnotationStroke>,
    currentToolIsHighlighter: Boolean,
    currentColor: Color,
    currentStrokeWidth: Float,
    onStrokeAdded: (AnnotationStroke) -> Unit,
    modifier: Modifier = Modifier
) {
    var activePoints = remember { mutableStateListOf<Offset>() }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(currentColor, currentStrokeWidth, currentToolIsHighlighter) {
                detectDragGestures(
                    onDragStart = { offset ->
                        activePoints.clear()
                        activePoints.add(offset)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        activePoints.add(change.position)
                    },
                    onDragEnd = {
                        if (activePoints.size > 1) {
                            onStrokeAdded(
                                AnnotationStroke(
                                    points = activePoints.toList(),
                                    color = currentColor,
                                    strokeWidth = currentStrokeWidth,
                                    isHighlighter = currentToolIsHighlighter
                                )
                            )
                        }
                        activePoints.clear()
                    },
                    onDragCancel = {
                        activePoints.clear()
                    }
                )
            }
    ) {
        // Draw existing strokes
        for (stroke in strokes) {
            if (stroke.points.size > 1) {
                val path = Path().apply {
                    moveTo(stroke.points[0].x, stroke.points[0].y)
                    for (i in 1 until stroke.points.size) {
                        lineTo(stroke.points[i].x, stroke.points[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = if (stroke.isHighlighter) stroke.color.copy(alpha = 0.45f) else stroke.color,
                    style = Stroke(
                        width = stroke.strokeWidth,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        // Draw live active stroke
        if (activePoints.size > 1) {
            val livePath = Path().apply {
                moveTo(activePoints[0].x, activePoints[0].y)
                for (i in 1 until activePoints.size) {
                    lineTo(activePoints[i].x, activePoints[i].y)
                }
            }
            drawPath(
                path = livePath,
                color = if (currentToolIsHighlighter) currentColor.copy(alpha = 0.45f) else currentColor,
                style = Stroke(
                    width = currentStrokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}
