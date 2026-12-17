package com.vocoinvo.nolcano.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.vocoinvo.nolcano.ui.screens.AboutScreen
import com.vocoinvo.nolcano.ui.screens.HomeScreen
import com.vocoinvo.nolcano.ui.screens.NoNetworkScreen
import com.vocoinvo.nolcano.ui.screens.games.pair.PairRoute
import com.vocoinvo.nolcano.ui.screens.games.threeinrow.ThreeInRowScreen
import com.vocoinvo.nolcano.ui.screens.settings.SettingsScreen
import com.vocoinvo.nolcano.ui.screens.splash.SplashScreen
import com.vocoinvo.nolcano.ui.screens.splash.SplashViewModel

@Composable
fun NavigationHost(
    navController: NavHostController,
    innerPadding: PaddingValues,
    startDestination: String = ScreenRoutes.SplashScreen.route,
) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(route = ScreenRoutes.SplashScreen.route) {
            val splashViewModel: SplashViewModel = hiltViewModel()

            SplashScreen(
                viewModel = splashViewModel,
                onHomeScreen = {
                    navController.navigate(ScreenRoutes.HomeScreen.route) {
                        popUpTo(ScreenRoutes.SplashScreen.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onNoNetworkScreen = {
                    navController.navigate(ScreenRoutes.NoNetworkScreen.route) {
                        popUpTo(ScreenRoutes.SplashScreen.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = ScreenRoutes.PairScreen.route) { PairRoute(navController, innerPadding) }

        composable(route = ScreenRoutes.HomeScreen.route) {
            HomeScreen(
                paddingValues = innerPadding,
                onGameScreen = {
                    navController.navigate(ScreenRoutes.ThreeInRowScreen.route) {
                        launchSingleTop = true
                    }
                },
                onGameScreen2 = {
                    navController.navigate(ScreenRoutes.PairScreen.route) {
                        launchSingleTop = true
                    }
                },
                onSettingsScreen = {
                    navController.navigate(ScreenRoutes.SettingsScreen.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = ScreenRoutes.NoNetworkScreen.route) {
            NoNetworkScreen(navController, innerPadding)
        }

        composable(route = ScreenRoutes.SettingsScreen.route) {
            SettingsScreen(navController, innerPadding)
        }

        composable(route = ScreenRoutes.AboutScreen.route) { AboutScreen(innerPadding) }

        composable(route = ScreenRoutes.ThreeInRowScreen.route) {
            ThreeInRowScreen(navController, innerPadding)
        }
    }
}
