package com.edu.aismartjournal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.edu.aismartjournal.ui.navigation.AppNavGraph
import com.edu.aismartjournal.ui.theme.AISmartJournalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AISmartJournalTheme {
                AppNavGraph()
            }
        }
    }
}
