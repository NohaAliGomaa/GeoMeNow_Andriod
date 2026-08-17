package com.noha.geoarlearning.data.geomenow.remote.mock

import android.content.res.AssetManager
import kotlinx.coroutines.delay
import java.io.IOException
import kotlin.random.Random

/**
 * Reads mock payloads from `assets/mock/` and simulates network latency.
 */
class MockAssetReader(
    private val assets: AssetManager,
    private val minDelayMs: Long = 500L,
    private val maxDelayMs: Long = 1500L,
    private val random: Random = Random.Default
) {
    suspend fun readText(relativePath: String): String {
        simulateDelay()
        val path = normalize(relativePath)
        return try {
            assets.open("$MOCK_ROOT/$path").bufferedReader().use { it.readText() }
        } catch (error: IOException) {
            throw MockAssetNotFoundException(path, error)
        }
    }

    fun exists(relativePath: String): Boolean {
        val path = normalize(relativePath)
        return try {
            assets.open("$MOCK_ROOT/$path").close()
            true
        } catch (_: IOException) {
            false
        }
    }

    private suspend fun simulateDelay() {
        val delayMs = random.nextLong(minDelayMs, maxDelayMs + 1)
        delay(delayMs)
    }

    private fun normalize(relativePath: String): String =
        relativePath.removePrefix("/").removePrefix("mock/")

    companion object {
        const val MOCK_ROOT = "mock"
    }
}

class MockAssetNotFoundException(
    val relativePath: String,
    cause: Throwable? = null
) : IOException("Mock asset not found: mock/$relativePath", cause)
