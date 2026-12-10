import React from 'react';
import { LucideIcon } from 'lucide-react';

interface KpiCardProps {
  title: string;
  value: string | number;
  subtitle?: string;
  icon: LucideIcon;
  badge?: string;
  badgeColor?: 'emerald' | 'amber' | 'rose' | 'blue' | 'slate';
  trend?: string;
}

export const KpiCard: React.FC<KpiCardProps> = ({
  title,
  value,
  subtitle,
  icon: Icon,
  badge,
  badgeColor = 'slate',
  trend
}) => {
  const badgeStyles = {
    emerald: 'bg-emerald-50 text-emerald-700 border-emerald-200',
    amber: 'bg-amber-50 text-amber-700 border-amber-200',
    rose: 'bg-rose-50 text-rose-700 border-rose-200',
    blue: 'bg-blue-50 text-blue-700 border-blue-200',
    slate: 'bg-slate-100 text-slate-700 border-slate-200'
  }[badgeColor];

  return (
    <div className="bg-white border border-slate-200/80 rounded-xl p-5 shadow-sm hover:shadow-md transition-shadow">
      <div className="flex items-center justify-between">
        <span className="text-xs font-semibold tracking-wider uppercase text-slate-500">{title}</span>
        <div className="p-2 rounded-lg bg-slate-50 border border-slate-100 text-slate-700">
          <Icon className="w-5 h-5 text-emerald-700" />
        </div>
      </div>
      <div className="mt-3 flex items-baseline gap-2">
        <span className="text-3xl font-bold tracking-tight text-slate-900">{value}</span>
        {badge && (
          <span className={'text-xs font-medium px-2 py-0.5 rounded-full border ' + badgeStyles}>
            {badge}
          </span>
        )}
      </div>
      {(subtitle || trend) && (
        <p className="mt-1 text-xs text-slate-500 flex items-center justify-between">
          <span>{subtitle}</span>
          {trend && <span className="text-emerald-600 font-medium">{trend}</span>}
        </p>
      )}
    </div>
  );
};
