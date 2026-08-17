package com.noha.geomenow.domain.usecase

/**
 * Marker for domain use cases (single-responsibility application actions).
 */
fun interface UseCase<in P, out R> {
    suspend operator fun invoke(params: P): R
}

fun interface UseCaseNoParams<out R> {
    suspend operator fun invoke(): R
}
