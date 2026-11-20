package com.example.newsappeuclid.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.newsappeuclid.presentation.screens.settngs.SettingsScreen
import com.example.newsappeuclid.presentation.screens.subscription.SubscriptionsScreen

@Composable
fun NavGraph(){
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.Subscription.route
    ){
        composable(Screen.Subscription.route){
            SubscriptionsScreen(
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
            )
        }
        composable(Screen.Settings.route){
            SettingsScreen(
                onNavigateToBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

sealed class Screen(val route: String){
    data object Subscription: Screen("Subscription")

    data object Settings: Screen("Settings")
}