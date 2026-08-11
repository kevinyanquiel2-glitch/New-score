package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppStrings
import com.example.data.ScanResult
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.WhitePure
import com.example.viewmodel.BeautiScoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: BeautiScoreViewModel
) {
    val context = LocalContext.current

    val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
    val isSettingsVisible by viewModel.isSettingsVisible.collectAsStateWithLifecycle()
    val strings = AppStrings.get(settingsState.language)

    val isWelcomeVisible by viewModel.isWelcomeVisible.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val currentAnalysisResult by viewModel.currentAnalysisResult.collectAsStateWithLifecycle()
    val shareScanState by viewModel.shareScanState.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()

    val allScans by viewModel.allScans.collectAsStateWithLifecycle()
    val topScans by viewModel.topScans.collectAsStateWithLifecycle()
    val averageScore by viewModel.averageScore.collectAsStateWithLifecycle()
    val maxScore by viewModel.maxScore.collectAsStateWithLifecycle()
    val totalCount by viewModel.totalCount.collectAsStateWithLifecycle()

    var showPhotoSourceSheet by remember { mutableStateOf(false) }

    var showLiveCameraClassifier by remember { mutableStateOf(false) }

    // ActivityResult Launchers
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            viewModel.processCapturedBitmap(context, bitmap)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            showLiveCameraClassifier = true
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.processImageUri(context, uri)
        }
    }

    val postNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    if (isSettingsVisible) {
        SettingsScreen(
            settingsState = settingsState,
            onUpdateSettings = { newState ->
                val oldState = settingsState
                val isActivatingReminders = newState.enableReminders && !oldState.enableReminders
                val isActivatingChallenges = newState.enableChallenges && !oldState.enableChallenges

                if (isActivatingReminders || isActivatingChallenges) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        if (ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            postNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                }
                viewModel.updateSettings(newState)
            },
            onBack = { viewModel.closeSettings() }
        )
    } else if (showLiveCameraClassifier) {
        CameraClassificationScreen(
            onClose = { showLiveCameraClassifier = false },
            onCapture = { bitmap ->
                showLiveCameraClassifier = false
                viewModel.processCapturedBitmap(context, bitmap)
            }
        )
    } else {
        FrostedPurpleBackground {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    MainTopAppBar(
                        onOpenSettings = { viewModel.openSettings() }
                    )
                },
                bottomBar = {
                    MainBottomNavigationBar(
                        selectedTab = selectedTab,
                        onSelectTab = { index -> viewModel.setSelectedTab(index) },
                        strings = strings
                    )
                }
            ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> {
                        GalleryScreen(
                            scans = allScans,
                            onSelectScan = { scan -> viewModel.showScanResult(scan) },
                            onDeleteScan = { id -> viewModel.deleteScan(id) },
                            onShareScan = { scan -> viewModel.openShareScan(scan) }
                        )
                    }

                    1 -> {
                        // Main Classification Home & Record Screen
                        MainClassificationHome(
                            scans = topScans,
                            onStartClassification = { showPhotoSourceSheet = true },
                            onSelectScan = { scan -> viewModel.showScanResult(scan) },
                            onDeleteScan = { id -> viewModel.deleteScan(id) },
                            onShareScan = { scan -> viewModel.openShareScan(scan) }
                        )
                    }

                    2 -> {
                        StatsScreen(
                            scans = allScans,
                            averageScore = averageScore,
                            maxScore = maxScore,
                            totalCount = totalCount
                        )
                    }
                }

                // Loading overlay when analyzing
                if (isAnalyzing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xBB0A0216)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xF2200E42),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = PurpleAccent)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Analizando rasgos faciales...",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = WhitePure,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "Evaluando simetría, luminosidad y armonía",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFFD1C4E9)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

        // Welcome Modal Dialog
        WelcomeDialog(
            isVisible = isWelcomeVisible,
            onAccept = { viewModel.acceptWelcome() }
        )

        // Result Dialog Modal
        ScanResultDialog(
            scanResult = currentAnalysisResult,
            onDismiss = { viewModel.dismissCurrentResult() },
            onShareScan = { scan -> viewModel.openShareScan(scan) }
        )

        // Share Scan Dialog
        if (shareScanState != null) {
            ShareScanDialog(
                scan = shareScanState,
                onDismiss = { viewModel.dismissShareScan() }
            )
        }

        // Photo Source Picker Sheet (Cámara / Galería)
        if (showPhotoSourceSheet) {
            ModalBottomSheet(
                onDismissRequest = { showPhotoSourceSheet = false },
                containerColor = Color(0xFF1E0D40),
                contentColor = WhitePure,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                ) {
                    Text(
                        text = "Seleccionar origen de imagen",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = WhitePure
                        )
                    )
                    Text(
                        text = "Elige tomar una foto o seleccionar desde tu galería",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFFD1C4E9)
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Option 1: Live Scanner ML Kit
                    Button(
                        onClick = {
                            showPhotoSourceSheet = false
                            if (ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                showLiveCameraClassifier = true
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("open_live_camera_option"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PurpleAccent,
                            contentColor = WhitePure
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Escanear en tiempo real (ML Kit)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Option 2: Quick Camera
                    Button(
                        onClick = {
                            showPhotoSourceSheet = false
                            if (ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                cameraLauncher.launch(null)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("open_camera_option"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0x337C4DFF),
                            contentColor = WhitePure
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = Color(0xFFE040FB)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Foto rápida con cámara",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Option 3: Gallery
                    Button(
                        onClick = {
                            showPhotoSourceSheet = false
                            galleryLauncher.launch("image/*")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("open_gallery_option"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0x337C4DFF),
                            contentColor = WhitePure
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            tint = Color(0xFFE040FB)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Seleccionar de Galería",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.navigationBarsPadding())
                }
            }
        }
    }
}

@Composable
private fun MainTopAppBar(
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFE040FB), PurplePrimary)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = WhitePure,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Beauty Score",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = WhitePure,
                    letterSpacing = 0.5.sp
                )
            )
        }

        // PURPLE BUTTON WITH "A" INITIAL FOR SETTINGS IN TOP RIGHT CORNER
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF9C27B0), Color(0xFF7C4DFF))
                    )
                )
                .border(1.dp, Color(0xFFE040FB), CircleShape)
                .clickable(onClick = onOpenSettings)
                .testTag("settings_button_a"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "A",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = WhitePure
                )
            )
        }
    }
}

