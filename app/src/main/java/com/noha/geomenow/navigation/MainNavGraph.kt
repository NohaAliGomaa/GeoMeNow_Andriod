package com.noha.geomenow.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import androidx.navigation.navigation
import com.noha.geomenow.presentation.home.HomeRoute
import com.noha.geomenow.presentation.explore.SearchRoute
import com.noha.geomenow.presentation.profile.ContactSupportRoute
import com.noha.geomenow.presentation.profile.HelpSupportRoute
import com.noha.geomenow.presentation.profile.PrivacyDataRoute
import com.noha.geomenow.presentation.profile.ProfileRoute
import com.noha.geomenow.presentation.profile.ProfileEditRoute
import com.noha.geomenow.presentation.messages.MessagesRoute
import com.noha.geomenow.presentation.ar.PropertyArRoute

/**
 * Main shell: five nested tab graphs for bottom navigation.
 * Stack / modal destinations live on the root host, not inside tabs.
 */
fun NavGraphBuilder.mainGraph(navController: NavHostController) {
    navigation(
        route = GeoMeNowRoutes.MAIN_GRAPH,
        startDestination = GeoMeNowRoutes.HOME_GRAPH
    ) {
        homeTab(navController)
        exploreTab(navController)
        arTab(navController)
        messagesTab(navController)
        profileTab(navController)
    }
}

private fun NavGraphBuilder.homeTab(navController: NavHostController) {
    navigation(
        route = GeoMeNowRoutes.HOME_GRAPH,
        startDestination = GeoMeNowRoutes.HOME
    ) {
        composable(
            route = GeoMeNowRoutes.HOME,
            deepLinks = listOf(navDeepLink { uriPattern = GeoMeNowDeepLinks.HOME })
        ) {
            HomeRoute(
                onOpenExplore = { navController.navigateToTab(GeoMeNowTab.Explore) },
                onOpenArView = { navController.navigateToTab(GeoMeNowTab.Ar) },
                onOpenPropertyAr = navController::navigateToPropertyAr,
                onOpenProperty = navController::navigateToProperty,
                onOpenSaved = { navController.navigate(GeoMeNowRoutes.SAVED_PROPERTIES) },
                onOpenArHistory = { navController.navigate(GeoMeNowRoutes.AR_HISTORY) },
                onOpenAiAssistant = { navController.navigate(GeoMeNowRoutes.AI_CHAT) }
            )
        }
    }
}

private fun NavGraphBuilder.exploreTab(navController: NavHostController) {
    navigation(
        route = GeoMeNowRoutes.EXPLORE_GRAPH,
        startDestination = GeoMeNowRoutes.EXPLORE
    ) {
        composable(
            route = GeoMeNowRoutes.EXPLORE,
            deepLinks = listOf(navDeepLink { uriPattern = GeoMeNowDeepLinks.EXPLORE })
        ) {
            SearchRoute(
                onOpenProperty = navController::navigateToProperty,
                onOpenArView = { navController.navigateToTab(GeoMeNowTab.Ar) },
                onOpenPropertyAr = navController::navigateToPropertyAr,
                onNavigate = { propertyId ->
                    navController.navigate(GeoMeNowRoutes.propertyNavigation(propertyId))
                },
                onOpenFilters = {
                    navController.navigate(GeoMeNowRoutes.EXPLORE_FILTERS)
                }
            )
        }
    }
}

private fun NavGraphBuilder.arTab(navController: NavHostController) {
    navigation(
        route = GeoMeNowRoutes.AR_GRAPH,
        startDestination = GeoMeNowRoutes.AR_VIEW
    ) {
        composable(
            route = GeoMeNowRoutes.AR_VIEW,
            deepLinks = listOf(navDeepLink { uriPattern = GeoMeNowDeepLinks.AR })
        ) {
            PropertyArRoute(
                propertyId = null,
                onBack = { navController.navigateToTab(GeoMeNowTab.Home) },
                onPropertyTapped = navController::navigateToProperty,
                onMapNavigation = { id -> navController.navigate(GeoMeNowRoutes.propertyNavigation(id)) },
                onOpenMapMode = { navController.navigateToTab(GeoMeNowTab.Explore) },
                onContactAgent = { id -> navController.navigateToAgentChat(conversationIdForProperty(id)) }
            )
        }
    }
}

