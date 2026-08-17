package com.noha.geoarlearning.domain.model

/**
 * Compass HUD state shared by AR navigation overlays.
 */
data class CompassGuidance(
    val headingDegrees: Double,
    val destinationBearingDegrees: Double,
    val relativeBearingDegrees: Double,
    val turnInstruction: String,
    val usedGpsFallback: Boolean
) {
    companion object {
        /**
         * Maps a signed relative bearing (−180…180, 0 = straight) to a short cue.
         */
        fun instructionFor(relativeBearingDegrees: Double): String {
            val abs = kotlin.math.abs(relativeBearingDegrees)
            return when {
                abs <= 20.0 -> "↑ Go Straight"
                abs >= 150.0 -> "↺ Turn Around"
                relativeBearingDegrees < 0.0 -> "← Turn Left"
                else -> "Turn Right →"
            }
        }
    }
}
