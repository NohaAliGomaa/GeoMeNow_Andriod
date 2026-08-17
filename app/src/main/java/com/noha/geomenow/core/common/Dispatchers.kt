package com.noha.geomenow.core.common

import javax.inject.Qualifier

/**
 * Shared coroutine dispatcher markers for Clean Architecture layers.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MainDispatcher
