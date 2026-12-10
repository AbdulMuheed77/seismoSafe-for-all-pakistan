import React from 'react';
import { UserProfile, UserRole } from '../lib/types';
import { DEMO_PROFILES } from '../lib/dataService';
import { Shield, Smartphone, AlertCircle, RefreshCw } from 'lucide-react';

interface NavbarProps {
  currentProfile: UserProfile;
  onProfileChange: (profile: UserProfile) => void;
  cloudStatus: { ok: boolean; message: string; latencyMs: number };
  onSimulateMobileSync: () => void;
  isSimulating: boolean;
  onLogout?: () => void;
}

export const Navbar: React.FC<NavbarProps> = ({
  currentProfile,
  onProfileChange,
  cloudStatus,
  onSimulateMobileSync,
  isSimulating,
  onLogout
}) => {
  return (
    <header className="bg-white text-[#172033] border-b border-[#E2E8F0] sticky top-0 z-30">
      <div className="px-6 py-3 flex items-center justify-between">
        {/* Left Branding */}
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-[#2563EB] flex items-center justify-center">
            <Shield className="w-5 h-5 text-white" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <span className="font-bold text-base tracking-tight text-[#172B4D]">SeismoSafe</span>
              <span className="text-[10px] bg-[#DBE1FF] text-[#00174B] px-2 py-0.5 rounded-full font-semibold uppercase tracking-wider">
                Global Portal
              </span>
            </div>
            <p className="text-xs text-[#64748B]">Seismic Risk Assessment & Structural Screening Platform</p>
          </div>
        </div>

        {/* Right Section: Cloud Sync + Authenticated Officer Info + Logout */}
        <div className="flex items-center gap-3">
          {/* Cloud Connection Badge */}
          <div className="hidden sm:flex items-center gap-2 px-3 py-1.5 rounded-lg bg-[#F1F5F9] border border-[#E2E8F0] text-xs">
            {cloudStatus.ok ? (
              <>
                <span className="w-2 h-2 rounded-full bg-[#16A34A]" />
                <span className="text-[#16A34A] font-semibold">Connected</span>
                <span className="text-[#64748B] font-mono">({cloudStatus.latencyMs}ms)</span>
              </>
            ) : (
              <>
                <span className="w-2.5 h-2.5 rounded-full bg-amber-400" />
                <span className="text-amber-300 font-medium">Local Fallback</span>
              </>
            )}
          </div>

          {/* User Profile Badge */}
          <div className="flex items-center gap-2.5 px-3 py-1.5 rounded-xl bg-slate-800/80 border border-slate-700">
            <div className="w-7 h-7 rounded-lg bg-emerald-600/30 border border-emerald-500/40 text-emerald-400 font-bold flex items-center justify-center text-xs">
              {currentProfile.full_name?.charAt(0) || 'A'}
            </div>
            <div className="flex flex-col text-left">
              <span className="text-xs font-bold text-white leading-tight truncate max-w-[150px]">
                {currentProfile.full_name}
              </span>
              <span className="text-[10px] text-emerald-400 font-semibold uppercase tracking-wider">
                {currentProfile.role?.replace('_', ' ')}
              </span>
            </div>
          </div>

          {/* Logout Button */}
          <button
            onClick={() => {
              localStorage.removeItem('seismosafe_auth_session');
              window.location.reload();
            }}
            className="px-3 py-1.5 rounded-lg bg-rose-950/60 hover:bg-rose-900/80 text-rose-300 border border-rose-500/40 text-xs font-semibold transition-colors flex items-center gap-1.5"
            title="Sign out of current session"
          >
            <span>Logout</span>
          </button>
        </div>
      </div>
    </header>
  );
};
