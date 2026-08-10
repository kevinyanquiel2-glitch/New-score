package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.rememberAsyncImagePainter
import com.example.data.ScanResult
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.WhitePure
import java.io.File

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.input.pointer.pointerInput

@Composable
fun ScanResultDialog(
    scanResult: ScanResult?,
    onDismiss: () -> Unit,
    onShareScan: ((ScanResult) -> Unit)? = null
) {
    if (scanResult == null) return

    var userWantsToIncrease by remember { mutableStateOf<Boolean?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC0E031E))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .border(
                        1.5.dp,
                        Brush.verticalGradient(
                            listOf(Color(0xFFE040FB), PurpleAccent, Color(0x33FFFFFF))
                        ),
                        RoundedCornerShape(28.dp)
                    ),
                color = Color(0xF21F0D42)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Close button row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFE040FB),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Resultado de Clasificación",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = WhitePure
                                )
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (onShareScan != null) {
                                IconButton(
                                    onClick = { onShareScan(scanResult) },
                                    modifier = Modifier.testTag("share_result_button_top")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Compartir",
                                        tint = Color(0xFFE040FB)
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("close_result_dialog")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cerrar",
                                    tint = Color(0xFFD1C4E9)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Captured Image preview
                    if (!scanResult.imagePath.isNullOrEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(140.dp)
                                .clip(CircleShape)
                                .border(3.dp, PurpleAccent, CircleShape)
                                .pointerInput(scanResult.id) {
                                    detectTapGestures(
                                        onLongPress = { onShareScan?.invoke(scanResult) },
                                        onTap = { onShareScan?.invoke(scanResult) }
                                    )
                                }
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(model = File(scanResult.imagePath)),
                                contentDescription = "Foto analizada",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Score Display
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(PurplePrimary, PurpleAccent)
                                )
                            )
                            .padding(horizontal = 28.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${scanResult.scorePercent}%",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = WhitePure,
                                letterSpacing = 2.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = scanResult.note,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFFE1D5FB),
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Metrics Breakdown
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x337C4DFF))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricRow("Simetría Facial", scanResult.symmetryScore, Icons.Default.Face)
                        MetricRow("Armonía y Proporción", scanResult.harmonyScore, Icons.Default.Spa)
                        MetricRow("Luminosidad y Tono", scanResult.glowScore, Icons.Default.LightMode)
                        MetricRow("Expresión y Mirada", scanResult.expressionScore, Icons.Default.SentimentSatisfied)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Increase Score Prompt Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                1.dp,
                                Brush.horizontalGradient(listOf(Color(0xFFE040FB), Color(0xFF7C4DFF))),
                                RoundedCornerShape(20.dp)
                            ),
                        color = Color(0x333A1875)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = Color(0xFFE040FB),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "¿Te gustaría aumentar tu clasificación?",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = WhitePure,
                                        textAlign = TextAlign.Center
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            when (userWantsToIncrease) {
                                null -> {
                                    Text(
                                        text = "Descubre recomendaciones prácticas para mejorar tu simetría, piel y armonía visual.",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = Color(0xFFD1C4E9),
                                            textAlign = TextAlign.Center
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // Button "Sí"
                                        Button(
                                            onClick = { userWantsToIncrease = true },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .testTag("increase_score_yes_button"),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFE040FB),
                                                contentColor = WhitePure
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Sí",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }

                                        // Button "No"
                                        OutlinedButton(
                                            onClick = { userWantsToIncrease = false },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                                .testTag("increase_score_no_button"),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, Color(0xFFB388FF)),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = Color(0xFFD1C4E9)
                                            )
                                        ) {
                                            Text(
                                                text = "No",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }

                                true -> {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "✨ Recomendaciones para Aumentar tu Clasificación:",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFE040FB)
                                            )
                                        )

                                        RecommendationTip(
                                            icon = Icons.Default.Spa,
                                            title = "1. Hidratación y Cuidado de la Piel",
                                            desc = "Bebe al menos 2L de agua al día y usa crema hidratante diaria para elevar la luminosidad y tono."
                                        )

                                        RecommendationTip(
                                            icon = Icons.Default.SentimentSatisfied,
                                            title = "2. Sueño Reparador y Expresión",
                                            desc = "Dormir de 7 a 8 horas previene ojeras y resalta la frescura natural de tu mirada."
                                        )

                                        RecommendationTip(
                                            icon = Icons.Default.Face,
                                            title = "3. Postura y Alineación Facial",
                                            desc = "Mantén el cuello erguido al caminar y evita apoyar la barbilla en la mano para mantener la simetría."
                                        )

                                        RecommendationTip(
                                            icon = Icons.Default.LightMode,
                                            title = "4. Ángulo e Iluminación de Captura",
                                            desc = "Escanea con luz frontal natural y uniforme para proyectar la mejor armonía de tus facciones."
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        OutlinedButton(
                                            onClick = { userWantsToIncrease = null },
                                            modifier = Modifier
                                                .align(Alignment.End)
                                                .height(36.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(0.8.dp, Color(0x66FFFFFF)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD1C4E9))
                                        ) {
                                            Text("Volver a preguntar", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }

                                false -> {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ThumbUp,
                                                contentDescription = null,
                                                tint = Color(0xFFB388FF),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "¡Excelente! Sigue manteniendo tu estilo y cuida tu bienestar diario.",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = Color(0xFFD1C4E9),
                                                    textAlign = TextAlign.Center
                                                )
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        OutlinedButton(
                                            onClick = { userWantsToIncrease = true },
                                            modifier = Modifier.height(36.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(0.8.dp, Color(0x66FFFFFF)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE040FB))
                                        ) {
                                            Text("Ver consejos de todos modos", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (onShareScan != null) {
                            OutlinedButton(
                                onClick = { onShareScan(scanResult) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("share_result_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, Color(0xFFE040FB)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = WhitePure)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = Color(0xFFE040FB),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Compartir",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Button(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(if (onShareScan != null) 1.5f else 1f)
                                .height(50.dp)
                                .testTag("dismiss_result_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PurpleAccent,
                                contentColor = WhitePure
                            )
                        ) {
                            Text(
                                text = "Aceptar y guardar",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendationTip(
    icon: ImageVector,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x22FFFFFF))
            .padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(0x44E040FB)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFE040FB),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = WhitePure
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color(0xFFD1C4E9)
                )
            )
        }
    }
}

@Composable
private fun MetricRow(
    label: String,
    score: Int,
    icon: ImageVector
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFFE040FB),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFE1D5FB),
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Text(
                text = "$score%",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = WhitePure,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { score / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = Color(0xFFE040FB),
            trackColor = Color(0x33FFFFFF)
        )
    }
}
