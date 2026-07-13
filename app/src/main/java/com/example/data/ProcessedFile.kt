package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "processed_files")
data class ProcessedFile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // "PDF", "IMAGE", "SLIDE_DECK", "SPREADSHEET"
    val timestamp: Long = System.currentTimeMillis(),
    val details: String, // e.g., "4K Upscaled", "OCR Processed", "3 Slides"
    val contentJson: String = "", // Holds serialized content (e.g. presentation slides, spreadsheet rows, or OCR text)
    val folderId: Int? = null // Association with a Folder. Null if in Root list
)

@Dao
interface ProcessedFileDao {
    @Query("SELECT * FROM processed_files ORDER BY timestamp DESC")
    fun getAllFiles(): Flow<List<ProcessedFile>>

    @Query("SELECT * FROM processed_files WHERE id = :id")
    suspend fun getFileById(id: Int): ProcessedFile?

    @Query("SELECT * FROM processed_files WHERE folderId = :folderId ORDER BY timestamp DESC")
    fun getFilesByFolder(folderId: Int): Flow<List<ProcessedFile>>

    @Query("SELECT * FROM processed_files WHERE folderId IS NULL ORDER BY timestamp DESC")
    fun getFilesWithoutFolder(): Flow<List<ProcessedFile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: ProcessedFile): Long

    @Query("UPDATE processed_files SET folderId = :folderId WHERE id = :fileId")
    suspend fun updateFileFolder(fileId: Int, folderId: Int?)

    @Query("DELETE FROM processed_files WHERE id = :id")
    suspend fun deleteFileById(id: Int)

    @Query("DELETE FROM processed_files")
    suspend fun deleteAllFiles()
}
