package com.example.catatbon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.catatbon.ui.navigation.CatatBonNavHost
import com.example.catatbon.ui.theme.CatatBonTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CatatBonTheme {
                CatatBonNavHost()
            }
        }
    }
}
