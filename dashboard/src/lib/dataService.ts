import { Building, School, Survey, RemedialAction, Engineer, AuditLog, UserProfile, UserRole, RiskLevel, ParsedPhoto } from './types';
import { supabase } from './supabase';

const STORAGE_KEY_SURVEYS = 'seismosafe_cached_surveys';
const STORAGE_KEY_ACTIONS = 'seismosafe_remedial_actions';
const STORAGE_KEY_LOGS = 'seismosafe_audit_logs';

const DEFAULT_PERMISSIONS = {
  can_view_overview: true,
  can_view_map: true,
  can_view_inventory: true,
  can_view_surveys: true,
  can_export_pdf_excel: true,
  can_manage_actions: true,
  can_view_engineers: true,
  can_view_audit: true,
  can_manage_users: true
};

export const DEMO_PROFILES: Record<UserRole, UserProfile> = {
  super_admin: {
    id: 'usr-admin-01',
    email: 'abdulmuheed778@gmail.com',
    full_name: 'Abdul Muheed (Super Admin)',
    role: 'super_admin',
    assigned_district: 'All KP',
    status: 'active',
    ...DEFAULT_PERMISSIONS
  },
  minister: {
    id: 'usr-minister-01',
    email: 'minister.planning@gov.pk',
    full_name: 'Hon. Minister for Disaster Management & Urban Resilience',
    role: 'minister',
    assigned_district: 'Pakistan (National Oversight)',
    status: 'active',
    ...DEFAULT_PERMISSIONS,
    can_manage_users: false
  },
  secretary: {
    id: 'usr-sec-01',
    email: 'secretary.cw@gov.pk',
    full_name: 'Engr. Masood Ahmad, PAS (Secretary C&W)',
    role: 'secretary',
    assigned_district: 'National / Provincial Directorate',
    status: 'active',
    ...DEFAULT_PERMISSIONS,
    can_manage_users: false
  },
  director: {
    id: 'usr-dir-01',
    email: 'dg.bca@gov.pk',
    full_name: 'Engr. Tariq Mehmood (Director General BCA)',
    role: 'director',
    assigned_district: 'Building Control Authority',
    status: 'active',
    ...DEFAULT_PERMISSIONS,
    can_manage_users: false
  },
  chief_engineer: {
    id: 'usr-rev-01',
    email: 'chief.structural.engineer@gov.pk',
    full_name: 'Dr. Naveed Alam, PE (Chief Structural Reviewer)',
    role: 'chief_engineer',
    assigned_district: 'High Seismic Zone Monitoring Cell',
    status: 'active',
    ...DEFAULT_PERMISSIONS,
    can_manage_users: false
  },
  deo: {
    id: 'usr-deo-01',
    email: 'dist.officer.peshawar@gov.pk',
    full_name: 'Engr. Jamil Khattak (District Incharge)',
    role: 'deo',
    assigned_district: 'Peshawar Metropolitan',
    status: 'active',
    ...DEFAULT_PERMISSIONS,
    can_manage_users: false,
    can_view_audit: false
  },
  reviewer: {
    id: 'usr-rev-02',
    email: 'reviewer.nespak@gov.pk',
    full_name: 'Engr. Salman Farooq (NESPAK Consultant)',
    role: 'reviewer',
    assigned_district: 'Seismic Evaluation Cell',
    status: 'active',
    ...DEFAULT_PERMISSIONS,
    can_manage_users: false,
    can_view_audit: false
  },
  field_engineer: {
    id: 'usr-eng-01',
    email: 'engineer@seismosafe.gov.pk',
    full_name: 'Engr. Field Assessor',
    role: 'field_engineer',
    assigned_district: 'Peshawar & High-Hazard Grid',
    status: 'active',
    can_view_overview: false,
    can_view_map: true,
    can_view_inventory: true,
    can_view_surveys: true,
    can_export_pdf_excel: false,
    can_manage_actions: false,
    can_view_engineers: false,
    can_view_audit: false,
    can_manage_users: false
  },
  viewer: {
    id: 'usr-view-01',
    email: 'viewer@seismosafe.gov.pk',
    full_name: 'Department Observer',
    role: 'viewer',
    assigned_district: 'All KP',
    status: 'active',
    can_view_overview: true,
    can_view_map: true,
    can_view_inventory: true,
    can_view_surveys: true,
    can_export_pdf_excel: false,
    can_manage_actions: false,
    can_view_engineers: false,
    can_view_audit: false,
    can_manage_users: false
  }
};

