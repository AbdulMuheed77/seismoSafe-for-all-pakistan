package com.example.data

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * STANDARDIZED RVS SCORING ENGINE
 *
 * Pipeline:
 * 1. BCP-2021 Hazard Lookup & Site Adjustment (Ss, S1 -> Fa, Fv -> SMS, SM1 -> SDS, SD1 -> SDC)
 * 2. FEMA P-154 (3rd Ed.) Seismicity Check (High Seismicity Level 1 & Optional Level 2)
 * 3. Base Score + Level 1 / Level 2 Modifiers -> Preliminary Score -> S_MIN Floor -> Final Score
 * 4. Cutoff Evaluation (Final Score < 2.0 -> Detailed Structural Evaluation Required)
 * 5. Qualitative EMS-98 Reference Context (no ungrounded numerical score-to-grade mapping)
 */
object RvsEngine {

    data class ModifierItem(val name: String, val value: Double)

    data class Level2Inputs(
        val enabled: Boolean = false,
        val hasRedundancy: Boolean = false,
        val poundingFloorsNotAligned: Boolean = false,
        val poundingTallerAdjacent: Boolean = false,
        val poundingEndOfBlock: Boolean = false,
        val hasComprehensiveRetrofit: Boolean = false,
        val urmHasGableWalls: Boolean = false,
        val s2HasKBracing: Boolean = false,
        val c1HasFlatPlate: Boolean = false,
        val mhHasSeismicBracing: Boolean = false
    )

    data class RvsResult(
        val femaBuildingType: String,
        val basicScore: Double,
        val modifiers: List<ModifierItem>,
        val preliminaryScore: Double,
        val femaMinimumApplied: Double?,
        val finalScore: Double,
        val cutoffScore: Double,
        val requiresDetailedEvaluation: Boolean,
        val damageGrade: String,
        val riskLevel: String,
        val recommendation: String,
        val retrofitPriority: String,
        val siteHazard: Bcp2021SiteHazardCalculator.SiteHazardResult,
        val seismicityWarning: String?,
        val traceSteps: List<String>,
        val ems98ReferenceNote: String
    )

