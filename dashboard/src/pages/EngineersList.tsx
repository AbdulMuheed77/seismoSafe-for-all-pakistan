import React, { useState, useEffect } from 'react';
import { Engineer } from '../lib/types';
import { getEngineers } from '../lib/dataService';
import { Users, CheckCircle2, Clock, Phone, Mail, MapPin } from 'lucide-react';

export const EngineersList: React.FC = () => {
  const [engineers, setEngineers] = useState<Engineer[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getEngineers()
      .then(setEngineers)
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="space-y-4">
      <div className="bg-white p-4 rounded-xl border border-slate-200 shadow-sm flex items-center justify-between">
        <div>
          <h2 className="text-base font-bold text-slate-900">Authorized Field Engineers & Surveyors</h2>
          <p className="text-xs text-slate-500">
            Certified Structural Assessors Deployed Across Khyber Pakhtunkhwa Districts ({engineers.length} Active Surveyors)
          </p>
        </div>
      </div>

      {loading ? (
        <div className="p-12 text-center text-slate-400 text-xs bg-white rounded-xl border border-slate-200">
          Loading active surveyors roster...
        </div>
      ) : engineers.length === 0 ? (
        <div className="p-12 text-center bg-white rounded-xl border border-slate-200 space-y-2">
          <Users className="w-10 h-10 text-slate-300 mx-auto" />
          <h3 className="font-bold text-sm text-slate-800">Zero Field Engineers Logged Yet</h3>
          <p className="text-xs text-slate-500 max-w-md mx-auto">
            Authorized surveyors will automatically register and appear in this roster upon submitting their first school assessment via the SeismoSafe Android app.
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          {engineers.map((eng) => (
            <div key={eng.id} className="bg-white p-5 rounded-xl border border-slate-200 shadow-sm hover:shadow-md transition-shadow space-y-3">
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-full bg-emerald-700 text-white font-bold flex items-center justify-center text-sm">
                  {eng.full_name.charAt(0)}
                </div>
                <div>
                  <h3 className="font-bold text-slate-900 text-xs">{eng.full_name}</h3>
                  <span className="text-[10px] bg-emerald-50 text-emerald-700 border border-emerald-200 px-2 py-0.5 rounded-full font-semibold">
                    {eng.status}
                  </span>
                </div>
              </div>

              <div className="text-xs space-y-1.5 text-slate-600 pt-1 border-t border-slate-100">
                <div className="flex items-center gap-1.5">
                  <MapPin className="w-3.5 h-3.5 text-slate-400" />
                  <span>Assigned: <b className="text-slate-800">{eng.assigned_district}</b></span>
                </div>
                <div className="flex items-center gap-1.5">
                  <Mail className="w-3.5 h-3.5 text-slate-400" />
                  <span className="truncate">{eng.email}</span>
                </div>
                <div className="flex items-center gap-1.5">
                  <Phone className="w-3.5 h-3.5 text-slate-400" />
                  <span>{eng.phone}</span>
                </div>
              </div>

              <div className="grid grid-cols-2 gap-2 pt-2 border-t border-slate-100 text-center">
                <div className="bg-emerald-50/70 p-2 rounded-lg border border-emerald-100">
                  <span className="text-[10px] text-slate-500 block">Completed</span>
                  <span className="font-bold text-emerald-800 text-sm">{eng.completed_surveys}</span>
                </div>
                <div className="bg-amber-50/70 p-2 rounded-lg border border-amber-100">
                  <span className="text-[10px] text-slate-500 block">Pending</span>
                  <span className="font-bold text-amber-800 text-sm">{eng.pending_surveys}</span>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
