package com.freedroid.pdfmaster2.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.freedroid.pdfmaster2.data.db.BookmarkDao
import com.freedroid.pdfmaster2.data.db.BookmarkEntity
import com.freedroid.pdfmaster2.data.db.DocumentHistoryDao
import com.freedroid.pdfmaster2.data.db.DocumentHistoryEntity
import com.freedroid.pdfmaster2.data.engine.PdfRendererEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class PdfDocumentRepository(
    private val context: Context,
    private val historyDao: DocumentHistoryDao,
    private val bookmarkDao: BookmarkDao
) {
    private val engine = PdfRendererEngine()

    private val _currentDocumentUri = MutableStateFlow<Uri?>(null)

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    val pageCount: Int
        get() = engine.pageCount

    val fileName: String
        get() = engine.fileName

    val fileSizeBytes: Long
        get() = engine.fileSizeBytes

    fun getAllHistory(): Flow<List<DocumentHistoryEntity>> = historyDao.getAllHistory()

    fun getFavorites(): Flow<List<DocumentHistoryEntity>> = historyDao.getFavorites()

    suspend fun getLastOpenedDocument(): DocumentHistoryEntity? = historyDao.getLastOpenedDocument()

    suspend fun openDocument(uri: Uri): Result<Int> {
        val result = engine.open(context, uri)
        if (result.isSuccess) {
            _currentDocumentUri.value = uri
            val count = result.getOrThrow()
            val existing = historyDao.getDocument(uri.toString())
            val initialPage = existing?.lastPage?.coerceIn(0, (count - 1).coerceAtLeast(0)) ?: 0
            _currentPage.value = initialPage

            historyDao.insertOrUpdate(
                DocumentHistoryEntity(
                    uri = uri.toString(),
                    fileName = engine.fileName,
                    pageCount = count,
                    lastPage = initialPage,
                    fileSizeBytes = engine.fileSizeBytes,
                    lastOpenedAt = System.currentTimeMillis(),
                    isFavorite = existing?.isFavorite ?: false
                )
            )
        }
        return result
    }

    suspend fun renderPage(pageIndex: Int, targetWidth: Int, targetHeight: Int, supersample: Boolean = true): Bitmap? =
        engine.renderPage(pageIndex, targetWidth, targetHeight, supersample)

    suspend fun updatePageProgress(pageIndex: Int, isPresentation: Boolean = false) {
        _currentPage.value = pageIndex
        _currentDocumentUri.value?.let { uri ->
            historyDao.updateProgress(uri.toString(), pageIndex, System.currentTimeMillis(), isPresentation)
        }
    }

    suspend fun setFavorite(uri: String, isFavorite: Boolean) {
        historyDao.setFavorite(uri, isFavorite)
    }

    suspend fun deleteHistoryItem(uri: String) {
        historyDao.deleteDocument(uri)
    }

    fun getBookmarks(uri: String): Flow<List<BookmarkEntity>> =
        bookmarkDao.getBookmarksForDocument(uri)

    suspend fun addBookmark(uri: String, page: Int, title: String) {
        bookmarkDao.addBookmark(BookmarkEntity(documentUri = uri, pageNumber = page, title = title))
    }

    suspend fun removeBookmark(id: Long) {
        bookmarkDao.deleteBookmark(id)
    }

    suspend fun closeDocument() {
        _currentDocumentUri.value = null
        _currentPage.value = 0
        engine.close()
    }
}
