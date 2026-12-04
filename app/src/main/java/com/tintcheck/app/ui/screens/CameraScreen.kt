package com.tintcheck.app.ui.screens

import android.Manifest
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.tintcheck.app.ui.theme.DarkBackground
import com.tintcheck.app.ui.theme.PrimaryCyan
import com.tintcheck.app.ui.theme.SecondarySilver
import java.io.File

@Composable
fun CameraScreen(
    onImageCaptured: (Uri) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    if (!hasCameraPermission) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Text("📷", fontSize = 56.sp)
                Spacer(Modifier.height(16.dp))
                Text(
                    "Autorisation caméra requise",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "L'accès à la caméra est indispensable pour réaliser le diagnostic de votre vitre automobile en temps réel.",
                    color = SecondarySilver,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Autoriser la caméra", color = DarkBackground, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onBack,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryCyan),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Retour à l'accueil", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    val executor = ContextCompat.getMainExecutor(context)

    // Animated scanning line
    val infiniteTransition = rememberInfiniteTransition(label = "scanner")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // CameraX live preview
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .build()

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageCapture
                    )
                } catch (e: Exception) {
                    Toast.makeText(ctx, "Erreur d'initialisation caméra : ${e.message}", Toast.LENGTH_LONG).show()
                }
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // Automotive Glass Diagnostic Reticle Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            val rectWidth = canvasWidth * 0.78f
            val rectHeight = canvasHeight * 0.45f
            val rectLeft = (canvasWidth - rectWidth) / 2
            val rectTop = (canvasHeight - rectHeight) / 2.2f

            // Frame rectangle corners
            val cornerLen = 34f
            val strokeW = 4.dp.toPx()
            val cyanColor = Color(0xFF00D4C7)

            // Top-left
            drawLine(cyanColor, Offset(rectLeft, rectTop), Offset(rectLeft + cornerLen, rectTop), strokeW)
            drawLine(cyanColor, Offset(rectLeft, rectTop), Offset(rectLeft, rectTop + cornerLen), strokeW)

            // Top-right
            drawLine(cyanColor, Offset(rectLeft + rectWidth, rectTop), Offset(rectLeft + rectWidth - cornerLen, rectTop), strokeW)
            drawLine(cyanColor, Offset(rectLeft + rectWidth, rectTop), Offset(rectLeft + rectWidth, rectTop + cornerLen), strokeW)

            // Bottom-left
            drawLine(cyanColor, Offset(rectLeft, rectTop + rectHeight), Offset(rectLeft + cornerLen, rectTop + rectHeight), strokeW)
            drawLine(cyanColor, Offset(rectLeft, rectTop + rectHeight), Offset(rectLeft, rectTop + rectHeight - cornerLen), strokeW)

            // Bottom-right
            drawLine(cyanColor, Offset(rectLeft + rectWidth, rectTop + rectHeight), Offset(rectLeft + rectWidth - cornerLen, rectTop + rectHeight), strokeW)
            drawLine(cyanColor, Offset(rectLeft + rectWidth, rectTop + rectHeight), Offset(rectLeft + rectWidth, rectTop + rectHeight - cornerLen), strokeW)

            // Subdued guide outline
            drawRect(
                color = cyanColor.copy(alpha = 0.25f),
                topLeft = Offset(rectLeft, rectTop),
                size = Size(rectWidth, rectHeight),
                style = Stroke(width = 1.dp.toPx())
            )

            // Laser scan bar
            val currentLineY = rectTop + (rectHeight * scanLineY)
            drawLine(
                color = cyanColor.copy(alpha = 0.85f),
                start = Offset(rectLeft + 8f, currentLineY),
                end = Offset(rectLeft + rectWidth - 8f, currentLineY),
                strokeWidth = 2.dp.toPx()
            )
        }

        // Overlay Controls
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground.copy(alpha = 0.75f))
                    .padding(top = 48.dp, bottom = 14.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retour",
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        "Diagnostic de Vitre",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        "Alignez la vitre automobile dans le cadre laser",
                        color = PrimaryCyan,
                        fontSize = 12.sp
                    )
                }
            }

            // Bottom Action Deck
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground.copy(alpha = 0.85f))
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Évitez les reflets directs et la contre-plongée.\nCapturez perpendiculairement à la vitre.",
                    color = SecondarySilver,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
                Spacer(Modifier.height(20.dp))

                // Diagnostic Shutter Trigger
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .border(3.dp, PrimaryCyan, CircleShape)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            val cap = imageCapture ?: return@Button
                            val dir = context.getExternalFilesDir("VitraScan") ?: context.filesDir
                            if (!dir.exists()) dir.mkdirs()
                            val photoFile = File(dir, "VS_${System.currentTimeMillis()}.jpg")
                            val opts = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                            cap.takePicture(
                                opts, executor,
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onError(e: ImageCaptureException) {
                                        Toast.makeText(
                                            context,
                                            "Échec capture : ${e.message}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                        onImageCaptured(Uri.fromFile(photoFile))
                                    }
                                }
                            )
                        },
                        modifier = Modifier.fillMaxSize(),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan)
                    ) {
                        // Center icon
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text("SCANNER LA VITRE", color = PrimaryCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            }
        }
    }
}
