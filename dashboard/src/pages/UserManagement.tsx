import React, { useState, useEffect } from 'react';
import { DashboardUserRecord, UserProfile, UserRole } from '../lib/types';
import { 
  fetchAllDashboardUsers, 
  createNewDashboardUser, 
  updateDashboardUser, 
  deleteDashboardUser 
} from '../lib/supabase';
import { addAuditLog } from '../lib/dataService';
import { 
  Users, 
  UserPlus, 
  ShieldCheck, 
  Check, 
  X, 
  Trash2, 
  AlertCircle, 
  CheckCircle2, 
  Lock, 
  Mail, 
  Phone, 
  MapPin, 
  KeyRound,
  Shield,
  Eye,
  EyeOff
} from 'lucide-react';

interface UserManagementProps {
  currentProfile: UserProfile;
}

const KP_DISTRICTS = [
  'All KP',
  'Peshawar',
  'Nowshera',
  'Charsadda',
  'Mardan',
  'Swabi',
  'Abbottabad',
  'Mansehra',
  'Haripur',
  'Battagram',
  'Torghar',
  'Kohistan Upper',
  'Kohistan Lower',
  'Kolai-Palas',
  'Swat',
  'Shangla',
  'Buner',
  'Malakand',
  'Dir Lower',
  'Dir Upper',
  'Chitral Lower',
  'Chitral Upper',
  'Kohat',
  'Hangu',
  'Karak',
  'Bannu',
  'Lakki Marwat',
  'Dera Ismail Khan',
  'Tank',
  'Khyber',
  'Mohmand',
  'Bajaur',
  'Kurram',
  'Orakzai',
  'North Waziristan',
  'South Waziristan'
];

