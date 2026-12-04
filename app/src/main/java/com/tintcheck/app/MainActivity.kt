package com.tintcheck.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tintcheck.app.ui.screens.VitraScanNavGraph
import com.tintcheck.app.ui.theme.VitraScanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VitraScanTheme {
                VitraScanNavGraph()
            }
        }
    }
}
