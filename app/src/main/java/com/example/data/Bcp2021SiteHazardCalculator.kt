package com.example.data

import kotlin.math.roundToInt

/**
 * BCP-2021 Site-Adjusted Seismic Hazard Calculator
 *
 * Grounded in:
 * Building Code of Pakistan — Seismic Provisions (BCP-2021), Sections 1613.2.1–1613.2.5:
 * - Section 1613.2.2: Site Class definitions (A–F); default Site Class D when unknown.
 * - Section 1613.2.3: Site coefficients Fa (Table 1613.2.3(1)) and Fv (Table 1613.2.3(2)),
 *   Equations 16-20 (SMS = Fa * Ss) and 16-21 (SM1 = Fv * S1).
 * - Section 1613.2.4: Design spectral acceleration parameters,
 *   Equations 16-22 (SDS = 2/3 * SMS) and 16-23 (SD1 = 2/3 * SM1).
 * - Section 1613.2.5: Seismic Design Category (Tables 1613.2.5(1) and 1613.2.5(2)).
 */
object Bcp2021SiteHazardCalculator {

    enum class SiteClass(val code: String, val description: String) {
        A("A", "Hard rock"),
        B("B", "Rock"),
        C("C", "Very dense soil and soft rock"),
        D("D", "Stiff soil (default when soil properties are unknown)"),
        E("E", "Soft clay soil"),
        F("F", "Soils requiring site response analysis");

