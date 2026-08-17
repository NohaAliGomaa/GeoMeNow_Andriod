package com.noha.geomenow.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.noha.geomenow.presentation.location.LocationGateRoute

fun NavGraphBuilder.locationGateGraph(navController: NavHostController) {
    composable(GeoMeNowRoutes.LOCATION_GATE) {
        LocationGateRoute(
            onLocationReady = { navController.navigateToMainClearingBackStack() }
        )
    }
}
