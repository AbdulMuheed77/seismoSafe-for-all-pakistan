import jsPDF from 'jspdf';
import autoTable from 'jspdf-autotable';
import { Survey } from './types';

export function exportOfficialSurveyPdf(survey: Survey): void {
  const doc = new jsPDF({
    orientation: 'portrait',
    unit: 'mm',
    format: 'a4'
  });

  const pageWidth = doc.internal.pageSize.getWidth();

  // 1. Header Banner
  doc.setFillColor(15, 23, 42); // Deep Slate (#0f172a)
  doc.rect(0, 0, pageWidth, 26, 'F');

  doc.setTextColor(255, 255, 255);
  doc.setFontSize(14);
  doc.setFont('helvetica', 'bold');
  doc.text('NATIONAL DISASTER MANAGEMENT & STRUCTURAL RESILIENCE', pageWidth / 2, 9, { align: 'center' });

  doc.setFontSize(9.5);
  doc.setFont('helvetica', 'normal');
  doc.text('Seismic Risk Evaluation Cell — Building Code of Pakistan (BCP-2021)', pageWidth / 2, 16, { align: 'center' });

  doc.setFontSize(8.5);
  doc.setTextColor(52, 211, 153); // Emerald-400
  doc.setFont('helvetica', 'bold');
  doc.text('SEISMOSAFE PAKISTAN: STRUCTURAL SEISMIC VULNERABILITY AUDIT REPORT', pageWidth / 2, 22, { align: 'center' });

  // 2. Document Meta Bar
  doc.setFillColor(241, 245, 249);
  doc.rect(14, 30, pageWidth - 28, 12, 'F');
  doc.setTextColor(30, 41, 59);
  doc.setFontSize(8.5);
  doc.setFont('helvetica', 'bold');
  doc.text('REPORT ID: SS-PK-' + survey.id, 18, 37);
  doc.text('BUILDING NO: ' + (survey.building_no || 'B-101'), 85, 37);
  doc.text('AUDIT DATE: ' + (survey.created_at ? survey.created_at.split(' ')[0] : '2026-10-28'), 145, 37);

  // 3. Building Details Table
  autoTable(doc, {
    startY: 46,
    head: [['Structure Profile & Architectural Characteristics', 'Engineering Attributes']],
    body: [
      ['Official Structure Name', survey.building_name],
      ['Building Identifier / Number', survey.building_no || 'N/A'],
      ['Occupancy Classification', survey.occupancy || 'Commercial / Mixed'],
      ['District & Locality', survey.district + ' (' + (survey.locality || 'Metropolitan') + ')'],
      ['Geographic Coordinates (GPS)', 'Lat: ' + (survey.latitude || 34.00).toFixed(6) + ', Lon: ' + (survey.longitude || 71.50).toFixed(6)],
      ['Storeys & Total Floor Area', (survey.number_of_stories || 2) + ' Storey(s) / ' + ((survey.total_floor_area_sqft || 18500).toLocaleString()) + ' Sq.Ft'],
      ['Structural Lateral System', survey.structural_type || survey.structural_system],
      ['Foundation & Roof Assembly', (survey.foundation_type || 'Raft / Strip') + ' / ' + (survey.roof_type || 'RCC Slab')],
      ['Assessing Engineer', (survey.surveyor_name || 'Engr. Abdul Muheed') + ' (' + (survey.surveyor_email || 'abdulmuheed778@gmail.com') + ')']
    ],
    theme: 'grid',
    headStyles: { fillColor: [30, 41, 59], textColor: [255, 255, 255], fontStyle: 'bold', fontSize: 9 },
    bodyStyles: { fontSize: 8.5, textColor: [30, 41, 59] },
    columnStyles: { 0: { cellWidth: 70, fontStyle: 'bold' } },
    margin: { left: 14, right: 14 }
  });

  // 4. Seismic Hazard & FEMA P-154 Results Table
  const lastY1 = (doc as any).lastAutoTable.finalY + 6;

  autoTable(doc, {
    startY: lastY1,
    head: [['Seismic Parameter & FEMA P-154 Scoring', 'Computed Value & Risk Grade']],
    body: [
      ['Seismic Hazard Zone (BCP-2021)', survey.zone + ' (Zone Factor Z = ' + (survey.zone_factor || 0.20) + ')'],
      ['Short-Period Spectral Acceleration (Ss)', (survey.ss || 0.6542).toFixed(4) + ' g (2475-yr Return Period)'],
      ['1-Second Spectral Acceleration (S1)', (survey.s1 || 0.2318).toFixed(4) + ' g (2475-yr Return Period)'],
      ['Peak Ground Acceleration (PGA 475 / 2475)', (survey.pga475 || 0.1852).toFixed(4) + ' g / ' + (survey.pga2475 || 0.3125).toFixed(4) + ' g'],
      ['FEMA P-154 Basic Score (S_basic)', (survey.basic_score || 1.2).toFixed(2)],
      ['FEMA P-154 Final Score (S_final)', (typeof survey.final_score === 'number' ? survey.final_score.toFixed(2) : survey.final_score)],
      ['Predicted Damage Grade (EMS-98)', survey.damage_grade || 'Grade 3 - Moderate to Heavy'],
      ['Vulnerability Assessment Level', survey.risk_level],
      ['Retrofit Action Priority', survey.retrofit_priority || 'Urgent Priority 1']
    ],
    theme: 'grid',
    headStyles: { fillColor: [5, 150, 105], textColor: [255, 255, 255], fontStyle: 'bold', fontSize: 9 },
    bodyStyles: { fontSize: 8.5, textColor: [30, 41, 59] },
    columnStyles: { 0: { cellWidth: 70, fontStyle: 'bold' } },
    margin: { left: 14, right: 14 }
  });

  // 5. Observed Defects & Engineering Remediation
  const lastY2 = (doc as any).lastAutoTable.finalY + 6;

  autoTable(doc, {
    startY: lastY2,
    head: [['Structural Defects Observed', 'Status']],
    body: [
      ['Load-Bearing Masonry / Column Cracks', survey.cracks_present ? 'CRITICAL - Shear / Deflection Cracks Present' : 'None Detected'],
      ['Foundation Differential Settlement', survey.settlement_of_foundation_present ? 'DEFECT - Active Foundation Settlement Noted' : 'Stable Bed'],
      ['Moisture Ingress & Wall Dampness', survey.dampness_present ? 'HIGH - Moisture Ingress / Seepage Observed' : 'Dry & Sealed'],
      ['Collapse Warning Signs', survey.collapse_signs_present ? 'YES - Evacuation or Immediate Shoring Advised' : 'No Signs of Collapse'],
      ['Field Engineering Notes', survey.notes || 'Routine structural monitoring recommended.']
    ],
    theme: 'grid',
    headStyles: { fillColor: [71, 85, 105], textColor: [255, 255, 255], fontStyle: 'bold', fontSize: 9 },
    bodyStyles: { fontSize: 8.5, textColor: [30, 41, 59] },
    columnStyles: { 0: { cellWidth: 70, fontStyle: 'bold' } },
    margin: { left: 14, right: 14 }
  });

  // 6. Remedial Directive Box
  const lastY3 = (doc as any).lastAutoTable.finalY + 6;
  doc.setFillColor(254, 242, 242);
  doc.setDrawColor(248, 113, 113);
  doc.rect(14, lastY3, pageWidth - 28, 22, 'FD');

  doc.setFontSize(8.5);
  doc.setFont('helvetica', 'bold');
  doc.setTextColor(153, 27, 27);
  doc.text('OFFICIAL STRUCTURAL DIRECTIVE & RETROFIT MANDATE:', 18, lastY3 + 6);

  doc.setFont('helvetica', 'normal');
  doc.setTextColor(69, 10, 10);
  doc.setFontSize(8);
  const directiveText = survey.recommendation || 'Building requires detailed non-destructive structural investigation and seismic retrofitting.';
  doc.text(doc.splitTextToSize(directiveText, pageWidth - 36), 18, lastY3 + 12);

  // 7. Signature Footer
  const footerY = 275;
  doc.setDrawColor(203, 213, 225);
  doc.line(14, footerY, 70, footerY);
  doc.line(pageWidth - 70, footerY, pageWidth - 14, footerY);

  doc.setFontSize(8);
  doc.setTextColor(100, 116, 139);
  doc.setFont('helvetica', 'bold');
  doc.text('FIELD INSPECTING ENGINEER', 14, footerY + 4);
  doc.text('Dr. Naveed Alam, PE', pageWidth - 70, footerY + 4);

  doc.setFont('helvetica', 'normal');
  doc.text('Seismic Vulnerability Monitoring Cell', 14, footerY + 8);
  doc.text('Chief Structural Reviewer (PE / NESPAK)', pageWidth - 70, footerY + 8);

  // Save the PDF file
  const filename = `SeismoSafe_Audit_${(survey.building_name || 'Building').replace(/[^a-zA-Z0-9]/g, '_')}_${survey.id}.pdf`;
  doc.save(filename);
}
