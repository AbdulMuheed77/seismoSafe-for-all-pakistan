import React, { useState } from 'react';
import { Building, Survey } from '../lib/types';
import { RiskBadge } from '../components/RiskBadge';
import { Search, Download, Filter, Building2, CheckCircle2, Camera } from 'lucide-react';

interface SchoolRegistryProps {
  schools: Building[];
  surveys: Survey[];
  onSelectSchool: (building: Building) => void;
  onSelectSurvey: (survey: Survey) => void;
}

export const SchoolRegistry: React.FC<SchoolRegistryProps> = ({
  schools,
  surveys,
  onSelectSchool,
  onSelectSurvey
}) => {
  const [search, setSearch] = useState('');
  const [occupancyFilter, setOccupancyFilter] = useState('All');
  const [page, setPage] = useState(1);
  const pageSize = 15;

  const surveyMap = new Map<string, Survey>();
  surveys.forEach(s => {
    if (s.building_name) surveyMap.set(s.building_name, s);
    surveyMap.set(String(s.id), s);
  });

  const filtered = schools.filter(s => {
    if (occupancyFilter !== 'All' && s.occupancy !== occupancyFilter) return false;
    if (search) {
      const q = search.toLowerCase();
      return (
        s.building_name.toLowerCase().includes(q) ||
        (s.building_no && s.building_no.toLowerCase().includes(q)) ||
        (s.locality && s.locality.toLowerCase().includes(q)) ||
        s.district.toLowerCase().includes(q) ||
        s.structural_system.toLowerCase().includes(q)
      );
    }
    return true;
  });

  const totalPages = Math.ceil(filtered.length / pageSize) || 1;
  const paginated = filtered.slice((page - 1) * pageSize, page * pageSize);

  return (
    <div className="space-y-6">
      {/* Header Bar */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-xl font-bold text-slate-900 tracking-tight">Building Inventory & Structural Registry</h1>
          <p className="text-xs text-slate-500 mt-0.5">
            Catalog of inspected residential, commercial, healthcare, and public facilities across Pakistan.
          </p>
        </div>

        <div className="flex items-center gap-2">
          <span className="text-xs font-semibold px-3 py-1.5 bg-emerald-50 text-emerald-700 border border-emerald-200 rounded-lg">
            {filtered.length} Structures Registered
          </span>
        </div>
      </div>

      {/* Filters and Search Bar */}
      <div className="bg-white p-4 rounded-xl border border-slate-200 shadow-sm flex flex-col md:flex-row items-stretch md:items-center justify-between gap-4">
        {/* Search Field */}
        <div className="relative flex-1">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            placeholder="Search building name, number, structural system, or locality..."
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setPage(1);
            }}
            className="w-full pl-9 pr-4 py-2 border border-slate-200 rounded-lg text-xs focus:outline-none focus:ring-2 focus:ring-emerald-500 bg-slate-50/50"
          />
        </div>

        {/* Occupancy Filter */}
        <div className="flex items-center gap-2">
          <Filter className="w-3.5 h-3.5 text-slate-400" />
          <span className="text-xs text-slate-500 font-medium">Occupancy:</span>
          <select
            value={occupancyFilter}
            onChange={(e) => {
              setOccupancyFilter(e.target.value);
              setPage(1);
            }}
            className="border border-slate-200 rounded-lg text-xs py-2 px-3 focus:outline-none focus:ring-2 focus:ring-emerald-500 bg-white"
          >
            <option value="All">All Types</option>
            <option value="Residential">Residential</option>
            <option value="Commercial">Commercial</option>
            <option value="Healthcare">Healthcare</option>
            <option value="Institutional">Institutional</option>
            <option value="Industrial">Industrial</option>
          </select>
        </div>
      </div>

      {/* Table Data */}
      <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse text-xs">
            <thead>
              <tr className="bg-slate-50 border-b border-slate-200 text-slate-600 font-semibold uppercase text-[10px] tracking-wider">
                <th className="py-3 px-4">Building Name & Details</th>
                <th className="py-3 px-4">Occupancy</th>
                <th className="py-3 px-4">Location / District</th>
                <th className="py-3 px-4">Structural System</th>
                <th className="py-3 px-4">Stories / Area</th>
                <th className="py-3 px-4">Seismic Status</th>
                <th className="py-3 px-4 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 text-slate-700">
              {paginated.length > 0 ? (
                paginated.map((bld) => {
                  const survey = surveyMap.get(bld.building_name) || (bld.id ? surveyMap.get(String(bld.id)) : undefined);
                  return (
                    <tr key={bld.id} className="hover:bg-slate-50/80 transition-colors">
                      <td className="py-3 px-4">
                        <div className="font-bold text-slate-900">{bld.building_name}</div>
                        <div className="text-[10px] text-slate-400">
                          No: {bld.building_no || 'N/A'} &bull; Built: {bld.year_built || '1990'}
                        </div>
                      </td>
                      <td className="py-3 px-4">
                        <span className="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-slate-100 text-slate-700 border border-slate-200">
                          {bld.occupancy || 'Building'}
                        </span>
                      </td>
                      <td className="py-3 px-4">
                        <div className="font-medium text-slate-800">{bld.locality || bld.address}</div>
                        <div className="text-[10px] text-slate-400">{bld.district}</div>
                      </td>
                      <td className="py-3 px-4 font-mono text-[11px] text-slate-600">
                        {bld.structural_system}
                      </td>
                      <td className="py-3 px-4">
                        <span className="font-semibold text-slate-800">{bld.number_of_stories || 2} Stories</span>
                        <div className="text-[10px] text-slate-400">{(bld.total_floor_area_sqft || 15000).toLocaleString()} Sq.Ft</div>
                      </td>
                      <td className="py-3 px-4">
                        {survey ? (
                          <div className="flex items-center gap-1.5">
                            <RiskBadge risk={survey.risk_level} size="sm" />
                          </div>
                        ) : (
                          <span className="text-[11px] text-slate-400 italic">Unassessed Baseline</span>
                        )}
                      </td>
                      <td className="py-3 px-4 text-right">
                        {survey ? (
                          <button
                            onClick={() => onSelectSurvey(survey)}
                            className="px-2.5 py-1 bg-emerald-50 hover:bg-emerald-100 text-emerald-700 font-semibold rounded border border-emerald-200 text-[11px] transition-colors"
                          >
                            Inspect Audit &rarr;
                          </button>
                        ) : (
                          <button
                            onClick={() => onSelectSchool(bld)}
                            className="px-2.5 py-1 bg-slate-100 hover:bg-slate-200 text-slate-600 font-medium rounded text-[11px] transition-colors"
                          >
                            View Details
                          </button>
                        )}
                      </td>
                    </tr>
                  );
                })
              ) : (
                <tr>
                  <td colSpan={7} className="py-8 text-center text-slate-400">
                    No buildings matching your filter criteria.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination */}
        <div className="p-3 border-t border-slate-200 bg-slate-50 flex items-center justify-between text-xs text-slate-500">
          <span>
            Page {page} of {totalPages} &bull; Showing {filtered.length} buildings
          </span>
          <div className="flex items-center gap-1">
            <button
              onClick={() => setPage((p) => Math.max(1, p - 1))}
              disabled={page === 1}
              className="px-2.5 py-1 rounded bg-white border border-slate-200 disabled:opacity-40"
            >
              Prev
            </button>
            <button
              onClick={() => setPage((p) => Math.min(totalPages, p + 1))}
              disabled={page === totalPages}
              className="px-2.5 py-1 rounded bg-white border border-slate-200 disabled:opacity-40"
            >
              Next
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
