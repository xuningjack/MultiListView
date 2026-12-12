package com.example.multilistview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.multilistview.ui.LinkageScreen
import com.example.multilistview.ui.theme.MultiListViewTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MultiListViewTheme {
                LinkageScreen()
            }
        }
    }
}
