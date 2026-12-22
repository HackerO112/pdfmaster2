package com.freedroid.pdfmaster2

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CoPresent
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.freedroid.pdfmaster2.data.model.CompressionLevel
import com.freedroid.pdfmaster2.data.model.ToolkitOperationState
import com.freedroid.pdfmaster2.ui.PdfReaderViewModel
import com.freedroid.pdfmaster2.ui.PresentationViewModel
import com.freedroid.pdfmaster2.ui.ToolkitViewModel
import com.freedroid.pdfmaster2.ui.screens.EditorScreen
import com.freedroid.pdfmaster2.ui.screens.HomeScreen
import com.freedroid.pdfmaster2.ui.screens.ImagePdfScreen
import com.freedroid.pdfmaster2.ui.screens.LibraryScreen
import com.freedroid.pdfmaster2.ui.screens.MergeSplitScreen
import com.freedroid.pdfmaster2.ui.screens.PageManagerScreen
import com.freedroid.pdfmaster2.ui.screens.PresentationHubScreen
import com.freedroid.pdfmaster2.ui.screens.PresentationScreen
import com.freedroid.pdfmaster2.ui.screens.ReaderScreen
import com.freedroid.pdfmaster2.ui.screens.SettingsScreen
import com.freedroid.pdfmaster2.ui.screens.ToolkitScreen
import com.freedroid.pdfmaster2.ui.theme.CharcoalBorder
import com.freedroid.pdfmaster2.ui.theme.CharcoalCard
import com.freedroid.pdfmaster2.ui.theme.CyanAccent
import com.freedroid.pdfmaster2.ui.theme.EmeraldPrimary
import com.freedroid.pdfmaster2.ui.theme.PDFMaster2Theme
import com.freedroid.pdfmaster2.ui.theme.PureBlack
import com.freedroid.pdfmaster2.ui.theme.TextMuted
import com.freedroid.pdfmaster2.ui.theme.TextSecondary
import com.freedroid.pdfmaster2.util.ImmersiveController
import com.freedroid.pdfmaster2.util.SafFileHelper
import kotlinx.coroutines.launch

enum class AppDestination {
    HOME,
    PRESENT_HUB,
    TOOLKIT,
    LIBRARY,
    PRESENTATION_PLAYER,
    READER,
    EDITOR,
    PAGE_MANAGER,
    MERGE_SPLIT,
    IMAGE_PDF,
    SETTINGS
}

class MainActivity : ComponentActivity() {

    private lateinit var immersiveController: ImmersiveController
    private lateinit var presentationViewModel: PresentationViewModel
    private lateinit var readerViewModel: PdfReaderViewModel
    private lateinit var toolkitViewModel: ToolkitViewModel

