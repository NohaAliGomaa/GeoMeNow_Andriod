package com.noha.geomenow.presentation.schedule

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import com.noha.geomenow.navigation.GeoMeNowRoutes

@Composable
fun scheduleSharedViewModel(
    navController: NavHostController,
    propertyId: String,
    currentEntry: NavBackStackEntry
): ScheduleViewingViewModel {
    val parentEntry = remember(currentEntry, propertyId) {
        runCatching {
            navController.getBackStackEntry(GeoMeNowRoutes.scheduleStep1(propertyId))
        }.getOrDefault(currentEntry)
    }
    return hiltViewModel(parentEntry)
}
