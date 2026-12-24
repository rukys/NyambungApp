package com.disinidev.nyambung.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.disinidev.nyambung.feature.createroom.CreateRoomRoute
import com.disinidev.nyambung.feature.discover.DiscoverRoute
import com.disinidev.nyambung.feature.home.HomeRoute
import com.disinidev.nyambung.feature.joinconfirm.JoinConfirmRoute
import com.disinidev.nyambung.feature.onboarding.displayname.DisplayNameRoute
import com.disinidev.nyambung.feature.onboarding.permission.PermissionRoute
import com.disinidev.nyambung.feature.onboarding.welcome.WelcomeRoute
import com.disinidev.nyambung.feature.room.RoomRoute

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
                onCreateRoomClick = { navController.navigate(NyambungDestination.CreateRoom) },
                onFindRoomClick = { navController.navigate(NyambungDestination.Discover) },
                onSettingsClick = {},
                onGrantPermissionClick = {
                    navController.navigate(NyambungDestination.Permission(PermissionOrigin.HOME))
                },
            )
        }
        composable<NyambungDestination.CreateRoom> {
            CreateRoomRoute(
                onRoomOpened = { navController.navigateReplacing(NyambungDestination.Room) },
                onBackClick = { navController.popBackStack() },
            )
        }
        composable<NyambungDestination.Discover> {
            DiscoverRoute(
                onJoinRequested = { navController.navigateReplacing(NyambungDestination.JoinConfirm) },
                onBackClick = { navController.popBackStack() },
            )
        }
        composable<NyambungDestination.JoinConfirm> {
            JoinConfirmRoute(
                onJoined = { navController.navigateReplacing(NyambungDestination.Room) },
                onClosed = { navController.popBackStack(NyambungDestination.Home, inclusive = false) },
            )
        }
        composable<NyambungDestination.Room> {
            RoomRoute(
                onRoomClosed = { navController.popBackStack(NyambungDestination.Home, inclusive = false) },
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

private fun NavHostController.navigateReplacing(destination: NyambungDestination) {
    val currentDestinationId = currentDestination?.id ?: return
    navigate(destination) {
        popUpTo(currentDestinationId) { inclusive = true }
        launchSingleTop = true
    }
}

private fun NavHostController.navigateClearingBackStack(destination: NyambungDestination) {
    navigate(destination) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
