package com.noha.geoarlearning.data.geomenow.di

import android.content.Context
import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.datasource.MockDataSource
import com.noha.geoarlearning.data.geomenow.remote.mock.MockScenarioConfig
import com.noha.geoarlearning.data.geomenow.repository.AgentRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.AiRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.ArExperienceRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.AuthRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.ContentRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.DirectionsRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.HomeRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.MessagingRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.NotificationRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.PropertyRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.SearchRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.UserRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.ViewingRepositoryImpl
import com.noha.geoarlearning.domain.geomenow.repository.AgentRepository
import com.noha.geoarlearning.domain.geomenow.repository.AiRepository
import com.noha.geoarlearning.domain.geomenow.repository.ArExperienceRepository
import com.noha.geoarlearning.domain.geomenow.repository.AuthRepository
import com.noha.geoarlearning.domain.geomenow.repository.ContentRepository
import com.noha.geoarlearning.domain.geomenow.repository.DirectionsRepository
import com.noha.geoarlearning.domain.geomenow.repository.HomeRepository
import com.noha.geoarlearning.domain.geomenow.repository.MessagingRepository
import com.noha.geoarlearning.domain.geomenow.repository.NotificationRepository
import com.noha.geoarlearning.domain.geomenow.repository.PropertyRepository
import com.noha.geoarlearning.domain.geomenow.repository.SearchRepository
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.repository.ViewingRepository

/**
 * Manual DI graph for the GeoMeNow data layer.
 *
 * To switch mock → Retrofit later, replace only [dataSource]
 * (e.g. with a Retrofit-backed [GeoMeNowDataSource]). Repositories stay unchanged.
 */
class GeoMeNowContainer(
    context: Context,
    scenario: MockScenarioConfig = MockScenarioConfig()
) {
    private val mockDataSource = MockDataSource(
        context = context.applicationContext,
        scenario = scenario
    )

    /**
     * Single remote binding. Swap implementation without touching repositories.
     */
    val dataSource: GeoMeNowDataSource = mockDataSource

    /** Debug / QA scenario switching (SUCCESS / EMPTY / ERROR). */
    val mockScenario: MockScenarioConfig = mockDataSource.scenario

    val authRepository: AuthRepository = AuthRepositoryImpl(dataSource)
    val userRepository: UserRepository = UserRepositoryImpl(dataSource)
    val homeRepository: HomeRepository = HomeRepositoryImpl(dataSource)
    val propertyRepository: PropertyRepository = PropertyRepositoryImpl(dataSource)
    val searchRepository: SearchRepository = SearchRepositoryImpl(dataSource)
    val arExperienceRepository: ArExperienceRepository = ArExperienceRepositoryImpl(dataSource)
    val directionsRepository: DirectionsRepository = DirectionsRepositoryImpl(dataSource)
    val messagingRepository: MessagingRepository = MessagingRepositoryImpl(dataSource)
    val aiRepository: AiRepository = AiRepositoryImpl(dataSource)
    val viewingRepository: ViewingRepository = ViewingRepositoryImpl(dataSource)
    val agentRepository: AgentRepository = AgentRepositoryImpl(dataSource)
    val contentRepository: ContentRepository = ContentRepositoryImpl(dataSource)
    val notificationRepository: NotificationRepository = NotificationRepositoryImpl(dataSource)
}
