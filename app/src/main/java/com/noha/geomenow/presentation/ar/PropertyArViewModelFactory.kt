package com.noha.geomenow.presentation.ar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.noha.geoarlearning.data.di.AppContainer
import com.noha.geoarlearning.data.repository.ARRepository
import com.noha.geoarlearning.data.repository.CompassRepository
import com.noha.geoarlearning.data.repository.LocationRepository
import com.noha.geoarlearning.data.repository.MapNavigationRepository
import com.noha.geoarlearning.data.repository.RouteRepository
import com.noha.geoarlearning.domain.geomenow.repository.ArExperienceRepository
import com.noha.geoarlearning.domain.geomenow.repository.PropertyRepository

class PropertyArViewModelFactory(
    private val appContext: android.content.Context,
    private val locationRepository: LocationRepository,
    private val propertyRepository: PropertyRepository,
    private val arExperienceRepository: ArExperienceRepository,
    private val arRepository: ARRepository,
    private val routeRepository: RouteRepository,
    private val mapNavigationRepository: MapNavigationRepository,
    private val compassRepository: CompassRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PropertyArViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PropertyArViewModel(
                appContext = appContext,
                locationRepository = locationRepository,
                propertyRepository = propertyRepository,
                arExperienceRepository = arExperienceRepository,
                arRepository = arRepository,
                routeRepository = routeRepository,
                mapNavigationRepository = mapNavigationRepository,
                compassRepository = compassRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }

    companion object {
        fun create(appContainer: AppContainer): PropertyArViewModelFactory {
            return PropertyArViewModelFactory(
                appContext = appContainer.applicationContext,
                locationRepository = appContainer.locationRepository,
                propertyRepository = appContainer.geoMeNow.propertyRepository,
                arExperienceRepository = appContainer.geoMeNow.arExperienceRepository,
                arRepository = appContainer.createArRepository(),
                routeRepository = appContainer.routeRepository,
                mapNavigationRepository = appContainer.mapNavigationRepository,
                compassRepository = appContainer.compassRepository
            )
        }
    }
}
