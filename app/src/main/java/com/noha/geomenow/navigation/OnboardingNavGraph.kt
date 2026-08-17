package com.noha.geomenow.navigation

import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geomenow.presentation.onboarding.OnboardingRoute

fun NavGraphBuilder.onboardingGraph(navController: NavHostController) {
    navigation(
        route = GeoMeNowRoutes.ONBOARDING_GRAPH,
        startDestination = GeoMeNowRoutes.ONBOARDING_STEP_1
    ) {
        composable(GeoMeNowRoutes.ONBOARDING_STEP_1) {
            val session = GeoMeNowSession(LocalContext.current)
            OnboardingRoute(
                step = 1,
                onNext = { navController.navigate(GeoMeNowRoutes.ONBOARDING_STEP_2) },
                onSkip = {
                    session.completeOnboarding()
                    navController.navigateToAuthClearingOnboarding()
                },
                onSignIn = {
                    session.completeOnboarding()
                    navController.navigateToAuthClearingOnboarding()
                }
            )
        }
        composable(GeoMeNowRoutes.ONBOARDING_STEP_2) {
            val session = GeoMeNowSession(LocalContext.current)
            OnboardingRoute(
                step = 2,
                onNext = { navController.navigate(GeoMeNowRoutes.ONBOARDING_STEP_3) },
                onSkip = {
                    session.completeOnboarding()
                    navController.navigateToAuthClearingOnboarding()
                },
                onSignIn = {
                    session.completeOnboarding()
                    navController.navigateToAuthClearingOnboarding()
                }
            )
        }
        composable(GeoMeNowRoutes.ONBOARDING_STEP_3) {
            val session = GeoMeNowSession(LocalContext.current)
            OnboardingRoute(
                step = 3,
                onNext = { navController.navigate(GeoMeNowRoutes.ONBOARDING_STEP_4) },
                onSkip = {
                    session.completeOnboarding()
                    navController.navigateToAuthClearingOnboarding()
                },
                onSignIn = {
                    session.completeOnboarding()
                    navController.navigateToAuthClearingOnboarding()
                }
            )
        }
        composable(GeoMeNowRoutes.ONBOARDING_STEP_4) {
            val session = GeoMeNowSession(LocalContext.current)
            OnboardingRoute(
                step = 4,
                onNext = {
                    session.completeOnboarding()
                    navController.navigateToAuthClearingOnboarding()
                },
                onSkip = {
                    session.completeOnboarding()
                    navController.navigateToAuthClearingOnboarding()
                },
                onSignIn = {
                    session.completeOnboarding()
                    navController.navigateToAuthClearingOnboarding()
                }
            )
        }
    }
}
