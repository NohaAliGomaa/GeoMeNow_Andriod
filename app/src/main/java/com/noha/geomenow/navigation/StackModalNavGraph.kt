package com.noha.geomenow.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import androidx.compose.ui.res.stringResource
import com.noha.geoarlearning.R
import com.noha.geomenow.presentation.saved.SavedPropertiesRoute
import com.noha.geomenow.presentation.messages.AgentChatRoute
import com.noha.geomenow.presentation.stack.AiChatRoute
import com.noha.geomenow.presentation.ar.ArHistoryRoute
import com.noha.geomenow.presentation.navigation.PropertyNavigationRoute
import com.noha.geomenow.presentation.property.PropertyDetailsRoute
import com.noha.geomenow.presentation.schedule.ScheduleStep1Route
import com.noha.geomenow.presentation.schedule.ScheduleStep2Route
import com.noha.geomenow.presentation.schedule.ScheduleStep3Route
import com.noha.geomenow.presentation.schedule.ViewingConfirmationRoute
import com.noha.geomenow.presentation.schedule.scheduleSharedViewModel

/**
 * Stack overlays + modal dialogs / sheets hosted on the root [NavHost].
 * These sit above [GeoMeNowRoutes.MAIN_GRAPH] and hide the bottom bar.
 */
fun NavGraphBuilder.stackAndModalGraph(navController: NavHostController) {
    composable(
        route = GeoMeNowRoutes.PROPERTY_DETAILS,
        arguments = listOf(
            navArgument(GeoMeNowRoutes.Args.PROPERTY_ID) { type = NavType.StringType }
        ),
        deepLinks = listOf(
            navDeepLink { uriPattern = GeoMeNowDeepLinks.PROPERTY },
            navDeepLink { uriPattern = GeoMeNowDeepLinks.PROPERTY_HTTPS },
            navDeepLink { uriPattern = GeoMeNowDeepLinks.PROPERTY_HTTPS_WWW }
        )
    ) { entry ->
        val propertyId = entry.arguments?.getString(GeoMeNowRoutes.Args.PROPERTY_ID).orEmpty()
        PropertyDetailsRoute(
            onBack = { navController.popBackStack() },
            onBackToAr = { navController.navigateToPropertyAr(propertyId) },
            onNavigate = { id -> navController.navigate(GeoMeNowRoutes.propertyNavigation(id)) },
            onOpenProperty = { id -> navController.navigate(GeoMeNowRoutes.propertyDetails(id)) },
            onContactAgent = {
                navController.navigateToAgentChat(conversationIdForProperty(propertyId))
            },
            onScheduleViewing = navController::navigateToSchedule
        )
    }

    composable(
        route = GeoMeNowRoutes.SAVED_PROPERTIES,
        deepLinks = listOf(navDeepLink { uriPattern = GeoMeNowDeepLinks.SAVED })
    ) {
        SavedPropertiesRoute(
            onBack = { navController.popBackStack() },
            onOpenProperty = navController::navigateToProperty,
            onOpenArView = { id -> navController.navigate(GeoMeNowRoutes.propertyArView(id)) },
            onNavigate = { id -> navController.navigate(GeoMeNowRoutes.propertyNavigation(id)) },
            onOpenArDiscovery = {
                navController.popBackStack()
                navController.navigateToTab(GeoMeNowTab.Ar)
            },
            onOpenExplore = {
                navController.popBackStack()
                navController.navigateToTab(GeoMeNowTab.Explore)
            }
        )
    }

    composable(
        route = GeoMeNowRoutes.AR_HISTORY,
        deepLinks = listOf(navDeepLink { uriPattern = GeoMeNowDeepLinks.AR_HISTORY })
    ) {
        ArHistoryRoute(
            onBack = { navController.popBackStack() },
            onOpenProperty = navController::navigateToProperty
        )
    }

    composable(
        route = GeoMeNowRoutes.AGENT_CHAT,
        arguments = listOf(navArgument(GeoMeNowRoutes.Args.CONVERSATION_ID) { type = NavType.StringType }),
        deepLinks = listOf(navDeepLink { uriPattern = GeoMeNowDeepLinks.AGENT_CHAT }, navDeepLink { uriPattern = GeoMeNowDeepLinks.AGENT_CHAT_HTTPS })
    ) { entry ->
        val conversationId = entry.arguments?.getString(GeoMeNowRoutes.Args.CONVERSATION_ID).orEmpty()
        AgentChatRoute(
            conversationId = conversationId,
            onBack = { navController.popBackStack() },
            onSchedule = { propertyId -> navController.navigateToSchedule(propertyId) },
            onOpenProperty = navController::navigateToProperty,
            onOpenArView = { id -> navController.navigate(GeoMeNowRoutes.propertyArView(id)) },
            onNavigate = { id -> navController.navigate(GeoMeNowRoutes.propertyNavigation(id)) }
        )
    }

    composable(
        route = GeoMeNowRoutes.AI_CHAT,
        deepLinks = listOf(navDeepLink { uriPattern = GeoMeNowDeepLinks.AI_CHAT })
    ) {
        AiChatRoute(onBack = { navController.popBackStack() }, onOpenProperty = { propertyId -> navController.navigateToProperty(propertyId) })
    }

    composable(
        route = GeoMeNowRoutes.PROPERTY_NAVIGATION,
        arguments = listOf(navArgument(GeoMeNowRoutes.Args.PROPERTY_ID) { type = NavType.StringType }),
        deepLinks = listOf(navDeepLink { uriPattern = GeoMeNowDeepLinks.NAVIGATION })
    ) { entry ->
        val propertyId = entry.arguments?.getString(GeoMeNowRoutes.Args.PROPERTY_ID).orEmpty()
        PropertyNavigationRoute(
            propertyId = propertyId,
            onBack = { navController.popBackStack() },
            onPreview = { navController.navigateToProperty(propertyId) },
            onOpenArNavigation = { id ->
                navController.navigate(GeoMeNowRoutes.propertyArView(id))
            }
        )
    }

    composable(
        route = GeoMeNowRoutes.PROPERTY_AR_VIEW,
        arguments = listOf(navArgument(GeoMeNowRoutes.Args.PROPERTY_ID) { type = NavType.StringType })
    ) { entry ->
        val propertyId = entry.arguments?.getString(GeoMeNowRoutes.Args.PROPERTY_ID).orEmpty()
        com.noha.geomenow.presentation.ar.PropertyArRoute(
            propertyId = propertyId,
            onBack = { navController.popBackStack() },
            onPropertyTapped = navController::navigateToProperty,
            onMapNavigation = { id -> navController.navigate(GeoMeNowRoutes.propertyNavigation(id)) },
            onOpenMapMode = { navController.popBackStack() },
            onContactAgent = { id -> navController.navigateToAgentChat(conversationIdForProperty(id)) }
        )
    }

    // Schedule viewing steps (modal stack flow)
    composable(
        route = GeoMeNowRoutes.SCHEDULE_STEP_1,
        arguments = listOf(
            navArgument(GeoMeNowRoutes.Args.PROPERTY_ID) { type = NavType.StringType }
        ),
        deepLinks = listOf(
            navDeepLink { uriPattern = GeoMeNowDeepLinks.SCHEDULE }
        )
    ) { entry ->
        val propertyId = entry.arguments?.getString(GeoMeNowRoutes.Args.PROPERTY_ID).orEmpty()
        val viewModel = scheduleSharedViewModel(navController, propertyId, entry)
        ScheduleStep1Route(
            viewModel = viewModel,
            onContinue = { navController.navigate(GeoMeNowRoutes.scheduleStep2(propertyId)) },
            onCancel = { navController.popBackStack() },
            onBack = { navController.popBackStack() }
        )
    }
    composable(
        route = GeoMeNowRoutes.SCHEDULE_STEP_2,
        arguments = listOf(
            navArgument(GeoMeNowRoutes.Args.PROPERTY_ID) { type = NavType.StringType }
        )
    ) { entry ->
        val propertyId = entry.arguments?.getString(GeoMeNowRoutes.Args.PROPERTY_ID).orEmpty()
        val viewModel = scheduleSharedViewModel(navController, propertyId, entry)
        ScheduleStep2Route(
            viewModel = viewModel,
            onReview = { navController.navigate(GeoMeNowRoutes.scheduleStep3(propertyId)) },
            onEditBooking = { navController.popBackStack() },
            onBack = { navController.popBackStack() }
        )
    }
    composable(
        route = GeoMeNowRoutes.SCHEDULE_STEP_3,
        arguments = listOf(
            navArgument(GeoMeNowRoutes.Args.PROPERTY_ID) { type = NavType.StringType }
        )
    ) { entry ->
        val propertyId = entry.arguments?.getString(GeoMeNowRoutes.Args.PROPERTY_ID).orEmpty()
        val viewModel = scheduleSharedViewModel(navController, propertyId, entry)
        ScheduleStep3Route(
            viewModel = viewModel,
            onConfirmed = { viewingId ->
                navController.navigateToViewingConfirmation(viewingId)
            },
            onEdit = {
                navController.popBackStack(GeoMeNowRoutes.scheduleStep1(propertyId), inclusive = false)
            },
            onChatAgent = { agentId ->
                navController.navigateToAgentChat(conversationIdForAgent(agentId))
            },
            onBack = { navController.popBackStack() }
        )
    }

    // Modal dialogs / sheets
    dialog(
        route = GeoMeNowRoutes.VIEWING_CONFIRMATION,
        arguments = listOf(
            navArgument(GeoMeNowRoutes.Args.VIEWING_ID) { type = NavType.StringType }
        )
    ) {
        ViewingConfirmationRoute(
            onBackToHome = { navController.navigateToMainClearingBackStack() },
            onViewInMessages = {
                navController.popBackStack(GeoMeNowRoutes.MAIN_GRAPH, inclusive = false)
                navController.navigateToTab(GeoMeNowTab.Messages)
            },
            onDismiss = { navController.popBackStack() }
        )
    }

    dialog(
        route = GeoMeNowRoutes.AR_NOT_AVAILABLE,
        arguments = listOf(navArgument(GeoMeNowRoutes.Args.PROPERTY_ID) { type = NavType.StringType })
    ) { entry ->
        val propertyId = entry.arguments?.getString(GeoMeNowRoutes.Args.PROPERTY_ID).orEmpty()
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { navController.popBackStack() },
            title = { androidx.compose.material3.Text(stringResource(R.string.ar_not_available)) },
            text = { androidx.compose.material3.Text(stringResource(R.string.ar_not_available_body)) },
            confirmButton = { androidx.compose.material3.TextButton(onClick = { navController.popBackStack(); navController.navigate(GeoMeNowRoutes.propertyNavigation(propertyId)) }) { androidx.compose.material3.Text(stringResource(R.string.ar_navigate_instead)) } },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { navController.popBackStack() }) { androidx.compose.material3.Text(stringResource(R.string.ar_dismiss)) } }
        )
    }

    dialog(
        route = GeoMeNowRoutes.AR_PROPERTY_PREVIEW,
        arguments = listOf(navArgument(GeoMeNowRoutes.Args.PROPERTY_ID) { type = NavType.StringType })
    ) { entry ->
        val propertyId = entry.arguments?.getString(GeoMeNowRoutes.Args.PROPERTY_ID).orEmpty()
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { navController.popBackStack() },
            title = { androidx.compose.material3.Text(stringResource(R.string.property_preview_title)) },
            text = { androidx.compose.material3.Text(stringResource(R.string.property_preview_body, propertyId)) },
            confirmButton = { androidx.compose.material3.TextButton(onClick = { navController.popBackStack(); navController.navigateToProperty(propertyId) }) { androidx.compose.material3.Text(stringResource(R.string.ar_details)) } },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { navController.popBackStack() }) { androidx.compose.material3.Text(stringResource(R.string.ar_close)) } }
        )
    }

    dialog(route = GeoMeNowRoutes.EXPLORE_FILTERS) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { navController.popBackStack() },
            title = { androidx.compose.material3.Text(stringResource(R.string.search_filters)) },
            text = { androidx.compose.material3.Text(stringResource(R.string.search_filters_body)) },
            confirmButton = { androidx.compose.material3.TextButton(onClick = { navController.popBackStack() }) { androidx.compose.material3.Text(stringResource(R.string.search_apply)) } },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { navController.popBackStack() }) { androidx.compose.material3.Text(stringResource(R.string.search_cancel)) } }
        )
    }

    dialog(route = GeoMeNowRoutes.SIGN_IN_REQUIRED) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { navController.popBackStack() },
            title = { androidx.compose.material3.Text(stringResource(R.string.guest_schedule_title)) },
            text = { androidx.compose.material3.Text(stringResource(R.string.guest_schedule_body)) },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        navController.popBackStack()
                        val session = com.noha.geomenow.data.session.GeoMeNowSession(
                            navController.context
                        )
                        session.clearAuthentication()
                        navController.navigate(GeoMeNowRoutes.AUTH_GRAPH) {
                            popUpTo(GeoMeNowRoutes.MAIN_GRAPH) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                ) { androidx.compose.material3.Text(stringResource(R.string.auth_sign_in)) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { navController.popBackStack() }) {
                    androidx.compose.material3.Text(stringResource(R.string.ar_dismiss))
                }
            }
        )
    }

    composable(GeoMeNowRoutes.NOTIFICATIONS) {
        com.noha.geomenow.presentation.notifications.NotificationsRoute(
            onBack = { navController.popBackStack() }
        )
    }
}