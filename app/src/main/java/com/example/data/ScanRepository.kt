package com.example.data

import kotlinx.coroutines.flow.Flow

class ScanRepository(private val scanDao: ScanDao) {
    val allScans: Flow<List<ScanResult>> = scanDao.getAllScans()
    val topScans: Flow<List<ScanResult>> = scanDao.getTopScans()
    val averageScore: Flow<Float?> = scanDao.getAverageScore()
    val maxScore: Flow<Int?> = scanDao.getMaxScore()
    val totalCount: Flow<Int> = scanDao.getTotalCount()

    suspend fun insert(scanResult: ScanResult): Long = scanDao.insertScan(scanResult)
    suspend fun deleteById(id: Long) = scanDao.deleteScanById(id)
    suspend fun clearAll() = scanDao.clearAll()
}