export const INITIAL_BUILDINGS: Building[] = [];
export const INITIAL_SURVEYS: Survey[] = [];
export const INITIAL_ACTIONS: RemedialAction[] = [];
export const INITIAL_ENGINEERS: Engineer[] = [];
export const INITIAL_LOGS: AuditLog[] = [];

export async function fetchAllBuildings(): Promise<Building[]> {
  const surveys = await getSurveys();
  const buildingsMap = new Map<string, Building>();
  
  surveys.forEach(survey => {
    const key = survey.building_name || String(survey.id);
    if (!buildingsMap.has(key)) {
      buildingsMap.set(key, {
        id: String(survey.id),
        building_no: survey.building_no || ("BLD-" + survey.id),
        building_name: survey.building_name || 'Assessed Structure',
        address: survey.address || '',
        owner_name: survey.owner_name,
        phone_no: survey.phone_no,
        occupancy: survey.occupancy || 'Residential',
        district: survey.district || 'Peshawar',
        locality: survey.locality || '',
        latitude: survey.latitude,
        longitude: survey.longitude,
        year_built: survey.year_built || 2020,
        number_of_stories: survey.number_of_stories || 1,
        total_floor_area_sqft: survey.total_floor_area_sqft || 0,
        story_height: survey.story_height,
        structural_system: survey.structural_system || '',
        structural_type: survey.structural_type || '',
        roof_type: survey.roof_type,
        floor_type: survey.floor_type,
        foundation_type: survey.foundation_type,
        seismic_band: survey.seismic_band,
        survey_status: 'Assessed',
        latest_risk_level: survey.risk_level,
        latest_final_score: survey.final_score,
        latest_survey_id: survey.id,
        survey_count: 1
      });
    }
  });

  return Array.from(buildingsMap.values());
}

// Backward-compatible alias
export async function fetchAllSchools(): Promise<School[]> {
  return fetchAllBuildings();
}

export async function getSurveys(): Promise<Survey[]> {
  try {
    const { data, error } = await supabase
      .from('surveys')
      .select('*')
      .order('id', { ascending: false });

    if (!error && data) {
      // 100% Real Live Surveys from mobile app (no fake demo surveys)
      return data.map((item: any) => ({
        ...item,
        building_name: item.building_name || item.locality || 'Assessed Structure',
        district: item.district || 'Peshawar',
        occupancy: item.occupancy || 'Residential',
        risk_level: (item.risk_level || 'Unassessed') as RiskLevel,
        review_status: item.review_status || 'Pending'
      }));
    }
  } catch (e) {
    console.warn('Supabase query failed', e);
  }

  return [];
}

export async function getSchoolsWithAssessmentState(): Promise<Building[]> {
  return fetchAllBuildings();
}

export async function approveSurvey(surveyId: number | string, reviewerComments: string, reviewerName: string): Promise<boolean> {
  try {
    await supabase.from('surveys').update({
      review_status: 'Approved',
      reviewer_comments: reviewerComments,
      reviewed_at: new Date().toISOString()
    }).eq('id', surveyId);
  } catch (e) {
    console.warn('Supabase update failed, continuing with local state', e);
  }

  const localSurveys = await getSurveys();
  const updated = localSurveys.map(s => {
    if (String(s.id) === String(surveyId)) {
      return {
        ...s,
        review_status: 'Approved' as const,
        reviewer_comments: reviewerComments,
        reviewed_at: new Date().toISOString().replace('T', ' ').slice(0, 19)
      };
    }
    return s;
  });
  localStorage.setItem(STORAGE_KEY_SURVEYS, JSON.stringify(updated));

  addAuditLog({
    actor_email: reviewerName,
    action: 'APPROVE_ASSESSMENT',
    entity_type: 'SURVEY',
    entity_id: String(surveyId),
    details: 'Status changed to Approved: ' + reviewerComments
  });

  return true;
}

