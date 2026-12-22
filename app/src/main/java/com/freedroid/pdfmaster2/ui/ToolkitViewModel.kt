package com.freedroid.pdfmaster2.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.freedroid.pdfmaster2.data.model.AnnotationStroke
import com.freedroid.pdfmaster2.data.model.CompressionLevel
import com.freedroid.pdfmaster2.data.model.PageItem
import com.freedroid.pdfmaster2.data.model.ToolkitOperationState
import com.freedroid.pdfmaster2.data.repository.PdfDocumentRepository
import com.freedroid.pdfmaster2.data.repository.PdfToolkitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ToolkitViewModel(
    private val toolkitRepository: PdfToolkitRepository,
    private val documentRepository: PdfDocumentRepository
) : ViewModel() {

    val operationState: StateFlow<ToolkitOperationState> = toolkitRepository.operationState

    private val _pageItems = MutableStateFlow<List<PageItem>>(emptyList())
    val pageItems: StateFlow<List<PageItem>> = _pageItems.asStateFlow()

    fun loadPagesForManagement(uri: Uri) {
        viewModelScope.launch {
            val result = documentRepository.openDocument(uri)
            if (result.isSuccess) {
                val total = result.getOrThrow()
                val items = (0 until total).map { index ->
                    PageItem(pageIndex = index)
                }
                _pageItems.value = items

                // Asynchronously populate thumbnails
                items.forEach { item ->
                    val thumb = documentRepository.renderPage(item.pageIndex, 240, 320, supersample = false)
                    _pageItems.value = _pageItems.value.map { current ->
                        if (current.pageIndex == item.pageIndex) current.copy(thumbnail = thumb) else current
                    }
                }
            }
        }
    }

    fun rotatePage(pageIndex: Int) {
        _pageItems.value = _pageItems.value.map {
            if (it.pageIndex == pageIndex) it.rotateClockwise() else it
        }
    }

    fun togglePageExcluded(pageIndex: Int) {
        _pageItems.value = _pageItems.value.map {
            if (it.pageIndex == pageIndex) it.toggleExcluded() else it
        }
    }

    fun exportOrganizedPages(uri: Uri, outputFileName: String) {
        viewModelScope.launch {
            toolkitRepository.exportOrganizedPages(uri, _pageItems.value, outputFileName)
        }
    }

    fun mergePdfs(uris: List<Uri>, outputFileName: String) {
        viewModelScope.launch {
            toolkitRepository.mergePdfs(uris, outputFileName)
        }
    }

    fun splitPdf(uri: Uri, pages: List<Int>, outputFileName: String) {
        viewModelScope.launch {
            toolkitRepository.splitPdf(uri, pages, outputFileName)
        }
    }

    fun compressPdf(uri: Uri, level: CompressionLevel, outputFileName: String) {
        viewModelScope.launch {
            toolkitRepository.compressPdf(uri, level, outputFileName)
        }
    }

    fun imagesToPdf(imageUris: List<Uri>, outputFileName: String) {
        viewModelScope.launch {
            toolkitRepository.imagesToPdf(imageUris, outputFileName)
        }
    }

    fun pdfToImages(pdfUri: Uri, format: Bitmap.CompressFormat) {
        viewModelScope.launch {
            toolkitRepository.pdfToImages(pdfUri, format)
        }
    }

    fun saveAnnotatedCopy(
        sourceUri: Uri,
        strokesByPage: Map<Int, List<AnnotationStroke>>,
        outputFileName: String
    ) {
        viewModelScope.launch {
            toolkitRepository.saveAnnotatedCopy(sourceUri, strokesByPage, outputFileName)
        }
    }
}