    private var currentDestination = AppDestination.HOME

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as PDFMaster2App
        immersiveController = ImmersiveController(this)

        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return when {
                    modelClass.isAssignableFrom(PresentationViewModel::class.java) ->
                        PresentationViewModel(app.documentRepository, app.preferencesManager) as T
                    modelClass.isAssignableFrom(PdfReaderViewModel::class.java) ->
                        PdfReaderViewModel(app.documentRepository, app.preferencesManager) as T
                    modelClass.isAssignableFrom(ToolkitViewModel::class.java) ->
                        ToolkitViewModel(app.toolkitRepository, app.documentRepository) as T
                    else -> throw IllegalArgumentException("Unknown ViewModel class")
                }
            }
        }

        presentationViewModel = ViewModelProvider(this, factory)[PresentationViewModel::class.java]
        readerViewModel = ViewModelProvider(this, factory)[PdfReaderViewModel::class.java]
        toolkitViewModel = ViewModelProvider(this, factory)[ToolkitViewModel::class.java]

        handleIncomingIntent(intent)

        setContent {
            PDFMaster2Theme {
                MainAppContent()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val uri: Uri? = when (intent.action) {
            Intent.ACTION_VIEW -> intent.data
            Intent.ACTION_SEND -> {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
            }
            else -> null
        }
        uri?.let {
            openDocumentFromUri(it, isPresentation = true)
        }
    }

    private fun openDocumentFromUri(uri: Uri, isPresentation: Boolean) {
        if (isPresentation) {
            currentDestination = AppDestination.PRESENTATION_PLAYER
            presentationViewModel.openPresentation(uri)
        } else {
            currentDestination = AppDestination.READER
            readerViewModel.openDocument(uri)
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (currentDestination == AppDestination.PRESENTATION_PLAYER) {
            val app = application as PDFMaster2App
            if (app.preferencesManager.preferences.value.volumeNavigation) {
                if (presentationViewModel.onKeyDown(keyCode)) {
                    return true
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    @Composable
    private fun MainAppContent() {
        var destination by remember { mutableStateOf(AppDestination.HOME) }
        currentDestination = destination

        val app = application as PDFMaster2App
        val preferences by app.preferencesManager.preferences.collectAsState()
        val historyList by readerViewModel.history.collectAsState()
        val presentationState by presentationViewModel.state.collectAsState()
        val readerState by readerViewModel.uiState.collectAsState()
        val readerBookmarks by readerViewModel.bookmarks.collectAsState()
        val toolkitOperationState by toolkitViewModel.operationState.collectAsState()
        val pageItems by toolkitViewModel.pageItems.collectAsState()

        // Sync keep awake & immersive mode with destination
        LaunchedEffect(destination, preferences.keepScreenAwake) {
            if (destination == AppDestination.PRESENTATION_PLAYER) {
                immersiveController.enterImmersiveMode()
                immersiveController.setKeepScreenAwake(preferences.keepScreenAwake)
            } else {
                immersiveController.exitImmersiveMode()
                immersiveController.setKeepScreenAwake(false)
            }
        }

        // Open PDF File Picker Launcher
        val openPdfLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->
            uri?.let {
                openDocumentFromUri(it, isPresentation = (destination == AppDestination.PRESENT_HUB))
                destination = if (destination == AppDestination.PRESENT_HUB) AppDestination.PRESENTATION_PLAYER else AppDestination.READER
            }
        }

        // Merge Picker Launcher
        val mergePickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenMultipleDocuments()
        ) { uris ->
            if (uris.size >= 2) {
                toolkitViewModel.mergePdfs(uris, "merged_${System.currentTimeMillis()}.pdf")
            } else if (uris.isNotEmpty()) {
                Toast.makeText(this@MainActivity, "Select at least 2 PDFs to merge", Toast.LENGTH_SHORT).show()
            }
        }

        // Photos to PDF Launcher
        val imagesPickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetMultipleContents()
        ) { uris ->
            if (uris.isNotEmpty()) {
                toolkitViewModel.imagesToPdf(uris, "photos_${System.currentTimeMillis()}.pdf")
            }
        }

        // Show operation success toasts
        LaunchedEffect(toolkitOperationState) {
            if (toolkitOperationState is ToolkitOperationState.Success) {
                Toast.makeText(
                    this@MainActivity,
                    (toolkitOperationState as ToolkitOperationState.Success).message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        // Back button handlers
        BackHandler(enabled = destination != AppDestination.HOME) {
            when (destination) {
                AppDestination.PRESENTATION_PLAYER -> {
                    presentationViewModel.closePresentation()
                    destination = AppDestination.HOME
                }
                AppDestination.READER -> {
                    readerViewModel.closeDocument()
                    destination = AppDestination.HOME
                }
                AppDestination.EDITOR -> {
                    destination = AppDestination.READER
                }
                AppDestination.PAGE_MANAGER,
                AppDestination.MERGE_SPLIT,
                AppDestination.IMAGE_PDF,
                AppDestination.SETTINGS -> {
                    destination = AppDestination.HOME
                }
                else -> {
                    destination = AppDestination.HOME
                }
            }
        }

        Scaffold(
            bottomBar = {
                // Show bottom navigation bar only on root tabs
                val showBottomBar = destination in listOf(
                    AppDestination.HOME,
                    AppDestination.PRESENT_HUB,
                    AppDestination.TOOLKIT,
                    AppDestination.LIBRARY
                )
                AnimatedVisibility(
                    visible = showBottomBar,
                    enter = slideInVertically(initialOffsetY = { it }),
                    exit = slideOutVertically(targetOffsetY = { it })
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        color = CharcoalCard,
                        border = androidx.compose.foundation.BorderStroke(1.dp, CharcoalBorder)
                    ) {
                        NavigationBar(
                            containerColor = CharcoalCard,
                            contentColor = EmeraldPrimary
                        ) {
                            NavigationBarItem(
                                selected = destination == AppDestination.HOME,
                                onClick = { destination = AppDestination.HOME },
                                icon = { Icon(Icons.Filled.Home, contentDescription = "Studio") },
                                label = { Text("Studio", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PureBlack,
                                    selectedTextColor = EmeraldPrimary,
                                    indicatorColor = EmeraldPrimary,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                            NavigationBarItem(
                                selected = destination == AppDestination.PRESENT_HUB,
                                onClick = { destination = AppDestination.PRESENT_HUB },
                                icon = { Icon(Icons.Filled.CoPresent, contentDescription = "Present") },
                                label = { Text("Present", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PureBlack,
                                    selectedTextColor = EmeraldPrimary,
                                    indicatorColor = EmeraldPrimary,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                            NavigationBarItem(
                                selected = destination == AppDestination.TOOLKIT,
                                onClick = { destination = AppDestination.TOOLKIT },
                                icon = { Icon(Icons.Filled.Widgets, contentDescription = "Tools") },
                                label = { Text("Tools", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PureBlack,
                                    selectedTextColor = EmeraldPrimary,
                                    indicatorColor = EmeraldPrimary,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                            NavigationBarItem(
                                selected = destination == AppDestination.LIBRARY,
                                onClick = { destination = AppDestination.LIBRARY },
                                icon = { Icon(Icons.Filled.Folder, contentDescription = "Library") },
                                label = { Text("Library", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PureBlack,
                                    selectedTextColor = EmeraldPrimary,
                                    indicatorColor = EmeraldPrimary,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }
            },
            containerColor = PureBlack
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (destination) {
                    AppDestination.HOME -> {
                        HomeScreen(
                            historyList = historyList,
                            onOpenPdfPicker = { openPdfLauncher.launch(arrayOf("application/pdf")) },
                            onOpenDocument = { uri, isPresentation ->
                                openDocumentFromUri(uri, isPresentation)
                                destination = if (isPresentation) AppDestination.PRESENTATION_PLAYER else AppDestination.READER
                            },
                            onNavigateToToolkit = { destination = AppDestination.TOOLKIT },
                            onNavigateToPresentHub = { destination = AppDestination.PRESENT_HUB },
                            onNavigateToAnnotate = {
                                if (historyList.isNotEmpty()) {
                                    readerViewModel.openDocument(Uri.parse(historyList.first().uri))
                                    destination = AppDestination.EDITOR
                                } else {
                                    openPdfLauncher.launch(arrayOf("application/pdf"))
                                }
                            },
                            onNavigateToOrganize = {
                                if (historyList.isNotEmpty()) {
                                    toolkitViewModel.loadPagesForManagement(Uri.parse(historyList.first().uri))
                                    destination = AppDestination.PAGE_MANAGER
                                } else {
                                    openPdfLauncher.launch(arrayOf("application/pdf"))
                                }
                            },
                            onNavigateToMerge = {
                                destination = AppDestination.MERGE_SPLIT
                            },
                            onNavigateToSplit = {
                                destination = AppDestination.MERGE_SPLIT
                            },
                            onNavigateToCompress = {
                                if (historyList.isNotEmpty()) {
                                    val uri = Uri.parse(historyList.first().uri)
                                    toolkitViewModel.compressPdf(uri, CompressionLevel.BALANCED, "compressed_${System.currentTimeMillis()}.pdf")
                                } else {
                                    openPdfLauncher.launch(arrayOf("application/pdf"))
                                }
                            },
                            onNavigateToImagesToPdf = {
                                imagesPickerLauncher.launch("image/*")
                            },
                            onToggleFavorite = { uri, fav ->
                                readerViewModel.toggleFavorite(uri, fav)
                            },
                            onSearchClick = {
                                destination = AppDestination.LIBRARY
                            },
                            onSettingsClick = {
                                destination = AppDestination.SETTINGS
                            }
                        )
                    }

                    AppDestination.PRESENT_HUB -> {
                        PresentationHubScreen(
                            presentations = historyList,
                            preferences = preferences,
                            onOpenPdfPicker = { openPdfLauncher.launch(arrayOf("application/pdf")) },
                            onStartPresentation = { uri ->
                                presentationViewModel.openPresentation(uri)
                                destination = AppDestination.PRESENTATION_PLAYER
                            },
                            onToggleKeepAwake = { app.preferencesManager.setKeepScreenAwake(it) },
                            onToggleVolumeNav = { app.preferencesManager.setVolumeNavigation(it) },
                            onToggleTransition = { app.preferencesManager.setPageTransition(it) },
                            onSelectLaserColor = { app.preferencesManager.setLaserColor(it) },
                            onToggleFavorite = { uri, fav -> readerViewModel.toggleFavorite(uri, fav) }
                        )
                    }

                    AppDestination.TOOLKIT -> {
                        ToolkitScreen(
                            onPresentClick = { destination = AppDestination.PRESENT_HUB },
                            onReaderClick = {
                                if (historyList.isNotEmpty()) {
                                    openDocumentFromUri(Uri.parse(historyList.first().uri), false)
                                    destination = AppDestination.READER
                                } else {
                                    openPdfLauncher.launch(arrayOf("application/pdf"))
                                }
                            },
                            onAnnotateClick = {
                                if (historyList.isNotEmpty()) {
                                    readerViewModel.openDocument(Uri.parse(historyList.first().uri))
                                    destination = AppDestination.EDITOR
                                } else {
                                    openPdfLauncher.launch(arrayOf("application/pdf"))
                                }
                            },
                            onOrganizeClick = {
                                if (historyList.isNotEmpty()) {
                                    toolkitViewModel.loadPagesForManagement(Uri.parse(historyList.first().uri))
                                    destination = AppDestination.PAGE_MANAGER
                                } else {
                                    openPdfLauncher.launch(arrayOf("application/pdf"))
                                }
                            },
                            onMergeClick = { destination = AppDestination.MERGE_SPLIT },
                            onSplitClick = { destination = AppDestination.MERGE_SPLIT },
                            onCompressClick = {
                                if (historyList.isNotEmpty()) {
                                    val uri = Uri.parse(historyList.first().uri)
                                    toolkitViewModel.compressPdf(uri, CompressionLevel.BALANCED, "compressed_${System.currentTimeMillis()}.pdf")
                                } else {
                                    openPdfLauncher.launch(arrayOf("application/pdf"))
                                }
                            },
                            onImagesToPdfClick = {
                                destination = AppDestination.IMAGE_PDF
                            },
                            onPdfToImagesClick = {
                                destination = AppDestination.IMAGE_PDF
                            }
                        )
                    }

                    AppDestination.LIBRARY -> {
                        LibraryScreen(
                            historyList = historyList,
                            onOpenDocument = { uri, isPresentation ->
                                openDocumentFromUri(uri, isPresentation)
                                destination = if (isPresentation) AppDestination.PRESENTATION_PLAYER else AppDestination.READER
                            },
                            onToggleFavorite = { uri, fav -> readerViewModel.toggleFavorite(uri, fav) },
                            onDeleteHistoryItem = { uri -> readerViewModel.deleteHistoryItem(uri) }
                        )
                    }

                    AppDestination.PRESENTATION_PLAYER -> {
                        PresentationScreen(
                            state = presentationState,
                            pageTransition = preferences.pageTransition,
                            onNextPage = { presentationViewModel.nextPage() },
                            onPrevPage = { presentationViewModel.prevPage() },
                            onJumpToPage = { presentationViewModel.jumpToPage(it) },
                            onToggleControls = { presentationViewModel.toggleControlsVisibility() },
                            onToggleBlackout = { presentationViewModel.toggleBlackout() },
                            onToggleWhiteout = { presentationViewModel.toggleWhiteout() },
                            onToggleInvert = { presentationViewModel.toggleInvert() },
                            onToggleLaser = { presentationViewModel.toggleLaser() },
                            onLaserMoved = { x, y -> presentationViewModel.updateLaserPosition(x, y) },
                            onLaserDeactivated = { presentationViewModel.deactivateLaser() },
                            onExitPresentation = {
                                presentationViewModel.closePresentation()
                                destination = AppDestination.HOME
                            }
                        )
                    }

                    AppDestination.READER -> {
                        ReaderScreen(
                            state = readerState,
                            onBack = {
                                readerViewModel.closeDocument()
                                destination = AppDestination.HOME
                            },
                            onJumpToPage = { readerViewModel.jumpToPage(it) },
                            onToggleMode = { readerViewModel.setReaderMode(it) },
                            onLaunchPresentation = {
                                readerState.uri?.let { uri ->
                                    presentationViewModel.openPresentation(uri, readerState.currentPage)
                                    destination = AppDestination.PRESENTATION_PLAYER
                                }
                            },
                            onLaunchEditor = {
                                destination = AppDestination.EDITOR
                            },
                            onLoadPageBitmap = { page, callback ->
                                readerViewModel.renderPageForReader(page, callback = callback)
                            },
                            bookmarks = readerBookmarks,
                            onToggleBookmark = { readerViewModel.toggleBookmarkOnCurrentPage() },
                            onRemoveBookmark = { id -> readerViewModel.removeBookmark(id) },
                            onJumpToBookmark = { page -> readerViewModel.jumpToPage(page) }
                        )
                    }

                    AppDestination.EDITOR -> {
                        EditorScreen(
                            currentBitmap = readerState.currentBitmap,
                            currentPage = readerState.currentPage,
                            pageCount = readerState.pageCount,
                            onBack = { destination = AppDestination.READER },
                            onPrevPage = { readerViewModel.jumpToPage(readerState.currentPage - 1) },
                            onNextPage = { readerViewModel.jumpToPage(readerState.currentPage + 1) },
                            onSaveAnnotatedCopy = { strokesByPage ->
                                readerState.uri?.let { uri ->
                                    toolkitViewModel.saveAnnotatedCopy(
                                        sourceUri = uri,
                                        strokesByPage = strokesByPage,
                                        outputFileName = "annotated_${System.currentTimeMillis()}.pdf"
                                    )
                                    destination = AppDestination.READER
                                }
                            }
                        )
                    }

                    AppDestination.PAGE_MANAGER -> {
                        PageManagerScreen(
                            currentUri = readerState.uri,
                            pages = pageItems,
                            onBack = { destination = AppDestination.HOME },
                            onOpenDocument = { openPdfLauncher.launch(arrayOf("application/pdf")) },
                            onRotatePage = { toolkitViewModel.rotatePage(it) },
                            onToggleExcluded = { toolkitViewModel.togglePageExcluded(it) },
                            onExportOrganized = {
                                readerState.uri?.let { uri ->
                                    toolkitViewModel.exportOrganizedPages(uri, "organized_${System.currentTimeMillis()}.pdf")
                                    destination = AppDestination.HOME
                                }
                            }
                        )
                    }

                    AppDestination.MERGE_SPLIT -> {
                        MergeSplitScreen(
                            operationState = toolkitOperationState,
                            onBack = { destination = AppDestination.HOME },
                            onSelectFilesToMerge = { mergePickerLauncher.launch(arrayOf("application/pdf")) },
                            onExecuteMerge = { uris ->
                                toolkitViewModel.mergePdfs(uris, "merged_${System.currentTimeMillis()}.pdf")
                            },
                            onSelectSplitDocument = { openPdfLauncher.launch(arrayOf("application/pdf")) },
                            onExecuteSplit = { uri, pages ->
                                toolkitViewModel.splitPdf(uri, pages, "split_${System.currentTimeMillis()}.pdf")
                            }
                        )
                    }

                    AppDestination.IMAGE_PDF -> {
                        ImagePdfScreen(
                            operationState = toolkitOperationState,
                            onBack = { destination = AppDestination.HOME },
                            onSelectImages = { imagesPickerLauncher.launch("image/*") },
                            onConvertImagesToPdf = { uris ->
                                toolkitViewModel.imagesToPdf(uris, "photos_${System.currentTimeMillis()}.pdf")
                            },
                            onSelectPdfForImages = { openPdfLauncher.launch(arrayOf("application/pdf")) },
                            onExportPdfToImages = { uri, format ->
                                toolkitViewModel.pdfToImages(uri, format)
                            }
                        )
                    }

                    AppDestination.SETTINGS -> {
                        SettingsScreen(
                            preferences = preferences,
                            onBack = { destination = AppDestination.HOME },
                            onToggleKeepAwake = { app.preferencesManager.setKeepScreenAwake(it) },
                            onToggleVolumeNav = { app.preferencesManager.setVolumeNavigation(it) },
                            onToggleAutoHide = { app.preferencesManager.setAutoHideControls(it) },
                            onSelectLaserColor = { app.preferencesManager.setLaserColor(it) },
                            onSelectTransition = { app.preferencesManager.setPageTransition(it) },
                            onSelectAutoAdvance = { app.preferencesManager.setAutoAdvanceInterval(it) },
                            onToggleInvertColors = { app.preferencesManager.setInvertColors(it) }
                        )
                    }
                }
            }
        }
    }
}
