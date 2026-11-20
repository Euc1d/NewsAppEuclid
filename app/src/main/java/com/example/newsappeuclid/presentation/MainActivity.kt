package com.example.newsappeuclid.presentation

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.example.newsappeuclid.presentation.navigation.NavGraph
import com.example.newsappeuclid.presentation.screens.subscription.SubscriptionsScreen
import com.example.newsappeuclid.presentation.ui.theme.NewsAppEuclidTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NewsAppEuclidTheme {
                NavGraph()
            }
        }
    }
}

