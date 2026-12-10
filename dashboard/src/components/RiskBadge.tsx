import React from 'react';
import { RiskLevel } from '../lib/types';

interface RiskBadgeProps {
  level?: RiskLevel | string;
  risk?: RiskLevel | string;
  size?: 'sm' | 'md' | 'lg';
}

export const RiskBadge: React.FC<RiskBadgeProps> = ({ level, risk, size = 'md' }) => {
  const currentRisk = (risk || level || 'Unassessed') as string;
  let colorClasses = 'bg-slate-100 text-slate-700 border-slate-300';
  let dotColor = 'bg-slate-400';

  if (currentRisk.includes('High') || currentRisk.includes('Critical')) {
    colorClasses = 'bg-rose-50 text-rose-700 border-rose-200';
    dotColor = 'bg-rose-500';
  } else if (currentRisk.includes('Moderate')) {
    colorClasses = 'bg-amber-50 text-amber-700 border-amber-200';
    dotColor = 'bg-amber-500';
  } else if (currentRisk.includes('Safe') || currentRisk.includes('Low')) {
    colorClasses = 'bg-emerald-50 text-emerald-700 border-emerald-200';
    dotColor = 'bg-emerald-500';
  }

  const sizeClasses = {
    sm: 'text-xs px-2 py-0.5 gap-1',
    md: 'text-xs px-2.5 py-1 gap-1.5 font-medium',
    lg: 'text-sm px-3.5 py-1.5 gap-2 font-semibold'
  }[size];

  return (
    <span className={'inline-flex items-center rounded-full border shadow-sm ' + sizeClasses + ' ' + colorClasses}>
      <span className={'w-2 h-2 rounded-full animate-pulse ' + dotColor} />
      {currentRisk}
    </span>
  );
};
