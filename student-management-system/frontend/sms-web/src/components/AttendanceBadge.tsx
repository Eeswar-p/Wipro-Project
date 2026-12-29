interface AttendanceBadgeProps {
  percentage: number;
  total?: number;
}

export function AttendanceBadge({ percentage, total }: AttendanceBadgeProps) {
  if (total === 0) {
    return (
      <span className="inline-flex items-center rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-medium text-slate-600">
        No Sessions
      </span>
    );
  }

  let badgeClass = 'bg-emerald-100 text-emerald-700';
  let label = 'Safe';
  if (percentage < 65) {
    badgeClass = 'bg-rose-100 text-rose-700';
    label = 'Shortage';
  } else if (percentage < 75) {
    badgeClass = 'bg-amber-100 text-amber-800';
    label = 'Warning';
  }

  return (
    <span className={`inline-flex items-center gap-1.5 rounded-full px-2.5 py-0.5 text-xs font-medium ${badgeClass}`}>
      <span>{percentage.toFixed(1)}%</span>
      <span>• {label}</span>
    </span>
  );
}
