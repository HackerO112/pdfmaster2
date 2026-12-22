package com.freedroid.pdfmaster2.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freedroid.pdfmaster2.data.model.PageItem
import com.freedroid.pdfmaster2.ui.theme.CharcoalBorder
import com.freedroid.pdfmaster2.ui.theme.CharcoalCard
import com.freedroid.pdfmaster2.ui.theme.EmeraldPrimary
import com.freedroid.pdfmaster2.ui.theme.ErrorRed
import com.freedroid.pdfmaster2.ui.theme.PureBlack
import com.freedroid.pdfmaster2.ui.theme.TextMuted
import com.freedroid.pdfmaster2.ui.theme.TextPrimary

@Composable
fun PageThumbnailGrid(
    pages: List<PageItem>,
    onRotatePage: (Int) -> Unit,
    onToggleExcluded: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 130.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(pages, key = { it.pageIndex }) { page ->
            PageThumbnailItem(
                page = page,
                onRotate = { onRotatePage(page.pageIndex) },
                onToggleExcluded = { onToggleExcluded(page.pageIndex) }
            )
        }
    }
}

@Composable
private fun PageThumbnailItem(
    page: PageItem,
    onRotate: () -> Unit,
    onToggleExcluded: () -> Unit
) {
    val isExcluded = page.isExcluded

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                1.dp,
                if (isExcluded) ErrorRed.copy(alpha = 0.5f) else CharcoalBorder,
                RoundedCornerShape(12.dp)
            ),
        color = CharcoalCard
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Page Preview Frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.75f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1E1E1E)),
                contentAlignment = Alignment.Center
            ) {
                if (page.thumbnail != null && !page.thumbnail.isRecycled) {
                    Image(
                        bitmap = page.thumbnail.asImageBitmap(),
                        contentDescription = "Page ${page.displayPageNumber}",
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(page.rotationDegrees.toFloat()),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Description,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(36.dp)
                    )
                }

                if (isExcluded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PureBlack.copy(alpha = 0.75f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "EXCLUDED",
                            color = ErrorRed,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action row: Page Number + Rotate + Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "p.${page.displayPageNumber}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isExcluded) TextMuted else TextPrimary,
                    fontSize = 12.sp
                )

                Row {
                    IconButton(onClick = onRotate, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Filled.RotateRight,
                            contentDescription = "Rotate",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = onToggleExcluded, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Toggle Delete",
                            tint = if (isExcluded) TextMuted else ErrorRed,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