@Composable
private fun MainClassificationHome(
    scans: List<ScanResult>,
    onStartClassification: () -> Unit,
    onSelectScan: (ScanResult) -> Unit,
    onDeleteScan: (Long) -> Unit,
    onShareScan: (ScanResult) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Center Hero Card with prominent "Clasificación" Button
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, shape = RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .border(
                    1.5.dp,
                    Brush.verticalGradient(
                        listOf(Color(0xFFE040FB), PurpleAccent, Color(0x33FFFFFF))
                    ),
                    RoundedCornerShape(28.dp)
                ),
            color = Color(0x80200E42) // Frosted purple glass
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Escaneo Estético Facial",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color(0xFFE1D5FB),
                        fontWeight = FontWeight.Medium
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Obtén tu clasificación del 1 al 100%",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = WhitePure,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                // CENTER PROMINENT CLASIFICACIÓN BUTTON
                Button(
                    onClick = onStartClassification,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(60.dp)
                        .shadow(12.dp, CircleShape)
                        .testTag("clasificacion_center_button"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurpleAccent,
                        contentColor = WhitePure
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Clasificación",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Clasificación",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            letterSpacing = 0.5.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Toma una foto o selecciona una desde tu galería",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFB39DDB),
                        fontSize = 12.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Recent Records Section
        RecordScreen(
            topScans = scans,
            onSelectScan = onSelectScan,
            onDeleteScan = onDeleteScan,
            onShareScan = onShareScan
        )
    }
}

@Composable
private fun MainBottomNavigationBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    strings: Map<String, String>
) {
    NavigationBar(
        modifier = Modifier
            .navigationBarsPadding()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .border(
                1.dp,
                Color(0x33B388FF),
                RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ),
        containerColor = Color(0xF2180A33),
        contentColor = WhitePure
    ) {
        val galleryText = strings["tab_gallery"] ?: "Galería"
        val recordText = strings["tab_record"] ?: "Récord"
        val statsText = strings["tab_stats"] ?: "Estadística"

        // 1. Galería
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = { onSelectTab(0) },
            icon = {
                Icon(
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = galleryText
                )
            },
            label = {
                Text(
                    text = galleryText,
                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = WhitePure,
                selectedTextColor = Color(0xFFE040FB),
                indicatorColor = PurpleAccent,
                unselectedIconColor = Color(0xFFB39DDB),
                unselectedTextColor = Color(0xFFB39DDB)
            ),
            modifier = Modifier.testTag("nav_item_gallery")
        )

        // 2. Récord
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = { onSelectTab(1) },
            icon = {
                Icon(
                    imageVector = Icons.Default.Leaderboard,
                    contentDescription = recordText
                )
            },
            label = {
                Text(
                    text = recordText,
                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = WhitePure,
                selectedTextColor = Color(0xFFE040FB),
                indicatorColor = PurpleAccent,
                unselectedIconColor = Color(0xFFB39DDB),
                unselectedTextColor = Color(0xFFB39DDB)
            ),
            modifier = Modifier.testTag("nav_item_record")
        )

        // 3. Estadística
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = { onSelectTab(2) },
            icon = {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = statsText
                )
            },
            label = {
                Text(
                    text = statsText,
                    fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = WhitePure,
                selectedTextColor = Color(0xFFE040FB),
                indicatorColor = PurpleAccent,
                unselectedIconColor = Color(0xFFB39DDB),
                unselectedTextColor = Color(0xFFB39DDB)
            ),
            modifier = Modifier.testTag("nav_item_stats")
        )
    }
}
