package com.noha.geoarlearning.domain.geomenow.model.saved

import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary

/**
 * A saved / favorited property entry.
 */
data class Favorite(
    val propertyId: String,
    val savedAt: String? = null,
    val property: PropertySummary? = null
)

data class SavePropertyResult(
    val saved: Boolean
)
