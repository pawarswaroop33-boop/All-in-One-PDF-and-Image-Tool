package com.example.data

import kotlinx.coroutines.flow.Flow

class ProcessedFileRepository(
    private val dao: ProcessedFileDao,
    private val folderDao: FolderDao
) {
    val allFiles: Flow<List<ProcessedFile>> = dao.getAllFiles()
    val allFolders: Flow<List<Folder>> = folderDao.getAllFolders()

    suspend fun getFileById(id: Int): ProcessedFile? {
        return dao.getFileById(id)
    }

    fun getFilesByFolder(folderId: Int): Flow<List<ProcessedFile>> {
        return dao.getFilesByFolder(folderId)
    }

    fun getFilesWithoutFolder(): Flow<List<ProcessedFile>> {
        return dao.getFilesWithoutFolder()
    }

    suspend fun insertFile(file: ProcessedFile): Long {
        return dao.insertFile(file)
    }

    suspend fun updateFileFolder(fileId: Int, folderId: Int?) {
        dao.updateFileFolder(fileId, folderId)
    }

    suspend fun deleteFileById(id: Int) {
        dao.deleteFileById(id)
    }

    suspend fun deleteAllFiles() {
        dao.deleteAllFiles()
    }

    suspend fun insertFolder(folder: Folder): Long {
        return folderDao.insertFolder(folder)
    }

    suspend fun deleteFolderById(id: Int) {
        folderDao.deleteFolderById(id)
    }
}
