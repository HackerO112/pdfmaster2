package com.freedroid.pdfmaster2.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.freedroid.pdfmaster2.data.model.ToolkitOperationState
import com.freedroid.pdfmaster2.ui.theme.CharcoalBorder
import com.freedroid.pdfmaster2.ui.theme.CharcoalCard
import com.freedroid.pdfmaster2.ui.theme.CyanAccent
import com.freedroid.pdfmaster2.ui.theme.EmeraldPrimary
import com.freedroid.pdfmaster2.ui.theme.ErrorRed
import com.freedroid.pdfmaster2.ui.theme.PureBlack
import com.freedroid.pdfmaster2.ui.theme.TextMuted
import com.freedroid.pdfmaster2.ui.theme.TextPrimary
import com.freedroid.pdfmaster2.ui.theme.TextSecondary

@Composable
fun MergeSplitScreen(
    operationState: ToolkitOperationState,
    onBack: () -> Unit,
    onSelectFilesToMerge: () -> Unit,
    onExecuteMerge: (List<Uri>) -> Unit,
    onSelectSplitDocument: () -> Unit,
    onExecuteSplit: (Uri, List<Int>) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val mergeUris = remember { mutableStateListOf<Uri>() }
    var splitSourceUri by remember { mutableStateOf<Uri?>(null) }
    var splitRangeText by remember { mutableStateOf("1-3") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            // Top Bar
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
                        text = if (selectedTab == 0) "Merge Documents" else "Split Document",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }

            // Tab Row
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CharcoalCard,
                contentColor = EmeraldPrimary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = EmeraldPrimary
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Merge PDFs", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Split Pages", fontWeight = FontWeight.Bold) }
                )
            }

            // Body
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp),
                contentPadding = PaddingValues(vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (selectedTab == 0) {
                    // MERGE TAB
                    item {
                        Button(
                            onClick = onSelectFilesToMerge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = PureBlack
                            )
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Select PDFs to Merge", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (mergeUris.isNotEmpty()) {
                        item {
                            Button(
                                onClick = { onExecuteMerge(mergeUris.toList()) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyanAccent,
                                    contentColor = PureBlack
                                )
                            ) {
                                Icon(Icons.Filled.MergeType, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Merge ${mergeUris.size} Documents", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    // SPLIT TAB
                    item {
                        Button(
                            onClick = onSelectSplitDocument,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = PureBlack
                            )
                        ) {
                            Icon(Icons.Filled.FolderOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Select PDF to Split", fontWeight = FontWeight.Bold)
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = splitRangeText,
                            onValueChange = { splitRangeText = it },
                            label = { Text("Page Ranges (e.g. 1-3, 5, 8-10)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = CharcoalBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )
                    }

                    item {
                        Button(
                            onClick = {
                                splitSourceUri?.let { uri ->
                                    val pages = parsePageRangeString(splitRangeText)
                                    onExecuteSplit(uri, pages)
                                }
                            },
                            enabled = splitSourceUri != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyanAccent,
                                contentColor = PureBlack
                            )
                        ) {
                            Icon(Icons.Filled.CallSplit, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Extract Selected Pages", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Operation Status Message
                when (operationState) {
                    is ToolkitOperationState.Processing -> {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = CharcoalCard
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        color = EmeraldPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = operationState.statusMessage,
                                        color = TextPrimary,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                    is ToolkitOperationState.Success -> {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldPrimary.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = operationState.message,
                                    color = EmeraldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                    is ToolkitOperationState.Error -> {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = ErrorRed.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = operationState.errorMessage,
                                    color = ErrorRed,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}

fun parsePageRangeString(rangeStr: String): List<Int> {
    val result = mutableSetOf<Int>()
    val tokens = rangeStr.split(",")
    for (rawToken in tokens) {
        val token = rawToken.trim()
        if (token.contains("-")) {
            val parts = token.split("-")
            if (parts.size == 2) {
                val start = parts[0].trim().toIntOrNull()
                val end = parts[1].trim().toIntOrNull()
                if (start != null && end != null) {
                    val low = minOf(start, end)
                    val high = maxOf(start, end)
                    for (p in low..high) {
                        if (p >= 1) result.add(p - 1)
                    }
                }
            }
        } else {
            val page = token.toIntOrNull()
            if (page != null && page >= 1) {
                result.add(page - 1)
            }
        }
    }
    return result.sorted()
}
