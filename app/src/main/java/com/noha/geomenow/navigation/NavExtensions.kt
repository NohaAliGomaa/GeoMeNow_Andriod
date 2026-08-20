package com.noha.geomenow.navigation

import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.navOptions
import com.noha.geomenow.data.session.GeoMeNowSession

/** Clears auth/onboarding/setup and enters the main tab shell. */
fun NavController.navigateToMainClearingBackStack(startOnAr: Boolean = false) {
    navigate(GeoMeNowRoutes.MAIN_GRAPH) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
    if (startOnAr) {
        navigate(GeoMeNowRoutes.AR_GRAPH) {
            launchSingleTop = true
        }
    }
}

fun NavController.navigateToCorporateClearingBackStack() {
    navigate(GeoMeNowRoutes.CORPORATE_GRAPH) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

/** Clears onboarding and opens auth. */
fun NavController.navigateToAuthClearingOnboarding() {
    navigate(GeoMeNowRoutes.AUTH_GRAPH) {
        popUpTo(GeoMeNowRoutes.ONBOARDING_GRAPH) { inclusive = true }
        launchSingleTop = true
    }
}

/** After auth → setup (personalization / permissions). */
fun NavController.navigateToSetupClearingAuth() {
    navigate(GeoMeNowRoutes.SETUP_GRAPH) {
        popUpTo(GeoMeNowRoutes.AUTH_GRAPH) { inclusive = true }
        launchSingleTop = true
    }
}

/** Bottom-nav tab switch with state save/restore. */
fun NavHostController.navigateToTab(tab: GeoMeNowTab) {
    navigate(tab.graphRoute) {
        popUpTo(GeoMeNowRoutes.MAIN_GRAPH) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

fun NavController.navigateToProperty(propertyId: String) {
    navigate(GeoMeNowRoutes.propertyDetails(propertyId))
}

/** Opens AR camera and auto-starts walking navigation to [propertyId]. */
fun NavController.navigateToPropertyAr(propertyId: String) {
    navigate(GeoMeNowRoutes.propertyArView(propertyId))
}

fun NavController.navigateToSchedule(propertyId: String) {
    val context = context
    val session = GeoMeNowSession(context)
    if (!session.canSchedule) {
        navigate(GeoMeNowRoutes.SIGN_IN_REQUIRED)
        return
    }
    navigate(GeoMeNowRoutes.scheduleStep1(propertyId))
}

fun NavController.navigateToAgentChat(conversationId: String) {
    navigate(GeoMeNowRoutes.agentChat(conversationId))
}

fun NavController.navigateToViewingConfirmation(viewingId: String) {
    navigate(GeoMeNowRoutes.viewingConfirmation(viewingId)) {
        launchSingleTop = true
    }
}

/**
 * Bottom bar is visible only on main tab leaf / graph routes.
 * Hidden for auth, setup, stack overlays, and modal destinations.
 */
fun shouldShowBottomBar(route: String?): Boolean {
    if (route == null) return false
    if (route == GeoMeNowRoutes.LOCATION_GATE) return false
    if (route.startsWith("corporate")) return false
    if (route == GeoMeNowRoutes.NOTIFICATIONS) return false
    if (GeoMeNowTab.leafRoutes.contains(route)) return true
    if (GeoMeNowTab.graphRoutes.contains(route)) return true
    // Nested destinations under a tab graph (future children)
    return GeoMeNowTab.entries.any { tab ->
        route.startsWith(tab.graphRoute) &&
            !route.startsWith("property/") &&
            !route.startsWith("schedule/") &&
            !route.startsWith("modal/") &&
            !route.startsWith("sheet/") &&
            !route.startsWith("messages/agent") &&
            !route.startsWith("messages/ai") &&
            route != GeoMeNowRoutes.SAVED_PROPERTIES &&
            route != GeoMeNowRoutes.AR_HISTORY &&
            !route.startsWith("navigation/") &&
            !route.startsWith("property_ar/")
    }
}

val singleTopOptions = navOptions {
    launchSingleTop = true
}

/** Opens agent chat for a property by creating/finding the live conversation. */
fun conversationIdForProperty(propertyId: String): String = "property:$propertyId"

/** Opens agent chat for an agent by property association when only the agent id is known. */
fun conversationIdForAgent(agentId: String): String = "agent:$agentId"
