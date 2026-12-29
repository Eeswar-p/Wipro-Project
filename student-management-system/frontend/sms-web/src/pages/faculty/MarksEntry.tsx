import { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { courseApi } from '../../api/courseApi';
import { facultyApi } from '../../api/facultyApi';
import { resultApi } from '../../api/resultApi';
import { AlertBanner } from '../../components/AlertBanner';
import type { EnrollmentResponse } from '../../types/course';
import type { FacultyAssignmentResponse } from '../../types/faculty';
import type { ExamResultResponse } from '../../types/result';
import { parseApiError } from '../../utils/errors';

export function MarksEntry() {
  const [searchParams] = useSearchParams();
  const [courses, setCourses] = useState<FacultyAssignmentResponse[]>([]);
  const [offeringId, setOfferingId] = useState<number | ''>(
    searchParams.get('offeringId') ? Number(searchParams.get('offeringId')) : '',
  );
  const [mode, setMode] = useState<'internal' | 'external'>('internal');
  const [roster, setRoster] = useState<EnrollmentResponse[]>([]);
  const [resultsByStudent, setResultsByStudent] = useState<Record<number, ExamResultResponse>>({});
  const [marksInput, setMarksInput] = useState<Record<number, string>>({});
  const [banner, setBanner] = useState<{ variant: 'success' | 'error'; message: string } | null>(null);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    facultyApi.getMyCourses().then((data) => {
      setCourses(data);
      if (!offeringId && data.length > 0) {
        setOfferingId(data[0].offeringId);
      }
    });
  }, [offeringId]);

  const loadOfferingMarks = useCallback(async (oid: number) => {
    try {
      const [enrollments, existingResults] = await Promise.all([
        courseApi.getOfferingEnrollments(oid),
        resultApi.getOfferingResults(oid).catch(() => []),
      ]);
      const active = enrollments.filter((e) => e.status === 'ENROLLED');
      setRoster(active);
      const map: Record<number, ExamResultResponse> = {};
      existingResults.forEach((r) => {
        map[r.studentId] = r;
      });
      setResultsByStudent(map);
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  }, []);

  useEffect(() => {
    if (offeringId) {
      loadOfferingMarks(Number(offeringId));
    }
  }, [offeringId, loadOfferingMarks]);

  useEffect(() => {
    const prefilled: Record<number, string> = {};
    roster.forEach((r) => {
      const existing = resultsByStudent[r.studentId];
      const val = mode === 'internal' ? existing?.internalMarks : existing?.externalMarks;
      prefilled[r.studentId] = val !== undefined && val !== null ? String(val) : '';
    });
    setMarksInput(prefilled);
  }, [mode, roster, resultsByStudent]);

  const maxMarks = mode === 'internal' ? 40 : 60;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!offeringId) return;
    setBanner(null);

    const entries: Array<{ studentId: number; marks: number }> = [];
    for (const r of roster) {
      const existing = resultsByStudent[r.studentId];
      if (existing?.status === 'PUBLISHED') continue;
      const raw = marksInput[r.studentId];
      if (raw === undefined || raw.trim() === '') continue;
      const num = Number(raw);
      if (Number.isNaN(num) || num < 0 || num > maxMarks) {
        setBanner({ variant: 'error', message: `Marks for Student #${r.studentId} must be between 0 and ${maxMarks}.` });
        return;
      }
      entries.push({ studentId: r.studentId, marks: num });
    }

    if (entries.length === 0) {
      setBanner({ variant: 'error', message: 'Enter marks for at least one draft student.' });
      return;
    }

    setSubmitting(true);
    try {
      const payload = { offeringId: Number(offeringId), entries };
      if (mode === 'internal') {
        await resultApi.enterInternal(payload);
      } else {
        await resultApi.enterExternal(payload);
      }
      setBanner({ variant: 'success', message: `${mode === 'internal' ? 'Internal' : 'External'} marks saved!` });
      await loadOfferingMarks(Number(offeringId));
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-900">Marks Entry</h1>
        <div className="inline-flex rounded-lg border border-slate-200 bg-white p-1">
          <button
            type="button"
            onClick={() => setMode('internal')}
            className={`rounded-md px-3 py-1.5 text-sm font-medium ${mode === 'internal' ? 'bg-indigo-600 text-white' : 'text-slate-600'}`}
          >
            Internal (0–40)
          </button>
          <button
            type="button"
            onClick={() => setMode('external')}
            className={`rounded-md px-3 py-1.5 text-sm font-medium ${mode === 'external' ? 'bg-indigo-600 text-white' : 'text-slate-600'}`}
          >
            External (0–60)
          </button>
        </div>
      </div>

      {banner && <AlertBanner variant={banner.variant} message={banner.message} onDismiss={() => setBanner(null)} />}

      <div className="rounded-xl border border-slate-200 bg-white p-4">
        <label className="block text-xs font-semibold uppercase text-slate-500">Select Offering</label>
        <select
          value={offeringId}
          onChange={(e) => setOfferingId(Number(e.target.value))}
          className="mt-1 w-full max-w-md rounded-lg border border-slate-300 px-3 py-2 text-sm"
        >
          {courses.map((c) => (
            <option key={c.offeringId} value={c.offeringId}>
              {c.offering?.courseCode ?? `Offering #${c.offeringId}`} — {c.offering?.courseTitle ?? c.academicTerm}
            </option>
          ))}
        </select>
      </div>

      <form onSubmit={handleSubmit} className="space-y-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200 text-sm">
            <thead className="bg-slate-50">
              <tr>
                <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Student ID</th>
                <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">
                  {mode === 'internal' ? 'Internal (0–40)' : 'External (0–60)'}
                </th>
                <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Total / Grade</th>
                <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {roster.map((r) => {
                const existing = resultsByStudent[r.studentId];
                const isPublished = existing?.status === 'PUBLISHED';
                return (
                  <tr key={r.studentId}>
                    <td className="px-4 py-2 font-medium">Student #{r.studentId}</td>
                    <td className="px-4 py-2">
                      <input
                        type="number"
                        step="0.01"
                        min={0}
                        max={maxMarks}
                        disabled={isPublished}
                        value={marksInput[r.studentId] ?? ''}
                        onChange={(e) => setMarksInput((prev) => ({ ...prev, [r.studentId]: e.target.value }))}
                        className="w-28 rounded-md border border-slate-300 px-2 py-1 text-sm disabled:bg-slate-100"
                      />
                    </td>
                    <td className="px-4 py-2 text-slate-600">
                      {existing?.totalMarks !== undefined ? `${existing.totalMarks} (${existing.grade})` : '—'}
                    </td>
                    <td className="px-4 py-2">
                      <span
                        className={`rounded-full px-2 py-0.5 text-xs font-medium ${
                          isPublished ? 'bg-emerald-100 text-emerald-700' : 'bg-amber-100 text-amber-800'
                        }`}
                      >
                        {existing?.status ?? 'NEW'}
                      </span>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>

        <button
          type="submit"
          disabled={submitting || roster.length === 0}
          className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
        >
          {submitting ? 'Saving...' : `Save ${mode === 'internal' ? 'Internal' : 'External'} Marks`}
        </button>
      </form>
    </div>
  );
}
