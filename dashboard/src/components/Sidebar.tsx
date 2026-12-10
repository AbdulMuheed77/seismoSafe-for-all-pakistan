import React from 'react';
import { 
  LayoutDashboard, 
  MapPin, 
  Building2, 
  ClipboardCheck, 
  Wrench, 
  Users, 
  History, 
  Settings as SettingsIcon,
  ShieldAlert,
  UserCog
} from 'lucide-react';
import { UserProfile } from '../lib/types';

export type PageId = 
  | 'overview' 
  | 'map' 
  | 'schools' 
  | 'surveys' 
  | 'actions' 
  | 'engineers' 
  | 'audit' 
  | 'users'
  | 'settings';

interface SidebarProps {
  currentPage: PageId;
  onPageChange: (page: PageId) => void;
  pendingCount: number;
  criticalCount: number;
  currentProfile: UserProfile;
}

export const Sidebar: React.FC<SidebarProps> = ({ 
  currentPage, 
  onPageChange, 
  pendingCount, 
  criticalCount,
  currentProfile 
}) => {
  // Dynamic navigation items based on user permissions
  const allNavItems = [
    { 
      id: 'overview', 
      label: 'Executive Overview', 
      icon: LayoutDashboard,
      visible: currentProfile.can_view_overview ?? true
    },
    { 
      id: 'map', 
      label: 'Interactive GIS Map', 
      icon: MapPin,
      visible: currentProfile.can_view_map ?? true
    },
    { 
      id: 'schools', 
      label: 'Building Inventory', 
      icon: Building2, 
      badge: 'Assessed',
      visible: currentProfile.can_view_inventory ?? true
    },
    { 
      id: 'surveys', 
      label: 'Seismic Assessments', 
      icon: ClipboardCheck, 
      alert: pendingCount > 0 ? String(pendingCount) : undefined,
      visible: currentProfile.can_view_surveys ?? true
    },
    { 
      id: 'actions', 
      label: 'Remedial Actions', 
      icon: Wrench, 
      alert: criticalCount > 0 ? String(criticalCount) : undefined, 
      alertColor: 'rose',
      visible: currentProfile.can_manage_actions ?? false
    },
    { 
      id: 'engineers', 
      label: 'Assessor Roster', 
      icon: Users,
      visible: currentProfile.can_view_engineers ?? false
    },
    { 
      id: 'audit', 
      label: 'Audit Trail & 2FA', 
      icon: History,
      visible: currentProfile.can_view_audit ?? false
    },
    { 
      id: 'users', 
      label: 'Personnel & Access', 
      icon: UserCog,
      badge: 'Admin',
      visible: currentProfile.can_manage_users ?? false
    },
    { 
      id: 'settings', 
      label: 'System & Diagnostics', 
      icon: SettingsIcon,
      visible: true
    },
  ];

  const visibleNavItems = allNavItems.filter(item => item.visible);

  return (
    <aside className="w-60 bg-[#172B4D] border-r border-[#243B5A] flex flex-col justify-between shrink-0 select-none">
      <div className="p-4 space-y-1">
        <div className="px-3 py-2 text-[11px] font-bold tracking-wider text-slate-400 uppercase flex items-center justify-between">
          <span>Governance & Monitoring</span>
          {currentProfile.role === 'super_admin' && (
            <span className="text-[9px] bg-emerald-950 text-emerald-400 px-1.5 py-0.5 rounded border border-emerald-500/40">
              SUPER ADMIN
            </span>
          )}
        </div>
        {visibleNavItems.map((item) => {
          const Icon = item.icon;
          const isActive = currentPage === item.id;
          return (
            <button
              key={item.id}
              onClick={() => onPageChange(item.id as PageId)}
              className={
                'w-full flex items-center justify-between px-3 py-2.5 rounded-lg text-xs font-medium transition-all ' +
                (isActive
                  ? 'bg-[#2563EB] text-white font-semibold'
                  : 'text-slate-300 hover:bg-[#243B5A] hover:text-white')
              }
            >
              <div className="flex items-center gap-3">
                <Icon className={'w-4 h-4 ' + (isActive ? 'text-white' : 'text-slate-400')} />
                <span>{item.label}</span>
              </div>
              {item.badge && (
                <span className={`text-[10px] px-2 py-0.5 rounded-full border ${
                  item.badge === 'Admin'
                    ? 'bg-rose-950/70 text-rose-300 border-rose-800/60 font-bold'
                    : 'bg-slate-800 text-slate-300 border-slate-700'
                }`}>
                  {item.badge}
                </span>
              )}
              {item.alert && (
                <span className={'text-[10px] font-bold px-1.5 py-0.5 rounded-full ' + (item.alertColor === 'rose' ? 'bg-rose-500 text-white' : 'bg-amber-500 text-slate-900')}>
                  {item.alert}
                </span>
              )}
            </button>
          );
        })}
      </div>

      {/* Footer Info Box */}
      <div className="p-4 border-t border-[#243B5A] text-xs text-slate-400 space-y-1 bg-[#0F1A2E]">
        <p className="font-semibold text-slate-200">SeismoSafe RVS</p>
        <p className="text-[11px]">Modified FEMA P-154 Screening</p>
        <p className="text-[10px] text-slate-500">v1.0.0 • Global Edition</p>
        <div className="pt-1 flex items-center justify-between">
          <span className="text-[10px] text-[#618BFF] font-mono font-medium">● Local Mode</span>
          <span className="text-[10px] text-slate-500 font-mono">{currentProfile.assigned_district || 'All Regions'}</span>
        </div>
      </div>
    </aside>
  );
};
