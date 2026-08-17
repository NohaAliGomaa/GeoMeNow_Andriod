package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
import com.noha.geoarlearning.domain.geomenow.model.home.HomeFeed
import com.noha.geoarlearning.domain.geomenow.repository.HomeRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult

class HomeRepositoryImpl(
    private val dataSource: GeoMeNowDataSource
) : HomeRepository {
    override suspend fun getHomeFeed(lat: Double, lng: Double, mode: String?): DataResult<HomeFeed> =
        DataResultMapper.safeCall { dataSource.getHomeFeed(lat, lng, mode) }
}
