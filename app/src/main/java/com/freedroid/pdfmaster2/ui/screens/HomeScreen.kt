package com.freedroid.pdfmaster2.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CoPresent
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freedroid.pdfmaster2.data.db.DocumentHistoryEntity
import com.freedroid.pdfmaster2.ui.components.DocumentCard
import com.freedroid.pdfmaster2.ui.components.FreeDroidCard
import com.freedroid.pdfmaster2.ui.components.FreeDroidTopBar
import com.freedroid.pdfmaster2.ui.components.HeroResumeCard
import com.freedroid.pdfmaster2.ui.components.ToolkitGrid
import com.freedroid.pdfmaster2.ui.theme.CharcoalBorder
import com.freedroid.pdfmaster2.ui.theme.CharcoalCard
import com.freedroid.pdfmaster2.ui.theme.CyanAccent
import com.freedroid.pdfmaster2.ui.theme.EmeraldPrimary
import com.freedroid.pdfmaster2.ui.theme.PureBlack
import com.freedroid.pdfmaster2.ui.theme.TextMuted
import com.freedroid.pdfmaster2.ui.theme.TextPrimary
import com.freedroid.pdfmaster2.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    historyList: List<DocumentHistoryEntity>,
    onOpenPdfPicker: () -> Unit,
    onOpenDocument: (Uri, Boolean) -> Unit, // Boolean: isPresentation
    onNavigateToToolkit: () -> Unit,
    onNavigateToPresentHub: () -> Unit,
    onNavigateToAnnotate: () -> Unit,
    onNavigateToOrganize: () -> Unit,
    onNavigateToMerge: () -> Unit,
    onNavigateToSplit: () -> Unit,
    onNavigateToCompress: () -> Unit,
    onNavigateToImagesToPdf: () -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lastDocument = historyList.firstOrNull()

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
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // App Top Bar
            item {
                FreeDroidTopBar(
                    onSearchClick = onSearchClick,
                    onSettingsClick = onSettingsClick
                )
            }

            // Hero Section: Resume Presentation if a document exists
            if (lastDocument != null) {
                item {
                    HeroResumeCard(
                        document = lastDocument,
                        onPresent = { onOpenDocument(Uri.parse(lastDocument.uri), true) },
                        onRead = { onOpenDocument(Uri.parse(lastDocument.uri), false) }
                    )
                }
            }

            // Quick Actions: Elegant Split Action Bar (Open PDF & Photos to PDF)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Open PDF Document
                    Surface(
                        modifier = Modifier
                            .weight(1.2f)
                            .height(60.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                1.dp,
                                Brush.linearGradient(listOf(EmeraldPrimary.copy(alpha = 0.6f), CharcoalBorder)),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable(onClick = onOpenPdfPicker),
                        color = CharcoalCard
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(EmeraldPrimary.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FolderOpen,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Open PDF",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Files & Storage",
                                    fontSize = 10.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    // Photos to PDF Quick Action
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, CharcoalBorder, RoundedCornerShape(14.dp))
                            .clickable(onClick = onNavigateToImagesToPdf),
                        color = CharcoalCard
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CyanAccent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = CyanAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Scan / Photo",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "To PDF",
                                    fontSize = 10.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }

            // Document Toolkit 8-Tool Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "DOCUMENT TOOLKIT",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPrimary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "8 Tools",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                ToolkitGrid(
                    onPresentClick = onNavigateToPresentHub,
                    onReaderClick = {
                        if (lastDocument != null) onOpenDocument(Uri.parse(lastDocument.uri), false)
                        else onOpenPdfPicker()
                    },
                    onAnnotateClick = onNavigateToAnnotate,
                    onOrganizeClick = onNavigateToOrganize,
                    onMergeClick = onNavigateToMerge,
                    onSplitClick = onNavigateToSplit,
                    onCompressClick = onNavigateToCompress,
                    onImagesToPdfClick = onNavigateToImagesToPdf
                )
            }

            // Recent Documents Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "RECENT DOCUMENTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "${historyList.size} files",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            // Documents List with Rendered Thumbnails
            if (historyList.isEmpty()) {
                item {
                    FreeDroidCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(EmeraldPrimary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CoPresent,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Ready for Presentations & Reading",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Open any PDF to present in fullscreen or use document tools.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            } else {
                items(historyList, key = { it.uri }) { doc ->
                    DocumentCard(
                        document = doc,
                        onPresentClick = { onOpenDocument(Uri.parse(doc.uri), true) },
                        onReadClick = { onOpenDocument(Uri.parse(doc.uri), false) },
                        onToggleFavorite = { onToggleFavorite(doc.uri, !doc.isFavorite) }
                    )
                }
            }

            // Pro Presenter Feature Showcase Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, CharcoalBorder, RoundedCornerShape(16.dp)),
                    color = CharcoalCard
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Security,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "100% Offline & Hardware Clicker Ready",
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Supports Volume keys, Bluetooth clickers (Page Up/Down, Space, Right/Left), Laser pointer, Stage Blackout ('B'), and Whiteout ('W').",
                            color = TextMuted,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
