package com.noha.geoarlearning.data.repository

import com.noha.geoarlearning.domain.model.FilteredLocation
import com.noha.geoarlearning.domain.model.NavigationRoute
import com.noha.geoarlearning.domain.model.NavigationSnapshot
import com.noha.geoarlearning.domain.model.Restaurant
import com.noha.geoarlearning.domain.navigation.NavigationEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Orchestrates active navigation state: route, waypoints, and arrival detection.
 */
class NavigationRepository(
    private val navigationEngine: NavigationEngine = NavigationEngine()
) {
    private val _snapshot = MutableStateFlow<NavigationSnapshot?>(null)
    val snapshot: StateFlow<NavigationSnapshot?> = _snapshot.asStateFlow()

    private val _isNavigating = MutableStateFlow(false)
    val isNavigating: StateFlow<Boolean> = _isNavigating.asStateFlow()

    fun startNavigation(
        destination: Restaurant,
        route: NavigationRoute
    ) {
        navigationEngine.start(destination, route)
        _isNavigating.value = true
    }

    fun updateLocation(filteredLocation: FilteredLocation) {
        val updated = navigationEngine.update(filteredLocation) ?: return
        _snapshot.value = updated
        if (updated.hasArrived) {
            _isNavigating.value = false
        }
    }

    fun stopNavigation() {
        navigationEngine.stop()
        _snapshot.value = null
        _isNavigating.value = false
    }

    fun currentRoute(): NavigationRoute? = navigationEngine.currentRoute()
}
