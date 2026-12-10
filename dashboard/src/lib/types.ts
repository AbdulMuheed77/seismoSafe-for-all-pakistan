export type UserRole = 
  | 'super_admin' 
  | 'minister' 
  | 'secretary' 
  | 'director' 
  | 'deo'
  | 'chief_engineer' 
  | 'field_engineer' 
  | 'reviewer'
  | 'viewer';

export interface UserPermissions {
  can_view_overview: boolean;
  can_view_map: boolean;
  can_view_inventory: boolean;
  can_view_surveys: boolean;
  can_export_pdf_excel: boolean;
  can_manage_actions: boolean;
  can_view_engineers: boolean;
  can_view_audit: boolean;
  can_manage_users: boolean;
}

export interface UserProfile extends UserPermissions {
  id: string;
  email: string;
  full_name: string;
  role: UserRole;
  assigned_district?: string;
  phone?: string;
  status?: 'active' | 'suspended';
}

export interface DashboardUserRecord extends UserProfile {
  auth_user_id?: string;
  created_at?: string;
  updated_at?: string;
}

export type RiskLevel = 'Critical' | 'High Risk' | 'Moderate Risk' | 'Low Risk / Safe' | 'Unassessed' | string;
export type BuildingOccupancy = 'Residential' | 'Commercial' | 'Institutional' | 'Educational' | 'Healthcare' | 'Industrial' | 'Public Assembly' | string;

export interface ParsedPhoto {
  category: string;
  url: string;
  isLocalPhone: boolean;
  fileName: string;
}

export interface Building {
  id: string;
  building_no: string;
  building_name: string;
  address: string;
  owner_name?: string;
  phone_no?: string;
  occupancy: BuildingOccupancy;
  district: string;
  locality: string;
  latitude: number;
  longitude: number;
  year_built: number;
  number_of_stories: number;
  total_floor_area_sqft: number;
  story_height?: number;
  structural_system: string;
  structural_type: string;
  roof_type?: string;
  floor_type?: string;
  foundation_type?: string;
  seismic_band?: string;
  // Computed assessment state
  survey_status?: 'Assessed' | 'Pending' | 'In Progress';
  latest_risk_level?: RiskLevel;
  latest_final_score?: number;
  latest_survey_id?: number | string;
  survey_count?: number;
  // Legacy aliases
  emis_code?: string;
  school_name?: string;
}

// Backward-compatible alias
export type School = Building;

export interface Survey {
  id: number | string;
  user_id: string;
  building_id?: string;
  building_no?: string;
  building_name: string;
  address?: string;
  owner_name?: string;
  phone_no?: string;
  occupancy?: BuildingOccupancy;
  district: string;
  locality?: string;
  union_council?: string;
  latitude: number;
  longitude: number;
  year_built: number;
  number_of_stories: number;
  total_floor_area_sqft?: number;
  story_height?: number;
  structural_system: string;
  structural_type: string;
  roof_type?: string;
  floor_type?: string;
  foundation_type?: string;
  seismic_band?: string;
  building_drawings_available?: boolean;
  soil_type?: string;
  morphology_of_site?: string;
  plan_irregularities?: string;
  vertical_irregularities?: string;
  exterior_falling_hazard?: string;
  settlement_of_foundation_present?: boolean;
  current_visual_condition?: string;
  post_earthquake_condition?: string;
  cracks_present: boolean;
  dampness_present: boolean;
  collapse_signs_present: boolean;
  notes?: string;
  basic_score: number;
  final_score: number;
  damage_grade: string;
  risk_level: RiskLevel;
  recommendation: string;
  retrofit_priority: string;
  zone: string;
  zone_factor: number;
  ss: number;
  s1: number;
  pga2475: number;
  pga475: number;
  photos_list: string;
  vertical_irregularity_type?: string;
  plan_irregularity_type?: string;
  landslide_present?: boolean;
  created_at: string;
  review_status: 'Approved' | 'Pending' | 'Needs Review' | 'Rejected';
  reviewer_comments?: string;
  reviewed_at?: string;
  surveyor_name?: string;
  surveyor_email?: string;
  location_verification_status?: string;
  is_live_sync?: boolean;
  // Optional legacy fields for backward compatibility
  emis_code?: string;
  pakka_classrooms?: number;
  kacha_classrooms?: number;
}

export interface RemedialAction {
  id: string;
  building_id?: string;
  building_name?: string;
  building_no?: string;
  district: string;
  title: string;
  description: string;
  responsible_authority: string;
  priority: 'Critical' | 'High' | 'Medium' | 'Low';
  status: 'Planned' | 'Budget Approved' | 'In Progress' | 'Completed' | 'Deferred';
  due_date: string;
  created_at: string;
  // Legacy compatibility fields
  school_id?: string;
  school_name?: string;
  emis_code?: string;
}

export interface Engineer {
  id: string;
  full_name: string;
  email: string;
  phone: string;
  assigned_district: string;
  completed_surveys: number;
  pending_surveys: number;
  status: 'Active' | 'On Leave' | 'Inactive';
}

export interface AuditLog {
  id: string;
  actor_email: string;
  action: string;
  entity_type: string;
  entity_id: string;
  details?: string;
  created_at: string;
}
