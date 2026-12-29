import { useEffect, useState } from 'react';
import { Printer } from 'lucide-react';
import { resultApi } from '../../api/resultApi';
import { AlertBanner } from '../../components/AlertBanner';
import { StatCard } from '../../components/StatCard';
import type { ExamResultResponse, TranscriptResponse } from '../../types/result';
import { parseApiError } from '../../utils/errors';
import { formatGpa, getGradeBadgeClass } from '../../utils/gpa';

export function StudentResults() {
  const [tab, setTab] = useState<'semester' | 'transcript'>('semester');
  const [semester, setSemester] = useState(1);
  const [semResults, setSemResults] = useState<ExamResultResponse[]>([]);
  const [transcript, setTranscript] = useState<TranscriptResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    Promise.all([resultApi.getMySemester(semester), resultApi.getMyTranscript()])
      .then(([sem, trans]) => {
        setSemResults(sem);
        setTranscript(trans);
      })
      .catch((err) => setError(parseApiError(err).message))
      .finally(() => setLoading(false));
  }, [semester]);

  const currentSummary = transcript?.semesters.find((s) => s.semester === semester);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-900">Results &amp; Transcript</h1>
        <div className="flex items-center gap-3 print:hidden">
          <div className="inline-flex rounded-lg border border-slate-200 bg-white p-1">
            <button
              type="button"
              onClick={() => setTab('semester')}
              className={`rounded-md px-3 py-1.5 text-sm font-medium ${tab === 'semester' ? 'bg-indigo-600 text-white' : 'text-slate-600'}`}
            >
              By Semester
            </button>
            <button
              type="button"
              onClick={() => setTab('transcript')}
              className={`rounded-md px-3 py-1.5 text-sm font-medium ${tab === 'transcript' ? 'bg-indigo-600 text-white' : 'text-slate-600'}`}
            >
              Full Transcript
            </button>
          </div>
          <button
            type="button"
            onClick={() => window.print()}
            className="inline-flex items-center gap-1.5 rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
          >
            <Printer className="h-4 w-4" /> Print
          </button>
        </div>
      </div>

      {error && <AlertBanner variant="error" message={error} onDismiss={() => setError(null)} />}

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <StatCard label="Cumulative CGPA" value={formatGpa(transcript?.cgpa)} />
        <StatCard label={`Semester ${semester} SGPA`} value={formatGpa(currentSummary?.sgpa)} />
        <StatCard label="Published Courses" value={transcript?.results.length ?? 0} />
      </div>

      {tab === 'semester' && (
        <div className="space-y-4">
          <div className="flex items-center gap-3 print:hidden">
            <label className="text-sm font-medium text-slate-700">Semester:</label>
            <select
              value={semester}
              onChange={(e) => setSemester(Number(e.target.value))}
              className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-sm"
            >
              {Array.from({ length: 10 }, (_, i) => i + 1).map((s) => (
                <option key={s} value={s}>
                  Semester {s}
                </option>
              ))}
            </select>
          </div>

          <ResultsTable rows={semResults} loading={loading} />
        </div>
      )}

      {tab === 'transcript' && <ResultsTable rows={transcript?.results ?? []} loading={loading} />}
    </div>
  );
}

function ResultsTable({ rows, loading }: { rows: ExamResultResponse[]; loading: boolean }) {
  return (
    <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-sm">
      <table className="min-w-full divide-y divide-slate-200 text-sm">
        <thead className="bg-slate-50">
          <tr>
            <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Course</th>
            <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Sem</th>
            <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Credits</th>
            <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Internal</th>
            <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">External</th>
            <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Total</th>
            <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Grade</th>
            <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Points</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-slate-100">
          {loading ? (
            <tr>
              <td colSpan={8} className="px-4 py-6 text-center text-slate-500">
                Loading results...
              </td>
            </tr>
          ) : rows.length === 0 ? (
            <tr>
              <td colSpan={8} className="px-4 py-6 text-center text-slate-500">
                No published results found.
              </td>
            </tr>
          ) : (
            rows.map((r) => (
              <tr key={r.id}>
                <td className="px-4 py-3 font-medium text-slate-900">
                  {r.courseCode} — {r.courseTitle}
                </td>
                <td className="px-4 py-3">{r.semester}</td>
                <td className="px-4 py-3">{r.credits}</td>
                <td className="px-4 py-3">{r.internalMarks ?? '—'}</td>
                <td className="px-4 py-3">{r.externalMarks ?? '—'}</td>
                <td className="px-4 py-3 font-medium">{r.totalMarks ?? '—'}</td>
                <td className="px-4 py-3">
                  <span className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${getGradeBadgeClass(r.grade)}`}>
                    {r.grade ?? '—'}
                  </span>
                </td>
                <td className="px-4 py-3">{r.gradePoint ?? '—'}</td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}
