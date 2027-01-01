package com.editfastpro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.editfastpro.app.ui.navigation.EditFastNavGraph
import com.editfastpro.app.ui.theme.EditFastProTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EditFastProTheme(forceRtl = true) {
                EditFastNavGraph()
            }
        }
    }
}
