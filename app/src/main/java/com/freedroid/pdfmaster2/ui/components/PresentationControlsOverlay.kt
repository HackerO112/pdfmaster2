package com.freedroid.pdfmaster2.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freedroid.pdfmaster2.ui.theme.CyanAccent
import com.freedroid.pdfmaster2.ui.theme.EmeraldPrimary
import com.freedroid.pdfmaster2.ui.theme.PureBlack
import com.freedroid.pdfmaster2.ui.theme.TextMuted
import com.freedroid.pdfmaster2.ui.theme.TextPrimary
import java.util.Locale

@Composable
fun PresentationControlsOverlay(
    isVisible: Boolean,
    currentPage: Int,
    pageCount: Int,
    elapsedSeconds: Long,
    isBlackout: Boolean,
    isWhiteout: Boolean,
    isInverted: Boolean,
    isLaserActive: Boolean,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    onPageSelected: (Int) -> Unit,
    onToggleBlackout: () -> Unit,
    onToggleWhiteout: () -> Unit,
    onToggleInvert: () -> Unit,
    onToggleLaser: () -> Unit,
    onExitPresentation: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Top Floating HUD
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 28.dp, start = 20.dp, end = 20.dp)
                    .clip(RoundedCornerShape(16.dp)),
                color = PureBlack.copy(alpha = 0.85f),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Session Timer
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatTimer(elapsedSeconds),
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    // Slide Counter
                    Text(
                        text = "Slide ${currentPage + 1} / $pageCount",
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // Exit button
                    IconButton(
                        onClick = onExitPresentation,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Exit",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Bottom Floating Controls
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 28.dp, start = 20.dp, end = 20.dp)
                    .clip(RoundedCornerShape(20.dp)),
                color = PureBlack.copy(alpha = 0.88f),
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Slide Jump Slider
                    if (pageCount > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(0.85f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "1",
                                color = TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Slider(
                                value = currentPage.toFloat(),
                                onValueChange = { onPageSelected(it.toInt()) },
                                valueRange = 0f..(pageCount - 1).toFloat(),
                                steps = if (pageCount > 2) pageCount - 2 else 0,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 10.dp),
                                colors = SliderDefaults.colors(
                                    thumbColor = EmeraldPrimary,
                                    activeTrackColor = EmeraldPrimary,
                                    inactiveTrackColor = Color(0xFF333333)
                                )
                            )
                            Text(
                                text = "$pageCount",
                                color = TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Action buttons row: Prev, Next, Laser, Blackout, Whiteout, Invert
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = onPrevPage, enabled = currentPage > 0) {
                            Icon(
                                imageVector = Icons.Filled.NavigateBefore,
                                contentDescription = "Prev",
                                tint = if (currentPage > 0) Color.White else TextMuted
                            )
                        }

                        IconButton(onClick = onNextPage, enabled = currentPage < pageCount - 1) {
                            Icon(
                                imageVector = Icons.Filled.NavigateNext,
                                contentDescription = "Next",
                                tint = if (currentPage < pageCount - 1) Color.White else TextMuted
                            )
                        }

                        // Laser Pointer Toggle
                        IconButton(
                            onClick = onToggleLaser,
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    if (isLaserActive) EmeraldPrimary.copy(alpha = 0.25f) else Color.Transparent,
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FiberManualRecord,
                                contentDescription = "Laser",
                                tint = if (isLaserActive) EmeraldPrimary else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        // Blackout 'B' button
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isBlackout) EmeraldPrimary else Color(0xFF222222))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            onClick = onToggleBlackout,
                            color = Color.Transparent
                        ) {
                            Text(
                                text = "B",
                                color = if (isBlackout) PureBlack else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        // Whiteout 'W' button
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isWhiteout) EmeraldPrimary else Color(0xFF222222))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            onClick = onToggleWhiteout,
                            color = Color.Transparent
                        ) {
                            Text(
                                text = "W",
                                color = if (isWhiteout) PureBlack else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        // Dark Invert 'I' button
                        IconButton(onClick = onToggleInvert, modifier = Modifier.size(36.dp)) {
                            Icon(
                                imageVector = Icons.Filled.InvertColors,
                                contentDescription = "Invert",
                                tint = if (isInverted) CyanAccent else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimer(seconds: Long): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}
