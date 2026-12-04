package com.tintcheck.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tintcheck.app.ui.theme.*
import com.tintcheck.app.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(settingsViewModel: SettingsViewModel) {
    val isDarkMode by settingsViewModel.isDarkMode.collectAsState()
    val currentLanguage by settingsViewModel.currentLanguage.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            // ── Preferences Card (Dark Mode & Language) ──────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = when (currentLanguage) {
                            "en" -> "Preferences"
                            "ar" -> "التفضيلات"
                            else -> "Préférences"
                        },
                        color = PrimaryCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(14.dp))

                    // Dark Mode Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (currentLanguage) {
                                "en" -> "Dark Mode"
                                "ar" -> "الوضع الليلي"
                                else -> "Mode Sombre"
                            },
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp
                        )
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { settingsViewModel.toggleDarkMode(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = PrimaryCyan)
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = SurfaceVariant, thickness = 1.dp)
                    Spacer(Modifier.height(12.dp))

                    // Language Selection
                    Text(
                        text = when (currentLanguage) {
                            "en" -> "Language (English / Français / العربية)"
                            "ar" -> "اللغة (English / Français / العربية)"
                            else -> "Langue (English / Français / العربية)"
                        },
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LangButton("Français", currentLanguage == "fr") { settingsViewModel.setLanguage("fr") }
                        LangButton("English", currentLanguage == "en") { settingsViewModel.setLanguage("en") }
                        LangButton("العربية", currentLanguage == "ar") { settingsViewModel.setLanguage("ar") }
                    }
                }
            }

            // ── App Information ──────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "VitraScan",
                        color = PrimaryCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Smart Glass Diagnostics · v1.0.0",
                        color = SecondarySilver,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = SurfaceVariant, thickness = 1.dp)
                    Spacer(Modifier.height(14.dp))

                    SettingInfoRow("Application ID", "com.tintcheck.app")
                    SettingInfoRow("Framework UI", "Jetpack Compose + Material 3")
                    SettingInfoRow("Gestion Caméra", "CameraX (Preview + Capture)")
                    SettingInfoRow("Base de données", "SQLite Database ORM")
                    SettingInfoRow("Moteur d'IA", "TensorFlow Lite / LiteRT")
                }
            }

            // ── Academic Context ─────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Cadre académique du projet",
                        color = PrimaryCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "• Établissement : OFPPT (Filière Développement Mobile)\n" +
                                "• Module : M205 — Composant Android\n" +
                                "• Sujet N° 5 : TintCheck (Rebrandé VitraScan)\n" +
                                "• Année de formation : 2026 / 2027",
                        color = SecondarySilver,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }
            }

            // ── AI Model Specifications ──────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Spécifications du modèle d'IA",
                        color = PrimaryCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Emplacement attendu : assets/models/tintcheck_model.tflite\n\n" +
                                "• Tenseur d'entrée : Float32 [1, 224, 224, 3] (RGB normalisé [0, 1])\n" +
                                "• Tenseur de sortie : Float32 [1, 1] (Pourcentage VLT [0, 100])\n" +
                                "• Mode de repli : Algorithme heuristique de vision par ordinateur (calcul de luminance sur zone centrale) lorsque le fichier .tflite est absent.",
                        color = SecondarySilver,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            // ── Confidentiality & Scientific Honesty ─────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Confidentialité & Avertissement légal",
                        color = PrimaryCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "🔒 Traitement 100% local : Vos clichés sont stockés et analysés exclusivement sur votre appareil. Aucune photo n'est transmise à des serveurs tiers.\n\n" +
                                "⚖ Non-homologation : Les pourcentages VLT et classifications fournis constituent des estimations indicatives et ne sauraient remplacer une mesure effectuée avec un photomètre optique étalonné par les forces de l'ordre ou les centres de contrôle technique.",
                        color = SecondarySilver,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(Modifier.height(48.dp))
        }
    }
}

@Composable
private fun LangButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isSelected) PrimaryCyan.copy(alpha = 0.15f) else Color.Transparent,
            contentColor = if (isSelected) PrimaryCyan else SecondarySilver
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) PrimaryCyan else SurfaceVariant),
        modifier = Modifier.height(36.dp)
    ) {
        Text(text = text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SettingInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = SecondarySilver, fontSize = 13.sp)
        Text(text = value, color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}
