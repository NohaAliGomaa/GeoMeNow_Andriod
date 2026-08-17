package com.noha.geoarlearning.domain.geomenow.repository

import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.result.DataResult

interface AgentRepository {
    suspend fun getAgent(agentId: String): DataResult<Agent>
}
