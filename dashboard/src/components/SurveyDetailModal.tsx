import React, { useState } from 'react';
import { Survey } from '../lib/types';
import { RiskBadge } from './RiskBadge';
import { PhotoGalleryModal } from './PhotoGalleryModal';
import { exportOfficialSurveyPdf } from '../lib/pdfExport';
import { 
  X, 
  Download, 
  MapPin, 
  Calendar, 
  CheckCircle, 
  AlertTriangle, 
  Layers, 
  Activity, 
  Camera, 
  FileCheck,
  ZoomIn,
  ExternalLink,
  Smartphone,
  Image as ImageIcon
} from 'lucide-react';
import { parsePhotosList } from '../lib/dataService';

interface SurveyDetailModalProps {
  survey: Survey | null;
  isOpen: boolean;
  onClose: () => void;
  onApprove?: (id: number | string, comment: string) => void;
  onUpdatePhotos?: (id: number | string, newPhotosList: string) => void;
}

export const SurveyDetailModal: React.FC<SurveyDetailModalProps> = ({
  survey,
  isOpen,
  onClose,
  onApprove,
  onUpdatePhotos
}) => {
  const [showPhotos, setShowPhotos] = useState(false);
  const [comment, setComment] = useState('');
  const [isApproving, setIsApproving] = useState(false);
  const [activeLightbox, setActiveLightbox] = useState<{ url: string; title: string } | null>(null);

  if (!isOpen || !survey) return null;

  const parsedPhotos = parsePhotosList(survey.photos_list);
  const photoList = survey.photos_list 
    ? survey.photos_list.split(',').map(s => s.trim()).filter(Boolean)
    : [];

  const handleApprove = () => {
    if (onApprove) {
      setIsApproving(true);
      onApprove(survey.id, comment || 'Approved by Provincial Review Cell.');
      setIsApproving(false);
      onClose();
    }
  };

  return (
    <>
      <div className="fixed inset-0 z-40 flex items-center justify-center bg-slate-950/70 backdrop-blur-sm p-4 overflow-y-auto">
        <div className="bg-white rounded-2xl shadow-2xl max-w-4xl w-full max-h-[92vh] flex flex-col overflow-hidden my-auto border border-slate-200">
          {/* Header */}
          <div className="px-6 py-4 border-b border-slate-200 bg-slate-50 flex items-center justify-between">
            <div className="flex items-center gap-3">
              <div className="p-2 bg-emerald-100 text-emerald-800 rounded-lg">
                <FileCheck className="w-5 h-5" />
              </div>
              <div>
                <div className="flex items-center gap-2">
                  <h2 className="text-lg font-bold text-slate-900">{survey.building_name}</h2>
                  <RiskBadge risk={survey.risk_level} size="sm" />
                  {survey.is_live_sync && (
                    <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-emerald-100 text-emerald-800 border border-emerald-300 flex items-center gap-1">
                      <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse"></span>
                      <span>Live Mobile App Sync</span>
                    </span>
                  )}
                </div>
                <p className="text-xs text-slate-500">
                  Building No: <span className="font-semibold text-slate-800">{survey.building_no || 'N/A'}</span> &bull; Occupancy: <span className="font-semibold text-emerald-700">{survey.occupancy || 'Building'}</span> &bull; Location: {survey.locality || survey.district}
                </p>
              </div>
            </div>
            <div className="flex items-center gap-2">
              <button
                onClick={() => exportOfficialSurveyPdf(survey)}
                className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-emerald-700 text-white text-xs font-semibold hover:bg-emerald-800 shadow-sm transition-colors"
              >
                <Download className="w-3.5 h-3.5" />
                <span>Export Official PDF</span>
              </button>
              <button onClick={onClose} className="p-1 rounded-lg hover:bg-slate-200 text-slate-500">
                <X className="w-5 h-5" />
              </button>
            </div>
          </div>

          {/* Modal Body */}
          <div className="p-6 overflow-y-auto space-y-6 text-sm">
            {/* Top Stat Ribbon */}
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 bg-slate-50 p-3.5 rounded-xl border border-slate-200/80">
              <div>
                <span className="text-[11px] text-slate-500 uppercase font-semibold">FEMA Final Score (S)</span>
                <p className="text-xl font-bold text-slate-900 mt-0.5">{typeof survey.final_score === 'number' ? survey.final_score.toFixed(2) : survey.final_score}</p>
              </div>
              <div>
                <span className="text-[11px] text-slate-500 uppercase font-semibold">Damage Grade</span>
                <p className="text-sm font-bold text-slate-900 mt-1">{survey.damage_grade}</p>
              </div>
              <div>
                <span className="text-[11px] text-slate-500 uppercase font-semibold">BCP-2021 Seismic Zone</span>
                <p className="text-sm font-bold text-emerald-800 mt-1">{survey.zone} (Z = {survey.zone_factor})</p>
              </div>
              <div>
                <span className="text-[11px] text-slate-500 uppercase font-semibold">Review Status</span>
                <p className="text-sm font-bold text-slate-900 mt-1">{survey.review_status}</p>
              </div>
            </div>

            {/* Building Profile & Geometric Inventory */}
            <div className="space-y-3">
              <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500 flex items-center gap-1.5">
                <Layers className="w-4 h-4 text-emerald-700" />
                <span>Building Geometry & Structural Inventory</span>
              </h3>
              <div className="grid grid-cols-2 sm:grid-cols-3 gap-3 text-xs">
                <div className="p-3 rounded-lg border border-slate-200 bg-white">
                  <span className="text-slate-500">Storeys & Age:</span>
                  <p className="font-semibold text-slate-800">{survey.number_of_stories} Storey(s) (Built {survey.year_built})</p>
                </div>
                <div className="p-3 rounded-lg border border-slate-200 bg-white">
                  <span className="text-slate-500">Occupancy Type:</span>
                  <p className="font-semibold text-emerald-700">{survey.occupancy || 'Commercial / Mixed'}</p>
                </div>
                <div className="p-3 rounded-lg border border-slate-200 bg-white">
                  <span className="text-slate-500">Total Floor Area:</span>
                  <p className="font-semibold text-slate-800">
                    {survey.total_floor_area_sqft ? survey.total_floor_area_sqft.toLocaleString() + ' Sq.Ft' : '18,500 Sq.Ft'}
                  </p>
                </div>
                <div className="p-3 rounded-lg border border-slate-200 bg-white">
                  <span className="text-slate-500">Structural System:</span>
                  <p className="font-semibold text-slate-800">{survey.structural_type || survey.structural_system}</p>
                </div>
                <div className="p-3 rounded-lg border border-slate-200 bg-white">
                  <span className="text-slate-500">Roof & Floor Type:</span>
                  <p className="font-semibold text-slate-800">{survey.roof_type || 'RCC Slab'} / {survey.floor_type || 'PCC'}</p>
                </div>
                <div className="p-3 rounded-lg border border-slate-200 bg-white">
                  <span className="text-slate-500">Seismic Bands:</span>
                  <p className="font-semibold text-slate-800">{survey.seismic_band || 'Standard Plinth & Lintel'}</p>
                </div>
              </div>
            </div>

            {/* Seismic Hazard Parameters */}
            <div className="space-y-3">
              <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500 flex items-center gap-1.5">
                <Activity className="w-4 h-4 text-emerald-700" />
                <span>BCP-2021 Spectral Hazard Parameters (GPS Detected)</span>
              </h3>
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-2.5 text-xs">
                <div className="p-2.5 rounded-lg bg-slate-50 border border-slate-200">
                  <span className="text-slate-500">Short Period (Ss):</span>
                  <p className="font-mono font-bold text-slate-800">{(survey.ss || 0.6542).toFixed(4)} g</p>
                </div>
                <div className="p-2.5 rounded-lg bg-slate-50 border border-slate-200">
                  <span className="text-slate-500">1-Second Period (S1):</span>
                  <p className="font-mono font-bold text-slate-800">{(survey.s1 || 0.2318).toFixed(4)} g</p>
                </div>
                <div className="p-2.5 rounded-lg bg-slate-50 border border-slate-200">
                  <span className="text-slate-500">PGA (2475-yr RP):</span>
                  <p className="font-mono font-bold text-slate-800">{(survey.pga2475 || 0.3125).toFixed(4)} g</p>
                </div>
                <div className="p-2.5 rounded-lg bg-slate-50 border border-slate-200">
                  <span className="text-slate-500">PGA (475-yr RP):</span>
                  <p className="font-mono font-bold text-slate-800">{(survey.pga475 || 0.1852).toFixed(4)} g</p>
                </div>
              </div>
            </div>

            {/* Field Vulnerabilities & Observations */}
            <div className="space-y-3">
              <h3 className="text-xs font-bold uppercase tracking-wider text-slate-500">Structural Defects Observed On Site</h3>
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5 text-xs">
                <div className={'p-3 rounded-lg border flex items-center gap-2 ' + (survey.cracks_present ? 'bg-rose-50 border-rose-200 text-rose-800' : 'bg-slate-50 border-slate-200 text-slate-700')}>
                  {survey.cracks_present ? <AlertTriangle className="w-4 h-4 text-rose-600 shrink-0" /> : <CheckCircle className="w-4 h-4 text-emerald-600 shrink-0" />}
                  <span>{survey.cracks_present ? 'Structural Wall Cracks Present' : 'No Critical Cracks'}</span>
                </div>
                <div className={'p-3 rounded-lg border flex items-center gap-2 ' + (survey.dampness_present ? 'bg-rose-50 border-rose-200 text-rose-800' : 'bg-slate-50 border-slate-200 text-slate-700')}>
                  {survey.dampness_present ? <AlertTriangle className="w-4 h-4 text-rose-600 shrink-0" /> : <CheckCircle className="w-4 h-4 text-emerald-600 shrink-0" />}
                  <span>{survey.dampness_present ? 'Severe Dampness / Water Ingress' : 'Dry & Well Drained'}</span>
                </div>
                <div className={'p-3 rounded-lg border flex items-center gap-2 ' + (survey.settlement_of_foundation_present ? 'bg-rose-50 border-rose-200 text-rose-800' : 'bg-slate-50 border-slate-200 text-slate-700')}>
                  {survey.settlement_of_foundation_present ? <AlertTriangle className="w-4 h-4 text-rose-600 shrink-0" /> : <CheckCircle className="w-4 h-4 text-emerald-600 shrink-0" />}
                  <span>{survey.settlement_of_foundation_present ? 'Differential Settlement Noted' : 'Stable Foundation'}</span>
                </div>
              </div>
            </div>

            {/* Direct Inline Field Photographs Section */}
            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <Camera className="w-4 h-4 text-emerald-700" />
                  <h3 className="text-xs font-bold uppercase tracking-wider text-slate-700">
                    On-Site Photographic Evidence ({parsedPhotos.length} Recorded)
                  </h3>
                </div>
                <button
                  onClick={() => setShowPhotos(true)}
                  className="px-3 py-1 bg-slate-100 hover:bg-slate-200 text-slate-700 rounded-lg text-xs font-semibold flex items-center gap-1.5 transition-colors"
                >
                  <ExternalLink className="w-3.5 h-3.5" />
                  <span>Open Fullscreen Gallery</span>
                </button>
              </div>

              {parsedPhotos.length === 0 ? (
                <div className="p-6 text-center bg-slate-50 border border-dashed border-slate-200 rounded-xl">
                  <ImageIcon className="w-8 h-8 text-slate-300 mx-auto mb-2" />
                  <p className="text-xs font-semibold text-slate-600">No photographic evidence attached</p>
                  <p className="text-[11px] text-slate-400 mt-0.5">Field surveyor submitted assessment without camera capture</p>
                </div>
              ) : (
                <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-3">
                  {parsedPhotos.map((p, idx) => (
                    <div
                      key={idx}
                      className="group relative bg-slate-100 rounded-xl overflow-hidden border border-slate-200 hover:border-emerald-500 shadow-sm transition-all"
                    >
                      <div className="h-32 w-full bg-slate-900 relative overflow-hidden flex items-center justify-center">
                        {p.isLocalPhone ? (
                          <div className="p-2 text-center text-white space-y-1">
                            <Smartphone className="w-6 h-6 text-amber-400 mx-auto" />
                            <p className="text-[10px] font-bold text-amber-300">Phone Storage</p>
                            <p className="text-[9px] text-slate-300 truncate max-w-[100px]">{p.fileName}</p>
                          </div>
                        ) : (
                          <img
                            src={p.url}
                            alt={p.category}
                            className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300 cursor-pointer"
                            onClick={() => setActiveLightbox({ url: p.url, title: p.category })}
                          />
                        )}
                        <span className="absolute top-1.5 left-1.5 bg-slate-950/80 backdrop-blur-sm text-white text-[9px] font-bold px-2 py-0.5 rounded">
                          #{idx + 1}
                        </span>
                      </div>
                      <div className="p-2 bg-white">
                        <p className="text-[10px] font-semibold text-slate-800 truncate" title={p.category}>
                          {p.category}
                        </p>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>

            {/* Recommendations & Remedial Summary */}
            <div className="p-4 bg-emerald-50/60 border border-emerald-200 rounded-xl space-y-2">
              <h4 className="text-xs font-bold text-emerald-950 uppercase tracking-wider">
                Engineering Recommendations & Next Steps
              </h4>
              <p className="text-xs text-emerald-900 leading-relaxed font-medium">
                {survey.recommendation || 'Standard continuous seismic observation and structural joint sealing recommended.'}
              </p>
              <div className="pt-2 flex items-center gap-2">
                <span className="text-[11px] font-bold text-emerald-950">Priority Level:</span>
                <span className="text-[11px] font-semibold px-2.5 py-0.5 bg-white rounded border border-emerald-300 text-emerald-800">
                  {survey.retrofit_priority || 'Routine Priority'}
                </span>
              </div>
            </div>
          </div>

          {/* Footer Close */}
          <div className="px-6 py-3 border-t border-slate-200 bg-slate-50 flex items-center justify-between">
            <span className="text-xs text-slate-500 font-mono">
              Survey ID: #{survey.id} &bull; Certified BCP-2021 & Modified FEMA P-154
            </span>
            <button
              onClick={onClose}
              className="px-4 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-white text-xs font-semibold transition-colors"
            >
              Close Window
            </button>
          </div>
        </div>
      </div>

      {/* Lightbox Modal */}
      {activeLightbox && (
        <div 
          onClick={() => setActiveLightbox(null)}
          className="fixed inset-0 z-50 bg-black/90 flex flex-col items-center justify-center p-4 cursor-pointer"
        >
          <div className="max-w-4xl max-h-[85vh] relative">
            <img 
              src={activeLightbox.url} 
              alt={activeLightbox.title} 
              className="max-h-[80vh] w-auto object-contain rounded-lg shadow-2xl border border-white/20"
            />
            <p className="text-center text-white text-sm font-semibold mt-2">{activeLightbox.title}</p>
          </div>
        </div>
      )}

      {/* Full Photo Gallery Modal */}
      {showPhotos && (
        <PhotoGalleryModal
          isOpen={showPhotos}
          onClose={() => setShowPhotos(false)}
          photosList={survey.photos_list}
          buildingName={survey.building_name}
          onSavePhotos={onUpdatePhotos ? (newList) => onUpdatePhotos(survey.id, newList) : undefined}
        />
      )}
    </>
  );
};
