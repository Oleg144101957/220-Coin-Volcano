package com.vocoinvo.nolcano.navigation

sealed class ScreenRoutes(val route: String) {
    data object SplashScreen : ScreenRoutes("Splash_Screen")

    data object HomeScreen : ScreenRoutes("Home_Screen")

    data object NoNetworkScreen : ScreenRoutes("No_Network_Screen")

    data object SettingsScreen : ScreenRoutes("Settings_Screen")

    data object AboutScreen : ScreenRoutes("About_Screen")

    data object PairScreen : ScreenRoutes("Pair_Screen")

    data object ThreeInRowScreen : ScreenRoutes("ThreeInRow_Screen")
}