private fun NavGraphBuilder.messagesTab(navController: NavHostController) {
    navigation(
        route = GeoMeNowRoutes.MESSAGES_GRAPH,
        startDestination = GeoMeNowRoutes.MESSAGES
    ) {
        composable(
            route = GeoMeNowRoutes.MESSAGES,
            deepLinks = listOf(navDeepLink { uriPattern = GeoMeNowDeepLinks.MESSAGES })
        ) {
            MessagesRoute(
                onOpenAgentChat = navController::navigateToAgentChat,
                onOpenAi = { navController.navigate(GeoMeNowRoutes.AI_CHAT) },
                onOpenExplore = { navController.navigateToTab(GeoMeNowTab.Explore) },
                onOpenSaved = { navController.navigate(GeoMeNowRoutes.SAVED_PROPERTIES) },
                onOpenArHistory = { navController.navigate(GeoMeNowRoutes.AR_HISTORY) },
                onBookViewing = navController::navigateToSchedule
            )
        }
    }
}

private fun NavGraphBuilder.profileTab(navController: NavHostController) {
    navigation(
        route = GeoMeNowRoutes.PROFILE_GRAPH,
        startDestination = GeoMeNowRoutes.PROFILE
    ) {
        composable(
            route = GeoMeNowRoutes.PROFILE,
            deepLinks = listOf(navDeepLink { uriPattern = GeoMeNowDeepLinks.PROFILE })
        ) {
            ProfileRoute(
                onOpenSaved = { navController.navigate(GeoMeNowRoutes.SAVED_PROPERTIES) },
                onOpenArHistory = { navController.navigate(GeoMeNowRoutes.AR_HISTORY) },
                onEditPreferences = { navController.navigate(GeoMeNowRoutes.profileEdit("preferences")) },
                onOpenBudget = { navController.navigate(GeoMeNowRoutes.profileEdit("budget")) },
                onOpenAreas = { navController.navigate(GeoMeNowRoutes.profileEdit("areas")) },
                onOpenInterests = { navController.navigate(GeoMeNowRoutes.profileEdit("interests")) },
                onOpenNotifications = { navController.navigate(GeoMeNowRoutes.NOTIFICATIONS) },
                onOpenPrivacy = { navController.navigate(GeoMeNowRoutes.PROFILE_PRIVACY) },
                onOpenHelp = { navController.navigate(GeoMeNowRoutes.PROFILE_HELP) },
                onOpenContact = { navController.navigate(GeoMeNowRoutes.PROFILE_CONTACT) },
                onLoggedOut = {
                    navController.navigate(GeoMeNowRoutes.AUTH_GRAPH) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(
            route = GeoMeNowRoutes.PROFILE_EDIT,
            arguments = listOf(
                androidx.navigation.navArgument("kind") {
                    type = androidx.navigation.NavType.StringType
                }
            )
        ) { entry ->
            val kind = entry.arguments?.getString("kind") ?: "preferences"
            ProfileEditRoute(kind = kind, onBack = { navController.popBackStack() })
        }
        composable(GeoMeNowRoutes.PROFILE_PRIVACY) {
            PrivacyDataRoute(
                onBack = { navController.popBackStack() },
                onAccountDeleted = {
                    navController.navigate(GeoMeNowRoutes.AUTH_GRAPH) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(GeoMeNowRoutes.PROFILE_HELP) {
            HelpSupportRoute(
                onBack = { navController.popBackStack() },
                onOpenContact = { navController.navigate(GeoMeNowRoutes.PROFILE_CONTACT) }
            )
        }
        composable(GeoMeNowRoutes.PROFILE_CONTACT) {
            ContactSupportRoute(onBack = { navController.popBackStack() })
        }
    }
}
