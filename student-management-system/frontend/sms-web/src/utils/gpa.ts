export function formatGpa(value?: number | null): string {
  if (value === undefined || value === null || Number.isNaN(value)) {
    return '0.00';
  }
  return value.toFixed(2);
}

export function getGradeBadgeClass(grade?: string | null): string {
  switch (grade) {
    case 'O':
    case 'A+':
      return 'bg-emerald-100 text-emerald-800';
    case 'A':
    case 'B+':
      return 'bg-indigo-100 text-indigo-800';
    case 'B':
    case 'C':
      return 'bg-amber-100 text-amber-800';
    case 'F':
      return 'bg-rose-100 text-rose-800';
    default:
      return 'bg-slate-100 text-slate-700';
  }
}
