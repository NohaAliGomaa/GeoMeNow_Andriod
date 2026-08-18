package com.noha.geoarlearning.domain.geomenow.repository

import com.noha.geoarlearning.domain.geomenow.model.ar.ArEligibility
import com.noha.geoarlearning.domain.geomenow.model.ar.ArOverlaysResult
import com.noha.geoarlearning.domain.geomenow.model.ar.ArReadiness
import com.noha.geoarlearning.domain.geomenow.model.ar.ArSession
import com.noha.geoarlearning.domain.geomenow.model.ar.CreateArSessionRequest
import com.noha.geoarlearning.domain.geomenow.model.ar.EndArSessionRequest
import com.noha.geoarlearning.domain.geomenow.model.ar.VpsScanProgress
import com.noha.geoarlearning.domain.geomenow.model.ar.VpsScanRequest
import com.noha.geoarlearning.domain.geomenow.result.DataResult

interface ArExperienceRepository {
    suspend fun getReadiness(lat: Double, lng: Double): DataResult<ArReadiness>
    suspend fun createSession(request: CreateArSessionRequest): DataResult<ArSession>
    suspend fun endSession(sessionId: String, request: EndArSessionRequest): DataResult<ArSession>
    suspend fun getOverlays(
        sessionId: String,
        lat: Double,
        lng: Double,
        radiusMeters: Int = 500
    ): DataResult<ArOverlaysResult>
    suspend fun getEligibility(
        propertyId: String,
        lat: Double,
        lng: Double
    ): DataResult<ArEligibility>
    suspend fun postVpsScan(request: VpsScanRequest): DataResult<VpsScanProgress>
}