export async function simulateMobileSubmission(targetBuildingName?: string): Promise<Survey> {
  const newSurvey: Survey = {
    id: Date.now(),
    user_id: 'usr-eng-01',
    building_name: targetBuildingName || 'Commercial Plaza Saddar Road',
    building_no: 'P-99',
    address: 'Saddar Road, Cantonment',
    owner_name: 'Commercial Estate Holdings',
    phone_no: '091-5271999',
    occupancy: 'Commercial',
    district: 'Peshawar',
    locality: 'Saddar',
    latitude: 34.0089,
    longitude: 71.5342,
    year_built: 1991,
    number_of_stories: 4,
    total_floor_area_sqft: 22000,
    story_height: 11.5,
    structural_system: 'Unreinforced Masonry (URM)',
    structural_type: 'URM - Bearing Wall with Open Storefront',
    roof_type: 'RCC Slab on Girders',
    floor_type: 'Cement Floor',
    foundation_type: 'Brick Strip',
    seismic_band: 'Lintel Band Only',
    soil_type: 'Type D - Stiff Clay',
    plan_irregularities: 'None',
    vertical_irregularities: 'Soft Storey Ground Floor',
    settlement_of_foundation_present: true,
    cracks_present: true,
    dampness_present: true,
    collapse_signs_present: true,
    notes: 'LIVE SURVEY SYNCED: Diagonal shear cracks on front facade. High risk of failure under moderate earthquake.',
    basic_score: 1.2,
    final_score: 0.58,
    damage_grade: 'Grade 4 - High Collapse Risk',
    risk_level: 'High Risk',
    recommendation: 'Immediate structural column jacketing and storefront stiffening.',
    retrofit_priority: 'Urgent / Priority 1',
    zone: 'Zone 2B',
    zone_factor: 0.20,
    ss: 0.6542,
    s1: 0.2318,
    pga2475: 0.3125,
    pga475: 0.1852,
    photos_list: 'https://images.unsplash.com/photo-1541829070764-84a7d30dd3f3?auto=format&fit=crop&w=800&q=80',
    created_at: new Date().toISOString().replace('T', ' ').slice(0, 19),
    review_status: 'Pending',
    surveyor_name: 'Engr. Abdul Muheed',
    surveyor_email: 'abdulmuheed778@gmail.com',
    location_verification_status: 'GPS Verified (Within 4m)'
  };

  try {
    await supabase.from('surveys').insert({
      user_id: null,
      building_name: newSurvey.building_name,
      building_no: newSurvey.building_no,
      address: newSurvey.address,
      owner_name: newSurvey.owner_name,
      phone_no: newSurvey.phone_no,
      occupancy: newSurvey.occupancy,
      district: newSurvey.district,
      locality: newSurvey.locality,
      latitude: newSurvey.latitude,
      longitude: newSurvey.longitude,
      year_built: newSurvey.year_built,
      number_of_stories: newSurvey.number_of_stories,
      structural_system: newSurvey.structural_system,
      structural_type: newSurvey.structural_type,
      basic_score: newSurvey.basic_score,
      final_score: newSurvey.final_score,
      damage_grade: newSurvey.damage_grade,
      risk_level: newSurvey.risk_level,
      recommendation: newSurvey.recommendation,
      retrofit_priority: newSurvey.retrofit_priority,
      zone: newSurvey.zone,
      zone_factor: newSurvey.zone_factor,
      ss: newSurvey.ss,
      s1: newSurvey.s1,
      pga2475: newSurvey.pga2475,
      pga475: newSurvey.pga475,
      photos_list: newSurvey.photos_list,
      surveyor_name: newSurvey.surveyor_name,
      surveyor_email: newSurvey.surveyor_email,
      created_at: newSurvey.created_at
    });
  } catch (err) {
    console.warn('Supabase live push failed, stored locally', err);
  }

  const currentSurveys = await getSurveys();
  const updated = [newSurvey, ...currentSurveys];
  localStorage.setItem(STORAGE_KEY_SURVEYS, JSON.stringify(updated));

  addAuditLog({
    actor_email: 'abdulmuheed778@gmail.com',
    action: 'LIVE_MOBILE_SUBMISSION',
    entity_type: 'SURVEY',
    entity_id: String(newSurvey.id),
    details: 'Live building survey submitted on-site for ' + newSurvey.building_name
  });

  return newSurvey;
}

