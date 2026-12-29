import { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { attendanceApi } from '../../api/attendanceApi';
import { courseApi } from '../../api/courseApi';
import { facultyApi } from '../../api/facultyApi';
import { AlertBanner } from '../../components/AlertBanner';
import type { AttendanceStatus, OfferingAttendanceOverviewResponse } from '../../types/attendance';
import type { EnrollmentResponse } from '../../types/course';
import type { FacultyAssignmentResponse } from '../../types/faculty';
import { parseApiError } from '../../utils/errors';

export function MarkAttendance() {
  const [searchParams] = useSearchParams();
  const [courses, setCourses] = useState<FacultyAssignmentResponse[]>([]);
  const [offeringId, setOfferingId] = useState<number | ''>(
    searchParams.get('offeringId') ? Number(searchParams.get('offeringId')) : '',
  );
  const [tab, setTab] = useState<'mark' | 'history'>('mark');
  const [sessionDate, setSessionDate] = useState(() => new Date().toISOString().slice(0, 10));
  const [slot, setSlot] = useState('GENERAL');
  const [topic, setTopic] = useState('');
  const [roster, setRoster] = useState<EnrollmentResponse[]>([]);
  const [entries, setEntries] = useState<Record<number, { status: AttendanceStatus; remarks: string }>>({});
  const [overview, setOverview] = useState<OfferingAttendanceOverviewResponse | null>(null);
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

  const loadOfferingData = useCallback(async (oid: number) => {
    try {
      const [enrollments, ov] = await Promise.all([
        courseApi.getOfferingEnrollments(oid),
        attendanceApi.getOfferingOverview(oid).catch(() => null),
      ]);
      const active = enrollments.filter((e) => e.status === 'ENROLLED');
      setRoster(active);
      const initial: Record<number, { status: AttendanceStatus; remarks: string }> = {};
      active.forEach((e) => {
        initial[e.studentId] = { status: 'PRESENT', remarks: '' };
      });
      setEntries(initial);
      setOverview(ov);
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  }, []);

  useEffect(() => {
    if (offeringId) {
      loadOfferingData(Number(offeringId));
    }
  }, [offeringId, loadOfferingData]);

  const markAllPresent = () => {
    setEntries((prev) => {
      const next = { ...prev };
      Object.keys(next).forEach((sid) => {
        next[Number(sid)] = { ...next[Number(sid)], status: 'PRESENT' };
      });
      return next;
    });
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!offeringId || roster.length === 0) return;
    setSubmitting(true);
    setBanner(null);
    try {
      await attendanceApi.createSession({
        offeringId: Number(offeringId),
        sessionDate,
        slot: slot || 'GENERAL',
        topic: topic || undefined,
        records: roster.map((r) => ({
          studentId: r.studentId,
          status: entries[r.studentId]?.status ?? 'PRESENT',
          remarks: entries[r.studentId]?.remarks || undefined,
        })),
      });
      setBanner({ variant: 'success', message: 'Attendance session saved!' });
      await loadOfferingData(Number(offeringId));
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    } finally {
      setSubmitting(false);
    }
  };

  const handleUpdateRecord = async (recordId: number, status: AttendanceStatus) => {
    try {
      await attendanceApi.updateRecord(recordId, { status });
      setBanner({ variant: 'success', message: `Record #${recordId} updated to ${status}.` });
      if (offeringId) await loadOfferingData(Number(offeringId));
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-900">Mark Attendance</h1>
        <div className="inline-flex rounded-lg border border-slate-200 bg-white p-1">
          <button
            type="button"
            onClick={() => setTab('mark')}
            className={`rounded-md px-3 py-1.5 text-sm font-medium ${tab === 'mark' ? 'bg-indigo-600 text-white' : 'text-slate-600'}`}
          >
            New Session
          </button>
          <button
            type="button"
            onClick={() => setTab('history')}
            className={`rounded-md px-3 py-1.5 text-sm font-medium ${tab === 'history' ? 'bg-indigo-600 text-white' : 'text-slate-600'}`}
          >
            Previous Sessions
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

      {tab === 'mark' && (
        <form onSubmit={handleSubmit} className="space-y-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
            <div>
              <label className="block text-sm font-medium text-slate-700">Session Date</label>
              <input
                type="date"
                value={sessionDate}
                onChange={(e) => setSessionDate(e.target.value)}
                required
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700">Slot</label>
              <input
                value={slot}
                onChange={(e) => setSlot(e.target.value)}
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700">Topic</label>
              <input
                value={topic}
                onChange={(e) => setTopic(e.target.value)}
                placeholder="Optional lecture topic"
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              />
            </div>
          </div>

          <div className="flex items-center justify-between pt-2">
            <span className="text-sm font-medium text-slate-700">Enrolled Students ({roster.length})</span>
            <button
              type="button"
              onClick={markAllPresent}
              className="rounded-md border border-slate-200 px-3 py-1 text-xs font-medium text-slate-700 hover:bg-slate-50"
            >
              Mark All Present
            </button>
          </div>

          <div className="overflow-x-auto rounded-lg border border-slate-200">
            <table className="min-w-full divide-y divide-slate-200 text-sm">
              <thead className="bg-slate-50">
                <tr>
                  <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Student ID</th>
                  <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Status</th>
                  <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Remarks</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {roster.map((r) => (
                  <tr key={r.studentId}>
                    <td className="px-4 py-2 font-medium">Student #{r.studentId}</td>
                    <td className="px-4 py-2">
                      <select
                        value={entries[r.studentId]?.status ?? 'PRESENT'}
                        onChange={(e) =>
                          setEntries((prev) => ({
                            ...prev,
                            [r.studentId]: {
                              ...prev[r.studentId],
                              status: e.target.value as AttendanceStatus,
                            },
                          }))
                        }
                        className="rounded-md border border-slate-300 px-2 py-1 text-sm"
                      >
                        <option value="PRESENT">PRESENT</option>
                        <option value="ABSENT">ABSENT</option>
                        <option value="EXCUSED">EXCUSED</option>
                      </select>
                    </td>
                    <td className="px-4 py-2">
                      <input
                        value={entries[r.studentId]?.remarks ?? ''}
                        onChange={(e) =>
                          setEntries((prev) => ({
                            ...prev,
                            [r.studentId]: { ...prev[r.studentId], remarks: e.target.value },
                          }))
                        }
                        placeholder="Optional remarks"
                        className="w-full rounded-md border border-slate-300 px-2 py-1 text-sm"
                      />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <button
            type="submit"
            disabled={submitting || roster.length === 0}
            className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
          >
            {submitting ? 'Saving...' : 'Submit Attendance'}
          </button>
        </form>
      )}

      {tab === 'history' && (
        <div className="space-y-4">
          {overview?.sessions.map((s) => (
            <div key={s.id} className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
              <div className="mb-2 flex items-center justify-between">
                <h3 className="text-sm font-semibold text-slate-900">
                  {s.sessionDate} • {s.slot} {s.topic ? `— ${s.topic}` : ''}
                </h3>
              </div>
              <div className="divide-y divide-slate-100 text-sm">
                {s.records.map((rec) => (
                  <div key={rec.id} className="flex items-center justify-between py-2">
                    <span>Student #{rec.studentId}</span>
                    <select
                      value={rec.status}
                      onChange={(e) => handleUpdateRecord(rec.id, e.target.value as AttendanceStatus)}
                      className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                    >
                      <option value="PRESENT">PRESENT</option>
                      <option value="ABSENT">ABSENT</option>
                      <option value="EXCUSED">EXCUSED</option>
                    </select>
                  </div>
                ))}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
