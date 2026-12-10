import React, { useState } from 'react';
import { Survey } from '../lib/types';
import { RiskBadge } from '../components/RiskBadge';
import { exportOfficialSurveyPdf } from '../lib/pdfExport';
import { Search, Download, CheckCircle2, Clock, AlertTriangle, Camera, Image as ImageIcon } from 'lucide-react';
import { parsePhotosList } from '../lib/dataService';

interface SurveyListProps {
  surveys: Survey[];
  onSelectSurvey: (survey: Survey) => void;
}

export const SurveyList: React.FC<SurveyListProps> = ({ surveys, onSelectSurvey }) => {
  const [filterStatus, setFilterStatus] = useState<string>('All');
  const [filterRisk, setFilterRisk] = useState<string>('All');
  const [search, setSearch] = useState<string>('');

  const [filterSource, setFilterSource] = useState<'All' | 'live'>('All');

  const filtered = surveys.filter(s => {
    if (filterSource === 'live' && !s.is_live_sync) return false;
    if (filterStatus !== 'All' && s.review_status !== filterStatus) return false;
    if (filterRisk !== 'All' && !s.risk_level.includes(filterRisk)) return false;
    if (search) {
      const q = search.toLowerCase();
      return (
        s.building_name.toLowerCase().includes(q) ||
        (s.building_no && s.building_no.toLowerCase().includes(q)) ||
        (s.locality && s.locality.toLowerCase().includes(q)) ||
        (s.district && s.district.toLowerCase().includes(q)) ||
        (s.emis_code && s.emis_code.toLowerCase().includes(q)) ||
        (s.surveyor_name && s.surveyor_name.toLowerCase().includes(q))
      );
    }
    return true;
  });

  return (
    <div className="space-y-4">
      <div className="bg-white p-4 rounded-xl border border-slate-200 shadow-sm flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <h2 className="text-base font-bold text-slate-900">Seismic Assessment Reports</h2>
          <p className="text-xs text-slate-500">Formal RVS (FEMA P-154) Audits Submitted by Field Engineers ({filtered.length} Submissions)</p>
        </div>

        {/* Source Toggle */}
        <div className="flex items-center gap-1.5 bg-slate-100 p-1 rounded-lg border border-slate-200 text-xs self-start sm:self-auto">
          <button
            onClick={() => setFilterSource('All')}
            className={`px-3 py-1 rounded-md font-semibold transition-all ${
              filterSource === 'All' ? 'bg-white text-slate-900 shadow-sm' : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            All Submissions ({surveys.length})
          </button>
          <button
            onClick={() => setFilterSource('live')}
            className={`px-3 py-1 rounded-md font-semibold flex items-center gap-1.5 transition-all ${
              filterSource === 'live' ? 'bg-emerald-600 text-white shadow-sm' : 'text-emerald-700 hover:text-emerald-800'
            }`}
          >
            <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse"></span>
            <span>Live Mobile App Only ({surveys.filter(s => s.is_live_sync).length})</span>
          </button>
        </div>
      </div>

      <div className="bg-white p-3.5 rounded-xl border border-slate-200 shadow-sm flex flex-wrap items-center justify-between gap-3 text-xs">
        <div className="flex flex-wrap items-center gap-3">
          <div className="relative w-64">
            <Search className="w-3.5 h-3.5 absolute left-3 top-2.5 text-slate-400" />
            <input
              type="text"
              placeholder="Search school, EMIS, engineer..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="w-full pl-9 pr-3 py-1.5 rounded-lg border border-slate-300 text-xs focus:outline-none focus:ring-1 focus:ring-emerald-500"
            />
          </div>

          <div className="flex items-center gap-1.5">
            <span className="text-slate-500 font-medium">Review Status:</span>
            <select
              value={filterStatus}
              onChange={(e) => setFilterStatus(e.target.value)}
              className="rounded-lg border border-slate-300 px-2.5 py-1.5 text-xs text-slate-700 focus:outline-none focus:ring-1 focus:ring-emerald-500"
            >
              <option value="All">All Reviews</option>
              <option value="Approved">Approved</option>
              <option value="Needs Review">Needs Review</option>
              <option value="Pending">Pending</option>
            </select>
          </div>

          <div className="flex items-center gap-1.5">
            <span className="text-slate-500 font-medium">Risk:</span>
            <select
              value={filterRisk}
              onChange={(e) => setFilterRisk(e.target.value)}
              className="rounded-lg border border-slate-300 px-2.5 py-1.5 text-xs text-slate-700 focus:outline-none focus:ring-1 focus:ring-emerald-500"
            >
              <option value="All">All Risks</option>
              <option value="High">High Risk</option>
              <option value="Moderate">Moderate Risk</option>
              <option value="Safe">Low Risk / Safe</option>
            </select>
          </div>
        </div>
      </div>

      <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
        <table className="w-full text-left text-xs text-slate-600">
          <thead className="bg-slate-50 text-[11px] uppercase tracking-wider text-slate-500 border-b border-slate-200 font-semibold">
            <tr>
              <th className="px-4 py-3">Audit ID / Date</th>
              <th className="px-4 py-3">School Name</th>
              <th className="px-4 py-3">Evidence Photos</th>
              <th className="px-4 py-3">FEMA Score (S)</th>
              <th className="px-4 py-3">Seismic Zone</th>
              <th className="px-4 py-3">Risk Level</th>
              <th className="px-4 py-3">Field Surveyor</th>
              <th className="px-4 py-3">Review Decision</th>
              <th className="px-4 py-3 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {filtered.length === 0 ? (
              <tr>
                <td colSpan={9} className="px-6 py-12 text-center text-slate-500">
                  <Camera className="w-8 h-8 text-slate-300 mx-auto mb-2" />
                  <p className="font-semibold text-xs text-slate-700">No Assessment Reports Found</p>
                  <p className="text-[11px] text-slate-400 mt-1">
                    {surveys.length === 0 
                      ? 'Zero surveys currently in database. Submit an assessment from any mobile phone to view reports here live.' 
                      : 'No surveys match the current search or filter criteria.'}
                  </p>
                </td>
              </tr>
            ) : (
              filtered.map((s) => {
                const photos = parsePhotosList(s.photos_list);
                return (
                  <tr key={s.id} className="hover:bg-slate-50/80 transition-colors">
                    <td className="px-4 py-3 font-mono font-bold text-slate-900">
                      #{String(s.id).length > 8 ? String(s.id).slice(0, 8) + '...' : s.id}<br/>
                      <span className="text-[10px] text-slate-400 font-normal">{s.created_at.split('T')[0].split(' ')[0]}</span>
                    </td>
                    <td className="px-4 py-3">
                      <div className="font-semibold text-slate-800">{s.building_name}</div>
                      <div className="text-[10px] text-slate-400">EMIS: {s.emis_code} ({s.district})</div>
                      {s.is_live_sync && (
                        <span className="inline-flex items-center gap-1 text-[10px] font-bold px-2 py-0.5 rounded-full bg-emerald-100 text-emerald-800 border border-emerald-300 mt-1">
                          <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse"></span>
                          <span>Live Mobile Sync</span>
                        </span>
                      )}
                    </td>
                    <td className="px-4 py-3">
                      {photos.length === 0 ? (
                        <span className="text-slate-400 text-[10px]">No photos</span>
                      ) : (
                        <div 
                          className="flex items-center gap-1 cursor-pointer" 
                          onClick={() => onSelectSurvey(s)}
                          title="Click to inspect all photographs"
                        >
                          {photos.slice(0, 3).map((p, idx) => (
                            <div key={idx} className="relative group">
                              {p.isLocalPhone ? (
                                <div className="w-7 h-7 rounded-md bg-amber-100 text-amber-800 flex items-center justify-center text-[9px] font-bold border border-amber-300">
                                  <Camera className="w-3 h-3" />
                                </div>
                              ) : (
                                <img
                                  src={p.url}
                                  alt=""
                                  className="w-7 h-7 rounded-md object-cover border border-slate-200 hover:scale-125 transition-transform shadow-xs"
                                />
                              )}
                            </div>
                          ))}
                          {photos.length > 3 && (
                            <span className="text-[9px] font-bold text-slate-600 bg-slate-100 px-1 py-0.5 rounded border border-slate-200">
                              +{photos.length - 3}
                            </span>
                          )}
                        </div>
                      )}
                    </td>
                    <td className="px-4 py-3 font-mono font-bold text-slate-800">
                      {typeof s.final_score === 'number' ? s.final_score.toFixed(2) : s.final_score}
                      <span className="text-[10px] text-slate-400 block font-normal">{s.damage_grade}</span>
                    </td>
                    <td className="px-4 py-3 text-slate-700 font-medium">
                      {s.zone} (Z={s.zone_factor})
                    </td>
                    <td className="px-4 py-3">
                      <RiskBadge level={s.risk_level} size="sm" />
                    </td>
                    <td className="px-4 py-3 text-slate-700">
                      {s.surveyor_name || 'Engr. Abdul Muheed'}
                    </td>
                    <td className="px-4 py-3">
                      <span className={'inline-flex items-center gap-1 text-[11px] font-semibold px-2 py-0.5 rounded-full border ' + 
                        (s.review_status === 'Approved' ? 'bg-emerald-50 text-emerald-700 border-emerald-200' : 
                         s.review_status === 'Needs Review' ? 'bg-rose-50 text-rose-700 border-rose-200' : 
                         'bg-amber-50 text-amber-700 border-amber-200')}>
                        {s.review_status}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-right space-x-1">
                      <button
                        onClick={() => onSelectSurvey(s)}
                        className="px-2.5 py-1 bg-slate-100 hover:bg-slate-200 text-slate-700 rounded font-semibold text-xs"
                      >
                        Inspect
                      </button>
                      <button
                        onClick={() => exportOfficialSurveyPdf(s)}
                        className="px-2.5 py-1 bg-emerald-50 hover:bg-emerald-100 text-emerald-700 border border-emerald-200 rounded font-semibold text-xs inline-flex items-center gap-1"
                      >
                        <Download className="w-3 h-3" />
                        <span>PDF</span>
                      </button>
                    </td>
                  </tr>
                );
              })
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};
