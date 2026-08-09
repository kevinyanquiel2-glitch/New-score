package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.analysis.BeautyAnalyzer
import com.example.data.AppDatabase
import com.example.data.ScanRepository
import com.example.data.ScanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class BeautiScoreViewModel(private val repository: ScanRepository) : ViewModel() {

    private val _isWelcomeVisible = MutableStateFlow(true)
    val isWelcomeVisible: StateFlow<Boolean> = _isWelcomeVisible.asStateFlow()

    private val _selectedTab = MutableStateFlow(1) // Default to Main/Record screen
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _currentAnalysisResult = MutableStateFlow<ScanResult?>(null)
    val currentAnalysisResult: StateFlow<ScanResult?> = _currentAnalysisResult.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    val allScans: StateFlow<List<ScanResult>> = repository.allScans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topScans: StateFlow<List<ScanResult>> = repository.topScans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val averageScore: StateFlow<Float?> = repository.averageScore
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val maxScore: StateFlow<Int?> = repository.maxScore
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val totalCount: StateFlow<Int> = repository.totalCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun acceptWelcome() {
        _isWelcomeVisible.value = false
    }

    fun showWelcomeAgain() {
        _isWelcomeVisible.value = true
    }

    fun setSelectedTab(index: Int) {
        _selectedTab.value = index
    }

    fun dismissCurrentResult() {
        _currentAnalysisResult.value = null
    }

    fun processCapturedBitmap(context: Context, bitmap: Bitmap) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            val analysis = withContext(Dispatchers.Default) {
                BeautyAnalyzer.analyzeFaceBitmap(bitmap)
            }

            val savedPath = withContext(Dispatchers.IO) {
                saveBitmapToLocalStorage(context, bitmap)
            }

            val result = ScanResult(
                scorePercent = analysis.scorePercent,
                symmetryScore = analysis.symmetryScore,
                harmonyScore = analysis.harmonyScore,
                glowScore = analysis.glowScore,
                expressionScore = analysis.expressionScore,
                imagePath = savedPath,
                timestamp = System.currentTimeMillis(),
                note = analysis.evaluationSummary
            )

            val id = repository.insert(result)
            _isAnalyzing.value = false
            _currentAnalysisResult.value = result.copy(id = id)
        }
    }

    fun processImageUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            val bitmap = withContext(Dispatchers.IO) {
                try {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                } catch (e: Exception) {
                    null
                }
            }

            if (bitmap != null) {
                val analysis = withContext(Dispatchers.Default) {
                    BeautyAnalyzer.analyzeFaceBitmap(bitmap)
                }

                val savedPath = withContext(Dispatchers.IO) {
                    saveBitmapToLocalStorage(context, bitmap)
                }

                val result = ScanResult(
                    scorePercent = analysis.scorePercent,
                    symmetryScore = analysis.symmetryScore,
                    harmonyScore = analysis.harmonyScore,
                    glowScore = analysis.glowScore,
                    expressionScore = analysis.expressionScore,
                    imagePath = savedPath,
                    timestamp = System.currentTimeMillis(),
                    note = analysis.evaluationSummary
                )

                val id = repository.insert(result)
                _isAnalyzing.value = false
                _currentAnalysisResult.value = result.copy(id = id)
            } else {
                _isAnalyzing.value = false
            }
        }
    }

    fun deleteScan(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    private fun saveBitmapToLocalStorage(context: Context, bitmap: Bitmap): String? {
        return try {
            val file = File(context.filesDir, "scan_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = AppDatabase.getDatabase(context)
            val repo = ScanRepository(db.scanDao())
            return BeautiScoreViewModel(repo) as T
        }
    }
}
