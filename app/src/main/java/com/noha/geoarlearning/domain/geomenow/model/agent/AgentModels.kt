package com.noha.geoarlearning.domain.geomenow.model.agent

import com.noha.geoarlearning.domain.geomenow.model.property.Review

data class Agent(
    val id: String,
    val name: String,
    val avatarUrl: String? = null,
    val title: String? = null,
    val rating: Float? = null,
    val reviewCount: Int? = null,
    val verified: Boolean = false,
    val online: Boolean = false,
    val phone: String? = null,
    val email: String? = null
)

/**
 * Optional extended agent profile with reviews.
 */
data class AgentProfile(
    val agent: Agent,
    val bio: String? = null,
    val reviews: List<Review> = emptyList()
)
