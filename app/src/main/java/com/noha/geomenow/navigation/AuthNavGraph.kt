package com.noha.geomenow.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import androidx.navigation.navigation
import androidx.compose.ui.platform.LocalContext
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geomenow.presentation.auth.CreateAccountRoute
import com.noha.geomenow.presentation.auth.ForgotPasswordRoute
import com.noha.geomenow.presentation.auth.ResetPasswordRoute
import com.noha.geomenow.presentation.auth.SignInRoute

fun NavGraphBuilder.authGraph(navController: NavHostController) {
    navigation(route = GeoMeNowRoutes.AUTH_GRAPH, startDestination = GeoMeNowRoutes.SIGN_IN) {
        composable(GeoMeNowRoutes.SIGN_IN, deepLinks = listOf(navDeepLink { uriPattern = GeoMeNowDeepLinks.SIGN_IN })) {
            val session = GeoMeNowSession(LocalContext.current)
            SignInRoute(
                onSignedIn = {
                    when {
                        session.isCorporatePortal -> navController.navigateToCorporateClearingBackStack()
                        session.isSetupCompleted -> navController.navigateToMainClearingBackStack()
                        else -> navController.navigateToSetupClearingAuth()
                    }
                },
                onCreateAccount = { navController.navigate(GeoMeNowRoutes.CREATE_ACCOUNT) },
                onForgotPassword = { navController.navigate(GeoMeNowRoutes.FORGOT_PASSWORD) },
                onContinueAsGuest = {
                    session.enterGuestMode()
                    if (session.locationLatitude == null || session.locationLongitude == null) {
                        navController.navigate(GeoMeNowRoutes.LOCATION_GATE) {
                            popUpTo(GeoMeNowRoutes.AUTH_GRAPH) { inclusive = true }
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigateToMainClearingBackStack()
                    }
                }
            )
        }

        composable(GeoMeNowRoutes.FORGOT_PASSWORD) {
            ForgotPasswordRoute(
                onBackToSignIn = { navController.popBackStack() },
                onCreateAccount = { navController.navigate(GeoMeNowRoutes.CREATE_ACCOUNT) },
                onEnterResetCode = { email ->
                    navController.navigate(GeoMeNowRoutes.resetPassword(email))
                }
            )
        }
        composable(
            route = GeoMeNowRoutes.RESET_PASSWORD,
            arguments = listOf(
                androidx.navigation.navArgument("email") {
                    type = androidx.navigation.NavType.StringType
                }
            )
        ) { entry ->
            val email = android.net.Uri.decode(entry.arguments?.getString("email").orEmpty())
            val session = GeoMeNowSession(LocalContext.current)
            ResetPasswordRoute(
                email = email,
                onResetComplete = {
                    when {
                        session.isCorporatePortal -> navController.navigateToCorporateClearingBackStack()
                        session.isSetupCompleted -> navController.navigateToMainClearingBackStack()
                        else -> navController.navigateToSetupClearingAuth()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(GeoMeNowRoutes.CREATE_ACCOUNT, deepLinks = listOf(navDeepLink { uriPattern = GeoMeNowDeepLinks.CREATE_ACCOUNT })) {
            val session = GeoMeNowSession(LocalContext.current)
            CreateAccountRoute(
                onBackToSignIn = { navController.popBackStack() },
                onRegistered = {
                    // A newly created account must always go through its own
                    // personalization + real permission flow, even if an older
                    // account had already completed setup on this device.
                    session.resetSetupForNewAccount()
                    navController.navigateToSetupClearingAuth()
                }
            )
        }
    }
}
