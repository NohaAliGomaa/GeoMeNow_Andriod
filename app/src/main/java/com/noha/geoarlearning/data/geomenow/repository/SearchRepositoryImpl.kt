package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
import com.noha.geoarlearning.domain.geomenow.model.search.CreateSavedSearchRequest
import com.noha.geoarlearning.domain.geomenow.model.search.RecentSearch
import com.noha.geoarlearning.domain.geomenow.model.search.SavedSearch
import com.noha.geoarlearning.domain.geomenow.repository.SearchRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult

class SearchRepositoryImpl(
    private val dataSource: GeoMeNowDataSource
) : SearchRepository {
    override suspend fun getRecentSearches(): DataResult<List<RecentSearch>> =
        DataResultMapper.safeCall { dataSource.getRecentSearches() }

    override suspend fun getSavedSearches(): DataResult<List<SavedSearch>> =
        DataResultMapper.safeCall { dataSource.getSavedSearches() }

    override suspend fun createSavedSearch(request: CreateSavedSearchRequest): DataResult<SavedSearch> =
        DataResultMapper.safeCall { dataSource.createSavedSearch(request) }

    override suspend fun deleteSavedSearch(searchId: String): DataResult<Unit> =
        DataResultMapper.safeCall { dataSource.deleteSavedSearch(searchId) }
}
