package com.freedroid.pdfmaster2.data.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import com.freedroid.pdfmaster2.data.model.PageItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object PdfMergeSplitEngine {

    suspend fun mergeDocuments(
        context: Context,
        sourceUris: List<Uri>,
        outputFile: File,
        onProgress: (current: Int, total: Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val pdfDocument = PdfDocument()
        var globalPageNumber = 1

        try {
            var totalPageSum = 0
            for (uri in sourceUris) {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { fd ->
                    PdfRenderer(fd).use { renderer ->
                        totalPageSum += renderer.pageCount
                    }
                }
            }

            var processedCount = 0

            for (uri in sourceUris) {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { fd ->
                    PdfRenderer(fd).use { renderer ->
                        for (p in 0 until renderer.pageCount) {
                            processedCount++
                            onProgress(processedCount, totalPageSum)

                            val page = renderer.openPage(p)
                            val pw = page.width
                            val ph = page.height

                            val bitmap = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888)
                            bitmap.eraseColor(Color.WHITE)
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                            page.close()

                            val pageInfo = PdfDocument.PageInfo.Builder(pw, ph, globalPageNumber++).create()
                            val docPage = pdfDocument.startPage(pageInfo)
                            docPage.canvas.drawBitmap(bitmap, 0f, 0f, null)
                            bitmap.recycle()
                            pdfDocument.finishPage(docPage)
                        }
                    }
                }
            }

            FileOutputStream(outputFile).use { out ->
                pdfDocument.writeTo(out)
            }
            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            pdfDocument.close()
        }
    }

    suspend fun splitDocument(
        context: Context,
        sourceUri: Uri,
        pagesToInclude: List<Int>,
        outputFile: File,
        onProgress: (current: Int, total: Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val fd = resolver.openFileDescriptor(sourceUri, "r")
            ?: return@withContext Result.failure(Exception("Cannot open document"))

        val pdfDocument = PdfDocument()
        try {
            val renderer = PdfRenderer(fd)
            val sortedPages = pagesToInclude.filter { it in 0 until renderer.pageCount }.sorted()
            val total = sortedPages.size

            for ((outIndex, targetPage) in sortedPages.withIndex()) {
                onProgress(outIndex + 1, total)

                val page = renderer.openPage(targetPage)
                val pw = page.width
                val ph = page.height

                val bitmap = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                page.close()

                val pageInfo = PdfDocument.PageInfo.Builder(pw, ph, outIndex + 1).create()
                val docPage = pdfDocument.startPage(pageInfo)
                docPage.canvas.drawBitmap(bitmap, 0f, 0f, null)
                bitmap.recycle()
                pdfDocument.finishPage(docPage)
            }

            FileOutputStream(outputFile).use { out ->
                pdfDocument.writeTo(out)
            }
            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            try { fd.close() } catch (_: Exception) {}
            pdfDocument.close()
        }
    }

    suspend fun exportReorderedDocument(
        context: Context,
        sourceUri: Uri,
        pages: List<PageItem>,
        outputFile: File,
        onProgress: (current: Int, total: Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val activePages = pages.filterNot { it.isExcluded }
        if (activePages.isEmpty()) {
            return@withContext Result.failure(Exception("All pages are excluded from export"))
        }

        val resolver = context.contentResolver
        val fd = resolver.openFileDescriptor(sourceUri, "r")
            ?: return@withContext Result.failure(Exception("Cannot open source document"))

        val pdfDocument = PdfDocument()
        try {
            val renderer = PdfRenderer(fd)
            val total = activePages.size

            for ((outIndex, item) in activePages.withIndex()) {
                onProgress(outIndex + 1, total)

                val page = renderer.openPage(item.pageIndex)
                val pw = page.width
                val ph = page.height

                val baseBitmap = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888)
                baseBitmap.eraseColor(Color.WHITE)
                page.render(baseBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                page.close()

                val finalBitmap: Bitmap
                val finalW: Int
                val finalH: Int

                if (item.rotationDegrees != 0) {
                    val matrix = Matrix().apply { postRotate(item.rotationDegrees.toFloat()) }
                    finalBitmap = Bitmap.createBitmap(baseBitmap, 0, 0, pw, ph, matrix, true)
                    baseBitmap.recycle()
                    finalW = finalBitmap.width
                    finalH = finalBitmap.height
                } else {
                    finalBitmap = baseBitmap
                    finalW = pw
                    finalH = ph
                }

                val pageInfo = PdfDocument.PageInfo.Builder(finalW, finalH, outIndex + 1).create()
                val docPage = pdfDocument.startPage(pageInfo)
                docPage.canvas.drawBitmap(finalBitmap, 0f, 0f, null)
                finalBitmap.recycle()
                pdfDocument.finishPage(docPage)
            }

            FileOutputStream(outputFile).use { out ->
                pdfDocument.writeTo(out)
            }
            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            try { fd.close() } catch (_: Exception) {}
            pdfDocument.close()
        }
    }
}
