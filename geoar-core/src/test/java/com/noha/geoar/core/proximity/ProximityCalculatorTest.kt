package com.noha.geoar.core.proximity

import com.noha.geoar.core.model.GeoPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProximityCalculatorTest {
    @Test
    fun samePointReturnsZeroDistance() {
        val point = GeoPoint(30.0, 31.0)
        assertEquals(0.0, ProximityCalculator.horizontalDistanceMeters(point, point), 0.001)
    }

    @Test
    fun oneDegreeAtEquatorIsApproximately111Kilometers() {
        val distance = ProximityCalculator.horizontalDistanceMeters(
            GeoPoint(0.0, 0.0),
            GeoPoint(0.0, 1.0)
        )
        assertEquals(111_195.0, distance, 200.0)
    }

    @Test
    fun elevenMetersIsInsideTwentyMetersAndOutsideFiveMeters() {
        val user = GeoPoint(30.0, 31.0)
        val target = GeoPoint(30.0001, 31.0)
        assertTrue(ProximityCalculator.isWithinRadius(user, target, 20.0))
        assertFalse(ProximityCalculator.isWithinRadius(user, target, 5.0))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidLatitudeThrows() {
        GeoPoint(100.0, 31.0)
    }
}
