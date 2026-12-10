package com.example.data

/**
 * STANDARDIZED RVS SCORING CONFIGURATION
 *
 * Grounded strictly in:
 * 1. FEMA P-154 (3rd Edition, 2015) — High Seismicity Level 1 & Level 2 Data Collection Forms
 *    (Figures 1 & 2, "Third Edition Update of FEMA P-154: Rapid Visual Screening for Potential Seismic Hazards")
 * 2. Building Code of Pakistan — Seismic Provisions (BCP-2021)
 * 3. European Macroseismic Scale 1998 (EMS-98) — Qualitative Damage Grade Reference (D1–D5)
 */
object RvsScoringConfig {

    const val CUTOFF_SCORE = 2.0
    const val BENCHMARK_YEAR = 2007 // BCP-2007 Seismic Provisions adoption in Pakistan

    const val SOURCE_REFERENCE =
        "FEMA P-154 (3rd Ed.) High Seismicity RVS; BCP-2021 Seismic Hazard & Site Factors; EMS-98 Qualitative Reference"

    data class FemaBuildingProfile(
        val code: String,
        val label: String,
        val basicScore: Double,
        val severeVerticalIrregularity: Double?,
        val moderateVerticalIrregularity: Double?,
        val planIrregularity: Double?,
        val preCode: Double,
        val postBenchmark: Double?,
        val soilTypeAB: Double,
        val soilTypeE1To3Stories: Double,
        val soilTypeEOver3Stories: Double?,
        val sMin: Double
    )

    /**
     * FEMA P-154 (3rd Edition) Figure 1: Level 1 High Seismicity Basic Scores, Modifiers, and S_MIN
     * for all 17 FEMA Model Building Types.
     */
    val FEMA_HIGH_SEISMICITY_TABLE: Map<String, FemaBuildingProfile> = listOf(
        FemaBuildingProfile("W1", "Light Wood Frame (<= 5,000 sq ft)", 3.6, -1.2, -0.7, -1.1, -1.1, 1.6, 0.1, 0.2, -0.3, 1.1),
        FemaBuildingProfile("W1A", "Multi-Story Multi-Family Wood Frame", 3.2, -1.2, -0.7, -1.0, -1.0, 1.9, 0.3, 0.2, -0.6, 0.9),
        FemaBuildingProfile("W2", "Commercial/Industrial Wood Frame (> 5,000 sq ft)", 2.9, -1.2, -0.7, -1.0, -0.9, 2.2, 0.5, 0.1, -0.9, 0.7),
        FemaBuildingProfile("S1", "Steel Moment-Resisting Frame", 2.1, -1.0, -0.6, -0.8, -0.6, 1.4, 0.4, -0.2, -0.6, 0.5),
        FemaBuildingProfile("S2", "Steel Braced Frame", 2.0, -1.0, -0.6, -0.7, -0.6, 1.4, 0.6, -0.4, -0.6, 0.5),
        FemaBuildingProfile("S3", "Light Metal Frame", 2.6, -1.1, -0.7, -0.9, -0.8, 1.1, 0.1, 0.2, null, 0.6),
        FemaBuildingProfile("S4", "Steel Frame with Cast-in-Place Concrete Shear Walls", 2.0, -1.0, -0.6, -0.7, -0.6, 1.9, 0.6, -0.1, -0.6, 0.5),
        FemaBuildingProfile("S5", "Steel Frame with URM Infill", 1.7, -0.8, -0.5, -0.6, -0.2, null, 0.5, -0.4, -0.4, 0.5),
        FemaBuildingProfile("C1", "Concrete Moment-Resisting Frame", 1.5, -0.9, -0.5, -0.6, -0.4, 1.9, 0.4, 0.0, -0.5, 0.3),
        FemaBuildingProfile("C2", "Concrete Shear Wall", 2.0, -1.0, -0.6, -0.8, -0.7, 2.1, 0.5, 0.0, -0.7, 0.3),
        FemaBuildingProfile("C3", "Concrete Frame with URM Infill", 1.2, -0.7, -0.4, -0.5, -0.1, null, 0.3, -0.2, -0.3, 0.3),
        FemaBuildingProfile("PC1", "Tilt-Up Precast Concrete", 1.6, -1.0, -0.6, -0.7, -0.5, 2.0, 0.6, -0.3, null, 0.2),
        FemaBuildingProfile("PC2", "Precast Concrete Frame", 1.4, -0.9, -0.5, -0.6, -0.3, 2.4, 0.4, -0.1, -0.4, 0.2),
        FemaBuildingProfile("RM1", "Reinforced Masonry (Flexible Diaphragm)", 1.7, -0.9, -0.5, -0.7, -0.5, 2.1, 0.5, -0.1, -0.5, 0.3),
        FemaBuildingProfile("RM2", "Reinforced Masonry (Rigid Diaphragm)", 1.7, -0.9, -0.5, -0.7, -0.5, 2.1, 0.5, -0.1, -0.6, 0.3),
        FemaBuildingProfile("URM", "Unreinforced Masonry Bearing Wall", 1.0, -0.7, -0.4, -0.4, 0.0, null, 0.3, -0.2, -0.2, 0.2),
        FemaBuildingProfile("MH", "Manufactured Housing", 1.5, null, null, null, -0.1, 1.2, 0.3, -0.4, null, 1.0)
    ).associateBy { it.code }

