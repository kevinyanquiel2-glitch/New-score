package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ScanResult
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.WhitePure
import kotlin.math.roundToInt

@Composable
fun StatsScreen(
    scans: List<ScanResult>,
    averageScore: Float?,
    maxScore: Int?,
    totalCount: Int
) {
    val avgVal = averageScore?.roundToInt() ?: 0
    val maxVal = maxScore ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Screen Header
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
                    imageVector = Icons.Default.BarChart,
                    contentDescription = "Estadística",
                    tint = Color(0xFFE040FB)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Estadísticas Globales",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = WhitePure
                    )
                )
                Text(
                    text = "Análisis acumulado de clasificaciones",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFD1C4E9)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Summary Metric Cards Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Promedio",
                value = "$avgVal%",
                icon = Icons.Default.QueryStats,
                accentColor = Color(0xFFE040FB),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Puntaje Máx.",
                value = "$maxVal%",
                icon = Icons.Default.EmojiEvents,
                accentColor = Color(0xFFFFD700),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Total Fotos",
                value = "$totalCount",
                icon = Icons.Default.CheckCircle,
                accentColor = Color(0xFF00E676),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Distribution Breakdown Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Color(0x33B388FF), RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(
                containerColor = Color(0x59200E42)
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoGraph,
                        contentDescription = null,
                        tint = PurpleAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Distribución de Calificación",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = WhitePure
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (scans.isEmpty()) {
                    Text(
                        text = "Realiza análisis faciales para ver el desglose gráfico por rangos.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFFD1C4E9)
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    val count90Plus = scans.count { it.scorePercent >= 90 }
                    val count80To89 = scans.count { it.scorePercent in 80..89 }
                    val count70To79 = scans.count { it.scorePercent in 70..79 }
                    val countBelow70 = scans.count { it.scorePercent < 70 }

                    DistributionBar("Nivel Élite (90% - 100%)", count90Plus, totalCount, Color(0xFFE040FB))
                    Spacer(modifier = Modifier.height(12.dp))
                    DistributionBar("Nivel Superior (80% - 89%)", count80To89, totalCount, PurpleAccent)
                    Spacer(modifier = Modifier.height(12.dp))
                    DistributionBar("Nivel Medio (70% - 79%)", count70To79, totalCount, Color(0xFF29B6F6))
                    Spacer(modifier = Modifier.height(12.dp))
                    DistributionBar("Nivel Base (< 70%)", countBelow70, totalCount, Color(0xFFFFA726))
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Info Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0x337C4DFF),
                            Color(0x33512DA8)
                        )
                    )
                )
                .border(1.dp, Color(0x33B388FF), RoundedCornerShape(20.dp))
                .padding(18.dp)
        ) {
            Column {
                Text(
                    text = "Procesamiento 100% Fuera de Línea",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = WhitePure
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Todos los cálculos métricos se ejecutan localmente en tu dispositivo. Tu información fotográfica no se transmite a servidores externos.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFD1C4E9),
                        lineHeight = 16.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(120.dp))
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, Color(0x33B388FF), RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color(0x59200E42)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = WhitePure
                )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFFD1C4E9),
                    fontSize = 11.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DistributionBar(
    label: String,
    count: Int,
    total: Int,
    color: Color
) {
    val ratio = if (total > 0) count.toFloat() / total else 0f
    val percentText = (ratio * 100).roundToInt()

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color(0xFFD1C4E9)
                )
            )
            Text(
                text = "$count ($percentText%)",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = WhitePure,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = Color(0x33FFFFFF)
        )
    }
}
