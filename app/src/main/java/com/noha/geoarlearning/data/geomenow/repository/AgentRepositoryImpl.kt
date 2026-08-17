package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.repository.AgentRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult

class AgentRepositoryImpl(
    private val dataSource: GeoMeNowDataSource
) : AgentRepository {
    override suspend fun getAgent(agentId: String): DataResult<Agent> =
        DataResultMapper.safeCall { dataSource.getAgent(agentId) }
}