    /**
     * Maps legacy app structural system labels to FEMA P-154 Model Building Types.
     */
    fun resolveFemaType(structuralSystem: String): Pair<FemaBuildingProfile, String?> {
        val normalized = structuralSystem.trim().uppercase()
        FEMA_HIGH_SEISMICITY_TABLE[normalized]?.let { return it to null }

        return when (normalized) {
            "STONE MASONRY", "STONE" ->
                FEMA_HIGH_SEISMICITY_TABLE.getValue("URM") to
                    "Legacy type '$structuralSystem' mapped to FEMA P-154 URM (Unreinforced Masonry)."
            "CM", "CONFINED MASONRY" ->
                FEMA_HIGH_SEISMICITY_TABLE.getValue("RM1") to
                    "Confined Masonry (CM) is not a distinct FEMA P-154 type; mapped to RM1 as nearest masonry proxy."
            else ->
                FEMA_HIGH_SEISMICITY_TABLE.getValue("URM") to
                    "Unrecognized structural system '$structuralSystem'; defaulted to URM (conservative)."
        }
    }

    fun getPlanIrregularityModifier(structuralSystem: String): Double {
        return resolveFemaType(structuralSystem).first.planIrregularity ?: 0.0
    }

    val SEVERE_VERTICAL_TYPES = listOf("Sloping Site", "Soft Story", "Out of Plane Setback", "Short Column")
    val MODERATE_VERTICAL_TYPES = listOf("In-Plane Setback", "Split Level", "Unbraced Cripple Wall")

    val ALL_VERTICAL_IRREGULARITY_OPTIONS = listOf(
        "Nil", "Sloping Site", "Soft Story", "Out of Plane Setback",
        "In-Plane Setback", "Short Column", "Split Level", "Unbraced Cripple Wall"
    )

    val ALL_PLAN_IRREGULARITY_OPTIONS = listOf(
        "Nil", "Non-Parallel System", "Re-entrant Corners",
        "Diaphragm Opening", "Beam Not Aligned with Column", "Torsion"
    )

    val ALL_SOIL_TYPE_OPTIONS = listOf("A", "B", "C", "D", "E", "F", "DNK")

    // FEMA P-154 (3rd Edition) Figure 2: Level 2 Optional Modifiers (High Seismicity)
    const val L2_REDUNDANCY_BONUS = 0.3
    const val L2_POUNDING_NOT_ALIGNED = -1.0
    const val L2_POUNDING_TALLER_ADJACENT = -1.0
    const val L2_POUNDING_END_OF_BLOCK = -0.5
    const val L2_POUNDING_CAP = -1.2
    const val L2_RETROFIT_BONUS = 1.4
    const val L2_URM_GABLE_WALLS = -0.4
    const val L2_S2_K_BRACING = -1.0
    const val L2_C1_FLAT_PLATE = -0.4
    const val L2_MH_SEISMIC_BRACING = 1.2

    // EMS-98 Qualitative Damage Grade Definitions (Reference Context Only)
    data class Ems98Grade(val grade: String, val title: String, val description: String)

    val EMS98_DAMAGE_GRADES = listOf(
        Ems98Grade("D1", "Negligible to slight damage", "No structural damage; slight non-structural damage (hairline cracks in plaster)."),
        Ems98Grade("D2", "Moderate damage", "Slight structural damage; moderate non-structural damage (cracks in walls, fall of fairly large pieces of plaster)."),
        Ems98Grade("D3", "Substantial to heavy damage", "Moderate structural damage; heavy non-structural damage (large and extensive cracks in most walls, roof tiles detach)."),
        Ems98Grade("D4", "Very heavy damage", "Heavy structural damage; very heavy non-structural damage (serious failure of walls, partial structural failure of roofs and floors)."),
        Ems98Grade("D5", "Destruction", "Very heavy structural damage (total or near-total collapse).")
    )
}
