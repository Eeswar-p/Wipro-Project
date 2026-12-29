import { useEffect, useState } from 'react';
import { courseApi } from '../../api/courseApi';
import { resultApi } from '../../api/resultApi';
import { AlertBanner } from '../../components/AlertBanner';
import { StatCard } from '../../components/StatCard';
import type { DepartmentResponse } from '../../types/course';
import type { DepartmentSummaryResponse } from '../../types/result';
import { parseApiError } from '../../utils/errors';
import { formatGpa } from '../../utils/gpa';

export function AcademicReports() {
  const [departments, setDepartments] = useState<DepartmentResponse[]>([]);
  const [deptId, setDeptId] = useState<string>('');
  const [academicTerm, setAcademicTerm] = useState('');
  const [semester, setSemester] = useState('');
  const [summary, setSummary] = useState<DepartmentSummaryResponse | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    courseApi.listDepartments().then((depts) => {
      setDepartments(depts);
      if (depts.length > 0) setDeptId(String(depts[0].id));
    });
  }, []);

  const handleLoadReport = async () => {
    if (!deptId) return;
    setError(null);
    try {
      const data = await resultApi.getDepartmentSummary(Number(deptId), {
        academicTerm: academicTerm || undefined,
        semester: semester ? Number(semester) : undefined,
      });
      setSummary(data);
    } catch (err) {
      setError(parseApiError(err).message);
    }
  };

  const maxCount = summary
    ? Math.max(1, ...Object.values(summary.gradeDistribution))
    : 1;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Academic Reports</h1>

      {error && <AlertBanner variant="error" message={error} onDismiss={() => setError(null)} />}

      <div className="grid grid-cols-1 gap-3 rounded-xl border border-slate-200 bg-white p-4 sm:grid-cols-4">
        <select value={deptId} onChange={(e) => setDeptId(e.target.value)} className="rounded-lg border border-slate-300 px-3 py-2 text-sm">
          {departments.map((d) => (
            <option key={d.id} value={d.id}>{d.code} — {d.name}</option>
          ))}
        </select>
        <input value={academicTerm} onChange={(e) => setAcademicTerm(e.target.value)} placeholder="Term (optional)" className="rounded-lg border border-slate-300 px-3 py-2 text-sm" />
        <input type="number" value={semester} onChange={(e) => setSemester(e.target.value)} placeholder="Semester (optional)" className="rounded-lg border border-slate-300 px-3 py-2 text-sm" />
        <button type="button" onClick={handleLoadReport} className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700">
          Generate Report
        </button>
      </div>

      {summary && (
        <>
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-4">
            <StatCard label="Students Evaluated" value={summary.studentCount} />
            <StatCard label="Pass Rate" value={`${summary.passPercentage.toFixed(1)}%`} hint={`${summary.passCount} pass / ${summary.failCount} fail`} />
            <StatCard label="Average SGPA" value={formatGpa(summary.averageSgpa)} />
            <StatCard label="Highest SGPA" value={formatGpa(summary.highestSgpa)} />
          </div>

          <div className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
            <h2 className="text-base font-semibold text-slate-900">Grade Distribution</h2>
            <div className="mt-4 space-y-3">
              {Object.entries(summary.gradeDistribution).length === 0 ? (
                <p className="text-sm text-slate-500">No published grades found for this filter.</p>
              ) : (
                Object.entries(summary.gradeDistribution).map(([grade, count]) => (
                  <div key={grade} className="flex items-center gap-3 text-sm">
                    <span className="w-10 font-semibold text-slate-700">{grade}</span>
                    <div className="h-5 flex-1 overflow-hidden rounded-full bg-slate-100">
                      <div
                        className="h-full rounded-full bg-indigo-600"
                        style={{ width: `${(count / maxCount) * 100}%` }}
                      />
                    </div>
                    <span className="w-10 text-right font-medium text-slate-700">{count}</span>
                  </div>
                ))
              )}
            </div>
          </div>
        </>
      )}
    </div>
  );
}
