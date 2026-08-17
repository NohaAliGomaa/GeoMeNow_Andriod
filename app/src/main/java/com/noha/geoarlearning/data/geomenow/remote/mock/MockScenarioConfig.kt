package com.noha.geoarlearning.data.geomenow.remote.mock

/**
 * Controls which mock JSON variant is loaded from assets.
 * Response bodies always come from files — never hardcoded.
 */
enum class MockResponseMode {
    /** Prefer `*.success.json` / `*.success.pageN.json` */
    SUCCESS,

    /** Prefer `*.empty.json` when present */
    EMPTY,

    /** Prefer `*.error.json` */
    ERROR
}

/**
 * Mutable scenario knobs for special Figma states that share one endpoint
 * but have multiple success fixtures.
 */
class MockScenarioConfig {
    @Volatile
    var mode: MockResponseMode = MockResponseMode.SUCCESS

    /** `ar/eligibility.success.out_of_range.json` vs in_range */
    @Volatile
    var arOutOfRange: Boolean = false

    /** `ar/readiness.error.partial.json` when mode is SUCCESS and this is true */
    @Volatile
    var arReadinessPartial: Boolean = false

    /** `ar/vps.scans.success.complete.json` vs scanning */
    @Volatile
    var vpsScanComplete: Boolean = false

    /**
     * Register error fixture when [mode] is ERROR:
     * `email` → register.error.json
     * `validation` → register.error.validation.json
     * `terms` → register.error.terms.json
     */
    @Volatile
    var registerErrorVariant: String = "email"
}
