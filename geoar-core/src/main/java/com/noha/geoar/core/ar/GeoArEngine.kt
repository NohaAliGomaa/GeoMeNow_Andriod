package com.noha.geoar.core.ar

interface GeoArEngine {
    fun initialize(): GeoArInitializationResult
    fun resume(): Result<Unit>
    fun pause()
    fun close()
}
