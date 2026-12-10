package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "surveys")
data class SurveyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val user_id: String,
    val building_no: String,
    val building_name: String,
    val address: String,
    val owner_name: String,
    val phone_no: String,
    val occupancy: String,
    val latitude: Double,
    val longitude: Double,
    val locality: String,
    val year_built: Int,
    val number_of_stories: Int,
    val total_floor_area_sqft: Double,
    val story_height: Double,
    val structural_system: String,
    val structural_type: String,
    val roof_type: String,
    val floor_type: String,
    val foundation_type: String,
    val seismic_band: String,
    val building_drawings_available: Boolean,
    val soil_type: String,
    val morphology_of_site: String,
    val plan_irregularities: String,
    val vertical_irregularities: String,
    val exterior_falling_hazard: String,
    val settlement_of_foundation_present: Boolean,
    val current_visual_condition: String,
    val post_earthquake_condition: String,
    val cracks_present: Boolean,
    val dampness_present: Boolean,
    val collapse_signs_present: Boolean,
    val notes: String,
    val basic_score: Double,
    val final_score: Double,
    val damage_grade: String,
    val risk_level: String,
    val recommendation: String,
    val retrofit_priority: String,
    
    // Thesis Table 3-7 scoring fields
    val vertical_irregularity_type: String = "Nil",
    val plan_irregularity_type: String = "Nil",
    val landslide_present: Boolean = false,
    
    // Improved Fields for User Requirements
    val zone: String = "Zone 3",
    val zone_factor: Double = 0.30,
    // BCP-2021 Spectral Hazard Parameters (auto-detected from GPS)
    val ss: Double = 1.1123,      // Short-period spectral acceleration Ss (g) at 2475-yr RP
    val s1: Double = 0.4104,      // 1-second spectral acceleration S1 (g) at 2475-yr RP
    val pga2475: Double = 0.5045, // Peak Ground Acceleration PGA (g) at 2475-yr RP
    val pga475: Double = 0.2748,  // Peak Ground Acceleration PGA (g) at 475-yr RP (zone determining threshold)
    val photos_list: String = "", // Comma-separated list of image filenames / base64 strings or Supabase links by Category (Front, Side, Cracks, Roof, Foundation)
    
    val preliminary_score: Double = 0.0,
    val fema_minimum_applied: Double? = null,
    val manual_score: Double? = null,
    
    val created_at: String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
    val synced: Boolean = false
)
