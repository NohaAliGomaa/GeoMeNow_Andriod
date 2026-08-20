package com.noha.geomenow.data.di

import android.content.Context
import com.noha.geoarlearning.data.geomenow.datasource.BaangolDataSource
import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.repository.AgentRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.AiRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.ArExperienceRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.AuthRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.ContentRepositoryImpl
import com.noha.geoarlearning.data.geomenow.repository.CorporateRepositoryImpl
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
import com.noha.geoarlearning.domain.geomenow.repository.CorporateRepository
import com.noha.geoarlearning.domain.geomenow.repository.DirectionsRepository
import com.noha.geoarlearning.domain.geomenow.repository.HomeRepository
import com.noha.geoarlearning.domain.geomenow.repository.MessagingRepository
import com.noha.geoarlearning.domain.geomenow.repository.NotificationRepository
import com.noha.geoarlearning.domain.geomenow.repository.PropertyRepository
import com.noha.geoarlearning.domain.geomenow.repository.SearchRepository
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.repository.ViewingRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt bindings for GeoMeNow data layer.
 *
 * Repositories depend on [GeoMeNowDataSource] only.
 * Production builds use [BaangolDataSource].
 */
@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideGeoMeNowDataSource(
        @ApplicationContext context: Context
    ): GeoMeNowDataSource = BaangolDataSource(context)

    @Provides
    @Singleton
    fun provideAuthRepository(dataSource: GeoMeNowDataSource): AuthRepository =
        AuthRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun provideUserRepository(dataSource: GeoMeNowDataSource): UserRepository =
        UserRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun provideHomeRepository(dataSource: GeoMeNowDataSource): HomeRepository =
        HomeRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun providePropertyRepository(dataSource: GeoMeNowDataSource): PropertyRepository =
        PropertyRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun provideSearchRepository(dataSource: GeoMeNowDataSource): SearchRepository =
        SearchRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun provideArExperienceRepository(dataSource: GeoMeNowDataSource): ArExperienceRepository =
        ArExperienceRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun provideDirectionsRepository(dataSource: GeoMeNowDataSource): DirectionsRepository =
        DirectionsRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun provideMessagingRepository(dataSource: GeoMeNowDataSource): MessagingRepository =
        MessagingRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun provideAiRepository(dataSource: GeoMeNowDataSource): AiRepository =
        AiRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun provideViewingRepository(dataSource: GeoMeNowDataSource): ViewingRepository =
        ViewingRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun provideAgentRepository(dataSource: GeoMeNowDataSource): AgentRepository =
        AgentRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun provideContentRepository(dataSource: GeoMeNowDataSource): ContentRepository =
        ContentRepositoryImpl(dataSource)

    @Provides
    @Singleton
    fun provideNotificationRepository(dataSource: GeoMeNowDataSource): NotificationRepository =
        NotificationRepositoryImpl(dataSource) {
            (dataSource as? BaangolDataSource)?.observeNotificationStream()
                ?: kotlinx.coroutines.flow.emptyFlow()
        }

    @Provides
    @Singleton
    fun provideCorporateRepository(dataSource: GeoMeNowDataSource): CorporateRepository =
        CorporateRepositoryImpl(dataSource)
}
