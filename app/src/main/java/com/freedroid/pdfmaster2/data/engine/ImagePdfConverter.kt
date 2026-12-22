package com.freedroid.pdfmaster2.data.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

object ImagePdfConverter {

    suspend fun imagesToPdf(
        context: Context,
        imageUris: List<Uri>,
        outputFile: File,
        onProgress: (current: Int, total: Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val pdfDocument = PdfDocument()
        val resolver = context.contentResolver
        val total = imageUris.size

        val a4Width = 595
        val a4Height = 842

        try {
            for ((index, uri) in imageUris.withIndex()) {
                onProgress(index + 1, total)

                val bitmap = resolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                } ?: continue

                val isLandscape = bitmap.width > bitmap.height
                val (pageW, pageH) = if (isLandscape) a4Height to a4Width else a4Width to a4Height

                val pageInfo = PdfDocument.PageInfo.Builder(pageW, pageH, index + 1).create()
                val docPage = pdfDocument.startPage(pageInfo)
                val canvas = docPage.canvas

                canvas.drawColor(Color.WHITE)

                val margin = 24f
                val availW = pageW - margin * 2
                val availH = pageH - margin * 2

                val scale = min(availW / bitmap.width.toFloat(), availH / bitmap.height.toFloat())
                val drawW = bitmap.width * scale
                val drawH = bitmap.height * scale

                val left = (pageW - drawW) / 2f
                val top = (pageH - drawH) / 2f

                val destRect = Rect(left.toInt(), top.toInt(), (left + drawW).toInt(), (top + drawH).toInt())
                canvas.drawBitmap(bitmap, null, destRect, null)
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
            pdfDocument.close()
        }
    }

    suspend fun pdfToImages(
        context: Context,
        pdfUri: Uri,
        outputDir: File,
        format: Bitmap.CompressFormat = Bitmap.CompressFormat.PNG,
        onProgress: (current: Int, total: Int) -> Unit
    ): Result<List<File>> = withContext(Dispatchers.IO) {
        val fd = context.contentResolver.openFileDescriptor(pdfUri, "r")
            ?: return@withContext Result.failure(Exception("Cannot open PDF file"))

        val exportedFiles = mutableListOf<File>()
        val extension = if (format == Bitmap.CompressFormat.PNG) "png" else "jpg"

        try {
            val renderer = PdfRenderer(fd)
            val total = renderer.pageCount

            for (p in 0 until total) {
                onProgress(p + 1, total)

                val page = renderer.openPage(p)
                val factor = 2.0f
                val w = (page.width * factor).toInt()
                val h = (page.height * factor).toInt()

                val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                page.close()

                val outFile = File(outputDir, "page_${p + 1}.$extension")
                FileOutputStream(outFile).use { outStream ->
                    bitmap.compress(format, 95, outStream)
                }
                bitmap.recycle()
                exportedFiles.add(outFile)
            }
            Result.success(exportedFiles)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            try { fd.close() } catch (_: Exception) {}
        }
    }
}
