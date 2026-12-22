package com.freedroid.pdfmaster2.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.freedroid.pdfmaster2.data.db.BookmarkEntity
import com.freedroid.pdfmaster2.data.db.DocumentHistoryEntity
import com.freedroid.pdfmaster2.data.model.ReaderMode
import com.freedroid.pdfmaster2.data.prefs.PreferencesManager
import com.freedroid.pdfmaster2.data.repository.PdfDocumentRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ReaderUiState(
    val uri: Uri? = null,
    val fileName: String = "",
    val pageCount: Int = 0,
    val currentPage: Int = 0,
    val isLoading: Boolean = false,
    val isLoaded: Boolean = false,
    val currentBitmap: Bitmap? = null,
    val readerMode: ReaderMode = ReaderMode.CONTINUOUS_VERTICAL,
    val zoomScale: Float = 1.0f,
    val error: String? = null
)

class PdfReaderViewModel(
    private val repository: PdfDocumentRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    val history = repository.getAllHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var bookmarkJob: Job? = null
    private val _bookmarks = MutableStateFlow<List<BookmarkEntity>>(emptyList())
    val bookmarks: StateFlow<List<BookmarkEntity>> = _bookmarks.asStateFlow()

    val preferences = preferencesManager.preferences

    fun openDocument(uri: Uri, startPage: Int = -1) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null, uri = uri)
            val result = repository.openDocument(uri)
            if (result.isSuccess) {
                val total = result.getOrThrow()
                val targetPage = if (startPage in 0 until total) startPage else repository.currentPage.value.coerceIn(0, total - 1)
                _uiState.value = _uiState.value.copy(
                    isLoaded = true,
                    isLoading = false,
                    fileName = repository.fileName,
                    pageCount = total,
                    currentPage = targetPage,
                    readerMode = preferences.value.defaultReaderMode
                )
                renderPage(targetPage)
                bookmarkJob?.cancel()
                bookmarkJob = viewModelScope.launch {
                    repository.getBookmarks(uri.toString()).collect { _bookmarks.value = it }
                }
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isLoaded = false,
                    error = result.exceptionOrNull()?.message ?: "Failed to open document"
                )
            }
        }
    }

    fun jumpToPage(page: Int) {
        val s = _uiState.value
        if (page in 0 until s.pageCount) {
            _uiState.value = s.copy(currentPage = page)
            renderPage(page)
            viewModelScope.launch {
                repository.updatePageProgress(page)
            }
        }
    }

    fun setReaderMode(mode: ReaderMode) {
        _uiState.value = _uiState.value.copy(readerMode = mode)
        preferencesManager.setDefaultReaderMode(mode)
    }

    fun toggleBookmarkOnCurrentPage() {
        val state = _uiState.value
        val uri = state.uri?.toString() ?: return
        val page = state.currentPage
        viewModelScope.launch {
            val existing = _bookmarks.value.firstOrNull { it.pageNumber == page }
            if (existing != null) {
                repository.removeBookmark(existing.id)
            } else {
                repository.addBookmark(uri, page, "Page ${page + 1}")
            }
        }
    }

    fun removeBookmark(id: Long) {
        viewModelScope.launch {
            repository.removeBookmark(id)
        }
    }

    fun toggleFavorite(uri: String, isFav: Boolean) {
        viewModelScope.launch {
            repository.setFavorite(uri, isFav)
        }
    }

    fun deleteHistoryItem(uri: String) {
        viewModelScope.launch {
            repository.deleteHistoryItem(uri)
        }
    }

    fun renderPageForReader(pageIndex: Int, width: Int = 1200, height: Int = 1800, callback: (Bitmap?) -> Unit) {
        viewModelScope.launch {
            val bitmap = repository.renderPage(pageIndex, width, height)
            callback(bitmap)
        }
    }

    private fun renderPage(page: Int) {
        viewModelScope.launch {
            val bmp = repository.renderPage(page, 1400, 2000)
            _uiState.value = _uiState.value.copy(currentBitmap = bmp)
        }
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun closeDocument() {
        bookmarkJob?.cancel()
        _bookmarks.value = emptyList()
        viewModelScope.launch {
            repository.closeDocument()
            _uiState.value = ReaderUiState()
        }
    }
}
