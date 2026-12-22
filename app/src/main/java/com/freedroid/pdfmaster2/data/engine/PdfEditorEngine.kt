package com.freedroid.pdfmaster2.data.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.compose.ui.graphics.toArgb
import com.freedroid.pdfmaster2.data.model.AnnotationStroke
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object PdfEditorEngine {

    suspend fun saveAnnotatedCopy(
        context: Context,
        sourceUri: Uri,
        strokesByPage: Map<Int, List<AnnotationStroke>>,
        outputFile: File,
        onProgress: (Int, Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val fd = resolver.openFileDescriptor(sourceUri, "r")
            ?: return@withContext Result.failure(Exception("Cannot read source PDF"))

        val pdfDocument = PdfDocument()
        try {
            val renderer = PdfRenderer(fd)
            val totalPages = renderer.pageCount

            for (pageIndex in 0 until totalPages) {
                onProgress(pageIndex + 1, totalPages)

                val page = renderer.openPage(pageIndex)
                val pw = page.width
                val ph = page.height

                val baseBitmap = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888)
                baseBitmap.eraseColor(Color.WHITE)
                page.render(baseBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                page.close()

                val pageInfo = PdfDocument.PageInfo.Builder(pw, ph, pageIndex + 1).create()
                val docPage = pdfDocument.startPage(pageInfo)
                val canvas = docPage.canvas

                // Draw base page bitmap
                canvas.drawBitmap(baseBitmap, 0f, 0f, null)
                baseBitmap.recycle()

                // Render annotation strokes
                val strokes = strokesByPage[pageIndex] ?: emptyList()
                for (stroke in strokes) {
                    val paint = Paint().apply {
                        color = stroke.color.toArgb()
                        strokeWidth = stroke.strokeWidth
                        style = Paint.Style.STROKE
                        strokeCap = Paint.Cap.ROUND
                        strokeJoin = Paint.Join.ROUND
                        isAntiAlias = true
                        if (stroke.isHighlighter) {
                            alpha = 115
                        }
                    }
                    if (stroke.points.size > 1) {
                        val path = Path()
                        path.moveTo(stroke.points[0].x, stroke.points[0].y)
                        for (i in 1 until stroke.points.size) {
                            path.lineTo(stroke.points[i].x, stroke.points[i].y)
                        }
                        canvas.drawPath(path, paint)
                    }
                }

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
