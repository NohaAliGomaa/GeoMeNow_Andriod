package com.noha.geomenow.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost

/**
 * Root GeoMeNow navigation host.
 *
 * ```
 * Root
 * ├── onboarding (nested)
 * ├── auth (nested)
 * ├── setup (nested) — personalization + permissions
 * ├── main (nested) — 5 tab graphs for bottom nav
 * └── stack / modal destinations (dialogs + sheets + detail flows)
 * ```
 */
@Composable
fun GeoMeNowNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = GeoMeNowRoutes.ONBOARDING_GRAPH
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        onboardingGraph(navController)
        authGraph(navController)
        setupGraph(navController)
        locationGateGraph(navController)
        mainGraph(navController)
        corporateGraph(navController)
        stackAndModalGraph(navController)
    }
}
