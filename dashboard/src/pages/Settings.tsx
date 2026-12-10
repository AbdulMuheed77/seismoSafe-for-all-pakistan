import React, { useState } from 'react';
import { checkSupabaseHealth } from '../lib/supabase';
import { Settings as SettingsIcon, CheckCircle2, AlertCircle, RefreshCw, Database, Shield } from 'lucide-react';

interface SettingsProps {
  cloudStatus: { ok: boolean; message: string; latencyMs: number };
}

export const Settings: React.FC<SettingsProps> = ({ cloudStatus: initialStatus }) => {
  const [status, setStatus] = useState(initialStatus);
  const [isChecking, setIsChecking] = useState(false);

  const handleTestConnection = async () => {
    setIsChecking(true);
    const res = await checkSupabaseHealth();
    setStatus(res);
    setIsChecking(false);
  };

  return (
    <div className="space-y-6 max-w-4xl">
      <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm">
        <h2 className="text-base font-bold text-slate-900">System Diagnostics & Cloud Connection</h2>
        <p className="text-xs text-slate-500">Verify backend database connectivity, latency, and platform configurations</p>
      </div>

      {/* Cloud Health Card */}
      <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm space-y-4">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="p-2.5 bg-slate-100 rounded-xl text-slate-700">
              <Database className="w-5 h-5 text-emerald-700" />
            </div>
            <div>
              <h3 className="font-bold text-slate-900 text-xs">Supabase Cloud Database (PostgreSQL)</h3>
              <p className="text-xs text-slate-500">https://vinwtfrqxvtoofhbjlcq.supabase.co</p>
            </div>
          </div>
          <button
            onClick={handleTestConnection}
            disabled={isChecking}
            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-slate-300 text-xs font-semibold hover:bg-slate-50"
          >
            <RefreshCw className={'w-3.5 h-3.5 ' + (isChecking ? 'animate-spin' : '')} />
            <span>Test Connection</span>
          </button>
        </div>

        <div className="grid grid-cols-3 gap-3 p-3 bg-slate-50 rounded-lg text-xs">
          <div>
            <span className="text-slate-500">Endpoint Status:</span>
            <div className="flex items-center gap-1.5 mt-0.5 font-bold text-emerald-700">
              <span className="w-2 h-2 rounded-full bg-emerald-500" />
              <span>{status.message}</span>
            </div>
          </div>
          <div>
            <span className="text-slate-500">Round-Trip Latency:</span>
            <p className="font-mono font-bold text-slate-800 mt-0.5">{status.latencyMs} ms</p>
          </div>
          <div>
            <span className="text-slate-500">Offline Fallback:</span>
            <p className="font-bold text-slate-800 mt-0.5">Active (IndexedDB / LocalCache)</p>
          </div>
        </div>
      </div>

      {/* Role Matrix */}
      <div className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm space-y-3">
        <h3 className="font-bold text-slate-900 text-xs flex items-center gap-2">
          <Shield className="w-4 h-4 text-emerald-700" />
          <span>Role-Based Access Control (RBAC) Governance Matrix</span>
        </h3>
        <table className="w-full text-left text-xs text-slate-600">
          <thead className="bg-slate-50 text-[10px] uppercase font-semibold text-slate-500 border-b">
            <tr>
              <th className="py-2 px-3">Role</th>
              <th className="py-2 px-3">Scope</th>
              <th className="py-2 px-3">View Analytics</th>
              <th className="py-2 px-3">Approve Surveys</th>
              <th className="py-2 px-3">Submit Survey</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            <tr>
              <td className="py-2 px-3 font-bold text-slate-800">Minister / Secretary</td>
              <td className="py-2 px-3 text-slate-500">Province-Wide (All KP)</td>
              <td className="py-2 px-3 text-emerald-600">Yes (Full)</td>
              <td className="py-2 px-3 text-slate-400">Read-Only</td>
              <td className="py-2 px-3 text-slate-400">No</td>
            </tr>
            <tr>
              <td className="py-2 px-3 font-bold text-slate-800">DEO (District Officer)</td>
              <td className="py-2 px-3 text-slate-500">Assigned District</td>
              <td className="py-2 px-3 text-emerald-600">Yes (District)</td>
              <td className="py-2 px-3 text-emerald-600">Yes (District)</td>
              <td className="py-2 px-3 text-slate-400">No</td>
            </tr>
            <tr>
              <td className="py-2 px-3 font-bold text-slate-800">Chief Reviewer (PE)</td>
              <td className="py-2 px-3 text-slate-500">Provincial Cell</td>
              <td className="py-2 px-3 text-emerald-600">Yes</td>
              <td className="py-2 px-3 text-emerald-600">Yes (Formal Seal)</td>
              <td className="py-2 px-3 text-slate-400">No</td>
            </tr>
            <tr>
              <td className="py-2 px-3 font-bold text-slate-800">Field Engineer</td>
              <td className="py-2 px-3 text-slate-500">Field Assignments</td>
              <td className="py-2 px-3 text-slate-400">Assigned Only</td>
              <td className="py-2 px-3 text-slate-400">No</td>
              <td className="py-2 px-3 text-emerald-600">Yes (Mobile App)</td>
            </tr>
          </tbody>
        </table>
      </div>

      {/* Clean Slate / Reset to ZERO Card */}
      <div className="bg-white p-5 rounded-xl border border-rose-200 shadow-sm space-y-4">
        <div className="flex items-center gap-3">
          <div className="p-2.5 bg-rose-50 text-rose-700 rounded-xl border border-rose-200">
            <RefreshCw className="w-5 h-5" />
          </div>
          <div>
            <h3 className="font-bold text-slate-900 text-xs">Reset All Data to ZERO (0) — Clean Slate Mode</h3>
            <p className="text-xs text-slate-500">Wipe all test submissions and local caches to start fresh from absolute zero</p>
          </div>
        </div>

        <div className="p-3.5 bg-slate-50 rounded-lg text-xs space-y-2 border border-slate-200">
          <p className="text-slate-700 font-semibold">Supabase Cloud Complete Reset Query:</p>
          <pre className="p-2.5 bg-slate-900 text-emerald-400 rounded-md font-mono text-[11px] overflow-x-auto select-all">
TRUNCATE TABLE public.surveys CASCADE;
DELETE FROM storage.objects WHERE bucket_id = 'survey-photos';
          </pre>
          <p className="text-[11px] text-slate-500">
            Run this in <b>Supabase Dashboard &rarr; SQL Editor</b> to purge all 8 old test submissions and cloud images.
          </p>
        </div>

        <button
          onClick={async () => {
            if (window.confirm('Are you sure you want to wipe local browser cache and reset portal to ZERO?')) {
              localStorage.clear();
              window.location.reload();
            }
          }}
          className="px-4 py-2 bg-rose-600 hover:bg-rose-700 text-white rounded-lg text-xs font-bold transition-colors shadow-sm flex items-center gap-2"
        >
          <RefreshCw className="w-3.5 h-3.5" />
          <span>Purge Local Cache & Refresh (Reset to 0)</span>
        </button>
      </div>
    </div>
  );
};
