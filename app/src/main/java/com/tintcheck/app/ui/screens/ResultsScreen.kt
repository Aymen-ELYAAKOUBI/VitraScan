package com.tintcheck.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tintcheck.app.ai.AnalysisResult
import com.tintcheck.app.ai.VltClassifier
import com.tintcheck.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ResultsScreen(
    result: AnalysisResult?,
    imageUri: String?,
    onNavigateHome: () -> Unit,
    onViewHistory: () -> Unit
) {
    val context = LocalContext.current
    val currentDateStr = remember {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
    }

    val vlt = result?.vltPercentage ?: 50f
    val accentColor = remember(vlt) { Color(VltClassifier.accentColor(vlt)) }

    val animatedProgress by animateFloatAsState(
        targetValue = (vlt / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1000),
        label = "vlt_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(48.dp))

            // ── Top header ──────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Rapport d'analyse",
                        color = PrimaryCyan,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "VitraScan · Smart Glass Analysis",
                        color = SecondarySilver,
                        fontSize = 13.sp
                    )
                }

                // Status Badge
                Surface(
                    color = if (result?.isDemo == true) ErrorRed.copy(alpha = 0.15f) else PrimaryCyan.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (result?.isDemo == true) ErrorRed.copy(alpha = 0.6f) else PrimaryCyan.copy(alpha = 0.6f)
                    )
                ) {
                    Text(
                        text = result?.engineLabel ?: "Analyse",
                        color = if (result?.isDemo == true) ErrorRed else PrimaryCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // ── Glass image preview card ────────────────────────────────────
            if (!imageUri.isNullOrBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = Uri.parse(imageUri),
                            contentDescription = "Vitre analysée",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(DarkBackground.copy(alpha = 0.7f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Photographie de la vitre · $currentDateStr",
                                color = SecondarySilver,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // ── VLT Gauge Card ──────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "TRANSMISSION LUMINEUSE (VLT)",
                        color = SecondarySilver,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )

                    Spacer(Modifier.height(20.dp))

                    // Circular gauge
                    Box(
                        modifier = Modifier.size(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { 1f },
                            modifier = Modifier.fillMaxSize(),
                            color = SurfaceVariant,
                            strokeWidth = 12.dp,
                            strokeCap = StrokeCap.Round
                        )
                        CircularProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier.fillMaxSize(),
                            color = accentColor,
                            strokeWidth = 12.dp,
                            strokeCap = StrokeCap.Round
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${String.format(Locale.US, "%.1f", vlt)}%",
                                color = TextWhite,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "VLT estimé",
                                color = SecondarySilver,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Classification Tag
                    Surface(
                        color = accentColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = result?.tintCategory ?: VltClassifier.classify(vlt),
                            color = accentColor,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // ── Detailed Indicators Table (per TP specification) ────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Indicateurs de l'analyse",
                        color = PrimaryCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(14.dp))

                    IndicatorRow(
                        label = "Taux VLT",
                        description = "Pourcentage estimé de lumière transmise",
                        value = "${String.format(Locale.US, "%.1f", vlt)}%"
                    )
                    HorizontalDivider(color = SurfaceVariant, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                    IndicatorRow(
                        label = "Niveau de teinte",
                        description = "Classification selon grille indicative",
                        value = result?.tintCategory ?: VltClassifier.classify(vlt)
                    )
                    HorizontalDivider(color = SurfaceVariant, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                    IndicatorRow(
                        label = "Confiance IA",
                        description = "Niveau de confiance de la classification",
                        value = if (result?.confidence != null) "${(result.confidence * 100).toInt()}%" else "Non disponible (Heuristique)"
                    )
                    HorizontalDivider(color = SurfaceVariant, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                    IndicatorRow(
                        label = "Date d'analyse",
                        description = "Date et heure de l'opération",
                        value = currentDateStr
                    )
                }
            }

            // ── Notes & Scientific Notice Card ──────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Notice technique & scientifique",
                        color = PrimaryCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = result?.notes ?: "Analyse optique réalisée avec succès.",
                        color = SecondarySilver,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "⚠ Avertissement légal : Cette application fournit des estimations basées sur l'imagerie mobile. Ces données ne constituent pas une mesure optique homologuée ni un certificat réglementaire.",
                        color = SecondarySilver.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }

            // ── Action Buttons ──────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val shareText = "Rapport VitraScan (Projet TintCheck):\n" +
                                "• VLT estimé : ${String.format(Locale.US, "%.1f", vlt)}%\n" +
                                "• Niveau de teinte : ${result?.tintCategory}\n" +
                                "• Moteur : ${result?.engineLabel}\n" +
                                "• Confiance : ${if (result?.confidence != null) "${(result.confidence * 100).toInt()}%" else "Heuristique"}\n" +
                                "• Date : $currentDateStr\n\n" +
                                "Note : Estimation optique informative issue de VitraScan."
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Rapport VitraScan")
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Partager le rapport"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "Partager le rapport",
                        color = DarkBackground,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Button(
                    onClick = onViewHistory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "Consulter l'historique",
                        color = SecondarySilver,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                OutlinedButton(
                    onClick = onNavigateHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryCyan),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryCyan.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "Nouvelle analyse / Accueil",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun IndicatorRow(label: String, description: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(text = description, color = SecondarySilver, fontSize = 11.sp)
        }
        Text(
            text = value,
            color = PrimaryCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
