package com.tintcheck.app.ui.screens

import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tintcheck.app.ui.theme.DarkBackground
import com.tintcheck.app.ui.theme.PrimaryCyan
import com.tintcheck.app.ui.theme.SecondarySilver
import com.tintcheck.app.ui.theme.SurfaceDark
import com.tintcheck.app.viewmodel.AnalysisState
import com.tintcheck.app.viewmodel.AnalysisViewModel

@Composable
fun AnalysisScreen(
    imageUri: String,
    viewModel: AnalysisViewModel,
    onAnalysisCompleted: (Long) -> Unit,
    onError: (String) -> Unit
) {
    val state by viewModel.analysisState.collectAsState()
    val uri = remember { Uri.parse(imageUri) }

    // Kick off analysis once
    LaunchedEffect(uri) {
        viewModel.performAnalysis(uri)
    }

    // React to state changes
    LaunchedEffect(state) {
        when (val s = state) {
            is AnalysisState.Success -> onAnalysisCompleted(s.savedId)
            is AnalysisState.Error   -> onError(s.message)
            else -> { /* idle / analyzing */ }
        }
    }

    // Spinner rotation
    val rotation by rememberInfiniteTransition(label = "spin").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing)
        ),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .rotate(rotation),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.fillMaxSize(),
                        color = PrimaryCyan,
                        strokeWidth = 5.dp,
                        trackColor = PrimaryCyan.copy(alpha = 0.15f)
                    )
                }

                Spacer(Modifier.height(28.dp))

                Text(
                    text = "Analyse en cours…",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Traitement de l'image par le moteur d'IA.\nVeuillez patienter.",
                    color = SecondarySilver,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                if (state is AnalysisState.Error) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Erreur : ${(state as AnalysisState.Error).message}",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
