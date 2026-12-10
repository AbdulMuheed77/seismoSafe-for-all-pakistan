import React, { useEffect, useRef, useState } from 'react';
import { School, Survey } from '../lib/types';
import L from 'leaflet';
import { Layers, Search, MapPin, Eye, ExternalLink, RotateCcw, Shield, Radio, Sparkles, Camera } from 'lucide-react';

interface GisMapProps {
  schools: School[];
  surveys: Survey[];
  onSelectSurvey: (survey: Survey) => void;
  onSelectSchool: (school: School) => void;
}

export const GisMap: React.FC<GisMapProps> = ({
  schools,
  surveys,
  onSelectSurvey,
  onSelectSchool
}) => {
  const mapContainerRef = useRef<HTMLDivElement>(null);
  const mapInstanceRef = useRef<L.Map | null>(null);
  const markersLayerRef = useRef<L.LayerGroup | null>(null);

  const [selectedDistrict, setSelectedDistrict] = useState<string>('All');
  const [selectedRisk, setSelectedRisk] = useState<string>('All');
  const [searchQuery, setSearchQuery] = useState<string>('');
  const [mapStyle, setMapStyle] = useState<'osm' | 'carto' | 'satellite'>('osm');

  // Robust Map of building_name and ID to Survey
  const surveyMap = new Map<string, Survey>();
  surveys.forEach(s => {
    if (s.building_name) surveyMap.set(s.building_name, s);
    surveyMap.set(String(s.id), s);
  });

  // Extract unique districts
  const districts = ['All', ...Array.from(new Set(schools.map(s => s.district))).filter(Boolean).sort()];

  // Filter buildings
  const filteredSchools = schools.filter(s => {
    if (!s.latitude || !s.longitude) return false;
    if (selectedDistrict !== 'All' && s.district !== selectedDistrict) return false;
    const survey = surveyMap.get(s.building_name) || (s.id ? surveyMap.get(String(s.id)) : undefined);
    const risk = survey ? survey.risk_level : 'Unassessed';
    if (selectedRisk !== 'All') {
      if (selectedRisk === 'Unassessed' && survey) return false;
      if (selectedRisk !== 'Unassessed' && (!survey || !risk?.includes(selectedRisk))) return false;
    }
    if (searchQuery) {
      const q = searchQuery.toLowerCase();
      return (
        s.building_name.toLowerCase().includes(q) ||
        (s.locality && s.locality.toLowerCase().includes(q)) ||
        s.district.toLowerCase().includes(q)
      );
    }
    return true;
  });

  // Initialize Map
  useEffect(() => {
    if (!mapContainerRef.current) return;

    if (!mapInstanceRef.current) {
      const map = L.map(mapContainerRef.current, {
        center: [33.7294, 72.8258], // Centered over Northern Pakistan (Peshawar - Islamabad corridor)
        zoom: 7,
        maxZoom: 20,
        zoomControl: true
      });

      L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
        maxZoom: 19
      }).addTo(map);

      const markersLayer = L.layerGroup().addTo(map);
      markersLayerRef.current = markersLayer;
      mapInstanceRef.current = map;
    }

    return () => {
      if (mapInstanceRef.current) {
        mapInstanceRef.current.remove();
        mapInstanceRef.current = null;
      }
    };
  }, []);

  // Update Markers
  useEffect(() => {
    const map = mapInstanceRef.current;
    const markersLayer = markersLayerRef.current;
    if (!map || !markersLayer) return;

    markersLayer.clearLayers();

    filteredSchools.forEach(bld => {
      const survey = surveyMap.get(bld.building_name) || (bld.id ? surveyMap.get(String(bld.id)) : undefined);
      let color = '#64748b'; // Unassessed Slate
      let riskLabel = 'Status: Unassessed Baseline';
      let isPulsing = false;

      if (survey) {
        const r = survey.risk_level || '';
        if (r.includes('Critical') || r.includes('High')) {
          color = '#e11d48'; // Vivid Red
          riskLabel = 'CRITICAL / HIGH SEISMIC RISK';
          isPulsing = true;
        } else if (r.includes('Moderate')) {
          color = '#f59e0b'; // Vivid Amber
          riskLabel = 'MODERATE SEISMIC RISK';
        } else if (r.includes('Safe') || r.includes('Low')) {
          color = '#059669'; // Emerald Green
          riskLabel = 'SAFE / LOW VULNERABILITY';
        }
      }

      const pulseHtml = isPulsing 
        ? `<div style="position: absolute; top: -6px; left: -6px; width: 44px; height: 44px; border-radius: 50%; background: rgba(225, 29, 72, 0.4); animation: mapPulse 1.8s infinite ease-out; pointer-events: none;"></div>`
        : '';

      const svgIconHtml = `
        <div style="position: relative; width: 32px; height: 32px; cursor: pointer;">
          ${pulseHtml}
          <svg viewBox="0 0 24 24" width="32" height="32" style="filter: drop-shadow(0 3px 6px rgba(0,0,0,0.45));">
            <path fill="${color}" stroke="#ffffff" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"
              d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7z"/>
            <circle cx="12" cy="9" r="3.2" fill="#ffffff" />
          </svg>
        </div>
      `;

      const customIcon = L.divIcon({
        className: 'custom-building-pin',
        html: svgIconHtml,
        iconSize: [32, 32],
        iconAnchor: [16, 32],
        popupAnchor: [0, -32]
      });

      const marker = L.marker([bld.latitude, bld.longitude], { icon: customIcon });

      const finalScoreFormatted = survey && typeof survey.final_score === 'number' 
        ? survey.final_score.toFixed(2) 
        : (survey?.final_score ?? 'N/A');

      const popupContent = `
        <div style="font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; padding: 4px; min-width: 260px; max-width: 320px;">
          <div style="margin-bottom: 6px;">
            <span style="font-size: 10px; font-weight: 800; text-transform: uppercase; letter-spacing: 0.5px; padding: 3px 8px; border-radius: 9999px; background: ${color}20; color: ${color}; border: 1px solid ${color}40; display: inline-block;">
              ${riskLabel}
            </span>
          </div>
          <b style="color: #0f172a; font-size: 14px; display: block; margin-bottom: 2px;">${bld.building_name}</b>
          <div style="font-size: 11px; color: #64748b; margin-bottom: 8px;">
            ${bld.locality || bld.address} &bull; ${bld.district} (${bld.occupancy || 'Building'})
          </div>

          <div style="background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 8px; margin-bottom: 10px; font-size: 11px; line-height: 1.5; color: #334155;">
            <div>Typology: <b>${bld.structural_system}</b></div>
            <div>Floors: <b>${bld.number_of_stories || 2} Stories</b> &bull; Area: <b>${(bld.total_floor_area_sqft || 15000).toLocaleString()} Sq.Ft</b></div>
            <div>FEMA P-154 Score: <b style="color: ${color}; font-size: 13px;">${finalScoreFormatted}</b></div>
          </div>

          ${survey ? `
            <button id="inspect-btn-${survey.id}" style="width: 100%; background: #059669; color: white; border: none; padding: 8px 12px; border-radius: 8px; font-weight: 700; font-size: 11px; cursor: pointer; box-shadow: 0 2px 4px rgba(5,150,105,0.3);">
              Inspect 360° Structural Audit & Photos &rarr;
            </button>
          ` : `
            <button id="view-btn-${bld.id}" style="width: 100%; background: #0f172a; color: white; border: none; padding: 7px 12px; border-radius: 8px; font-weight: 600; font-size: 11px; cursor: pointer;">
              View Baseline Profile &rarr;
            </button>
          `}
        </div>
      `;

      marker.bindPopup(popupContent, { maxWidth: 340 });

      marker.on('popupopen', () => {
        if (survey) {
          const btn = document.getElementById('inspect-btn-' + survey.id);
          if (btn) btn.onclick = () => onSelectSurvey(survey);
        } else {
          const btn = document.getElementById('view-btn-' + bld.id);
          if (btn) btn.onclick = () => onSelectSchool(bld);
        }
      });

      markersLayer.addLayer(marker);
    });
  }, [filteredSchools]);

  return (
    <div className="space-y-4">
      {/* Controls Bar */}
      <div className="bg-white p-4 rounded-xl border border-slate-200 shadow-sm flex flex-col md:flex-row items-stretch md:items-center justify-between gap-4">
        {/* Search */}
        <div className="relative flex-1">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            placeholder="Search building name, locality, or district..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="w-full pl-9 pr-4 py-2 border border-slate-200 rounded-lg text-xs focus:outline-none focus:ring-2 focus:ring-emerald-500 bg-slate-50/50"
          />
        </div>

        {/* District Filter */}
        <div className="flex items-center gap-2">
          <span className="text-xs text-slate-500 font-medium">District:</span>
          <select
            value={selectedDistrict}
            onChange={(e) => setSelectedDistrict(e.target.value)}
            className="border border-slate-200 rounded-lg text-xs py-2 px-3 focus:outline-none focus:ring-2 focus:ring-emerald-500 bg-white"
          >
            {districts.map(d => (
              <option key={d} value={d}>{d}</option>
            ))}
          </select>
        </div>

        {/* Risk Filter */}
        <div className="flex items-center gap-2">
          <span className="text-xs text-slate-500 font-medium">Seismic Risk:</span>
          <select
            value={selectedRisk}
            onChange={(e) => setSelectedRisk(e.target.value)}
            className="border border-slate-200 rounded-lg text-xs py-2 px-3 focus:outline-none focus:ring-2 focus:ring-emerald-500 bg-white"
          >
            <option value="All">All Risk Ratings</option>
            <option value="Critical">Critical (Immediate Hazard)</option>
            <option value="High">High Risk (Priority 1)</option>
            <option value="Moderate">Moderate Risk</option>
            <option value="Safe">Safe / Certified</option>
          </select>
        </div>
      </div>

      {/* Map Container */}
      <div className="relative h-[600px] rounded-2xl overflow-hidden border border-slate-200 shadow-md">
        <div ref={mapContainerRef} className="w-full h-full z-10" />

        {/* Map Legend Overlay */}
        <div className="absolute bottom-5 left-5 z-20 bg-slate-900/90 backdrop-blur-md text-white border border-slate-700/80 p-3 rounded-xl shadow-xl text-xs space-y-1.5 pointer-events-auto">
          <div className="text-[10px] font-bold text-slate-400 uppercase tracking-wider mb-1">
            Seismic Risk Pin Legend
          </div>
          <div className="flex items-center gap-2">
            <span className="w-3 h-3 rounded-full bg-rose-600 border border-white"></span>
            <span>🔴 Red Pin: Critical / High Collapse Risk</span>
          </div>
          <div className="flex items-center gap-2">
            <span className="w-3 h-3 rounded-full bg-amber-500 border border-white"></span>
            <span>🟡 Yellow Pin: Moderate Seismic Vulnerability</span>
          </div>
          <div className="flex items-center gap-2">
            <span className="w-3 h-3 rounded-full bg-emerald-500 border border-white"></span>
            <span>🟢 Green Pin: Safe & Robust (BCP-2021 Compliant)</span>
          </div>
        </div>
      </div>
    </div>
  );
};
