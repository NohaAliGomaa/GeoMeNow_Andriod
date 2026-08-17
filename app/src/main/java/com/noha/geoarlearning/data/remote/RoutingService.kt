package com.noha.geoarlearning.data.remote

import com.noha.geoar.core.model.GeoPoint
import com.noha.geoarlearning.domain.model.NavigationRoute
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Free walking-route client. Prefers OpenRouteService, falls back to public OSRM.
 *
 * Google Directions is **not** used. Google Maps remains only for map tile rendering.
 *
 * Path: `app/src/main/java/com/noha/geoarlearning/data/remote/RoutingService.kt`
 *
 * OpenRouteService key (optional but preferred):
 * ```
 * # local.properties
 * ORS_API_KEY=your_openrouteservice_key
 * ```
 * Free key: https://openrouteservice.org/dev/#/signup
 */
class RoutingService(
    private val openRouteServiceApiKey: String,
    private val httpClient: OkHttpClient = defaultClient()
) {

    /**
     * Fetches a street-following walking route.
     * Never returns a straight-line origin→destination fake path.
     */
    suspend fun fetchWalkingRoute(
        originLat: Double,
        originLng: Double,
        destLat: Double,
        destLng: Double
    ): Result<NavigationRoute> = withContext(Dispatchers.IO) {
        val orsError = if (openRouteServiceApiKey.isNotBlank()) {
            fetchFromOpenRouteService(originLat, originLng, destLat, destLng)
                .fold(
                    onSuccess = { return@withContext Result.success(it) },
                    onFailure = { it }
                )
        } else {
            null
        }

        fetchFromOsrm(originLat, originLng, destLat, destLng)
            .recoverCatching { osrmError ->
                throw IOException(
                    buildString {
                        append("Routing failed. ")
                        if (orsError != null) {
                            append("OpenRouteService: ${orsError.message}. ")
                        } else {
                            append("Add ORS_API_KEY to local.properties for OpenRouteService, ")
                            append("or ensure OSRM is reachable. ")
                        }
                        append("OSRM: ${osrmError.message}")
                    }
                )
            }
    }

    /**
     * OpenRouteService foot-walking directions (encoded polyline).
     * Docs: https://openrouteservice.org/dev/#/api-docs/v2/directions/{profile}/post
     */
    private fun fetchFromOpenRouteService(
        originLat: Double,
        originLng: Double,
        destLat: Double,
        destLng: Double
    ): Result<NavigationRoute> = runCatching {
        val bodyJson = JSONObject()
            .put(
                "coordinates",
                JSONArray()
                    .put(JSONArray().put(originLng).put(originLat))
                    .put(JSONArray().put(destLng).put(destLat))
            )
            .toString()

        val request = Request.Builder()
            .url("https://api.openrouteservice.org/v2/directions/foot-walking")
            .header("Authorization", openRouteServiceApiKey)
            .header("Content-Type", "application/json")
            .post(bodyJson.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IOException(parseOrsError(body, response.code))
            }
            parseOpenRouteServiceResponse(body)
        }
    }

    /**
     * Public OSRM demo server — no API key, no Google billing.
     * https://router.project-osrm.org/
     */
    private fun fetchFromOsrm(
        originLat: Double,
        originLng: Double,
        destLat: Double,
        destLng: Double
    ): Result<NavigationRoute> = runCatching {
        // OSRM uses lon,lat order.
        val path = "$originLng,$originLat;$destLng,$destLat"
        val url =
            "https://router.project-osrm.org/route/v1/foot/$path" +
                "?overview=full&geometries=polyline&steps=false"

        val request = Request.Builder().url(url).get().build()
        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IOException("OSRM HTTP ${response.code}")
            }
            parseOsrmResponse(body)
        }
    }

    private fun parseOpenRouteServiceResponse(json: String): NavigationRoute {
        val root = JSONObject(json)
        val routes = root.optJSONArray("routes")
            ?: throw IOException("OpenRouteService: missing routes")
        if (routes.length() == 0) {
            throw IOException("OpenRouteService: no walking route found")
        }

        val route = routes.getJSONObject(0)
        val encoded = route.getString("geometry")
        val streetPoints = PolylineDecoder.decode(encoded)
        if (streetPoints.size < 2) {
            throw IOException("OpenRouteService: decoded polyline too short")
        }

        val summary = route.getJSONObject("summary")
        val distanceMeters = summary.getDouble("distance")
        val durationSeconds = summary.getDouble("duration").toInt().coerceAtLeast(1)

        return toNavigationRoute(
            streetPoints = streetPoints,
            distanceMeters = distanceMeters,
            durationSeconds = durationSeconds,
            encodedPolyline = encoded
        )
    }

    private fun parseOsrmResponse(json: String): NavigationRoute {
        val root = JSONObject(json)
        val status = root.optString("code")
        if (status != "Ok") {
            throw IOException("OSRM status: $status")
        }
        val routes = root.optJSONArray("routes")
            ?: throw IOException("OSRM: missing routes")
        if (routes.length() == 0) {
            throw IOException("OSRM: no walking route found")
        }

        val route = routes.getJSONObject(0)
        val encoded = route.getString("geometry")
        val streetPoints = PolylineDecoder.decode(encoded)
        if (streetPoints.size < 2) {
            throw IOException("OSRM: decoded polyline too short")
        }

        return toNavigationRoute(
            streetPoints = streetPoints,
            distanceMeters = route.getDouble("distance"),
            durationSeconds = route.getDouble("duration").toInt().coerceAtLeast(1),
            encodedPolyline = encoded
        )
    }

    private fun toNavigationRoute(
        streetPoints: List<GeoPoint>,
        distanceMeters: Double,
        durationSeconds: Int,
        encodedPolyline: String
    ): NavigationRoute {
        val navigationWaypoints = PolylineDecoder.simplify(
            streetPoints,
            minSpacingMeters = 12.0
        ).ifEmpty { streetPoints }

        return NavigationRoute(
            waypoints = navigationWaypoints,
            mapPolyline = streetPoints,
            totalDistanceMeters = distanceMeters,
            totalDurationSeconds = durationSeconds,
            encodedPolyline = encodedPolyline,
            isStreetRoute = true
        )
    }

    private fun parseOrsError(body: String, code: Int): String {
        val message = runCatching {
            JSONObject(body).optJSONObject("error")?.optString("message")
        }.getOrNull()
        return message?.takeIf { it.isNotBlank() }
            ?: "OpenRouteService HTTP $code"
    }

    private companion object {
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }
}
