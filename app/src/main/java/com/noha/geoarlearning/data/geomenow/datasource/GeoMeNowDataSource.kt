package com.noha.geoarlearning.data.geomenow.datasource

import com.noha.geoarlearning.data.geomenow.remote.GeoMeNowApi

/**
 * Remote data-source contract for GeoMeNow.
 *
 * Repositories depend only on this abstraction.
 * Production implementation: [BaangolDataSource].
 */
interface GeoMeNowDataSource : GeoMeNowApi
