package com.noha.geoar.core.ar

sealed interface GeoArInitializationResult {
    data object Ready : GeoArInitializationResult
    data object CheckingAvailability : GeoArInitializationResult
    data object InstallationRequired : GeoArInitializationResult
    data object ArCoreUnsupported : GeoArInitializationResult
    data object GeospatialUnsupported : GeoArInitializationResult
    data object PermissionRequired : GeoArInitializationResult
    data class Failed(val message: String) : GeoArInitializationResult
}
