import { DashboardUserRecord } from './types';

export const supabaseUrl = 'offline://local';
export const supabaseAnonKey = '';

// Offline stub client — no external network or Supabase connection
const noopQuery: any = {
  select: () => noopQuery,
  insert: () => noopQuery,
  update: () => noopQuery,
  delete: () => noopQuery,
  eq: () => noopQuery,
  order: () => noopQuery,
  limit: () => noopQuery,
  single: () => Promise.resolve({ data: null, error: null }),
  then: (resolve: any) => resolve({ data: [], error: null }),
};

export const supabase: any = {
  from: () => noopQuery,
  channel: () => ({
    on: () => ({ subscribe: () => ({}) }),
  }),
  removeChannel: () => {},
  auth: {
    signOut: async () => ({ error: null }),
  },
};

export async function checkSupabaseHealth(): Promise<{ ok: boolean; message: string; latencyMs: number }> {
  return { ok: false, message: 'Offline local mode (Supabase disconnected)', latencyMs: 0 };
}

export async function getDashboardUserProfile(_email: string): Promise<DashboardUserRecord | null> {
  return null;
}

export async function requestDashboardLoginOtp(_email: string, _password: string): Promise<{ ok: boolean; message?: string }> {
  return { ok: true, message: 'Offline mode: enter any code to continue' };
}

export async function verifyDashboardOtp(email: string, _token: string): Promise<{ ok: boolean; profile?: DashboardUserRecord; message?: string }> {
  return {
    ok: true,
    profile: {
      id: 'local-admin',
      email,
      full_name: 'Local Admin',
      role: 'super_admin',
      district: 'All',
      is_active: true,
      can_view_overview: true,
      can_view_map: true,
      can_view_inventory: true,
      can_view_surveys: true,
      can_export_pdf_excel: true,
      can_manage_actions: true,
      can_view_engineers: true,
      can_view_audit: true,
      can_manage_users: true,
    } as DashboardUserRecord,
  };
}

export async function fetchAllDashboardUsers(): Promise<DashboardUserRecord[]> {
  return [];
}

export async function createNewDashboardUser(..._args: any[]): Promise<{ ok: boolean; message?: string }> {
  return { ok: false, message: 'Offline mode: user creation disabled' };
}

export async function updateDashboardUser(..._args: any[]): Promise<{ ok: boolean; message?: string }> {
  return { ok: false, message: 'Offline mode: user update disabled' };
}

export async function deleteDashboardUser(_id: string, _email: string): Promise<{ ok: boolean; message?: string }> {
  return { ok: false, message: 'Offline mode: user deletion disabled' };
}
