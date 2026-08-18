package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
import com.noha.geoarlearning.domain.geomenow.model.ar.ArEligibility
import com.noha.geoarlearning.domain.geomenow.model.ar.ArOverlaysResult
import com.noha.geoarlearning.domain.geomenow.model.ar.ArReadiness
import com.noha.geoarlearning.domain.geomenow.model.ar.ArSession
import com.noha.geoarlearning.domain.geomenow.model.ar.CreateArSessionRequest
import com.noha.geoarlearning.domain.geomenow.model.ar.EndArSessionRequest
import com.noha.geoarlearning.domain.geomenow.model.ar.VpsScanProgress
import com.noha.geoarlearning.domain.geomenow.model.ar.VpsScanRequest
import com.noha.geoarlearning.domain.geomenow.repository.ArExperienceRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult

class ArExperienceRepositoryImpl(
    private val dataSource: GeoMeNowDataSource
) : ArExperienceRepository {
    override suspend fun getReadiness(lat: Double, lng: Double): DataResult<ArReadiness> =
        DataResultMapper.safeCall { dataSource.getArReadiness(lat, lng) }

    override suspend fun createSession(request: CreateArSessionRequest): DataResult<ArSession> =
        DataResultMapper.safeCall { dataSource.createArSession(request) }

    override suspend fun endSession(
        sessionId: String,
        request: EndArSessionRequest
    ): DataResult<ArSession> =
        DataResultMapper.safeCall { dataSource.endArSession(sessionId, request) }

    override suspend fun getOverlays(
        sessionId: String,
        lat: Double,
        lng: Double,
        radiusMeters: Int
    ): DataResult<ArOverlaysResult> =
        DataResultMapper.safeCall { dataSource.getArProperties(sessionId, lat, lng, radiusMeters) }

    override suspend fun getEligibility(
        propertyId: String,
        lat: Double,
        lng: Double
    ): DataResult<ArEligibility> =
        DataResultMapper.safeCall { dataSource.getArEligibility(propertyId, lat, lng) }

    override suspend fun postVpsScan(request: VpsScanRequest): DataResult<VpsScanProgress> =
        DataResultMapper.safeCall { dataSource.postVpsScan(request) }
}
