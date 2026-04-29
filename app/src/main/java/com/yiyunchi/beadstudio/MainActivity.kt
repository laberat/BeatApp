package com.yiyunchi.beadstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.yiyunchi.beadstudio.ui.home.BeadStudioApp
import com.yiyunchi.beadstudio.ui.theme.BeadStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BeadStudioTheme {
                BeadStudioApp()
            }
        }
    }
}

