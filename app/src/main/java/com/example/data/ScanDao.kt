package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {
    @Query("SELECT * FROM scan_results ORDER BY timestamp DESC")
    fun getAllScans(): Flow<List<ScanResult>>

    @Query("SELECT * FROM scan_results ORDER BY scorePercent DESC")
    fun getTopScans(): Flow<List<ScanResult>>

    @Query("SELECT AVG(scorePercent) FROM scan_results")
    fun getAverageScore(): Flow<Float?>

    @Query("SELECT MAX(scorePercent) FROM scan_results")
    fun getMaxScore(): Flow<Int?>

    @Query("SELECT COUNT(*) FROM scan_results")
    fun getTotalCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(scanResult: ScanResult): Long

    @Query("DELETE FROM scan_results WHERE id = :id")
    suspend fun deleteScanById(id: Long)

    @Query("DELETE FROM scan_results")
    suspend fun clearAll()
}