    fun calculate(
        structuralSystem: String,
        yearBuilt: Int,
        verticalIrregularityType: String,
        planIrregularityType: String,
        soilType: String,
        landslidePresent: Boolean,
        storiesAboveGrade: Int = 1,
        ss: Double = 1.0,
        s1: Double = 0.4,
        level2: Level2Inputs = Level2Inputs()
    ): RvsResult {
        val trace = mutableListOf<String>()

        // 1. BCP-2021 Site-Adjusted Hazard
        val hazard = Bcp2021SiteHazardCalculator.calculate(ss = ss, s1 = s1, soilTypeCode = soilType)
        trace.add(
            "1. BCP-2021 Hazard: Ss=${hazard.ss}g, S1=${hazard.s1}g, Site Class=${hazard.siteClass.code}" +
                (if (hazard.sds != null && hazard.sd1 != null)
                    " -> SMS=${hazard.sms}g, SM1=${hazard.sm1}g, SDS=${hazard.sds}g, SD1=${hazard.sd1}g, SDC=${hazard.seismicDesignCategory}"
                else " -> SDC=${hazard.seismicDesignCategory}")
        )
        hazard.notes.forEach { trace.add("   Note: $it") }

        // 2. Seismicity Check against attached FEMA P-154 High Seismicity table
        val isHighSeismicity = (hazard.sds == null || hazard.sds >= 0.50) || (hazard.sd1 == null || hazard.sd1 >= 0.20)
        val seismicityWarning = if (!isHighSeismicity) {
            "Site falls below High Seismicity (SDS=${hazard.sds}g, SD1=${hazard.sd1}g, SDC=${hazard.seismicDesignCategory}). " +
                "Attached FEMA P-154 paper provides High Seismicity tables only; High Seismicity values applied as conservative fallback."
        } else null
        if (seismicityWarning != null) {
            trace.add("2. Seismicity Warning: $seismicityWarning")
        } else {
            trace.add("2. Seismicity Level: High Seismicity (FEMA P-154 3rd Ed. Level 1/Level 2 High Seismicity tables).")
        }

        // 3. Resolve FEMA Building Type & Basic Score
        val (profile, typeNote) = RvsScoringConfig.resolveFemaType(structuralSystem)
        if (typeNote != null) trace.add("3. Building Type Mapping: $typeNote")
        trace.add("3. Basic Score (${profile.code} - ${profile.label}): ${profile.basicScore}")

        val modifiersList = mutableListOf<ModifierItem>()

        // 4. Level 1 Modifiers (FEMA P-154 Figure 1)
        when {
            verticalIrregularityType in RvsScoringConfig.SEVERE_VERTICAL_TYPES -> {
                val mod = profile.severeVerticalIrregularity ?: 0.0
                if (mod != 0.0) {
                    modifiersList.add(ModifierItem("Severe Vertical Irregularity ($verticalIrregularityType)", mod))
                }
            }
            verticalIrregularityType in RvsScoringConfig.MODERATE_VERTICAL_TYPES -> {
                val mod = profile.moderateVerticalIrregularity ?: 0.0
                if (mod != 0.0) {
                    modifiersList.add(ModifierItem("Moderate Vertical Irregularity ($verticalIrregularityType)", mod))
                }
            }
        }

        if (planIrregularityType != "Nil" && planIrregularityType.isNotBlank()) {
            val mod = profile.planIrregularity ?: 0.0
            if (mod != 0.0) {
                modifiersList.add(ModifierItem("Plan Irregularity ($planIrregularityType)", mod))
            }
        }

        if (yearBuilt < RvsScoringConfig.BENCHMARK_YEAR) {
            if (profile.preCode != 0.0) {
                modifiersList.add(ModifierItem("Pre-Code (Built $yearBuilt < ${RvsScoringConfig.BENCHMARK_YEAR})", profile.preCode))
            }
        } else {
            val postMod = profile.postBenchmark ?: 0.0
            if (postMod != 0.0) {
                modifiersList.add(ModifierItem("Post-Benchmark (Built $yearBuilt >= ${RvsScoringConfig.BENCHMARK_YEAR})", postMod))
            }
        }

        when (hazard.siteClass) {
            Bcp2021SiteHazardCalculator.SiteClass.A,
            Bcp2021SiteHazardCalculator.SiteClass.B -> {
                modifiersList.add(ModifierItem("Soil Type ${hazard.siteClass.code} Bonus", profile.soilTypeAB))
            }
            Bcp2021SiteHazardCalculator.SiteClass.E -> {
                val mod = if (storiesAboveGrade <= 3) profile.soilTypeE1To3Stories else (profile.soilTypeEOver3Stories ?: 0.0)
                if (mod != 0.0) {
                    modifiersList.add(ModifierItem("Soil Type E ($storiesAboveGrade stories)", mod))
                }
            }
            else -> Unit
        }

        // 5. Optional Level 2 Modifiers (FEMA P-154 Figure 2)
        if (level2.enabled) {
            if (level2.hasRedundancy) {
                modifiersList.add(ModifierItem("L2 Redundancy Bonus", RvsScoringConfig.L2_REDUNDANCY_BONUS))
            }
            var poundingSum = 0.0
            if (level2.poundingFloorsNotAligned) poundingSum += RvsScoringConfig.L2_POUNDING_NOT_ALIGNED
            if (level2.poundingTallerAdjacent) poundingSum += RvsScoringConfig.L2_POUNDING_TALLER_ADJACENT
            if (level2.poundingEndOfBlock) poundingSum += RvsScoringConfig.L2_POUNDING_END_OF_BLOCK
            if (poundingSum < 0.0) {
                val cappedPounding = max(poundingSum, RvsScoringConfig.L2_POUNDING_CAP)
                modifiersList.add(ModifierItem("L2 Pounding Hazard (capped at ${RvsScoringConfig.L2_POUNDING_CAP})", cappedPounding))
            }
            if (level2.hasComprehensiveRetrofit) {
                modifiersList.add(ModifierItem("L2 Comprehensive Seismic Retrofit", RvsScoringConfig.L2_RETROFIT_BONUS))
            }
            if (profile.code == "URM" && level2.urmHasGableWalls) {
                modifiersList.add(ModifierItem("L2 URM Gable Walls", RvsScoringConfig.L2_URM_GABLE_WALLS))
            }
            if (profile.code == "S2" && level2.s2HasKBracing) {
                modifiersList.add(ModifierItem("L2 S2 K-Bracing", RvsScoringConfig.L2_S2_K_BRACING))
            }
            if (profile.code == "C1" && level2.c1HasFlatPlate) {
                modifiersList.add(ModifierItem("L2 C1 Flat Plate", RvsScoringConfig.L2_C1_FLAT_PLATE))
            }
            if (profile.code == "MH" && level2.mhHasSeismicBracing) {
                modifiersList.add(ModifierItem("L2 MH Seismic Bracing", RvsScoringConfig.L2_MH_SEISMIC_BRACING))
            }
        }

        // Note geologic hazard (FEMA P-154 Level 1 treats Landslide as an "Other Hazard" trigger for detailed evaluation, not a numeric modifier)
        if (landslidePresent) {
            trace.add("4. Geologic Hazard: Landslide hazard reported (triggers Detailed Structural Evaluation per FEMA P-154 Level 1).")
        }

        val modifiersSum = modifiersList.sumOf { it.value }
        val preliminaryScore = round2(profile.basicScore + modifiersSum)
        val finalScore = round2(max(preliminaryScore, profile.sMin))
        val femaMinimumApplied = if (preliminaryScore < profile.sMin) profile.sMin else null

        trace.add("5. Preliminary Score = ${profile.basicScore} + (${round2(modifiersSum)}) = $preliminaryScore")
        if (femaMinimumApplied != null) {
            trace.add("6. S_MIN Floor Applied: $preliminaryScore < ${profile.sMin} -> Final Score = $finalScore")
        } else {
            trace.add("6. Final Score = $finalScore (S_MIN = ${profile.sMin})")
        }

        // 6. Cutoff Evaluation (FEMA P-154 Cutoff = 2.0)
        val belowCutoff = finalScore < RvsScoringConfig.CUTOFF_SCORE
        val requiresDetailed = belowCutoff || landslidePresent || hazard.requiresSiteSpecificEvaluation

        val riskLevel = when {
            finalScore < 1.0 -> "Critical"
            belowCutoff -> "High"
            else -> "Acceptable"
        }

        val retrofitPriority = when {
            finalScore < 1.0 || landslidePresent -> "Critical"
            belowCutoff -> "High"
            else -> "Low"
        }

        val recommendation = if (requiresDetailed) {
            "Final Score ($finalScore) is below FEMA P-154 cutoff (${RvsScoringConfig.CUTOFF_SCORE}) or site/geologic hazards are present. " +
                "Detailed structural evaluation by a qualified structural engineer (e.g., ASCE/SEI 41) is required."
        } else {
            "Final Score ($finalScore) meets or exceeds FEMA P-154 cutoff (${RvsScoringConfig.CUTOFF_SCORE}). " +
                "Building appears to have adequate seismic resistance against collapse in MCE_R shaking; periodic inspection advised."
        }

        val ems98Note = "FEMA P-154 RVS Final Score ($finalScore) estimates collapse probability and is distinct from EMS-98 " +
            "post-earthquake damage grades (D1–D5). See EMS-98 qualitative definitions for damage-state context."

        trace.add("7. Cutoff Evaluation: Final Score $finalScore vs Cutoff ${RvsScoringConfig.CUTOFF_SCORE} -> Risk=$riskLevel, DetailedEval=$requiresDetailed")

        return RvsResult(
            femaBuildingType = profile.code,
            basicScore = profile.basicScore,
            modifiers = modifiersList,
            preliminaryScore = preliminaryScore,
            femaMinimumApplied = femaMinimumApplied,
            finalScore = finalScore,
            cutoffScore = RvsScoringConfig.CUTOFF_SCORE,
            requiresDetailedEvaluation = requiresDetailed,
            damageGrade = "EMS-98 Ref (D1–D5)",
            riskLevel = riskLevel,
            recommendation = recommendation,
            retrofitPriority = retrofitPriority,
            siteHazard = hazard,
            seismicityWarning = seismicityWarning,
            traceSteps = trace,
            ems98ReferenceNote = ems98Note
        )
    }

    private fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
