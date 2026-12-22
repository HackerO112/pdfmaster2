package com.freedroid.pdfmaster2.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freedroid.pdfmaster2.data.model.AnnotationStroke
import com.freedroid.pdfmaster2.ui.components.AnnotationCanvas
import com.freedroid.pdfmaster2.ui.theme.CharcoalBorder
import com.freedroid.pdfmaster2.ui.theme.CharcoalCard
import com.freedroid.pdfmaster2.ui.theme.CyanAccent
import com.freedroid.pdfmaster2.ui.theme.EmeraldPrimary
import com.freedroid.pdfmaster2.ui.theme.NeonYellow
import com.freedroid.pdfmaster2.ui.theme.PureBlack
import com.freedroid.pdfmaster2.ui.theme.TextMuted
import com.freedroid.pdfmaster2.ui.theme.TextPrimary

@Composable
fun EditorScreen(
    currentBitmap: Bitmap?,
    currentPage: Int,
    pageCount: Int,
    onBack: () -> Unit,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    onSaveAnnotatedCopy: (Map<Int, List<AnnotationStroke>>) -> Unit,
    modifier: Modifier = Modifier
) {
    val strokesByPage = remember { mutableStateMapOf<Int, MutableList<AnnotationStroke>>() }
    var isHighlighter by remember { mutableStateOf(false) }
    var selectedColor by remember { mutableStateOf(EmeraldPrimary) }
    var strokeWidth by remember { mutableFloatStateOf(5f) }

    val currentStrokes = strokesByPage.getOrPut(currentPage) { mutableListOf() }

    val colorPalette = listOf(
        EmeraldPrimary,
        CyanAccent,
        NeonYellow,
        Color(0xFFFF5252),
        Color.White
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Toolbar: Back, Page info, Undo, Clear, Save Copy
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CharcoalCard,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }

                    Text(
                        text = "Page ${currentPage + 1} / $pageCount",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    // Undo
                    IconButton(
                        onClick = {
                            if (currentStrokes.isNotEmpty()) {
                                currentStrokes.removeAt(currentStrokes.size - 1)
                            }
                        },
                        enabled = currentStrokes.isNotEmpty()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Undo,
                            contentDescription = "Undo",
                            tint = if (currentStrokes.isNotEmpty()) TextPrimary else TextMuted
                        )
                    }

                    // Clear
                    IconButton(
                        onClick = { currentStrokes.clear() },
                        enabled = currentStrokes.isNotEmpty()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = "Clear",
                            tint = if (currentStrokes.isNotEmpty()) Color(0xFFFF5252) else TextMuted
                        )
                    }

                    // Save Copy Button
                    Button(
                        onClick = { onSaveAnnotatedCopy(strokesByPage) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = PureBlack
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Save Copy",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Canvas & PDF Slide Preview
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (currentBitmap != null && !currentBitmap.isRecycled) {
                    Image(
                        bitmap = currentBitmap.asImageBitmap(),
                        contentDescription = "Slide to annotate",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )

                    // Touch drawing layer
                    AnnotationCanvas(
                        strokes = currentStrokes,
                        currentToolIsHighlighter = isHighlighter,
                        currentColor = selectedColor,
                        currentStrokeWidth = strokeWidth,
                        onStrokeAdded = { currentStrokes.add(it) }
                    )
                } else {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            }

            // Bottom Tool Palette: Pen/Highlighter, Colors, Width, Page Nav
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CharcoalCard
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Tool Switch: Pen vs Highlighter
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (!isHighlighter) EmeraldPrimary else Color(0xFF222222))
                                    .clickable {
                                        isHighlighter = false
                                        strokeWidth = 5f
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                color = Color.Transparent
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Draw,
                                        contentDescription = null,
                                        tint = if (!isHighlighter) PureBlack else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Pen",
                                        color = if (!isHighlighter) PureBlack else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isHighlighter) CyanAccent else Color(0xFF222222))
                                    .clickable {
                                        isHighlighter = true
                                        strokeWidth = 22f
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                color = Color.Transparent
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Highlight,
                                        contentDescription = null,
                                        tint = if (isHighlighter) PureBlack else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Highlighter",
                                        color = if (isHighlighter) PureBlack else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        // Colors Palette
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            colorPalette.forEach { color ->
                                val isSelected = selectedColor == color
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            if (isSelected) 2.dp else 1.dp,
                                            if (isSelected) Color.White else Color.Transparent,
                                            CircleShape
                                        )
                                        .clickable { selectedColor = color }
                                )
                            }
                        }

                        // Page Navigation (< >)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onPrevPage, enabled = currentPage > 0, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.NavigateBefore,
                                    contentDescription = "Prev",
                                    tint = if (currentPage > 0) Color.White else TextMuted
                                )
                            }
                            IconButton(onClick = onNextPage, enabled = currentPage < pageCount - 1, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.NavigateNext,
                                    contentDescription = "Next",
                                    tint = if (currentPage < pageCount - 1) Color.White else TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