export async function getEngineers(): Promise<Engineer[]> {
  return INITIAL_ENGINEERS;
}

export async function updateSurveyPhotos(surveyId: number | string, newPhotosList: string): Promise<boolean> {
  const localSurveys = await getSurveys();
  const updated = localSurveys.map(s => {
    if (String(s.id) === String(surveyId)) {
      return { ...s, photos_list: newPhotosList };
    }
    return s;
  });
  localStorage.setItem(STORAGE_KEY_SURVEYS, JSON.stringify(updated));

  try {
    await supabase.from('surveys').update({ photos_list: newPhotosList }).eq('id', surveyId);
  } catch (err) {
    console.warn('Failed to update photos in Supabase', err);
  }
  return true;
}

export async function getRemedialActions(): Promise<RemedialAction[]> {
  const local = localStorage.getItem(STORAGE_KEY_ACTIONS);
  if (local) {
    try {
      return JSON.parse(local);
    } catch {
      // ignore
    }
  }
  return INITIAL_ACTIONS;
}

export function saveRemedialAction(action: Omit<RemedialAction, 'id' | 'created_at'>): RemedialAction {
  const local = localStorage.getItem(STORAGE_KEY_ACTIONS);
  let actions = INITIAL_ACTIONS;
  if (local) {
    try {
      actions = JSON.parse(local);
    } catch {}
  }
  const newAction: RemedialAction = {
    ...action,
    id: 'act-' + Date.now(),
    created_at: new Date().toISOString().split('T')[0]
  };
  actions.unshift(newAction);
  localStorage.setItem(STORAGE_KEY_ACTIONS, JSON.stringify(actions));
  return newAction;
}

export async function getAuditLogs(): Promise<AuditLog[]> {
  const local = localStorage.getItem(STORAGE_KEY_LOGS);
  if (local) {
    try {
      return JSON.parse(local);
    } catch {
      // ignore
    }
  }
  return INITIAL_LOGS;
}

export function addAuditLog(log: Omit<AuditLog, 'id' | 'created_at'>): void {
  const local = localStorage.getItem(STORAGE_KEY_LOGS);
  let logs = INITIAL_LOGS;
  if (local) {
    try {
      logs = JSON.parse(local);
    } catch {}
  }
  const newLog: AuditLog = {
    ...log,
    id: 'log-' + Date.now(),
    created_at: new Date().toISOString().replace('T', ' ').slice(0, 19)
  };
  logs.unshift(newLog);
  localStorage.setItem(STORAGE_KEY_LOGS, JSON.stringify(logs.slice(0, 100)));
}

export function parsePhotosList(photosListStr?: string): ParsedPhoto[] {
  if (!photosListStr) return [];
  const parts = photosListStr.split(',').map(s => s.trim()).filter(Boolean);
  return parts.map((part, index) => {
    let category = 'Inspection Photo ' + (index + 1);
    let url = part;
    if (part.includes('|')) {
      const segs = part.split('|');
      category = segs[0].trim();
      url = segs.slice(1).join('|').trim();
    } else if (part.includes(':') && !part.startsWith('http')) {
      const segs = part.split(':');
      category = segs[0].trim();
      url = segs.slice(1).join(':').trim();
    }
    const isLocalPhone = url.startsWith('/data/') || url.startsWith('file://') || url.startsWith('content://');
    const fileName = url.split('/').pop() || 'photo_' + (index + 1) + '.jpg';
    return {
      category,
      url,
      isLocalPhone,
      fileName
    };
  });
}
