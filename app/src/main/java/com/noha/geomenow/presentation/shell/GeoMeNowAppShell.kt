package com.noha.geomenow.presentation.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import com.noha.geomenow.data.session.SessionAuthEvents
import com.noha.geomenow.navigation.GeoMeNowRoutes
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.noha.geoarlearning.R
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.navigation.GeoMeNowNavHost
import com.noha.geomenow.navigation.GeoMeNowTab
import com.noha.geomenow.navigation.navigateToTab
import com.noha.geomenow.navigation.shouldShowBottomBar

/**
 * App shell: root [GeoMeNowNavHost] + 5-tab bottom navigation.
 * Shared product shell with the Figma-inspired five-tab navigation.
 */
@Composable
fun GeoMeNowAppShell() {
    val context = LocalContext.current
    val session = remember(context) { com.noha.geomenow.data.session.GeoMeNowSession(context) }
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = shouldShowBottomBar(currentRoute)

    LaunchedEffect(navController) {
        SessionAuthEvents.unauthorized.collect {
            navController.navigate(GeoMeNowRoutes.AUTH_GRAPH) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                GeoMeNowBottomBar(
                    currentRoute = currentRoute,
                    onTabSelected = { tab -> navController.navigateToTab(tab) }
                )
            }
        }
    ) { padding ->
        GeoMeNowNavHost(
            navController = navController,
            modifier = Modifier.padding(padding),
            startDestination = session.initialRoute()
        )
    }
}

@Composable
private fun GeoMeNowBottomBar(
    currentRoute: String?,
    onTabSelected: (GeoMeNowTab) -> Unit
) {
    Surface(color = GeoMeNowColors.White, shadowElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            GeoMeNowTab.entries.forEach { tab ->
                val tabLabel = tabLabel(tab)
                val selected = currentRoute != null && (
                    currentRoute == tab.startRoute || currentRoute == tab.graphRoute || currentRoute.startsWith(tab.graphRoute)
                )
                if (tab == GeoMeNowTab.Ar) {
                    Box(modifier = Modifier.size(70.dp), contentAlignment = Alignment.Center) {
                        Surface(
                            onClick = { onTabSelected(tab) },
                            shape = CircleShape,
                            color = GeoMeNowColors.Teal500,
                            shadowElevation = 5.dp,
                            modifier = Modifier.size(62.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(GeoIcons.Camera, contentDescription = tabLabel, tint = GeoMeNowColors.White, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                } else {
                    Surface(
                        onClick = { onTabSelected(tab) },
                        color = androidx.compose.ui.graphics.Color.Transparent,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)) {
                            Icon(tabIcon(tab), contentDescription = tabLabel, tint = if (selected) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral400, modifier = Modifier.size(23.dp))
                            Text(tabLabel, color = if (selected) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral400, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: GeoMeNowTab) = when (tab) {
    GeoMeNowTab.Home -> GeoIcons.Home
    GeoMeNowTab.Explore -> GeoIcons.Explore
    GeoMeNowTab.Ar -> GeoIcons.ArView
    GeoMeNowTab.Messages -> GeoIcons.Messages
    GeoMeNowTab.Profile -> GeoIcons.Profile
}

@Composable
private fun tabLabel(tab: GeoMeNowTab): String = when (tab) {
    GeoMeNowTab.Home -> stringResource(R.string.tab_home)
    GeoMeNowTab.Explore -> stringResource(R.string.tab_explore)
    GeoMeNowTab.Ar -> stringResource(R.string.tab_ar)
    GeoMeNowTab.Messages -> stringResource(R.string.tab_messages)
    GeoMeNowTab.Profile -> stringResource(R.string.tab_profile)
}
