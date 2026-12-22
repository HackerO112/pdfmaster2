package com.freedroid.pdfmaster2.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "document_history")
data class DocumentHistoryEntity(
    @PrimaryKey val uri: String,
    val fileName: String,
    val pageCount: Int,
    val lastPage: Int = 0,
    val fileSizeBytes: Long = 0L,
    val lastOpenedAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val isPresentationModeLast: Boolean = false
)
