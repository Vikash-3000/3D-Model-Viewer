package com.infusory.modelstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.infusory.modelstudio.ui.ModelStudioScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(12, 16, 25)
        window.navigationBarColor = android.graphics.Color.rgb(12, 16, 25)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color(0xFF0C1019))) {
                    ModelStudioScreen()
                }
            }
        }
    }
}
