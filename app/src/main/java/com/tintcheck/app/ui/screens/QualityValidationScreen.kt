package com.tintcheck.app.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tintcheck.app.ui.theme.DarkBackground
import com.tintcheck.app.ui.theme.PrimaryCyan
import com.tintcheck.app.ui.theme.SecondarySilver
import com.tintcheck.app.ui.theme.SurfaceDark
import com.tintcheck.app.ui.theme.TextWhite

@Composable
fun QualityValidationScreen(
    imageUri: String,
    onProceedToAnalysis: (Uri) -> Unit,
    onRetake: () -> Unit
) {
    val uri = remember { Uri.parse(imageUri) }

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
            Spacer(Modifier.height(52.dp))

            // Header
            Text(
                text = "Vérification de l'image",
                color = PrimaryCyan,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Vérifiez que la vitre est bien visible avant l'analyse.",
                color = SecondarySilver,
                fontSize = 14.sp
            )

            // Image preview
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                AsyncImage(
                    model = uri,
                    contentDescription = "Aperçu de la vitre",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // Validation checklist
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Checklist de qualité",
                        color = PrimaryCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    CheckItem("Image chargée avec succès", true)
                    CheckItem("Vitre visible dans le cadre", null)
                    CheckItem("Pas de reflets excessifs", null)
                    CheckItem("Éclairage suffisant", null)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "ℹ Les conditions d'éclairage et de reflets ne peuvent pas être " +
                                "évaluées automatiquement. Vérifiez visuellement l'image.",
                        color = SecondarySilver.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            // Actions
            Button(
                onClick = { onProceedToAnalysis(uri) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "Lancer l'analyse",
                    color = DarkBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            OutlinedButton(
                onClick = onRetake,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryCyan),
                border = androidx.compose.foundation.BorderStroke(
                    1.5.dp, PrimaryCyan.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "Reprendre la photo",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CheckItem(label: String, passed: Boolean?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = when (passed) {
                true  -> "✓"
                false -> "✗"
                null  -> "·"
            },
            color = when (passed) {
                true  -> PrimaryCyan
                false -> com.tintcheck.app.ui.theme.ErrorRed
                null  -> SecondarySilver.copy(alpha = 0.5f)
            },
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(24.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            color = if (passed == false) com.tintcheck.app.ui.theme.ErrorRed else TextWhite,
            fontSize = 14.sp
        )
    }
}
