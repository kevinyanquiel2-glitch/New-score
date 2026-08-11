package com.example.viewmodel

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaActionSound
import android.net.Uri
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.analysis.BeautyAnalyzer
import com.example.analysis.FaceClassificationHelper
import com.example.data.AppDatabase
import com.example.data.PhotoQuality
import com.example.data.ScanRepository
import com.example.data.ScanResult
import com.example.data.SettingsPreferences
import com.example.data.SettingsState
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

class BeautiScoreViewModel(
    private val repository: ScanRepository,
    private val context: Context
) : ViewModel() {

    private val settingsPreferences = SettingsPreferences(context.applicationContext)

    private val _settingsState = MutableStateFlow(settingsPreferences.loadSettings())
    val settingsState: StateFlow<SettingsState> = _settingsState.asStateFlow()

    private val _isSettingsVisible = MutableStateFlow(false)
    val isSettingsVisible: StateFlow<Boolean> = _isSettingsVisible.asStateFlow()

    private val _isWelcomeVisible = MutableStateFlow(!_settingsState.value.welcomeAccepted)
    val isWelcomeVisible: StateFlow<Boolean> = _isWelcomeVisible.asStateFlow()

    private val _selectedTab = MutableStateFlow(1) // Default to Main/Record screen
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _currentAnalysisResult = MutableStateFlow<ScanResult?>(null)
    val currentAnalysisResult: StateFlow<ScanResult?> = _currentAnalysisResult.asStateFlow()

    private val _shareScanState = MutableStateFlow<ScanResult?>(null)
    val shareScanState: StateFlow<ScanResult?> = _shareScanState.asStateFlow()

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

    fun openSettings() {
        _isSettingsVisible.value = true
    }

    fun closeSettings() {
        _isSettingsVisible.value = false
    }

    fun updateSettings(newState: SettingsState) {
        val oldState = _settingsState.value
        _settingsState.value = newState
        settingsPreferences.saveSettings(newState)

        val appContext = context.applicationContext

        // Reminders WorkManager logic
        if (newState.enableReminders) {
            if (!oldState.enableReminders || oldState.reminderTime != newState.reminderTime) {
                scheduleDailyReminder(appContext, newState.reminderTime)
            }
        } else {
            if (oldState.enableReminders) {
                cancelDailyReminder(appContext)
            }
        }

        // Challenges WorkManager logic
        if (newState.enableChallenges) {
            if (!oldState.enableChallenges || oldState.challengeType != newState.challengeType) {
                settingsPreferences.resetChallengeDay()
                scheduleDailyChallenge(appContext, newState.challengeType)
            }
        } else {
            if (oldState.enableChallenges) {
                settingsPreferences.resetChallengeDay()
                cancelDailyChallenge(appContext)
            }
        }
    }

    private fun scheduleDailyReminder(context: Context, reminderTime: String) {
        val parts = reminderTime.split(":")
        val hours = parts.getOrNull(0)?.toIntOrNull() ?: 8
        val minutes = parts.getOrNull(1)?.toIntOrNull() ?: 0

        val currentTime = java.util.Calendar.getInstance()
        val targetTime = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, hours)
            set(java.util.Calendar.MINUTE, minutes)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }

        if (targetTime.before(currentTime)) {
            targetTime.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }

        val initialDelayMs = targetTime.timeInMillis - currentTime.timeInMillis

        val workRequest = androidx.work.PeriodicWorkRequestBuilder<com.example.notifications.ReminderWorker>(24, java.util.concurrent.TimeUnit.HOURS)
            .setInitialDelay(initialDelayMs, java.util.concurrent.TimeUnit.MILLISECONDS)
            .addTag("daily_reminder")
            .build()

        androidx.work.WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "daily_reminder",
            androidx.work.ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    private fun cancelDailyReminder(context: Context) {
        androidx.work.WorkManager.getInstance(context).cancelUniqueWork("daily_reminder")
    }

    private fun scheduleDailyChallenge(context: Context, challengeType: String) {
        val currentTime = java.util.Calendar.getInstance()
        val targetTime = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 12) // Predeterminado a mediodía
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }

        if (targetTime.before(currentTime)) {
            targetTime.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }

        val initialDelayMs = targetTime.timeInMillis - currentTime.timeInMillis

        val data = androidx.work.workDataOf("challenge_type" to challengeType)

        val workRequest = androidx.work.PeriodicWorkRequestBuilder<com.example.notifications.ChallengeWorker>(24, java.util.concurrent.TimeUnit.HOURS)
            .setInputData(data)
            .setInitialDelay(initialDelayMs, java.util.concurrent.TimeUnit.MILLISECONDS)
            .addTag("daily_challenge")
            .build()

        androidx.work.WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "daily_challenge",
            androidx.work.ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    private fun cancelDailyChallenge(context: Context) {
        androidx.work.WorkManager.getInstance(context).cancelUniqueWork("daily_challenge")
    }

    fun acceptWelcome() {
        _isWelcomeVisible.value = false
        updateSettings(_settingsState.value.copy(welcomeAccepted = true))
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

    fun openShareScan(scan: ScanResult) {
        _shareScanState.value = scan
    }

    fun dismissShareScan() {
        _shareScanState.value = null
    }

    fun processCapturedBitmap(context: Context, rawBitmap: Bitmap) {
        viewModelScope.launch {
            val currentSettings = _settingsState.value

            // Play shutter sound if enabled
            if (currentSettings.shutterSound) {
                try {
                    val sound = MediaActionSound()
                    sound.play(MediaActionSound.SHUTTER_CLICK)
                } catch (_: Exception) {}
            }

            // Adjust photo quality according to setting
            val processedBitmap = withContext(Dispatchers.Default) {
                when (currentSettings.photoQuality) {
                    PhotoQuality.ALTA -> rawBitmap
                    PhotoQuality.MEDIA -> Bitmap.createScaledBitmap(rawBitmap, (rawBitmap.width * 0.75).toInt().coerceAtLeast(100), (rawBitmap.height * 0.75).toInt().coerceAtLeast(100), true)
                    PhotoQuality.BAJA -> Bitmap.createScaledBitmap(rawBitmap, (rawBitmap.width * 0.50).toInt().coerceAtLeast(100), (rawBitmap.height * 0.50).toInt().coerceAtLeast(100), true)
                }
            }

            // Save to public gallery if enabled
            if (currentSettings.saveToGallery) {
                withContext(Dispatchers.IO) {
                    saveImageToPublicGallery(context, processedBitmap)
                }
            }

            _isAnalyzing.value = true
            val analysis = withContext(Dispatchers.Default) {
                BeautyAnalyzer.analyzeFaceBitmap(processedBitmap)
            }

            val faceClassification = withContext(Dispatchers.Default) {
                FaceClassificationHelper.classifyFace(processedBitmap)
            }

            val finalExpressionScore = if (faceClassification.hasFace) {
                val smileScore = ((faceClassification.smilingProbability ?: 0.5f) * 10).toInt()
                val eyesScore = (((faceClassification.leftEyeOpenProbability ?: 0.5f) + (faceClassification.rightEyeOpenProbability ?: 0.5f)) * 5).toInt()
                (80 + smileScore + eyesScore).coerceIn(75, 99)
            } else {
                analysis.expressionScore
            }

            val finalScore = if (faceClassification.hasFace) {
                (
                    analysis.symmetryScore * 0.35 +
                    analysis.harmonyScore * 0.25 +
                    analysis.glowScore * 0.25 +
                    finalExpressionScore * 0.15
                ).toInt().coerceIn(78, 99)
            } else {
                analysis.scorePercent
            }

            val mlKitNote = if (faceClassification.hasFace) {
                "${analysis.evaluationSummary}\n\n🤖 Clasificación ML Kit (${faceClassification.classificationLabel}):\n${faceClassification.description}"
            } else {
                "${analysis.evaluationSummary}\n\n🤖 Clasificación ML Kit:\n• Rostro no detectado, se usaron valores predeterminados."
            }

            val savedPath = withContext(Dispatchers.IO) {
                saveBitmapToLocalStorage(context, processedBitmap, currentSettings.photoQuality)
            }

            val result = ScanResult(
                scorePercent = finalScore,
                symmetryScore = analysis.symmetryScore,
                harmonyScore = analysis.harmonyScore,
                glowScore = analysis.glowScore,
                expressionScore = finalExpressionScore,
                imagePath = savedPath,
                timestamp = System.currentTimeMillis(),
                note = mlKitNote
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
                val currentSettings = _settingsState.value
                val analysis = withContext(Dispatchers.Default) {
                    BeautyAnalyzer.analyzeFaceBitmap(bitmap)
                }

                val faceClassification = withContext(Dispatchers.Default) {
                    FaceClassificationHelper.classifyFace(bitmap)
                }

                val finalExpressionScore = if (faceClassification.hasFace) {
                    val smileScore = ((faceClassification.smilingProbability ?: 0.5f) * 10).toInt()
                    val eyesScore = (((faceClassification.leftEyeOpenProbability ?: 0.5f) + (faceClassification.rightEyeOpenProbability ?: 0.5f)) * 5).toInt()
                    (80 + smileScore + eyesScore).coerceIn(75, 99)
                } else {
                    analysis.expressionScore
                }

                val finalScore = if (faceClassification.hasFace) {
                    (
                        analysis.symmetryScore * 0.35 +
                        analysis.harmonyScore * 0.25 +
                        analysis.glowScore * 0.25 +
                        finalExpressionScore * 0.15
                    ).toInt().coerceIn(78, 99)
                } else {
                    analysis.scorePercent
                }

                val mlKitNote = if (faceClassification.hasFace) {
                    "${analysis.evaluationSummary}\n\n🤖 Clasificación ML Kit (${faceClassification.classificationLabel}):\n${faceClassification.description}"
                } else {
                    "${analysis.evaluationSummary}\n\n🤖 Clasificación ML Kit:\n• Rostro no detectado, se usaron valores predeterminados."
                }

                val savedPath = withContext(Dispatchers.IO) {
                    saveBitmapToLocalStorage(context, bitmap, currentSettings.photoQuality)
                }

                val result = ScanResult(
                    scorePercent = finalScore,
                    symmetryScore = analysis.symmetryScore,
                    harmonyScore = analysis.harmonyScore,
                    glowScore = analysis.glowScore,
                    expressionScore = finalExpressionScore,
                    imagePath = savedPath,
                    timestamp = System.currentTimeMillis(),
                    note = mlKitNote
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

    fun showScanResult(scan: ScanResult) {
        _currentAnalysisResult.value = scan
    }

    private fun saveBitmapToLocalStorage(context: Context, bitmap: Bitmap, quality: PhotoQuality): String? {
        return try {
            val file = File(context.filesDir, "scan_${System.currentTimeMillis()}.jpg")
            val compressQuality = when (quality) {
                PhotoQuality.ALTA -> 95
                PhotoQuality.MEDIA -> 75
                PhotoQuality.BAJA -> 50
            }
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, compressQuality, out)
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    private fun saveImageToPublicGallery(context: Context, bitmap: Bitmap) {
        try {
            val filename = "BeautyScore_${System.currentTimeMillis()}.jpg"
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/BeautyScore")
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
            }
        } catch (_: Exception) {}
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = AppDatabase.getDatabase(context)
            val repo = ScanRepository(db.scanDao())
            return BeautiScoreViewModel(repo, context) as T
        }
    }
}

