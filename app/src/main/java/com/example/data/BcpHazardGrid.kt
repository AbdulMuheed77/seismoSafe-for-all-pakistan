package com.example.data

import android.content.Context
import android.util.Log
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * BCP-2021 SEISMIC HAZARD GRID LOOKUP
 *
 * Provides coordinate-accurate Ss and S1 values from the official BCP-2021 Probabilistic
 * Seismic Hazard Analysis (PSHA) grid output file:
 *
 *   Source file: output-421-hazard_map-mean_166.csv
 *   Coverage:    Pakistan (lon 60.99°–79.27°E, lat 23.68°–36.99°N)
 *   Grid points: 9,817 irregular scatter points (~0.09° spacing, approx 10 km)
 *   Columns:     lon, lat, SA(0.2)-0.02, SA(1.0)-0.02
 *   Units:       g (gravitational acceleration)
 *   Return period: 2,475 years (2% probability of exceedance in 50 years)
 *
 * The binary asset `bcp2021_hazard_grid.bin` was pre-processed from the CSV:
 *   - Records sorted by (lat, lon)
 *   - Each record: 4 × Float32 (lon, lat, Ss, S1) = 16 bytes
 *   - Header: 4-byte UInt32 record count
 *   - Total: ~153 KB
 *
 * Lookup method: Inverse Distance Weighting (IDW) using 4 nearest grid points.
 * This is appropriate for scatter-point grids where bilinear interpolation on a
 * regular rectangular grid is not directly applicable.
 *
 * IMPORTANT: This class only provides Ss and S1 (spectral accelerations at 2475y RP).
 * PGA values (at 475y and 2475y RP) are NOT available in this dataset and must
 * not be derived from Ss/S1. Use PakistanSeismicHazardRegistry for PGA and zone info.
 */
object BcpHazardGrid {

    private const val TAG = "BcpHazardGrid"
    private const val ASSET_FILE = "bcp2021_hazard_grid.bin"

    // Pakistan bounding box with small margin
    private const val LON_MIN = 60.0
    private const val LON_MAX = 80.0
    private const val LAT_MIN = 23.0
    private const val LAT_MAX = 37.5

    // Loaded grid data: interleaved [lon0, lat0, ss0, s1_0, lon1, lat1, ss1, s1_1, ...]
    private var gridData: FloatArray? = null
    private var recordCount: Int = 0
    private var isLoaded = false

    data class GridResult(
        val ss: Double,          // Short-period spectral acceleration (g) at 2475y RP
        val s1: Double,          // 1-second spectral acceleration (g) at 2475y RP
        val nearestDistanceDeg: Double,  // Distance to nearest grid point in degrees
        val isWithinCoverage: Boolean,   // Whether coordinates are within Pakistan PSHA coverage
        val interpolationNote: String    // Description of how the value was determined
    )

    /**
     * Load the binary grid asset into memory. Must be called once before lookup,
     * typically from Application.onCreate() or lazily on first lookup.
     * This is safe to call multiple times; it only loads once.
     */
    fun loadGrid(context: Context) {
        if (isLoaded) return
        try {
            val stream: InputStream = context.assets.open(ASSET_FILE)
            val bytes = stream.readBytes()
            stream.close()

            val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            recordCount = buf.int  // first 4 bytes = count
            gridData = FloatArray(recordCount * 4)
            for (i in gridData!!.indices) {
                gridData!![i] = buf.float
            }
            isLoaded = true
            Log.i(TAG, "BCP-2021 hazard grid loaded: $recordCount points from $ASSET_FILE")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load BCP-2021 hazard grid: ${e.message}")
            isLoaded = false
        }
    }

    /**
     * Look up Ss and S1 from the BCP-2021 PSHA grid for the given coordinates.
     *
     * Uses Inverse Distance Weighting (IDW) with 4 nearest grid points.
     * If coordinates are outside Pakistan coverage, returns null and logs a warning.
     *
     * @param latitude  WGS-84 latitude (degrees North)
     * @param longitude WGS-84 longitude (degrees East)
     * @param context   Application context (required for lazy loading)
     * @return GridResult with Ss, S1, and metadata, or null if grid not available
     */
    fun lookup(latitude: Double, longitude: Double, context: Context? = null): GridResult? {
        // Lazy load if not yet loaded and context is available
        if (!isLoaded && context != null) {
            loadGrid(context)
        }

        if (!isLoaded || gridData == null || recordCount == 0) {
            Log.w(TAG, "Grid not loaded — cannot perform lookup")
            return null
        }

        // Bounds check - return null immediately if completely outside Pakistan bounds
        val withinCoverage = latitude in LAT_MIN..LAT_MAX && longitude in LON_MIN..LON_MAX
        if (!withinCoverage) {
            Log.w(TAG, "Coordinates ($latitude, $longitude) are outside Pakistan PSHA coverage box")
            return null
        }

        // Find 4 nearest points using squared Euclidean distance in degree space
        val data = gridData!!
        val candidates = ArrayList<Pair<Float, Int>>(16) // (distSq, recordIndex)

        for (i in 0 until recordCount) {
            val base = i * 4
            val rLon = data[base]
            val rLat = data[base + 1]
            val dLon = (rLon - longitude).toFloat()
            val dLat = (rLat - latitude).toFloat()
            val distSq = dLon * dLon + dLat * dLat
            // Only consider points within ~2 degrees (generous search radius)
            if (distSq < 4.0f) {
                candidates.add(Pair(distSq, i))
            }
        }

        if (candidates.isEmpty()) {
            Log.w(TAG, "No PSHA grid points within 2° of ($latitude, $longitude)")
            return null
        }

        // Sort and take 4 nearest
        candidates.sortBy { it.first }
        val top4 = candidates.take(4)

        // Check for exact match
        if (top4[0].first < 1e-8f) {
            val base = top4[0].second * 4
            return GridResult(
                ss = data[base + 2].toDouble(),
                s1 = data[base + 3].toDouble(),
                nearestDistanceDeg = 0.0,
                isWithinCoverage = withinCoverage,
                interpolationNote = "Exact grid point match"
            )
        }

        // IDW interpolation with 4 nearest points
        var weightedSs = 0.0
        var weightedS1 = 0.0
        var totalWeight = 0.0
        for ((distSq, idx) in top4) {
            val base = idx * 4
            val weight = 1.0 / distSq.toDouble()
            weightedSs += data[base + 2].toDouble() * weight
            weightedS1 += data[base + 3].toDouble() * weight
            totalWeight += weight
        }

        val nearestDist = Math.sqrt(top4[0].first.toDouble())
        val usedPoints = top4.size

        return GridResult(
            ss = weightedSs / totalWeight,
            s1 = weightedS1 / totalWeight,
            nearestDistanceDeg = nearestDist,
            isWithinCoverage = withinCoverage,
            interpolationNote = "IDW from $usedPoints nearest grid points (nearest: ${String.format("%.4f", nearestDist)}°)"
        )
    }

    /**
     * Returns true if the grid has been successfully loaded into memory.
     */
    fun isAvailable(): Boolean = isLoaded && gridData != null

    /**
     * Unload the grid from memory (call if memory pressure is a concern).
     */
    fun unload() {
        gridData = null
        isLoaded = false
        Log.i(TAG, "BCP-2021 hazard grid unloaded from memory")
    }
}
