package com.tintcheck.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tintcheck.app.ui.theme.DarkBackground
import com.tintcheck.app.ui.theme.PrimaryCyan
import com.tintcheck.app.ui.theme.SecondarySilver

@Composable
fun GalleryScreen(
    onImageSelected: (Uri) -> Unit,
    onBack: () -> Unit
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onImageSelected(uri)
        } else {
            onBack()
        }
    }

    LaunchedEffect(true) {
        launcher.launch("image/*")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = PrimaryCyan)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Opening Gallery...", color = SecondarySilver)
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedButton(onClick = onBack) {
                Text("Cancel", color = PrimaryCyan)
            }
        }
    }
}
