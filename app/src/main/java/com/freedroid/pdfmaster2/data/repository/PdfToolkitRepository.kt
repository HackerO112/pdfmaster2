package com.freedroid.pdfmaster2.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.freedroid.pdfmaster2.data.engine.ImagePdfConverter
import com.freedroid.pdfmaster2.data.engine.PdfCompressEngine
import com.freedroid.pdfmaster2.data.engine.PdfEditorEngine
import com.freedroid.pdfmaster2.data.engine.PdfMergeSplitEngine
import com.freedroid.pdfmaster2.data.model.AnnotationStroke
import com.freedroid.pdfmaster2.data.model.CompressionLevel
import com.freedroid.pdfmaster2.data.model.PageItem
import com.freedroid.pdfmaster2.data.model.ToolkitOperationState
import com.freedroid.pdfmaster2.util.SafFileHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class PdfToolkitRepository(private val context: Context) {

    private val _operationState = MutableStateFlow<ToolkitOperationState>(ToolkitOperationState.Idle)
    val operationState: StateFlow<ToolkitOperationState> = _operationState.asStateFlow()

    fun resetState() {
        _operationState.value = ToolkitOperationState.Idle
    }

    suspend fun mergePdfs(uris: List<Uri>, outputFileName: String): Result<File> {
        val destFile = File(SafFileHelper.getExportDirectory(context), outputFileName)
        _operationState.value = ToolkitOperationState.Processing(0f, "Merging documents...")
        val result = PdfMergeSplitEngine.mergeDocuments(context, uris, destFile) { current, total ->
            val progress = current.toFloat() / total.coerceAtLeast(1)
            _operationState.value = ToolkitOperationState.Processing(progress, "Merging page $current of $total...")
        }
        if (result.isSuccess) {
            _operationState.value = ToolkitOperationState.Success(destFile, "Merged ${uris.size} files into $outputFileName")
        } else {
            _operationState.value = ToolkitOperationState.Error(result.exceptionOrNull()?.message ?: "Merge failed")
        }
        return result
    }

    suspend fun splitPdf(uri: Uri, pages: List<Int>, outputFileName: String): Result<File> {
        val destFile = File(SafFileHelper.getExportDirectory(context), outputFileName)
        _operationState.value = ToolkitOperationState.Processing(0f, "Splitting pages...")
        val result = PdfMergeSplitEngine.splitDocument(context, uri, pages, destFile) { current, total ->
            val progress = current.toFloat() / total.coerceAtLeast(1)
            _operationState.value = ToolkitOperationState.Processing(progress, "Extracting page $current of $total...")
        }
        if (result.isSuccess) {
            _operationState.value = ToolkitOperationState.Success(destFile, "Extracted ${pages.size} pages into $outputFileName")
        } else {
            _operationState.value = ToolkitOperationState.Error(result.exceptionOrNull()?.message ?: "Split failed")
        }
        return result
    }

    suspend fun exportOrganizedPages(uri: Uri, pages: List<PageItem>, outputFileName: String): Result<File> {
        val destFile = File(SafFileHelper.getExportDirectory(context), outputFileName)
        _operationState.value = ToolkitOperationState.Processing(0f, "Organizing pages...")
        val result = PdfMergeSplitEngine.exportReorderedDocument(context, uri, pages, destFile) { current, total ->
            val progress = current.toFloat() / total.coerceAtLeast(1)
            _operationState.value = ToolkitOperationState.Processing(progress, "Rendering page $current of $total...")
        }
        if (result.isSuccess) {
            _operationState.value = ToolkitOperationState.Success(destFile, "Exported organized document to $outputFileName")
        } else {
            _operationState.value = ToolkitOperationState.Error(result.exceptionOrNull()?.message ?: "Organization export failed")
        }
        return result
    }

    suspend fun compressPdf(uri: Uri, level: CompressionLevel, outputFileName: String): Result<File> {
        val destFile = File(SafFileHelper.getExportDirectory(context), outputFileName)
        _operationState.value = ToolkitOperationState.Processing(0f, "Compressing document (${level.label})...")
        val result = PdfCompressEngine.compressDocument(context, uri, level, destFile) { current, total ->
            val progress = current.toFloat() / total.coerceAtLeast(1)
            _operationState.value = ToolkitOperationState.Processing(progress, "Compressing page $current of $total...")
        }
        if (result.isSuccess) {
            val originalSize = SafFileHelper.getFileSize(context, uri)
            val newSize = destFile.length()
            val ratio = if (originalSize > 0) ((1f - (newSize.toFloat() / originalSize)) * 100f).toInt() else 0
            _operationState.value = ToolkitOperationState.Success(destFile, "Compressed by $ratio%! Output: $outputFileName")
        } else {
            _operationState.value = ToolkitOperationState.Error(result.exceptionOrNull()?.message ?: "Compression failed")
        }
        return result
    }

    suspend fun imagesToPdf(imageUris: List<Uri>, outputFileName: String): Result<File> {
        val destFile = File(SafFileHelper.getExportDirectory(context), outputFileName)
        _operationState.value = ToolkitOperationState.Processing(0f, "Creating PDF from images...")
        val result = ImagePdfConverter.imagesToPdf(context, imageUris, destFile) { current, total ->
            val progress = current.toFloat() / total.coerceAtLeast(1)
            _operationState.value = ToolkitOperationState.Processing(progress, "Adding image $current of $total...")
        }
        if (result.isSuccess) {
            _operationState.value = ToolkitOperationState.Success(destFile, "Created PDF with ${imageUris.size} images: $outputFileName")
        } else {
            _operationState.value = ToolkitOperationState.Error(result.exceptionOrNull()?.message ?: "Image to PDF failed")
        }
        return result
    }

    suspend fun pdfToImages(pdfUri: Uri, format: Bitmap.CompressFormat): Result<List<File>> {
        val exportDir = File(SafFileHelper.getExportDirectory(context), "images_${System.currentTimeMillis()}")
        if (!exportDir.exists()) exportDir.mkdirs()
        _operationState.value = ToolkitOperationState.Processing(0f, "Exporting pages as images...")
        val result = ImagePdfConverter.pdfToImages(context, pdfUri, exportDir, format) { current, total ->
            val progress = current.toFloat() / total.coerceAtLeast(1)
            _operationState.value = ToolkitOperationState.Processing(progress, "Exporting page $current of $total...")
        }
        if (result.isSuccess) {
            _operationState.value = ToolkitOperationState.Success(exportDir, "Exported ${result.getOrThrow().size} images to ${exportDir.name}")
        } else {
            _operationState.value = ToolkitOperationState.Error(result.exceptionOrNull()?.message ?: "PDF to Images failed")
        }
        return result
    }

    suspend fun saveAnnotatedCopy(
        sourceUri: Uri,
        strokesByPage: Map<Int, List<AnnotationStroke>>,
        outputFileName: String
    ): Result<File> {
        val destFile = File(SafFileHelper.getExportDirectory(context), outputFileName)
        _operationState.value = ToolkitOperationState.Processing(0f, "Saving annotated PDF copy...")
        val result = PdfEditorEngine.saveAnnotatedCopy(context, sourceUri, strokesByPage, destFile) { current, total ->
            val progress = current.toFloat() / total.coerceAtLeast(1)
            _operationState.value = ToolkitOperationState.Processing(progress, "Rendering annotations on page $current of $total...")
        }
        if (result.isSuccess) {
            _operationState.value = ToolkitOperationState.Success(destFile, "Saved annotated copy to $outputFileName")
        } else {
            _operationState.value = ToolkitOperationState.Error(result.exceptionOrNull()?.message ?: "Save annotated copy failed")
        }
        return result
    }
}
