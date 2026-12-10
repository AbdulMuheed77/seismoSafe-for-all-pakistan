import React, { useState, useEffect } from 'react';
import { AuditLog } from '../lib/types';
import { getAuditLogs } from '../lib/dataService';
import { ShieldCheck, Clock, User, FileText, ShieldAlert } from 'lucide-react';

export const AuditLogs: React.FC = () => {
  const [logs, setLogs] = useState<AuditLog[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getAuditLogs()
      .then(setLogs)
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="space-y-4">
      <div className="bg-white p-4 rounded-xl border border-slate-200 shadow-sm">
        <h2 className="text-base font-bold text-slate-900">System Audit Trail & Governance Log</h2>
        <p className="text-xs text-slate-500">
          Immutable Record of Survey Submissions, Review Approvals, and Administrative Actions ({logs.length} Logged Entries)
        </p>
      </div>

      <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
        <table className="w-full text-left text-xs text-slate-600">
          <thead className="bg-slate-50 text-[11px] uppercase tracking-wider text-slate-500 border-b border-slate-200 font-semibold">
            <tr>
              <th className="px-4 py-3">Timestamp</th>
              <th className="px-4 py-3">Actor / Email</th>
              <th className="px-4 py-3">Action Performed</th>
              <th className="px-4 py-3">Target Entity</th>
              <th className="px-4 py-3">Audit Details</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {loading ? (
              <tr>
                <td colSpan={5} className="px-6 py-10 text-center text-slate-400">
                  Loading audit logs...
                </td>
              </tr>
            ) : logs.length === 0 ? (
              <tr>
                <td colSpan={5} className="px-6 py-12 text-center text-slate-500">
                  <ShieldCheck className="w-8 h-8 text-slate-300 mx-auto mb-2" />
                  <p className="font-semibold text-xs text-slate-700">Zero Audit Events Recorded</p>
                  <p className="text-[11px] text-slate-400 mt-1">
                    All survey submissions and administrative approvals will generate an immutable audit log here.
                  </p>
                </td>
              </tr>
            ) : (
              logs.map((log) => (
                <tr key={log.id} className="hover:bg-slate-50/80">
                  <td className="px-4 py-3 font-mono text-slate-500 text-[11px]">{log.created_at}</td>
                  <td className="px-4 py-3 font-semibold text-slate-800">{log.actor_email}</td>
                  <td className="px-4 py-3">
                    <span className="px-2 py-0.5 rounded font-mono text-[10px] bg-slate-100 border border-slate-200 text-slate-800 font-bold">
                      {log.action}
                    </span>
                  </td>
                  <td className="px-4 py-3 font-medium text-slate-700">{log.entity_type} #{log.entity_id}</td>
                  <td className="px-4 py-3 text-slate-600">{log.details}</td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};
