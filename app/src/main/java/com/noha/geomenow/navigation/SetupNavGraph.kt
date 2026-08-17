package com.noha.geomenow.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.compose.ui.platform.LocalContext
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geomenow.presentation.setup.SetupStepRoute

fun NavGraphBuilder.setupGraph(navController: NavHostController) {
    navigation(route = GeoMeNowRoutes.SETUP_GRAPH, startDestination = GeoMeNowRoutes.PERSONALIZATION_STEP_1) {
        composable(GeoMeNowRoutes.PERSONALIZATION_STEP_1) {
            SetupStepRoute(1, onContinue = { navController.navigate(GeoMeNowRoutes.PERSONALIZATION_BUDGET) }, onBack = { navController.popBackStack() }, onSkip = { navController.navigate(GeoMeNowRoutes.PERMISSION_CAMERA) })
        }
        composable(GeoMeNowRoutes.PERSONALIZATION_BUDGET) {
            SetupStepRoute(2, onContinue = { navController.navigate(GeoMeNowRoutes.PERSONALIZATION_STEP_3) }, onBack = { navController.popBackStack() })
        }
        composable(GeoMeNowRoutes.PERSONALIZATION_STEP_3) {
            SetupStepRoute(3, onContinue = { navController.navigate(GeoMeNowRoutes.PERMISSION_CAMERA) }, onBack = { navController.popBackStack() })
        }
        composable(GeoMeNowRoutes.PERMISSION_CAMERA) {
            SetupStepRoute(4, onContinue = { navController.navigate(GeoMeNowRoutes.PERMISSION_LOCATION) }, onBack = { navController.popBackStack() })
        }
        composable(GeoMeNowRoutes.PERMISSION_LOCATION) {
            SetupStepRoute(5, onContinue = { navController.navigate(GeoMeNowRoutes.PERMISSION_VPS) }, onBack = { navController.popBackStack() })
        }
        composable(GeoMeNowRoutes.PERMISSION_VPS) {
            SetupStepRoute(6, onContinue = { navController.navigate(GeoMeNowRoutes.PERMISSION_AR_READY) }, onBack = { navController.popBackStack() })
        }
        composable(GeoMeNowRoutes.PERMISSION_AR_READY) {
            val session = GeoMeNowSession(LocalContext.current)
            SetupStepRoute(
                7,
                onContinue = {
                    session.markSetupCompleted()
                    navController.navigateToMainClearingBackStack(startOnAr = true)
                },
                onBack = { navController.popBackStack() },
                onGoHome = {
                    session.markSetupCompleted()
                    navController.navigateToMainClearingBackStack()
                }
            )
        }
    }
}
