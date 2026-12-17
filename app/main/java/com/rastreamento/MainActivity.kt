package com.rastreamento

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.rastreamento.theme.RastreamentoTheme
import com.rastreamento.ui.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RastreamentoTheme { HomeScreen() } }
    }
}