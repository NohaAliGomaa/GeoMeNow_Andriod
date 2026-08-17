package com.noha.geoarlearning.domain.geomenow.repository

import com.noha.geoarlearning.domain.geomenow.model.home.HomeFeed
import com.noha.geoarlearning.domain.geomenow.result.DataResult

interface HomeRepository {
    suspend fun getHomeFeed(lat: Double, lng: Double, mode: String? = null): DataResult<HomeFeed>
}
