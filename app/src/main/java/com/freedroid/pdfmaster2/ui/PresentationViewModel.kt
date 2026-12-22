package com.freedroid.pdfmaster2.ui

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.view.KeyEvent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.freedroid.pdfmaster2.data.model.PresentationState
import com.freedroid.pdfmaster2.data.prefs.AutoAdvanceInterval
import com.freedroid.pdfmaster2.data.prefs.PreferencesManager
import com.freedroid.pdfmaster2.data.repository.PdfDocumentRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PresentationViewModel(
    private val repository: PdfDocumentRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _state = MutableStateFlow(PresentationState())
    val state: StateFlow<PresentationState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var autoHideJob: Job? = null
    private var autoAdvanceJob: Job? = null

    val preferences = preferencesManager.preferences

    fun openPresentation(uri: Uri, startPage: Int = -1) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null, uri = uri)
            val result = repository.openDocument(uri)
            if (result.isSuccess) {
                val total = result.getOrThrow()
                val targetPage = if (startPage in 0 until total) startPage else repository.currentPage.value.coerceIn(0, total - 1)
                _state.value = _state.value.copy(
                    isLoaded = true,
                    isLoading = false,
                    fileName = repository.fileName,
                    pageCount = total,
                    currentPage = targetPage,
                    areControlsVisible = true,
                    sessionElapsedSeconds = 0L
                )
                renderCurrentPage()
                startSessionTimer()
                scheduleAutoHide()
                startAutoAdvanceIfConfigured()
            } else {
                _state.value = _state.value.copy(
                    isLoading = false,
                    isLoaded = false,
                    error = result.exceptionOrNull()?.message ?: "Failed to open document"
                )
            }
        }
    }

    fun nextPage() {
        val s = _state.value
        if (s.currentPage < s.pageCount - 1) {
            val nextIndex = s.currentPage + 1
            _state.value = s.copy(currentPage = nextIndex)
            renderCurrentPage()
            persistProgress(nextIndex)
            scheduleAutoHide()
        }
    }

    fun prevPage() {
        val s = _state.value
        if (s.currentPage > 0) {
            val prevIndex = s.currentPage - 1
            _state.value = s.copy(currentPage = prevIndex)
            renderCurrentPage()
            persistProgress(prevIndex)
            scheduleAutoHide()
        }
    }

    fun jumpToPage(pageIndex: Int) {
        val s = _state.value
        if (pageIndex in 0 until s.pageCount && pageIndex != s.currentPage) {
            _state.value = s.copy(currentPage = pageIndex)
            renderCurrentPage()
            persistProgress(pageIndex)
            scheduleAutoHide()
        }
    }

    fun toggleControlsVisibility() {
        val current = _state.value.areControlsVisible
        _state.value = _state.value.copy(areControlsVisible = !current)
        if (!current) {
            scheduleAutoHide()
        }
    }

    fun toggleBlackout() {
        _state.value = _state.value.copy(isBlackout = !_state.value.isBlackout, isWhiteout = false)
        scheduleAutoHide()
    }

    fun toggleWhiteout() {
        _state.value = _state.value.copy(isWhiteout = !_state.value.isWhiteout, isBlackout = false)
        scheduleAutoHide()
    }

    fun toggleInvert() {
        _state.value = _state.value.copy(isInverted = !_state.value.isInverted)
        scheduleAutoHide()
    }

    fun toggleLaser() {
        _state.value = _state.value.copy(isLaserActive = !_state.value.isLaserActive)
        scheduleAutoHide()
    }

    fun updateLaserPosition(x: Float, y: Float) {
        _state.value = _state.value.copy(laserX = x, laserY = y)
    }

    fun deactivateLaser() {
        _state.value = _state.value.copy(laserX = 0f, laserY = 0f)
    }

    fun onKeyDown(keyCode: Int): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_DOWN,
            KeyEvent.KEYCODE_PAGE_DOWN,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_SPACE -> {
                nextPage()
                true
            }
            KeyEvent.KEYCODE_VOLUME_UP,
            KeyEvent.KEYCODE_PAGE_UP,
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                prevPage()
                true
            }
            KeyEvent.KEYCODE_B -> {
                toggleBlackout()
                true
            }
            KeyEvent.KEYCODE_W -> {
                toggleWhiteout()
                true
            }
            KeyEvent.KEYCODE_I -> {
                toggleInvert()
                true
            }
            else -> false
        }
    }

    private fun renderCurrentPage() {
        val page = _state.value.currentPage
        viewModelScope.launch {
            // Render current page at adaptive high resolution (1920x1080 bounding box supersampled)
            val current = repository.renderPage(page, 1920, 1080)
            _state.value = _state.value.copy(currentBitmap = current)

            // Pre-render adjacent slides
            if (page + 1 < _state.value.pageCount) {
                val next = repository.renderPage(page + 1, 1920, 1080)
                _state.value = _state.value.copy(nextBitmap = next)
            }
            if (page - 1 >= 0) {
                val prev = repository.renderPage(page - 1, 1920, 1080)
                _state.value = _state.value.copy(prevBitmap = prev)
            }
        }
    }

    private fun persistProgress(page: Int) {
        viewModelScope.launch {
            repository.updatePageProgress(page, isPresentation = true)
        }
    }

    private fun startSessionTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                _state.value = _state.value.copy(
                    sessionElapsedSeconds = _state.value.sessionElapsedSeconds + 1
                )
            }
        }
    }

    private fun scheduleAutoHide() {
        autoHideJob?.cancel()
        if (!preferences.value.autoHideControls) return
        val timeoutMs = (preferences.value.autoHideTimeoutSec * 1000L).coerceAtLeast(1500L)
        autoHideJob = viewModelScope.launch {
            delay(timeoutMs)
            _state.value = _state.value.copy(areControlsVisible = false)
        }
    }

    private fun startAutoAdvanceIfConfigured() {
        autoAdvanceJob?.cancel()
        val interval = preferences.value.autoAdvanceInterval
        if (interval != AutoAdvanceInterval.OFF) {
            autoAdvanceJob = viewModelScope.launch {
                while (isActive) {
                    delay(interval.seconds * 1000L)
                    nextPage()
                }
            }
        }
    }

    fun dismissError() {
        _state.value = _state.value.copy(error = null)
    }

    fun closePresentation() {
        timerJob?.cancel()
        autoHideJob?.cancel()
        autoAdvanceJob?.cancel()
        _state.value = PresentationState()
    }

    override fun onCleared() {
        super.onCleared()
        closePresentation()
    }
}
