package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_results")
data class ScanResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scorePercent: Int, // 1 to 100
    val symmetryScore: Int,
    val harmonyScore: Int,
    val glowScore: Int,
    val expressionScore: Int,
    val imagePath: String?, // local file path
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = ""
)
