package com.noha.geoarlearning.domain.geomenow.repository

import com.noha.geoarlearning.domain.geomenow.model.search.CreateSavedSearchRequest
import com.noha.geoarlearning.domain.geomenow.model.search.RecentSearch
import com.noha.geoarlearning.domain.geomenow.model.search.SavedSearch
import com.noha.geoarlearning.domain.geomenow.result.DataResult

interface SearchRepository {
    suspend fun getRecentSearches(): DataResult<List<RecentSearch>>
    suspend fun getSavedSearches(): DataResult<List<SavedSearch>>
    suspend fun createSavedSearch(request: CreateSavedSearchRequest): DataResult<SavedSearch>
    suspend fun deleteSavedSearch(searchId: String): DataResult<Unit>
}
