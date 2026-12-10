package com.example

import com.example.data.PakistanSeismicHazardRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class LocationLocalityDetectionTest {

    @Test
    fun testPeshawarCoordinatesDetection() {
        // Test coordinates from problem statement: 34.019919, 71.493467 (Peshawar area)
        val result = PakistanSeismicHazardRegistry.findHazardByCoordinates(34.019919, 71.493467)
        assertNotNull(result)
        assertNotNull(result.location)
        assertEquals("FR Peshawar", result.location!!.district)
        assertEquals("FATA (Merged Districts)", result.location!!.region)
        assertTrue(result.distanceKm < 30.0)
    }

    @Test
    fun testSecondPeshawarLocationDetection() {
        // Second Peshawar location (Hayatabad / University area: 33.9946, 71.4647)
        val result = PakistanSeismicHazardRegistry.findHazardByCoordinates(33.9946, 71.4647)
        assertNotNull(result)
        assertNotNull(result.location)
        assertEquals("FR Peshawar", result.location!!.district)
        assertEquals("FATA (Merged Districts)", result.location!!.region)
        assertTrue(result.distanceKm < 30.0)
    }

    @Test
    fun testNowsheraCoordinatesDetection() {
        // Nowshera coordinates: approx 34.0153, 71.9747
        val result = PakistanSeismicHazardRegistry.findHazardByCoordinates(34.0153, 71.9747)
        assertNotNull(result)
        assertNotNull(result.location)
        assertEquals("Nowshera", result.location!!.district)
        assertEquals("Khyber Pakhtunkhwa", result.location!!.region)
    }

    @Test
    fun testDirCoordinatesDetection() {
        // Dir coordinates: 35.2074, 71.8760
        val result = PakistanSeismicHazardRegistry.findHazardByCoordinates(35.2074, 71.8760)
        assertNotNull(result)
        assertNotNull(result.location)
        assertEquals("Dir (Upper)", result.location!!.district)
        assertEquals("Khyber Pakhtunkhwa", result.location!!.region)
    }

    @Test
    fun testOutsidePakistanCoordinates() {
        // Far outside Pakistan (e.g. London: 51.5074, -0.1278)
        val result = PakistanSeismicHazardRegistry.findHazardByCoordinates(51.5074, -0.1278)
        assertNotNull(result)
        // Distance should be much larger than 150km coverage threshold
        assertTrue("Distance should exceed coverage limit", result.distanceKm > 150.0)
    }

    @Test
    fun testFourDecimalHazardValueFormatting() {
        val testSs = 0.8405709348185832
        val testS1 = 0.3027797221578334
        val testPga = 0.215

        val formattedSs = String.format(Locale.US, "%.4fg", testSs)
        val formattedS1 = String.format(Locale.US, "%.4fg", testS1)
        val formattedPga = String.format(Locale.US, "%.4fg", testPga)

        assertEquals("0.8406g", formattedSs)
        assertEquals("0.3028g", formattedS1)
        assertEquals("0.2150g", formattedPga)
    }
}
