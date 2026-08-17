package com.noha.geoarlearning.data.repository

import com.noha.geoarlearning.data.remote.RoutingService
import com.noha.geoarlearning.domain.model.NavigationRoute
import com.noha.geoarlearning.domain.model.Restaurant

/**
 * Fetches and caches walking routes via free [RoutingService]
 * (OpenRouteService preferred, OSRM fallback).
 *
 * Path: `app/src/main/java/com/noha/geoarlearning/data/repository/RouteRepository.kt`
 */
class RouteRepository(
    private val routingService: RoutingService
) {
    private var cachedRoute: NavigationRoute? = null
    private var cachedDestinationId: String? = null
    private var cachedOriginKey: String? = null

    suspend fun fetchRoute(
        originLat: Double,
        originLng: Double,
        destination: Restaurant
    ): Result<NavigationRoute> {
        val originKey = "%.5f,%.5f".format(originLat, originLng)
        val cacheHit = cachedRoute
            ?.takeIf { it.isStreetRoute }
            ?.takeIf { cachedDestinationId == destination.id }
            ?.takeIf { cachedOriginKey == originKey }

        if (cacheHit != null) {
            return Result.success(cacheHit)
        }

        return routingService.fetchWalkingRoute(
            originLat = originLat,
            originLng = originLng,
            destLat = destination.latitude,
            destLng = destination.longitude
        ).mapCatching { route ->
            require(route.isStreetRoute && route.mapPolyline.size >= 2) {
                "Refusing to use a non-street route"
            }
            cachedRoute = route
            cachedDestinationId = destination.id
            cachedOriginKey = originKey
            route
        }
    }

    fun getCachedRoute(destinationId: String): NavigationRoute? {
        return cachedRoute
            ?.takeIf { it.isStreetRoute && cachedDestinationId == destinationId }
    }

    fun clearCache() {
        cachedRoute = null
        cachedDestinationId = null
        cachedOriginKey = null
    }
}
