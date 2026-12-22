package com.freedroid.pdfmaster2.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentHistoryDao {
    @Query("SELECT * FROM document_history ORDER BY lastOpenedAt DESC")
    fun getAllHistory(): Flow<List<DocumentHistoryEntity>>

    @Query("SELECT * FROM document_history WHERE isFavorite = 1 ORDER BY lastOpenedAt DESC")
    fun getFavorites(): Flow<List<DocumentHistoryEntity>>

    @Query("SELECT * FROM document_history WHERE uri = :uri LIMIT 1")
    suspend fun getDocument(uri: String): DocumentHistoryEntity?

    @Query("SELECT * FROM document_history ORDER BY lastOpenedAt DESC LIMIT 1")
    suspend fun getLastOpenedDocument(): DocumentHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(document: DocumentHistoryEntity)

    @Query("UPDATE document_history SET lastPage = :page, lastOpenedAt = :timestamp, isPresentationModeLast = :isPresentation WHERE uri = :uri")
    suspend fun updateProgress(uri: String, page: Int, timestamp: Long = System.currentTimeMillis(), isPresentation: Boolean = false)

    @Query("UPDATE document_history SET isFavorite = :isFavorite WHERE uri = :uri")
    suspend fun setFavorite(uri: String, isFavorite: Boolean)

    @Query("DELETE FROM document_history WHERE uri = :uri")
    suspend fun deleteDocument(uri: String)
}
