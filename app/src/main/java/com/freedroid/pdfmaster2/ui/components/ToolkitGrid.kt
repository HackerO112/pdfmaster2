package com.freedroid.pdfmaster2.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.CoPresent
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freedroid.pdfmaster2.ui.theme.CharcoalBorder
import com.freedroid.pdfmaster2.ui.theme.CharcoalCard
import com.freedroid.pdfmaster2.ui.theme.CyanAccent
import com.freedroid.pdfmaster2.ui.theme.EmeraldPrimary
import com.freedroid.pdfmaster2.ui.theme.NeonYellow
import com.freedroid.pdfmaster2.ui.theme.TextMuted
import com.freedroid.pdfmaster2.ui.theme.TextPrimary

@Composable
fun ToolkitGrid(
    onPresentClick: () -> Unit,
    onReaderClick: () -> Unit,
    onAnnotateClick: () -> Unit,
    onOrganizeClick: () -> Unit,
    onMergeClick: () -> Unit,
    onSplitClick: () -> Unit,
    onCompressClick: () -> Unit,
    onImagesToPdfClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Row 1: Core Present & View
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ToolTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.CoPresent,
                iconColor = EmeraldPrimary,
                title = "Present",
                subtitle = "SlideView Deck",
                onClick = onPresentClick
            )
            ToolTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.AutoStories,
                iconColor = CyanAccent,
                title = "Read",
                subtitle = "Continuous / Zoom",
                onClick = onReaderClick
            )
            ToolTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Draw,
                iconColor = NeonYellow,
                title = "Annotate",
                subtitle = "Pen & Marker",
                onClick = onAnnotateClick
            )
            ToolTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.ViewCarousel,
                iconColor = Color(0xFFB388FF),
                title = "Organize",
                subtitle = "Reorder & Rotate",
                onClick = onOrganizeClick
            )
        }

        // Row 2: Document Toolkit
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ToolTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.MergeType,
                iconColor = EmeraldPrimary,
                title = "Merge",
                subtitle = "Combine PDFs",
                onClick = onMergeClick
            )
            ToolTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.CallSplit,
                iconColor = CyanAccent,
                title = "Split",
                subtitle = "Extract Pages",
                onClick = onSplitClick
            )
            ToolTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Compress,
                iconColor = Color(0xFFFF9100),
                title = "Compress",
                subtitle = "Reduce Size",
                onClick = onCompressClick
            )
            ToolTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.AddPhotoAlternate,
                iconColor = Color(0xFFFF4081),
                title = "Photos to PDF",
                subtitle = "Camera / Gallery",
                onClick = onImagesToPdfClick
            )
        }
    }
}

@Composable
private fun ToolTile(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(86.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, CharcoalBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = CharcoalCard
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    fontSize = 9.sp,
                    maxLines = 1
                )
            }
        }
    }
}
