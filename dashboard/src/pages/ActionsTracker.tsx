import React, { useState, useEffect } from 'react';
import { RemedialAction } from '../lib/types';
import { getRemedialActions } from '../lib/dataService';
import { Plus, Wrench, CheckCircle2, Clock, AlertTriangle } from 'lucide-react';

export const ActionsTracker: React.FC = () => {
  const [actions, setActions] = useState<RemedialAction[]>([]);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [newTitle, setNewTitle] = useState('');
  const [newSchool, setNewSchool] = useState('');
  const [newEmis, setNewEmis] = useState('');
  const [newAuthority, setNewAuthority] = useState('Communication & Works (C&W) Dept');
  const [newPriority, setNewPriority] = useState<'Critical' | 'High' | 'Medium' | 'Low'>('High');

  useEffect(() => {
    getRemedialActions().then(setActions);
  }, []);

  const handleCreate = () => {
    if (!newTitle || !newSchool) return;
    const newAct: RemedialAction = {
      id: 'act-' + Date.now(),
      school_id: 'sch-' + Date.now(),
      school_name: newSchool,
      emis_code: newEmis || '00225',
      district: 'Peshawar',
      title: newTitle,
      description: 'Dispatched structural retrofit order per BCP-2021 engineering recommendations.',
      responsible_authority: newAuthority,
      priority: newPriority,
      status: 'Planned',
      due_date: '2026-12-31',
      created_at: new Date().toISOString().split('T')[0]
    };
    setActions([newAct, ...actions]);
    setIsModalOpen(false);
    setNewTitle('');
    setNewSchool('');
  };

  return (
    <div className="space-y-4">
      <div className="bg-white p-4 rounded-xl border border-slate-200 shadow-sm flex items-center justify-between">
        <div>
          <h2 className="text-base font-bold text-slate-900">Remedial Actions & Retrofit Tracker</h2>
          <p className="text-xs text-slate-500">Government Repair Directives for Seismic-Vulnerable Schools ({actions.length} Directives)</p>
        </div>
        <button
          onClick={() => setIsModalOpen(true)}
          className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-emerald-700 text-white text-xs font-semibold hover:bg-emerald-800 shadow-sm"
        >
          <Plus className="w-4 h-4" />
          <span>New Remedial Action</span>
        </button>
      </div>

      <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
        <table className="w-full text-left text-xs text-slate-600">
          <thead className="bg-slate-50 text-[11px] uppercase tracking-wider text-slate-500 border-b border-slate-200 font-semibold">
            <tr>
              <th className="px-4 py-3">Action Title</th>
              <th className="px-4 py-3">Target School</th>
              <th className="px-4 py-3">Responsible Authority</th>
              <th className="px-4 py-3">Priority</th>
              <th className="px-4 py-3">Target Due Date</th>
              <th className="px-4 py-3">Status</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {actions.length === 0 ? (
              <tr>
                <td colSpan={6} className="px-6 py-12 text-center text-slate-500">
                  <Wrench className="w-8 h-8 text-slate-300 mx-auto mb-2" />
                  <p className="font-semibold text-xs text-slate-700">Zero Active Remedial Directives</p>
                  <p className="text-[11px] text-slate-400 mt-1">
                    Retrofit and repair orders are automatically generated when critical/high-risk school assessments are submitted.
                  </p>
                </td>
              </tr>
            ) : (
              actions.map((act) => (
                <tr key={act.id} className="hover:bg-slate-50/80">
                  <td className="px-4 py-3">
                    <div className="font-semibold text-slate-900">{act.title}</div>
                    <div className="text-[10px] text-slate-500">{act.description}</div>
                  </td>
                  <td className="px-4 py-3">
                    <div className="font-semibold text-slate-800">{act.school_name}</div>
                    <div className="text-[10px] text-slate-400">EMIS: {act.emis_code} ({act.district})</div>
                  </td>
                  <td className="px-4 py-3 font-medium text-slate-700">{act.responsible_authority}</td>
                  <td className="px-4 py-3">
                    <span className={'px-2 py-0.5 rounded-full font-bold text-[10px] ' + 
                      (act.priority === 'Critical' ? 'bg-rose-100 text-rose-800' :
                       act.priority === 'High' ? 'bg-amber-100 text-amber-800' : 'bg-slate-100 text-slate-700')}>
                      {act.priority}
                    </span>
                  </td>
                  <td className="px-4 py-3 text-slate-700 font-mono">{act.due_date}</td>
                  <td className="px-4 py-3">
                    <span className="px-2.5 py-1 rounded bg-slate-100 text-slate-800 font-semibold text-[11px]">
                      {act.status}
                    </span>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {isModalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/70 backdrop-blur-sm p-4">
          <div className="bg-white rounded-xl shadow-2xl max-w-md w-full p-5 border border-slate-200 space-y-4">
            <h3 className="text-sm font-bold text-slate-900">Issue Official Retrofit Directive</h3>
            <div className="space-y-3 text-xs">
              <div>
                <label className="text-slate-600 font-medium">Directive Title:</label>
                <input
                  type="text"
                  value={newTitle}
                  onChange={(e) => setNewTitle(e.target.value)}
                  placeholder="e.g. Jacketing load-bearing walls"
                  className="w-full mt-1 px-3 py-1.5 border border-slate-300 rounded-lg text-xs"
                />
              </div>
              <div>
                <label className="text-slate-600 font-medium">School Name:</label>
                <input
                  type="text"
                  value={newSchool}
                  onChange={(e) => setNewSchool(e.target.value)}
                  placeholder="e.g. GGPS MIAN GUJJAR"
                  className="w-full mt-1 px-3 py-1.5 border border-slate-300 rounded-lg text-xs"
                />
              </div>
              <div>
                <label className="text-slate-600 font-medium">EMIS Code:</label>
                <input
                  type="text"
                  value={newEmis}
                  onChange={(e) => setNewEmis(e.target.value)}
                  placeholder="e.g. 00223"
                  className="w-full mt-1 px-3 py-1.5 border border-slate-300 rounded-lg text-xs"
                />
              </div>
              <div>
                <label className="text-slate-600 font-medium">Priority:</label>
                <select
                  value={newPriority}
                  onChange={(e: any) => setNewPriority(e.target.value)}
                  className="w-full mt-1 px-3 py-1.5 border border-slate-300 rounded-lg text-xs"
                >
                  <option value="Critical">Critical (Immediate Evacuate/Shore)</option>
                  <option value="High">High (Retrofit within 30 days)</option>
                  <option value="Medium">Medium (Routine structural repair)</option>
                </select>
              </div>
            </div>
            <div className="flex justify-end gap-2 pt-2 border-t border-slate-100">
              <button onClick={() => setIsModalOpen(false)} className="px-3 py-1.5 border border-slate-300 rounded-lg text-xs">Cancel</button>
              <button onClick={handleCreate} className="px-3 py-1.5 bg-emerald-700 text-white rounded-lg text-xs font-semibold hover:bg-emerald-800">Dispatch Order</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
