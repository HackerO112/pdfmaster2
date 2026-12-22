package com.freedroid.pdfmaster2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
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
import com.freedroid.pdfmaster2.ui.theme.PureBlack
import com.freedroid.pdfmaster2.ui.theme.TextMuted
import com.freedroid.pdfmaster2.ui.theme.TextPrimary
import com.freedroid.pdfmaster2.ui.theme.TextSecondary

@Composable
fun ToolkitScreen(
    onPresentClick: () -> Unit,
    onReaderClick: () -> Unit,
    onAnnotateClick: () -> Unit,
    onOrganizeClick: () -> Unit,
    onMergeClick: () -> Unit,
    onSplitClick: () -> Unit,
    onCompressClick: () -> Unit,
    onImagesToPdfClick: () -> Unit,
    onPdfToImagesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Document Toolkit",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Offline document utilities & conversion tools",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmeraldPrimary,
                        fontSize = 12.sp
                    )
                }
            }

            // Category 1: Presentation & Reading
            item {
                SectionHeader("PRESENTATION & READING")
            }
            item {
                ToolkitWideCard(
                    icon = Icons.Filled.CoPresent,
                    iconColor = EmeraldPrimary,
                    title = "SlideView Presentation Player",
                    description = "True fullscreen immersive player with timer, laser pointer, and remote clicker keys.",
                    onClick = onPresentClick
                )
            }
            item {
                ToolkitWideCard(
                    icon = Icons.Filled.AutoStories,
                    iconColor = CyanAccent,
                    title = "Multi-Mode PDF Reader",
                    description = "Smooth continuous vertical scroll & single page view with 5x pinch-to-zoom.",
                    onClick = onReaderClick
                )
            }

            // Category 2: Editing & Organization
            item {
                SectionHeader("EDITING & ORGANIZATION")
            }
            item {
                ToolkitWideCard(
                    icon = Icons.Filled.Draw,
                    iconColor = NeonYellow,
                    title = "Annotate & Markup",
                    description = "Touch pen and highlighter drawing canvas. Edits are always saved as non-destructive copies.",
                    onClick = onAnnotateClick
                )
            }
            item {
                ToolkitWideCard(
                    icon = Icons.Filled.ViewCarousel,
                    iconColor = Color(0xFFB388FF),
                    title = "Page Manager",
                    description = "Visual grid to reorder pages, rotate 90° clockwise, delete unwanted pages, and export.",
                    onClick = onOrganizeClick
                )
            }
            item {
                ToolkitWideCard(
                    icon = Icons.Filled.MergeType,
                    iconColor = EmeraldPrimary,
                    title = "Merge Documents",
                    description = "Combine multiple PDF files sequentially into a single unified document.",
                    onClick = onMergeClick
                )
            }
            item {
                ToolkitWideCard(
                    icon = Icons.Filled.CallSplit,
                    iconColor = CyanAccent,
                    title = "Split & Extract Pages",
                    description = "Extract individual pages or custom ranges (e.g. '1-3, 5, 8-10') into a new PDF.",
                    onClick = onSplitClick
                )
            }

            // Category 3: Optimization & Conversion
            item {
                SectionHeader("CONVERSION & COMPRESSION")
            }
            item {
                ToolkitWideCard(
                    icon = Icons.Filled.Compress,
                    iconColor = Color(0xFFFF9100),
                    title = "Compress PDF",
                    description = "Reduce file size with High, Balanced, and Maximum compression presets.",
                    onClick = onCompressClick
                )
            }
            item {
                ToolkitWideCard(
                    icon = Icons.Filled.AddPhotoAlternate,
                    iconColor = Color(0xFFFF4081),
                    title = "Images to PDF",
                    description = "Create crisp A4 documents from gallery photos and camera snapshots.",
                    onClick = onImagesToPdfClick
                )
            }
            item {
                ToolkitWideCard(
                    icon = Icons.Filled.PhotoLibrary,
                    iconColor = Color(0xFF00E5FF),
                    title = "PDF to Images",
                    description = "Export all pages of a PDF as high-resolution PNG or JPEG image files.",
                    onClick = onPdfToImagesClick
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun ToolkitWideCard(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, CharcoalBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = CharcoalCard
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
