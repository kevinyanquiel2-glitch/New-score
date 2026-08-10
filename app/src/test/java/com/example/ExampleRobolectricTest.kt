package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.ScanRepository
import com.example.data.ScanResult
import com.example.viewmodel.BeautiScoreViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Beauty Score", appName)
  }

  @Test
  fun `showScanResult updates currentAnalysisResult correctly`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    val dao = db.scanDao()
    val repository = ScanRepository(dao)
    val viewModel = BeautiScoreViewModel(repository, context)

    val testScan = ScanResult(
        scorePercent = 95,
        symmetryScore = 94,
        harmonyScore = 96,
        glowScore = 93,
        expressionScore = 97,
        imagePath = "/dummy/path.jpg",
        timestamp = 123456789L,
        note = "Test note"
    )

    viewModel.showScanResult(testScan)

    val currentResult = viewModel.currentAnalysisResult.value
    assertEquals(testScan, currentResult)
    db.close()
  }
}
