package com.freedroid.pdfmaster2.data.engine

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import kotlin.math.min
import kotlin.math.roundToInt

data class PageDimensions(val width: Int, val height: Int)

private data class CacheKey(val pageIndex: Int, val width: Int, val height: Int)

class PdfRendererEngine {
    private var pdfRenderer: PdfRenderer? = null
    private var fileDescriptor: ParcelFileDescriptor? = null
    private val mutex = Mutex()

    private val pageCache = object : LruCache<CacheKey, Bitmap>(16) {
        override fun sizeOf(key: CacheKey, value: Bitmap): Int = 1
    }

    val pageCount: Int
        get() = pdfRenderer?.pageCount ?: 0

    var currentUri: Uri? = null
        private set

    var fileName: String = ""
        private set

    var fileSizeBytes: Long = 0L
        private set

    suspend fun open(context: Context, uri: Uri): Result<Int> = mutex.withLock {
        withContext(Dispatchers.IO) {
            try {
                closeInternal()
                val resolver = context.contentResolver

                try {
                    resolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {}

                val fd = resolver.openFileDescriptor(uri, "r")
                    ?: return@withContext Result.failure(IOException("Unable to open PDF file descriptor"))

                try {
                    val renderer = PdfRenderer(fd)
                    if (renderer.pageCount <= 0) {
                        renderer.close()
                        fd.close()
                        return@withContext Result.failure(IOException("PDF contains no pages"))
                    }
                    fileDescriptor = fd
                    pdfRenderer = renderer
                    currentUri = uri
                    fileName = resolveFileName(context, uri)
                    fileSizeBytes = resolveFileSize(context, uri, fd)
                    pageCache.evictAll()
                    Result.success(renderer.pageCount)
                } catch (e: SecurityException) {
                    try { fd.close() } catch (_: Exception) {}
                    Result.failure(SecurityException("This document is password protected."))
                } catch (e: Exception) {
                    try { fd.close() } catch (_: Exception) {}
                    Result.failure(IOException("Invalid or damaged PDF document: ${e.message}"))
                }
            } catch (e: FileNotFoundException) {
                Result.failure(IOException("Document not found. It may have been moved or deleted."))
            } catch (e: SecurityException) {
                Result.failure(e)
            } catch (e: Exception) {
                Result.failure(IOException("Failed to open document: ${e.message}"))
            }
        }
    }

    suspend fun getDimensions(pageIndex: Int): PageDimensions? = mutex.withLock {
        withContext(Dispatchers.IO) {
            val renderer = pdfRenderer ?: return@withContext null
            if (pageIndex !in 0 until renderer.pageCount) return@withContext null
            renderer.openPage(pageIndex).use { page ->
                PageDimensions(page.width, page.height)
            }
        }
    }

    suspend fun renderPage(
        pageIndex: Int,
        targetWidth: Int,
        targetHeight: Int,
        supersample: Boolean = true
    ): Bitmap? = mutex.withLock {
        withContext(Dispatchers.IO) {
            val renderer = pdfRenderer ?: return@withContext null
            if (pageIndex !in 0 until renderer.pageCount) return@withContext null
            if (targetWidth <= 0 || targetHeight <= 0) return@withContext null

            val cacheKey = CacheKey(pageIndex, targetWidth, targetHeight)
            pageCache.get(cacheKey)?.let { cached ->
                if (!cached.isRecycled) return@withContext cached
            }

            try {
                renderer.openPage(pageIndex).use { page ->
                    val pw = page.width
                    val ph = page.height

                    val scaleX = targetWidth.toFloat() / pw
                    val scaleY = targetHeight.toFloat() / ph
                    val baseScale = min(scaleX, scaleY)
                    val factor = if (supersample) 1.5f else 1.0f

                    // Clamp to max 4096 px per dimension to support up to 4K/8K without OOM
                    val finalW = (pw * baseScale * factor).roundToInt().coerceIn(1, 4096)
                    val finalH = (ph * baseScale * factor).roundToInt().coerceIn(1, 4096)

                    val bitmap = Bitmap.createBitmap(finalW, finalH, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(Color.WHITE)

                    page.render(
                        bitmap,
                        null,
                        null,
                        PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                    )

                    pageCache.put(cacheKey, bitmap)
                    bitmap
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    suspend fun close() = mutex.withLock {
        withContext(Dispatchers.IO) {
            closeInternal()
        }
    }

    private fun closeInternal() {
        try {
            pageCache.evictAll()
            pdfRenderer?.close()
            pdfRenderer = null
            fileDescriptor?.close()
            fileDescriptor = null
            currentUri = null
            fileName = ""
            fileSizeBytes = 0L
        } catch (_: Exception) {}
    }

    private fun resolveFileName(context: Context, uri: Uri): String {
        var name = ""
        if (uri.scheme == "content") {
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (index >= 0) {
                            name = cursor.getString(index) ?: ""
                        }
                    }
                }
            } catch (_: Exception) {}
        }
        if (name.isBlank()) {
            name = uri.lastPathSegment ?: "document.pdf"
        }
        return name
    }

    private fun resolveFileSize(context: Context, uri: Uri, fd: ParcelFileDescriptor): Long {
        if (uri.scheme == "content") {
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (index >= 0) {
                            val size = cursor.getLong(index)
                            if (size > 0) return size
                        }
                    }
                }
            } catch (_: Exception) {}
        }
        return try {
            fd.statSize.coerceAtLeast(0L)
        } catch (_: Exception) {
            0L
        }
    }

    companion object {
        private val thumbnailMemoryCache = object : LruCache<String, Bitmap>(32) {
            override fun sizeOf(key: String, value: Bitmap): Int = 1
        }

        /**
         * Renders an isolated first-page thumbnail for any document URI, caching it in memory.
         * Used to render realistic page covers for recent documents.
         */
        suspend fun renderThumbnail(
            context: Context,
            uri: Uri,
            targetWidth: Int = 140,
            targetHeight: Int = 200
        ): Bitmap? = withContext(Dispatchers.IO) {
            val cacheKey = "${uri}_${targetWidth}x$targetHeight"
            thumbnailMemoryCache.get(cacheKey)?.let { cached ->
                if (!cached.isRecycled) return@withContext cached
            }

            try {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { fd ->
                    PdfRenderer(fd).use { renderer ->
                        if (renderer.pageCount > 0) {
                            renderer.openPage(0).use { page ->
                                val pw = page.width
                                val ph = page.height
                                val scale = min(targetWidth.toFloat() / pw, targetHeight.toFloat() / ph)
                                val w = (pw * scale).roundToInt().coerceAtLeast(1)
                                val h = (ph * scale).roundToInt().coerceAtLeast(1)

                                val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                                bitmap.eraseColor(Color.WHITE)
                                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                thumbnailMemoryCache.put(cacheKey, bitmap)
                                bitmap
                            }
                        } else null
                    }
                }
            } catch (_: Exception) {
                null
            }
        }
    }
}
