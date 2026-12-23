package com.disinidev.nyambung.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.disinidev.nyambung.feature.home.HomeRoute

@Composable
fun NyambungNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = NyambungDestination.Home,
        modifier = modifier,
    ) {
        composable<NyambungDestination.Home> {
            HomeRoute()
        }
    }
}
