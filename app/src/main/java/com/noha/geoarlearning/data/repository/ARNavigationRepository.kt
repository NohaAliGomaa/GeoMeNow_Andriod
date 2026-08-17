package com.noha.geoarlearning.data.repository

/**
 * Clear AR-navigation boundary name for DI / architecture docs.
 *
 * Implementation lives in [ARRepository]; this alias avoids subclassing
 * a final Kotlin class while keeping the requested repository naming.
 */
typealias ARNavigationRepository = ARRepository
