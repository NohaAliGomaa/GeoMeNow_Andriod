package com.noha.geoarlearning.arisolation

/**
 * Isolation boundary for the existing GPS + ARCore restaurant demo.
 *
 * IMPORTANT:
 * - Do **not** modify [com.noha.geoar.core] (geoar-core) from GeoMeNow features.
 * - Do **not** couple GeoMeNow screens to ARCore Session / geospatial anchors directly.
 * - Integrate later by navigating to [LEGACY_DEMO_ROUTE] or injecting a future
 *   `ArBridge` implementation behind this facade.
 */
object ArIsolation {

    /** Compose Navigation route hosted by the app shell. */
    const val LEGACY_DEMO_ROUTE = "legacy_ar_demo"

    /**
     * Future integration hook. GeoMeNow can depend on this interface without
     * importing ARCore types. Implementation lives in the legacy feature module.
     */
    interface ArBridge {
        /** Returns true when the legacy AR stack is available on this device. */
        fun isAvailable(): Boolean
    }

    /** No-op bridge until AR is re-attached to GeoMeNow property flow. */
    class NoOpArBridge @javax.inject.Inject constructor() : ArBridge {
        override fun isAvailable(): Boolean = false
    }
}
