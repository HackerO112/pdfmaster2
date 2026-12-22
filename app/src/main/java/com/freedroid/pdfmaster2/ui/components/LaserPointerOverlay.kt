package com.freedroid.pdfmaster2.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import com.freedroid.pdfmaster2.data.model.LaserColor

@Composable
fun LaserPointerOverlay(
    isActive: Boolean,
    laserColor: LaserColor = LaserColor.EMERALD,
    onLaserMoved: (Float, Float) -> Unit,
    onLaserDeactivated: () -> Unit,
    modifier: Modifier = Modifier
) {
    var touchPos by remember { mutableStateOf<Offset?>(null) }
    val baseColor = Color(laserColor.colorLong)

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(isActive) {
                if (isActive) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            touchPos = offset
                            onLaserMoved(offset.x, offset.y)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            touchPos = change.position
                            onLaserMoved(change.position.x, change.position.y)
                        },
                        onDragEnd = {
                            touchPos = null
                            onLaserDeactivated()
                        },
                        onDragCancel = {
                            touchPos = null
                            onLaserDeactivated()
                        }
                    )
                }
            }
    ) {
        touchPos?.let { pos ->
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Outer diffuse glow
                drawCircle(
                    color = baseColor.copy(alpha = 0.22f),
                    radius = 36f,
                    center = pos
                )
                // Mid glow
                drawCircle(
                    color = baseColor.copy(alpha = 0.55f),
                    radius = 18f,
                    center = pos
                )
                // Inner solid core
                drawCircle(
                    color = baseColor,
                    radius = 9f,
                    center = pos
                )
                // Hotspot center
                drawCircle(
                    color = Color.White,
                    radius = 3.5f,
                    center = pos
                )
            }
        }
    }
}