export const UserManagement: React.FC<UserManagementProps> = ({ currentProfile }) => {
  const [users, setUsers] = useState<DashboardUserRecord[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [showCreateModal, setShowCreateModal] = useState<boolean>(false);
  const [statusMessage, setStatusMessage] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  // Form State
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [role, setRole] = useState<UserRole>('viewer');
  const [assignedDistrict, setAssignedDistrict] = useState('All KP');

  // Granular Checkboxes State
  const [canViewOverview, setCanViewOverview] = useState(true);
  const [canViewMap, setCanViewMap] = useState(true);
  const [canViewInventory, setCanViewInventory] = useState(true);
  const [canViewSurveys, setCanViewSurveys] = useState(true);
  const [canExportPdfExcel, setCanExportPdfExcel] = useState(false);
  const [canManageActions, setCanManageActions] = useState(false);
  const [canViewEngineers, setCanViewEngineers] = useState(false);
  const [canViewAudit, setCanViewAudit] = useState(false);
  const [canManageUsers, setCanManageUsers] = useState(false);

  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    loadUsers();
  }, []);

  const loadUsers = async () => {
    setIsLoading(true);
    const data = await fetchAllDashboardUsers();
    setUsers(data);
    setIsLoading(false);
  };

  const handleRolePreset = (selectedRole: UserRole) => {
    setRole(selectedRole);
    if (selectedRole === 'super_admin') {
      setCanViewOverview(true);
      setCanViewMap(true);
      setCanViewInventory(true);
      setCanViewSurveys(true);
      setCanExportPdfExcel(true);
      setCanManageActions(true);
      setCanViewEngineers(true);
      setCanViewAudit(true);
      setCanManageUsers(true);
    } else if (selectedRole === 'director' || selectedRole === 'secretary' || selectedRole === 'minister') {
      setCanViewOverview(true);
      setCanViewMap(true);
      setCanViewInventory(true);
      setCanViewSurveys(true);
      setCanExportPdfExcel(true);
      setCanManageActions(true);
      setCanViewEngineers(true);
      setCanViewAudit(true);
      setCanManageUsers(false);
    } else if (selectedRole === 'deo') {
      setCanViewOverview(true);
      setCanViewMap(true);
      setCanViewInventory(true);
      setCanViewSurveys(true);
      setCanExportPdfExcel(true);
      setCanManageActions(true);
      setCanViewEngineers(false);
      setCanViewAudit(false);
      setCanManageUsers(false);
    } else if (selectedRole === 'field_engineer') {
      setCanViewOverview(false);
      setCanViewMap(true);
      setCanViewInventory(true);
      setCanViewSurveys(true);
      setCanExportPdfExcel(false);
      setCanManageActions(false);
      setCanViewEngineers(false);
      setCanViewAudit(false);
      setCanManageUsers(false);
    } else {
      // viewer
      setCanViewOverview(true);
      setCanViewMap(true);
      setCanViewInventory(true);
      setCanViewSurveys(true);
      setCanExportPdfExcel(false);
      setCanManageActions(false);
      setCanViewEngineers(false);
      setCanViewAudit(false);
      setCanManageUsers(false);
    }
  };

  const resetForm = () => {
    setFullName('');
    setEmail('');
    setPhone('');
    setPassword('');
    setShowPassword(false);
    setRole('viewer');
    setAssignedDistrict('All KP');
    handleRolePreset('viewer');
  };

  const handleCreateUser = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!email.trim() || !fullName.trim() || !password) {
      setStatusMessage({ type: 'error', text: 'Please fill all required fields.' });
      return;
    }

    if (password.length < 6) {
      setStatusMessage({ type: 'error', text: 'Password must be at least 6 characters.' });
      return;
    }

    setIsSubmitting(true);
    setStatusMessage(null);

    const res = await createNewDashboardUser({
      email: email.trim().toLowerCase(),
      full_name: fullName.trim(),
      phone: phone.trim() || undefined,
      role: role,
      assigned_district: assignedDistrict,
      status: 'active',
      can_view_overview: canViewOverview,
      can_view_map: canViewMap,
      can_view_inventory: canViewInventory,
      can_view_surveys: canViewSurveys,
      can_export_pdf_excel: canExportPdfExcel,
      can_manage_actions: canManageActions,
      can_view_engineers: canViewEngineers,
      can_view_audit: canViewAudit,
      can_manage_users: canManageUsers
    }, password);

    setIsSubmitting(false);

    if (res.ok) {
      addAuditLog({
        actor_email: currentProfile.email,
        action: 'CREATE_AUTHORIZED_USER',
        entity_type: 'USER_MANAGEMENT',
        entity_id: email,
        details: `Created new authorized personnel: ${fullName} (${role}) for district ${assignedDistrict}`
      });

      setStatusMessage({ type: 'success', text: `Authorized account created for ${email}. Handover credentials to user.` });
      setShowCreateModal(false);
      resetForm();
      loadUsers();
    } else {
      setStatusMessage({ type: 'error', text: res.message || 'Failed to create user.' });
    }
  };

  const handleToggleStatus = async (user: DashboardUserRecord) => {
    if (user.email.toLowerCase() === 'abdulmuheed778@gmail.com') return;

    const newStatus = user.status === 'active' ? 'suspended' : 'active';
    const res = await updateDashboardUser(user.id, { status: newStatus });
    if (res.ok) {
      addAuditLog({
        actor_email: currentProfile.email,
        action: 'UPDATE_USER_STATUS',
        entity_type: 'USER_MANAGEMENT',
        entity_id: user.email,
        details: `Changed status to ${newStatus} for user ${user.email}`
      });
      loadUsers();
    }
  };

  const handleDeleteUser = async (user: DashboardUserRecord) => {
    if (user.email.toLowerCase() === 'abdulmuheed778@gmail.com') return;

    if (!window.confirm(`Are you sure you want to permanently revoke access for ${user.full_name} (${user.email})?`)) {
      return;
    }

    const res = await deleteDashboardUser(user.id, user.email);
    if (res.ok) {
      addAuditLog({
        actor_email: currentProfile.email,
        action: 'REVOKE_USER_ACCESS',
        entity_type: 'USER_MANAGEMENT',
        entity_id: user.email,
        details: `Revoked access and deleted dashboard profile for ${user.email}`
      });
      loadUsers();
    } else {
      alert(res.message || 'Failed to delete user.');
    }
  };

  return (
    <div className="space-y-6">
      
      {/* Header Bar */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 bg-slate-900 border border-slate-800 p-6 rounded-2xl">
        <div className="space-y-1">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 rounded-lg bg-emerald-600/20 border border-emerald-500/30 flex items-center justify-center text-emerald-400">
              <Users className="w-4 h-4" />
            </div>
            <h1 className="text-xl font-black text-white">Personnel & Access Control</h1>
          </div>
          <p className="text-xs text-slate-400">
            Super Administrator Command: Issue departmental credentials, customize granular view permissions, and audit 2FA status.
          </p>
        </div>

        <button
          onClick={() => { setShowCreateModal(true); setStatusMessage(null); }}
          className="px-4 py-2.5 rounded-xl bg-gradient-to-r from-emerald-600 to-emerald-700 hover:from-emerald-500 hover:to-emerald-600 text-white text-xs font-bold flex items-center gap-2 shadow-lg shadow-emerald-950/60 transition-all shrink-0"
        >
          <UserPlus className="w-4 h-4" />
          <span>Provision New Authorized User</span>
        </button>
      </div>

      {statusMessage && (
        <div className={`p-4 rounded-xl border text-xs flex items-center gap-2.5 ${
          statusMessage.type === 'success' 
            ? 'bg-emerald-950/70 border-emerald-500/50 text-emerald-300' 
            : 'bg-rose-950/70 border-rose-500/50 text-rose-300'
        }`}>
          {statusMessage.type === 'success' ? <CheckCircle2 className="w-4 h-4 shrink-0 text-emerald-400" /> : <AlertCircle className="w-4 h-4 shrink-0 text-rose-400" />}
          <span>{statusMessage.text}</span>
        </div>
      )}

      {/* Users Table */}
      <div className="bg-slate-900 border border-slate-800 rounded-2xl overflow-hidden shadow-xl">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs text-slate-300">
            <thead className="bg-slate-800/80 text-[11px] font-bold uppercase tracking-wider text-slate-400 border-b border-slate-800">
              <tr>
                <th className="py-3.5 px-4">Officer / User</th>
                <th className="py-3.5 px-4">Designation & Role</th>
                <th className="py-3.5 px-4">Jurisdiction</th>
                <th className="py-3.5 px-4">Granted Permissions</th>
                <th className="py-3.5 px-4">Status</th>
                <th className="py-3.5 px-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800/60">
              {isLoading ? (
                <tr>
                  <td colSpan={6} className="py-8 text-center text-slate-500">
                    Loading authorized personnel directory...
                  </td>
                </tr>
              ) : users.length === 0 ? (
                <tr>
                  <td colSpan={6} className="py-8 text-center text-slate-500">
                    No users registered in directory.
                  </td>
                </tr>
              ) : (
                users.map((u) => {
                  const isSuperAdmin = u.email.toLowerCase() === 'abdulmuheed778@gmail.com';
                  return (
                    <tr key={u.id} className="hover:bg-slate-800/30 transition-colors">
                      <td className="py-3.5 px-4">
                        <div className="font-bold text-white flex items-center gap-2">
                          <span>{u.full_name}</span>
                          {isSuperAdmin && (
                            <span className="px-1.5 py-0.5 rounded bg-emerald-950 border border-emerald-500/40 text-[9px] font-mono text-emerald-400">
                              ROOT ADMIN
                            </span>
                          )}
                        </div>
                        <div className="text-[11px] text-slate-400 font-mono mt-0.5">{u.email}</div>
                      </td>
                      <td className="py-3.5 px-4">
                        <span className="px-2.5 py-1 rounded-full bg-slate-800 border border-slate-700 text-slate-300 font-semibold text-[10px] uppercase tracking-wide">
                          {u.role.replace('_', ' ')}
                        </span>
                      </td>
                      <td className="py-3.5 px-4 font-medium text-slate-300">
                        {u.assigned_district || 'All KP'}
                      </td>
                      <td className="py-3.5 px-4">
                        <div className="flex flex-wrap gap-1 max-w-xs">
                          {u.can_view_overview && <span className="px-1.5 py-0.5 rounded bg-blue-950/60 text-blue-300 border border-blue-800/50 text-[10px]">Overview</span>}
                          {u.can_view_map && <span className="px-1.5 py-0.5 rounded bg-emerald-950/60 text-emerald-300 border border-emerald-800/50 text-[10px]">GIS Map</span>}
                          {u.can_view_inventory && <span className="px-1.5 py-0.5 rounded bg-indigo-950/60 text-indigo-300 border border-indigo-800/50 text-[10px]">Inventory</span>}
                          {u.can_view_surveys && <span className="px-1.5 py-0.5 rounded bg-amber-950/60 text-amber-300 border border-amber-800/50 text-[10px]">Surveys</span>}
                          {u.can_export_pdf_excel && <span className="px-1.5 py-0.5 rounded bg-teal-950/60 text-teal-300 border border-teal-800/50 text-[10px]">Export</span>}
                          {u.can_manage_actions && <span className="px-1.5 py-0.5 rounded bg-purple-950/60 text-purple-300 border border-purple-800/50 text-[10px]">Actions</span>}
                          {u.can_view_audit && <span className="px-1.5 py-0.5 rounded bg-slate-800 text-slate-300 border border-slate-700 text-[10px]">Audit</span>}
                          {u.can_manage_users && <span className="px-1.5 py-0.5 rounded bg-rose-950/60 text-rose-300 border border-rose-800/50 text-[10px]">Admin Access</span>}
                        </div>
                      </td>
                      <td className="py-3.5 px-4">
                        <button
                          disabled={isSuperAdmin}
                          onClick={() => handleToggleStatus(u)}
                          className={`px-2 py-0.5 rounded-full text-[10px] font-bold uppercase tracking-wider border ${
                            u.status === 'active'
                              ? 'bg-emerald-950 text-emerald-400 border-emerald-500/40'
                              : 'bg-rose-950 text-rose-400 border-rose-500/40'
                          } ${isSuperAdmin ? 'opacity-80 cursor-default' : 'hover:opacity-80'}`}
                        >
                          {u.status || 'active'}
                        </button>
                      </td>
                      <td className="py-3.5 px-4 text-right">
                        {!isSuperAdmin && (
                          <button
                            onClick={() => handleDeleteUser(u)}
                            className="p-1.5 rounded-lg text-slate-400 hover:text-rose-400 hover:bg-rose-950/50 transition-colors"
                            title="Revoke Access"
                          >
                            <Trash2 className="w-4 h-4" />
                          </button>
                        )}
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* CREATE USER MODAL */}
      {showCreateModal && (
        <div className="fixed inset-0 z-50 bg-black/80 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-800 rounded-3xl max-w-2xl w-full p-6 space-y-6 shadow-2xl max-h-[90vh] overflow-y-auto">
            
            {/* Modal Header */}
            <div className="flex items-center justify-between border-b border-slate-800 pb-4">
              <div className="flex items-center gap-2.5">
                <div className="w-9 h-9 rounded-xl bg-emerald-600/20 border border-emerald-500/30 flex items-center justify-center text-emerald-400">
                  <UserPlus className="w-5 h-5" />
                </div>
                <div>
                  <h2 className="text-base font-bold text-white">Issue Departmental User Account</h2>
                  <p className="text-[11px] text-slate-400">Creates credentials and configures permission gates for government personnel.</p>
                </div>
              </div>
              <button
                onClick={() => setShowCreateModal(false)}
                className="p-1.5 rounded-xl text-slate-400 hover:text-white hover:bg-slate-800"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form onSubmit={handleCreateUser} className="space-y-5">
              
              {/* Row 1: Name & Email */}
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-slate-300">Officer Full Name *</label>
                  <input
                    type="text"
                    required
                    value={fullName}
                    onChange={(e) => setFullName(e.target.value)}
                    placeholder="e.g. Engr. Ahmad Khan"
                    className="w-full px-3.5 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white text-xs placeholder:text-slate-500 focus:outline-none focus:border-emerald-500"
                  />
                </div>

                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-slate-300">Official Government Email *</label>
                  <input
                    type="email"
                    required
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="officer@kp.gov.pk"
                    className="w-full px-3.5 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white text-xs placeholder:text-slate-500 focus:outline-none focus:border-emerald-500 font-mono"
                  />
                </div>
              </div>

              {/* Row 2: Phone & Password */}
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-slate-300">Department Phone / Mobile</label>
                  <input
                    type="text"
                    value={phone}
                    onChange={(e) => setPhone(e.target.value)}
                    placeholder="+92 300 1234567"
                    className="w-full px-3.5 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white text-xs placeholder:text-slate-500 focus:outline-none focus:border-emerald-500 font-mono"
                  />
                </div>

                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-slate-300">Initial Password (Min 6 chars) *</label>
                  <div className="relative">
                    <input
                      type={showPassword ? 'text' : 'password'}
                      required
                      value={password}
                      onChange={(e) => setPassword(e.target.value)}
                      placeholder="Handover password"
                      className="w-full px-3.5 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white text-xs placeholder:text-slate-500 focus:outline-none focus:border-emerald-500 pr-10"
                    />
                    <button
                      type="button"
                      onClick={() => setShowPassword(!showPassword)}
                      className="absolute right-3 top-2.5 text-slate-400 hover:text-slate-200"
                    >
                      {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                    </button>
                  </div>
                </div>
              </div>

              {/* Row 3: Role & District */}
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-slate-300">Designation / Role Preset</label>
                  <select
                    value={role}
                    onChange={(e) => handleRolePreset(e.target.value as UserRole)}
                    className="w-full px-3.5 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white text-xs focus:outline-none focus:border-emerald-500"
                  >
                    <option value="viewer">Viewer (Read Only Observer)</option>
                    <option value="field_engineer">Field Engineer (Surveys & Map)</option>
                    <option value="deo">District Education Officer (DEO)</option>
                    <option value="director">Director General (Executive)</option>
                    <option value="secretary">Secretary C&W</option>
                    <option value="minister">Minister (Planning / Oversight)</option>
                    <option value="super_admin">Super Administrator (Full System Access)</option>
                  </select>
                </div>

                <div className="space-y-1.5">
                  <label className="text-xs font-semibold text-slate-300">Assigned District Jurisdiction</label>
                  <select
                    value={assignedDistrict}
                    onChange={(e) => setAssignedDistrict(e.target.value)}
                    className="w-full px-3.5 py-2.5 rounded-xl bg-slate-800 border border-slate-700 text-white text-xs focus:outline-none focus:border-emerald-500"
                  >
                    {KP_DISTRICTS.map((d) => (
                      <option key={d} value={d}>{d}</option>
                    ))}
                  </select>
                </div>
              </div>

              {/* Granular Permission Gates (Checkboxes) */}
              <div className="space-y-3 pt-2 border-t border-slate-800">
                <div className="flex items-center justify-between">
                  <label className="text-xs font-bold uppercase tracking-wider text-emerald-400">
                    Granular Access Permissions (Checkboxes):
                  </label>
                  <span className="text-[10px] text-slate-500">Only checked modules will appear in user's sidebar</span>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5 bg-slate-800/50 p-4 rounded-2xl border border-slate-700/60 text-xs">
                  
                  <label className="flex items-center gap-2.5 cursor-pointer text-slate-200 hover:text-white select-none">
                    <input
                      type="checkbox"
                      checked={canViewOverview}
                      onChange={(e) => setCanViewOverview(e.target.checked)}
                      className="w-4 h-4 rounded text-emerald-600 focus:ring-emerald-500 bg-slate-900 border-slate-700"
                    />
                    <span>Executive Overview / KPIs</span>
                  </label>

                  <label className="flex items-center gap-2.5 cursor-pointer text-slate-200 hover:text-white select-none">
                    <input
                      type="checkbox"
                      checked={canViewMap}
                      onChange={(e) => setCanViewMap(e.target.checked)}
                      className="w-4 h-4 rounded text-emerald-600 focus:ring-emerald-500 bg-slate-900 border-slate-700"
                    />
                    <span>Interactive GIS Earthquake Map</span>
                  </label>

                  <label className="flex items-center gap-2.5 cursor-pointer text-slate-200 hover:text-white select-none">
                    <input
                      type="checkbox"
                      checked={canViewInventory}
                      onChange={(e) => setCanViewInventory(e.target.checked)}
                      className="w-4 h-4 rounded text-emerald-600 focus:ring-emerald-500 bg-slate-900 border-slate-700"
                    />
                    <span>Building & School Inventory</span>
                  </label>

                  <label className="flex items-center gap-2.5 cursor-pointer text-slate-200 hover:text-white select-none">
                    <input
                      type="checkbox"
                      checked={canViewSurveys}
                      onChange={(e) => setCanViewSurveys(e.target.checked)}
                      className="w-4 h-4 rounded text-emerald-600 focus:ring-emerald-500 bg-slate-900 border-slate-700"
                    />
                    <span>Seismic Assessments / Survey List</span>
                  </label>

                  <label className="flex items-center gap-2.5 cursor-pointer text-slate-200 hover:text-white select-none">
                    <input
                      type="checkbox"
                      checked={canExportPdfExcel}
                      onChange={(e) => setCanExportPdfExcel(e.target.checked)}
                      className="w-4 h-4 rounded text-emerald-600 focus:ring-emerald-500 bg-slate-900 border-slate-700"
                    />
                    <span>Export Reports (PDF / Excel)</span>
                  </label>

                  <label className="flex items-center gap-2.5 cursor-pointer text-slate-200 hover:text-white select-none">
                    <input
                      type="checkbox"
                      checked={canManageActions}
                      onChange={(e) => setCanManageActions(e.target.checked)}
                      className="w-4 h-4 rounded text-emerald-600 focus:ring-emerald-500 bg-slate-900 border-slate-700"
                    />
                    <span>Remedial Actions / Retrofit Tracker</span>
                  </label>

                  <label className="flex items-center gap-2.5 cursor-pointer text-slate-200 hover:text-white select-none">
                    <input
                      type="checkbox"
                      checked={canViewEngineers}
                      onChange={(e) => setCanViewEngineers(e.target.checked)}
                      className="w-4 h-4 rounded text-emerald-600 focus:ring-emerald-500 bg-slate-900 border-slate-700"
                    />
                    <span>Assessor Roster / Engineers</span>
                  </label>

                  <label className="flex items-center gap-2.5 cursor-pointer text-slate-200 hover:text-white select-none">
                    <input
                      type="checkbox"
                      checked={canViewAudit}
                      onChange={(e) => setCanViewAudit(e.target.checked)}
                      className="w-4 h-4 rounded text-emerald-600 focus:ring-emerald-500 bg-slate-900 border-slate-700"
                    />
                    <span>Security Audit Trail & 2FA Logs</span>
                  </label>

                  <label className="flex items-center gap-2.5 cursor-pointer text-rose-300 hover:text-rose-200 select-none col-span-1 sm:col-span-2 pt-2 border-t border-slate-700/50">
                    <input
                      type="checkbox"
                      checked={canManageUsers}
                      onChange={(e) => setCanManageUsers(e.target.checked)}
                      className="w-4 h-4 rounded text-rose-600 focus:ring-rose-500 bg-slate-900 border-slate-700"
                    />
                    <span className="font-bold">Super Admin: Allow Provisioning & Managing Other Users</span>
                  </label>
                </div>
              </div>

              {/* Submit Buttons */}
              <div className="flex items-center justify-end gap-3 pt-3 border-t border-slate-800">
                <button
                  type="button"
                  onClick={() => setShowCreateModal(false)}
                  className="px-4 py-2.5 rounded-xl border border-slate-700 text-slate-300 hover:bg-slate-800 text-xs font-semibold"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={isSubmitting}
                  className="px-5 py-2.5 rounded-xl bg-gradient-to-r from-emerald-600 to-emerald-700 hover:from-emerald-500 hover:to-emerald-600 text-white text-xs font-bold shadow-lg shadow-emerald-950/60 flex items-center gap-2 disabled:opacity-60"
                >
                  {isSubmitting ? (
                    <span>Registering Account in Supabase...</span>
                  ) : (
                    <>
                      <ShieldCheck className="w-4 h-4" />
                      <span>Issue Account & Lock Permissions</span>
                    </>
                  )}
                </button>
              </div>

            </form>
          </div>
        </div>
      )}

    </div>
  );
};

