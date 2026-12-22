package com.freedroid.pdfmaster2.data.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import com.freedroid.pdfmaster2.data.model.CompressionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

object PdfCompressEngine {

    suspend fun compressDocument(
        context: Context,
        sourceUri: Uri,
        level: CompressionLevel,
        outputFile: File,
        onProgress: (current: Int, total: Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val fd = resolver.openFileDescriptor(sourceUri, "r")
            ?: return@withContext Result.failure(Exception("Cannot open document for compression"))

        val pdfDocument = PdfDocument()
        try {
            val renderer = PdfRenderer(fd)
            val total = renderer.pageCount

            for (p in 0 until total) {
                onProgress(p + 1, total)

                val page = renderer.openPage(p)
                val pw = page.width
                val ph = page.height

                val scale = level.dpi / 150f
                val targetW = (pw * scale).roundToInt().coerceAtLeast(1)
                val targetH = (ph * scale).roundToInt().coerceAtLeast(1)

                val rawBitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                rawBitmap.eraseColor(Color.WHITE)
                page.render(rawBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                page.close()

                val compressedStream = ByteArrayOutputStream()
                rawBitmap.compress(Bitmap.CompressFormat.JPEG, level.quality, compressedStream)
                rawBitmap.recycle()

                val compressedBitmap = BitmapFactory.decodeStream(ByteArrayInputStream(compressedStream.toByteArray()))
                val pageInfo = PdfDocument.PageInfo.Builder(pw, ph, p + 1).create()
                val docPage = pdfDocument.startPage(pageInfo)

                val destRect = android.graphics.Rect(0, 0, pw, ph)
                docPage.canvas.drawBitmap(compressedBitmap, null, destRect, null)
                compressedBitmap.recycle()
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
