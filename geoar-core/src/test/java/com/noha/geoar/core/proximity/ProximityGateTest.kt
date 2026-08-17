package com.noha.geoar.core.proximity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProximityGateTest {
    @Test
    fun hysteresisPreventsGpsDriftFromTogglingTheZone() {
        val gate = ProximityGate(20.0, 25.0)
        assertEquals(ProximityTransition.ENTERED, gate.update(19.0).transition)
        val drift = gate.update(23.0)
        assertTrue(drift.isInside)
        assertEquals(ProximityTransition.NONE, drift.transition)
        val exit = gate.update(25.0)
        assertFalse(exit.isInside)
        assertEquals(ProximityTransition.EXITED, exit.transition)
    }

    @Test(expected = IllegalArgumentException::class)
    fun exitRadiusMustBeGreaterThanEnterRadius() {
        ProximityGate(20.0, 15.0)
    }
}
