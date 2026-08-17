package com.noha.geoarlearning.data.geomenow.remote.mock

/**
 * Resolves `assets/mock/...` file paths for success / empty / error / pagination.
 * Never embeds response payloads — only selects which JSON file to load.
 */
class MockPathResolver(
    private val reader: MockAssetReader,
    private val config: MockScenarioConfig
) {

    fun resolve(
        basePath: String,
        cursor: String? = null,
        successSuffix: String? = null,
        errorSuffix: String? = null
    ): String {
        val mode = config.mode
        return when (mode) {
            MockResponseMode.ERROR -> firstExisting(
                errorSuffix?.let { "$basePath.error.$it.json" },
                "$basePath.error.json"
            )
            MockResponseMode.EMPTY -> firstExisting(
                "$basePath.empty.json",
                successFile(basePath, cursor, successSuffix)
            )
            MockResponseMode.SUCCESS -> successFile(basePath, cursor, successSuffix)
        }
    }

    private fun successFile(
        basePath: String,
        cursor: String?,
        successSuffix: String?
    ): String {
        if (!successSuffix.isNullOrBlank()) {
            return firstExisting(
                "$basePath.success.$successSuffix.json",
                "$basePath.success.json"
            )
        }
        val wantsPage2 = !cursor.isNullOrBlank()
        return if (wantsPage2) {
            firstExisting(
                "$basePath.success.page2.json",
                "$basePath.success.json"
            )
        } else {
            firstExisting(
                "$basePath.success.page1.json",
                "$basePath.success.json"
            )
        }
    }

    private fun firstExisting(vararg candidates: String?): String {
        val options = candidates.filterNotNull()
        for (path in options) {
            if (reader.exists(path)) return path
        }
        return options.lastOrNull()
            ?: throw IllegalArgumentException("No mock path candidates")
    }
}
