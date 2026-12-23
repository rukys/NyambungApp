package com.disinidev.nyambung.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.disinidev.nyambung.feature.home.HomeRoute
import com.disinidev.nyambung.feature.onboarding.displayname.DisplayNameRoute
import com.disinidev.nyambung.feature.onboarding.permission.PermissionRoute
import com.disinidev.nyambung.feature.onboarding.welcome.WelcomeRoute

@Composable
fun NyambungNavHost(
    startDestination: NyambungDestination,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable<NyambungDestination.Welcome> {
            WelcomeRoute(
                onStartClick = {
                    navController.navigate(NyambungDestination.Permission(PermissionOrigin.ONBOARDING))
                },
            )
        }
        composable<NyambungDestination.Permission> { backStackEntry ->
            val origin = backStackEntry.toRoute<NyambungDestination.Permission>().origin
            PermissionRoute(
                onPermissionsGranted = { navController.navigateAfterPermissions(origin) },
            )
        }
        composable<NyambungDestination.DisplayName> {
            DisplayNameRoute(
                onDisplayNameSaved = { navController.navigateClearingBackStack(NyambungDestination.Home) },
            )
        }
        composable<NyambungDestination.Home> {
            HomeRoute(
                onCreateRoomClick = {},
                onFindRoomClick = {},
                onSettingsClick = {},
                onGrantPermissionClick = {
                    navController.navigate(NyambungDestination.Permission(PermissionOrigin.HOME))
                },
            )
        }
    }
}

private fun NavHostController.navigateAfterPermissions(origin: PermissionOrigin) {
    when (origin) {
        PermissionOrigin.ONBOARDING -> navigateClearingBackStack(NyambungDestination.DisplayName)
        PermissionOrigin.HOME -> popBackStack()
    }
}

private fun NavHostController.navigateClearingBackStack(destination: NyambungDestination) {
    navigate(destination) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
