import React, { useState } from 'react';
import Papa from 'papaparse';
import { Upload, X, CheckCircle, AlertTriangle, Download, FileSpreadsheet } from 'lucide-react';

interface ExcelImportModalProps {
  isOpen: boolean;
  onClose: () => void;
  onImportSuccess: (count: number) => void;
}

export const ExcelImportModal: React.FC<ExcelImportModalProps> = ({ isOpen, onClose, onImportSuccess }) => {
  const [file, setFile] = useState<File | null>(null);
  const [previewData, setPreviewData] = useState<any[]>([]);
  const [errors, setErrors] = useState<string[]>([]);
  const [isProcessing, setIsProcessing] = useState(false);
  const [importSummary, setImportSummary] = useState<{ total: number; valid: number; duplicates: number } | null>(null);

  if (!isOpen) return null;

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const selectedFile = e.target.files?.[0];
    if (!selectedFile) return;

    setFile(selectedFile);
    setErrors([]);
    setImportSummary(null);

    Papa.parse(selectedFile, {
      header: true,
      skipEmptyLines: true,
      complete: (results) => {
        const rows = results.data as any[];
        const detectedErrors: string[] = [];
        const emisSet = new Set<string>();
        let validCount = 0;
        let dupCount = 0;

        rows.forEach((row, idx) => {
          const emis = row.EMIS_Code || row.emis_code || row.EMIS;
          if (!emis) {
            detectedErrors.push('Row ' + (idx + 1) + ': Missing EMIS Code');
          } else if (emisSet.has(emis)) {
            dupCount++;
            detectedErrors.push('Row ' + (idx + 1) + ': Duplicate EMIS Code ' + emis);
          } else {
            emisSet.add(emis);
            validCount++;
          }
        });

        setPreviewData(rows.slice(0, 5));
        setErrors(detectedErrors);
        setImportSummary({
          total: rows.length,
          valid: validCount,
          duplicates: dupCount
        });
      },
      error: (err) => {
        setErrors(['CSV parse error: ' + err.message]);
      }
    });
  };

  const handleCommitImport = () => {
    setIsProcessing(true);
    setTimeout(() => {
      setIsProcessing(false);
      onImportSuccess(importSummary?.valid || 0);
      onClose();
    }, 800);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/70 backdrop-blur-sm p-4">
      <div className="bg-white rounded-2xl shadow-2xl max-w-2xl w-full max-h-[90vh] flex flex-col overflow-hidden border border-slate-200">
        <div className="p-4 border-b border-slate-200 flex items-center justify-between bg-slate-50">
          <div className="flex items-center gap-2">
            <FileSpreadsheet className="w-5 h-5 text-emerald-700" />
            <h3 className="font-bold text-slate-900 text-sm">Import Government Schools Registry (Excel / CSV)</h3>
          </div>
          <button onClick={onClose} className="p-1 rounded-lg hover:bg-slate-200 text-slate-500">
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="p-6 space-y-4 overflow-y-auto text-xs">
          {/* File Upload Box */}
          <div className="border-2 border-dashed border-slate-300 rounded-xl p-6 text-center hover:border-emerald-500 transition-colors bg-slate-50/50">
            <Upload className="w-8 h-8 text-slate-400 mx-auto mb-2" />
            <p className="font-semibold text-slate-700 text-xs">Click to browse or drop school registry file (.csv)</p>
            <p className="text-[11px] text-slate-500 mt-1">Accepts standard KP EMIS School Master Data exports</p>
            <input
              type="file"
              accept=".csv"
              onChange={handleFileChange}
              className="mt-3 block w-full text-xs text-slate-500 file:mr-4 file:py-1.5 file:px-3 file:rounded-lg file:border-0 file:text-xs file:font-semibold file:bg-emerald-50 file:text-emerald-700 hover:file:bg-emerald-100 cursor-pointer"
            />
          </div>

          {/* Download Official Template Link */}
          <div className="flex items-center justify-between bg-emerald-50/60 p-3 rounded-lg border border-emerald-100">
            <span className="text-emerald-800 font-medium">Need the official KP Education Department template format?</span>
            <a
              href="/kp_schools_import_template.csv"
              download="kp_schools_import_template.csv"
              className="inline-flex items-center gap-1 text-emerald-700 font-bold hover:underline"
            >
              <Download className="w-3.5 h-3.5" />
              <span>Download Template</span>
            </a>
          </div>

          {/* Summary / Preview */}
          {importSummary && (
            <div className="space-y-3">
              <div className="grid grid-cols-3 gap-2 bg-slate-50 p-3 rounded-lg border border-slate-200">
                <div>
                  <span className="text-slate-500">Total Rows:</span>
                  <p className="font-bold text-slate-800 text-sm">{importSummary.total}</p>
                </div>
                <div>
                  <span className="text-emerald-600">Valid Records:</span>
                  <p className="font-bold text-emerald-700 text-sm">{importSummary.valid}</p>
                </div>
                <div>
                  <span className="text-rose-600">Duplicates/Errors:</span>
                  <p className="font-bold text-rose-700 text-sm">{importSummary.duplicates}</p>
                </div>
              </div>

              {errors.length > 0 && (
                <div className="bg-rose-50 border border-rose-200 rounded-lg p-3 text-rose-800 space-y-1">
                  <p className="font-semibold flex items-center gap-1">
                    <AlertTriangle className="w-3.5 h-3.5 text-rose-600" />
                    <span>Validation Warnings ({errors.length}):</span>
                  </p>
                  <ul className="list-disc pl-4 space-y-0.5 text-[11px] max-h-24 overflow-y-auto">
                    {errors.map((err, i) => (
                      <li key={i}>{err}</li>
                    ))}
                  </ul>
                </div>
              )}
            </div>
          )}
        </div>

        <div className="p-4 border-t border-slate-200 bg-slate-50 flex items-center justify-end gap-2">
          <button onClick={onClose} className="px-3.5 py-1.5 rounded-lg border border-slate-300 text-slate-700 text-xs font-medium hover:bg-slate-100">
            Cancel
          </button>
          <button
            onClick={handleCommitImport}
            disabled={!importSummary || importSummary.valid === 0 || isProcessing}
            className="px-4 py-1.5 rounded-lg bg-emerald-700 text-white text-xs font-semibold hover:bg-emerald-800 disabled:opacity-50"
          >
            {isProcessing ? 'Importing Schools...' : 'Commit ' + (importSummary?.valid || 0) + ' Schools'}
          </button>
        </div>
      </div>
    </div>
  );
};
