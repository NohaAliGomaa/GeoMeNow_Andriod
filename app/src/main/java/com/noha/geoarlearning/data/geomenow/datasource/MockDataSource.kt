package com.noha.geoarlearning.data.geomenow.datasource

import android.content.Context
import com.noha.geoarlearning.data.geomenow.remote.GeoMeNowApi
import com.noha.geoarlearning.data.geomenow.remote.mock.MockApiService
import com.noha.geoarlearning.data.geomenow.remote.mock.MockScenarioConfig

/**
 * Mock remote data source backed by [MockApiService] + `assets/mock/` JSON.
 *
 * Repositories receive this as [GeoMeNowDataSource] and never reference
 * asset paths or JSON parsing directly.
 */
class MockDataSource(
    context: Context,
    val scenario: MockScenarioConfig = MockScenarioConfig()
) : GeoMeNowDataSource, GeoMeNowApi by MockApiService(
    context = context.applicationContext,
    scenario = scenario
)