        companion object {
            fun fromCode(code: String?): SiteClass {
                return entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) } ?: D
            }
        }
    }

    enum class RiskCategory {
        I_OR_II,
        III,
        IV
    }

    data class SiteHazardResult(
        val ss: Double,
        val s1: Double,
        val siteClass: SiteClass,
        val usedDefaultSiteClassD: Boolean,
        val fa: Double?,
        val fv: Double?,
        val sms: Double?,
        val sm1: Double?,
        val sds: Double?,
        val sd1: Double?,
        val seismicDesignCategory: String,
        val requiresSiteSpecificEvaluation: Boolean,
        val notes: List<String>
    )

    // Table 1613.2.3(1): Values of Site Coefficient Fa as a Function of Site Class and Mapped Short-Period Spectral Acceleration (Ss)
    private val ssBreakpoints = doubleArrayOf(0.25, 0.50, 0.75, 1.00, 1.25, 1.50)
    private val faTable: Map<SiteClass, DoubleArray> = mapOf(
        SiteClass.A to doubleArrayOf(0.8, 0.8, 0.8, 0.8, 0.8, 0.8),
        SiteClass.B to doubleArrayOf(0.9, 0.9, 0.9, 0.9, 0.9, 0.9),
        SiteClass.C to doubleArrayOf(1.3, 1.3, 1.2, 1.2, 1.2, 1.2),
        SiteClass.D to doubleArrayOf(1.6, 1.4, 1.2, 1.1, 1.0, 1.0),
        SiteClass.E to doubleArrayOf(2.4, 1.7, 1.3, 1.1, 0.9, 0.8)
    )

    // Table 1613.2.3(2): Values of Site Coefficient Fv as a Function of Site Class and Mapped 1-Second Spectral Acceleration (S1)
    private val s1Breakpoints = doubleArrayOf(0.10, 0.20, 0.30, 0.40, 0.50, 0.60)
    private val fvTable: Map<SiteClass, DoubleArray> = mapOf(
        SiteClass.A to doubleArrayOf(0.8, 0.8, 0.8, 0.8, 0.8, 0.8),
        SiteClass.B to doubleArrayOf(0.8, 0.8, 0.8, 0.8, 0.8, 0.8),
        SiteClass.C to doubleArrayOf(1.5, 1.5, 1.5, 1.5, 1.5, 1.4),
        SiteClass.D to doubleArrayOf(2.4, 2.2, 2.0, 1.9, 1.8, 1.7),
        SiteClass.E to doubleArrayOf(4.2, 3.3, 2.8, 2.4, 2.2, 2.0)
    )

    fun calculate(
        ss: Double,
        s1: Double,
        soilTypeCode: String?,
        riskCategory: RiskCategory = RiskCategory.I_OR_II
    ): SiteHazardResult {
        val normalizedInput = soilTypeCode?.trim()?.uppercase()
        val usedDefault = normalizedInput.isNullOrBlank() || normalizedInput == "DNK" || normalizedInput == "UNKNOWN"
        val siteClass = if (usedDefault) SiteClass.D else SiteClass.fromCode(normalizedInput)
        val notes = mutableListOf<String>()

        if (usedDefault) {
            notes.add("Soil class not specified; BCP-2021 Section 1613.2.2 default Site Class D applied.")
        }

        if (siteClass == SiteClass.F) {
            notes.add("Site Class F requires site-specific geotechnical/response evaluation per BCP-2021 Section 1613.2.2.")
            return SiteHazardResult(
                ss = ss,
                s1 = s1,
                siteClass = siteClass,
                usedDefaultSiteClassD = usedDefault,
                fa = null,
                fv = null,
                sms = null,
                sm1 = null,
                sds = null,
                sd1 = null,
                seismicDesignCategory = "F (Site-Specific Required)",
                requiresSiteSpecificEvaluation = true,
                notes = notes
            )
        }

        val fa = interpolate(ss, ssBreakpoints, faTable.getValue(siteClass))
        val fv = interpolate(s1, s1Breakpoints, fvTable.getValue(siteClass))

        val sms = round4(fa * ss)
        val sm1 = round4(fv * s1)
        val sds = round4((2.0 / 3.0) * sms)
        val sd1 = round4((2.0 / 3.0) * sm1)

        val sdc = determineSeismicDesignCategory(sds, sd1, s1, riskCategory)

        return SiteHazardResult(
            ss = ss,
            s1 = s1,
            siteClass = siteClass,
            usedDefaultSiteClassD = usedDefault,
            fa = round4(fa),
            fv = round4(fv),
            sms = sms,
            sm1 = sm1,
            sds = sds,
            sd1 = sd1,
            seismicDesignCategory = sdc,
            requiresSiteSpecificEvaluation = false,
            notes = notes
        )
    }

    private fun determineSeismicDesignCategory(
        sds: Double,
        sd1: Double,
        s1: Double,
        riskCategory: RiskCategory
    ): String {
        if (s1 >= 0.75) {
            return if (riskCategory == RiskCategory.IV) "F" else "E"
        }

        val sdcFromSds = when (riskCategory) {
            RiskCategory.I_OR_II, RiskCategory.III -> when {
                sds < 0.167 -> "A"
                sds < 0.33 -> "B"
                sds < 0.50 -> "C"
                else -> "D"
            }
            RiskCategory.IV -> when {
                sds < 0.167 -> "A"
                sds < 0.33 -> "C"
                sds < 0.50 -> "D"
                else -> "D"
            }
        }

        val sdcFromSd1 = when (riskCategory) {
            RiskCategory.I_OR_II, RiskCategory.III -> when {
                sd1 < 0.067 -> "A"
                sd1 < 0.133 -> "B"
                sd1 < 0.20 -> "C"
                else -> "D"
            }
            RiskCategory.IV -> when {
                sd1 < 0.067 -> "A"
                sd1 < 0.133 -> "C"
                sd1 < 0.20 -> "D"
                else -> "D"
            }
        }

        return maxOf(sdcFromSds, sdcFromSd1)
    }

    private fun interpolate(value: Double, breakpoints: DoubleArray, tableValues: DoubleArray): Double {
        if (value <= breakpoints.first()) return tableValues.first()
        if (value >= breakpoints.last()) return tableValues.last()

        for (i in 0 until breakpoints.size - 1) {
            val x0 = breakpoints[i]
            val x1 = breakpoints[i + 1]
            if (value in x0..x1) {
                val y0 = tableValues[i]
                val y1 = tableValues[i + 1]
                return y0 + ((value - x0) / (x1 - x0)) * (y1 - y0)
            }
        }
        return tableValues.last()
    }

    private fun round4(value: Double): Double = (value * 10000.0).roundToInt() / 10000.0
}
