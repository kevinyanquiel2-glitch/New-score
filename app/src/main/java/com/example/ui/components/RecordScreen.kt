package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.data.ScanResult
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.WhitePure
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecordScreen(
    topScans: List<ScanResult>,
    onSelectScan: (ScanResult) -> Unit,
    onDeleteScan: (Long) -> Unit,
    onShareScan: (ScanResult) -> Unit = {}
) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Title Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0x337C4DFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Leaderboard,
                    contentDescription = "Récord",
                    tint = Color(0xFFFFD700)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Récord & Ranking",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = WhitePure
                    )
                )
                Text(
                    text = "Tus mejores puntuaciones (Mantén presionado para compartir)",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFD1C4E9)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (topScans.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0x66FFD700),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Sin récords guardados",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = WhitePure
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Realiza tu primer escaneo desde el botón principal para registrar tu mayor puntaje.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFFD1C4E9)
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(topScans, key = { _, item -> item.id }) { index, scan ->
                    RecordRankCard(
                        rankPosition = index + 1,
                        scan = scan,
                        dateFormat = dateFormat,
                        onClick = { onSelectScan(scan) },
                        onDelete = { onDeleteScan(scan.id) },
                        onShare = { onShareScan(scan) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RecordRankCard(
    rankPosition: Int,
    scan: ScanResult,
    dateFormat: SimpleDateFormat,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit
) {
    val rankBadgeColor = when (rankPosition) {
        1 -> Color(0xFFFFD700) // Gold
        2 -> Color(0xFFC0C0C0) // Silver
        3 -> Color(0xFFCD7F32) // Bronze
        else -> PurpleAccent
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = if (rankPosition == 1) 1.5.dp else 1.dp,
                brush = if (rankPosition == 1) Brush.horizontalGradient(
                    listOf(Color(0xFFFFD700), PurpleAccent)
                ) else Brush.linearGradient(listOf(Color(0x33B388FF), Color(0x1AFFFFFF))),
                shape = RoundedCornerShape(20.dp)
            )
            .pointerInput(scan.id) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { onShare() }
                )
            }
            .testTag("record_rank_item_$rankPosition"),
        colors = CardDefaults.cardColors(
            containerColor = Color(0x59200E42)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank Number Badge
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(rankBadgeColor.copy(alpha = 0.25f))
                    .border(1.dp, rankBadgeColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#$rankPosition",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = rankBadgeColor
                    )
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Thumbnail Image or Avatar
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color(0x66B388FF), CircleShape)
            ) {
                if (!scan.imagePath.isNullOrEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(model = File(scan.imagePath)),
                        contentDescription = "Récord",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PurplePrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Leaderboard,
                            contentDescription = null,
                            tint = WhitePure
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${scan.scorePercent}% Clasificación",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = WhitePure
                    )
                )
                Text(
                    text = "Simetría ${scan.symmetryScore}% · Armonía ${scan.harmonyScore}%",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFD1C4E9),
                        fontSize = 11.sp
                    )
                )
                Text(
                    text = dateFormat.format(Date(scan.timestamp)),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xAAFFFFFF),
                        fontSize = 10.sp
                    )
                )
            }

            Row {
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Compartir",
                        tint = Color(0xFFB388FF),
                        modifier = Modifier.size(17.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = Color(0xFFEF9A9A),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}
