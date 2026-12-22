package com.freedroid.pdfmaster2.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CoPresent
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewCarousel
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freedroid.pdfmaster2.data.db.BookmarkEntity
import com.freedroid.pdfmaster2.data.model.ReaderMode
import com.freedroid.pdfmaster2.ui.ReaderUiState
import com.freedroid.pdfmaster2.ui.theme.CharcoalCard
import com.freedroid.pdfmaster2.ui.theme.CyanAccent
import com.freedroid.pdfmaster2.ui.theme.EmeraldPrimary
import com.freedroid.pdfmaster2.ui.theme.PureBlack
import com.freedroid.pdfmaster2.ui.theme.TextMuted
import com.freedroid.pdfmaster2.ui.theme.TextPrimary

@Composable
fun ReaderScreen(
    state: ReaderUiState,
    onBack: () -> Unit,
    onJumpToPage: (Int) -> Unit,
    onToggleMode: (ReaderMode) -> Unit,
    onLaunchPresentation: () -> Unit,
    onLaunchEditor: () -> Unit,
    onLoadPageBitmap: (Int, (Bitmap?) -> Unit) -> Unit,
    bookmarks: List<BookmarkEntity> = emptyList(),
    onToggleBookmark: () -> Unit = {},
    onRemoveBookmark: (Long) -> Unit = {},
    onJumpToBookmark: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar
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

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.fileName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Page ${state.currentPage + 1} of ${state.pageCount}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldPrimary,
                            fontSize = 11.sp
                        )
                    }

                    // Bookmark current page
                    val isBookmarked = bookmarks.any { it.pageNumber == state.currentPage }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark page",
                            tint = if (isBookmarked) EmeraldPrimary else TextPrimary
                        )
                    }

                    // Mode Toggle (Continuous / Single)
                    IconButton(
                        onClick = {
                            val nextMode = if (state.readerMode == ReaderMode.SINGLE_PAGE) ReaderMode.CONTINUOUS_VERTICAL else ReaderMode.SINGLE_PAGE
                            onToggleMode(nextMode)
                        }
                    ) {
                        Icon(
                            imageVector = if (state.readerMode == ReaderMode.SINGLE_PAGE) Icons.Filled.ViewCarousel else Icons.Filled.ViewAgenda,
                            contentDescription = "Toggle View Mode",
                            tint = CyanAccent
                        )
                    }

                    // Launch Presentation
                    IconButton(onClick = onLaunchPresentation) {
                        Icon(
                            imageVector = Icons.Filled.CoPresent,
                            contentDescription = "Present",
                            tint = EmeraldPrimary
                        )
                    }

                    // Launch Editor
                    IconButton(onClick = onLaunchEditor) {
                        Icon(
                            imageVector = Icons.Filled.Draw,
                            contentDescription = "Annotate",
                            tint = Color(0xFFFFEA00)
                        )
                    }
                }
            }

            // Reader Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 5f)
                            if (scale > 1f) {
                                offsetX += pan.x
                                offsetY += pan.y
                            } else {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1f) {
                                    scale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                } else {
                                    scale = 2.5f
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                } else if (state.currentBitmap != null && !state.currentBitmap.isRecycled) {
                    Image(
                        bitmap = state.currentBitmap.asImageBitmap(),
                        contentDescription = "Page ${state.currentPage + 1}",
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offsetX,
                                translationY = offsetY
                            ),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            // Bookmark Quick-Jump Strip
            if (bookmarks.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = CharcoalCard
                ) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(bookmarks, key = { it.id }) { bookmark ->
                            val isCurrent = bookmark.pageNumber == state.currentPage
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isCurrent) Color(0xFF0E2A1B) else Color(0xFF1A1A1A))
                                    .clickable { onJumpToBookmark(bookmark.pageNumber) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = bookmark.title.ifBlank { "Page ${bookmark.pageNumber + 1}" },
                                    color = if (isCurrent) EmeraldPrimary else TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp)
                                )
                                IconButton(onClick = { onRemoveBookmark(bookmark.id) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Remove bookmark",
                                        tint = TextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Slider Bar
            if (state.pageCount > 1) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = CharcoalCard
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "1",
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = state.currentPage.toFloat(),
                            onValueChange = { onJumpToPage(it.toInt()) },
                            valueRange = 0f..(state.pageCount - 1).toFloat(),
                            steps = if (state.pageCount > 2) state.pageCount - 2 else 0,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = EmeraldPrimary,
                                activeTrackColor = EmeraldPrimary,
                                inactiveTrackColor = Color(0xFF333333)
                            )
                        )
                        Text(
                            text = "${state.pageCount}",
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
