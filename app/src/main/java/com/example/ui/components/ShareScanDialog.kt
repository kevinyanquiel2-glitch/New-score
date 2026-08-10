package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import com.example.data.ScanResult
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.WhitePure
import java.io.File

@Composable
fun ShareScanDialog(
    scan: ScanResult?,
    onDismiss: () -> Unit
) {
    if (scan == null) return
    val context = LocalContext.current

    val shareText = "✨ Mi Clasificación Estética Facial es ${scan.scorePercent}% ✨\n" +
            "📊 Simetría: ${scan.symmetryScore}% · Armonía: ${scan.harmonyScore}%\n" +
            "💡 ${scan.note}\n" +
            "📱 Evaluado con BeautiScore"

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
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = Color(0xFFE040FB),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Compartir Clasificación",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = WhitePure
                                )
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_share_dialog")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = Color(0xFFD1C4E9)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Image Card Preview with Score Badge
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(2.dp, PurpleAccent, RoundedCornerShape(20.dp))
                    ) {
                        if (!scan.imagePath.isNullOrEmpty() && File(scan.imagePath).exists()) {
                            Image(
                                painter = rememberAsyncImagePainter(model = File(scan.imagePath)),
                                contentDescription = "Foto",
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
                                Text(
                                    text = "${scan.scorePercent}%",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = WhitePure
                                    )
                                )
                            }
                        }

                        // Score overlay
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xEE673AB7))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${scan.scorePercent}%",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFE040FB)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Simetría ${scan.symmetryScore}% · Armonía ${scan.harmonyScore}%",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE1D5FB)
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Elige la aplicación para compartir:",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = WhitePure
                        ),
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Apps Grid / List
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // WhatsApp
                        SocialShareTile(
                            appName = "WhatsApp",
                            subtitle = "Enviar por mensaje o estado",
                            badgeColor = Color(0xFF25D366),
                            initial = "WA",
                            onClick = {
                                shareScanIntent(context, scan, shareText, "com.whatsapp")
                            }
                        )

                        // Instagram
                        SocialShareTile(
                            appName = "Instagram",
                            subtitle = "Compartir en historias o chats",
                            badgeColor = Color(0xFFE1306C),
                            initial = "IG",
                            onClick = {
                                shareScanIntent(context, scan, shareText, "com.instagram.android")
                            }
                        )

                        // Telegram
                        SocialShareTile(
                            appName = "Telegram",
                            subtitle = "Enviar a tus contactos",
                            badgeColor = Color(0xFF0088CC),
                            initial = "TG",
                            onClick = {
                                shareScanIntent(context, scan, shareText, "org.telegram.messenger")
                            }
                        )

                        // Facebook
                        SocialShareTile(
                            appName = "Facebook",
                            subtitle = "Publicar en tu perfil o grupos",
                            badgeColor = Color(0xFF1877F2),
                            initial = "FB",
                            onClick = {
                                shareScanIntent(context, scan, shareText, "com.facebook.katana")
                            }
                        )

                        // Discord
                        SocialShareTile(
                            appName = "Discord",
                            subtitle = "Enviar a servidores y canales",
                            badgeColor = Color(0xFF5865F2),
                            initial = "DC",
                            onClick = {
                                shareScanIntent(context, scan, shareText, "com.discord")
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Action buttons (General Share + Copy Text)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("BeautiScore", shareText)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Texto copiado al portapapeles", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE1D5FB))
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Copiar", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                shareScanIntent(context, scan, shareText, null)
                            },
                            modifier = Modifier.weight(1.2f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PurpleAccent,
                                contentColor = WhitePure
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Más opciones", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SocialShareTile(
    appName: String,
    subtitle: String,
    badgeColor: Color,
    initial: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Color(0x33B388FF), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = Color(0x333A1875)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = WhitePure,
                        fontSize = 15.sp
                    )
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = WhitePure
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFD1C4E9),
                        fontSize = 11.sp
                    )
                )
            }

            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = null,
                tint = Color(0xFFB388FF),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

fun shareScanIntent(
    context: Context,
    scan: ScanResult,
    shareText: String,
    targetPackage: String?
) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        val file = if (!scan.imagePath.isNullOrEmpty()) File(scan.imagePath) else null
        if (file != null && file.exists()) {
            type = "image/*"
            val uri: Uri = try {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
            } catch (e: Exception) {
                Uri.fromFile(file)
            }
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }

        if (!targetPackage.isNullOrEmpty()) {
            setPackage(targetPackage)
        }
    }

    try {
        if (!targetPackage.isNullOrEmpty()) {
            context.startActivity(shareIntent)
        } else {
            val chooser = Intent.createChooser(shareIntent, "Compartir en...")
            context.startActivity(chooser)
        }
    } catch (e: Exception) {
        // Fallback to chooser if specific package is not installed
        try {
            val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                val file = if (!scan.imagePath.isNullOrEmpty()) File(scan.imagePath) else null
                if (file != null && file.exists()) {
                    type = "image/*"
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } else {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
            }
            context.startActivity(Intent.createChooser(fallbackIntent, "Compartir en..."))
        } catch (ex: Exception) {
            Toast.makeText(context, "No se pudo abrir la aplicación para compartir", Toast.LENGTH_SHORT).show()
        }
    }
}
