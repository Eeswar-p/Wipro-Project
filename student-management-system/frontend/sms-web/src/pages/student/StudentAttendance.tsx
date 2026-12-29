import { useEffect, useState } from 'react';
import { attendanceApi } from '../../api/attendanceApi';
import { AlertBanner } from '../../components/AlertBanner';
import { AttendanceBadge } from '../../components/AttendanceBadge';
import type { AttendanceHistoryItem, StudentAttendanceSummaryResponse } from '../../types/attendance';
import { parseApiError } from '../../utils/errors';

export function StudentAttendance() {
  const [summary, setSummary] = useState<StudentAttendanceSummaryResponse | null>(null);
  const [selectedOfferingId, setSelectedOfferingId] = useState<number | null>(null);
  const [history, setHistory] = useState<AttendanceHistoryItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    attendanceApi
      .getMySummary()
      .then(setSummary)
      .catch((err) => setError(parseApiError(err).message))
      .finally(() => setLoading(false));
  }, []);

  const handleViewHistory = async (offeringId: number) => {
    if (!summary) return;
    if (selectedOfferingId === offeringId) {
      setSelectedOfferingId(null);
      return;
    }
    setSelectedOfferingId(offeringId);
    try {
      const items = await attendanceApi.getStudentOfferingHistory(summary.studentId, offeringId);
      setHistory(items);
    } catch (err) {
      setError(parseApiError(err).message);
    }
  };

  if (loading) return <div className="p-6 text-sm text-slate-500">Loading attendance...</div>;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">My Attendance</h1>

      {error && <AlertBanner variant="error" message={error} onDismiss={() => setError(null)} />}

      {summary && (
        <>
          <div className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div>
                <p className="text-sm text-slate-500">Overall Attendance</p>
                <p className="text-2xl font-bold text-slate-900">
                  {summary.totalAttended} / {summary.totalSessions} sessions
                </p>
              </div>
              <AttendanceBadge percentage={summary.overallPercentage} total={summary.totalSessions} />
            </div>
            <div className="mt-4 h-3 w-full overflow-hidden rounded-full bg-slate-100">
              <div
                className={`h-full rounded-full ${summary.overallPercentage < summary.threshold ? 'bg-rose-500' : 'bg-emerald-500'}`}
                style={{ width: `${Math.min(100, summary.overallPercentage)}%` }}
              />
            </div>
          </div>

          <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
            {summary.offerings.map((o) => (
              <div key={o.offeringId} className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <p className="text-xs font-semibold text-indigo-600">{o.courseCode ?? `Offering #${o.offeringId}`}</p>
                    <h3 className="font-semibold text-slate-900">{o.courseTitle ?? 'Course'}</h3>
                    <p className="mt-1 text-xs text-slate-500">
                      Attended {o.attended} of {o.total} sessions
                    </p>
                  </div>
                  <AttendanceBadge percentage={o.percentage} total={o.total} />
                </div>
                <button
                  type="button"
                  onClick={() => handleViewHistory(o.offeringId)}
                  className="mt-4 text-xs font-medium text-indigo-600 hover:underline"
                >
                  {selectedOfferingId === o.offeringId ? 'Hide Session History' : 'View Session History'}
                </button>
              </div>
            ))}
          </div>

          {selectedOfferingId && (
            <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
              <h3 className="mb-3 text-sm font-semibold text-slate-900">
                Session History (Offering #{selectedOfferingId})
              </h3>
              <table className="min-w-full divide-y divide-slate-200 text-sm">
                <thead className="bg-slate-50">
                  <tr>
                    <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Date</th>
                    <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Slot</th>
                    <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Topic</th>
                    <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Status</th>
                    <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Remarks</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {history.map((h) => (
                    <tr key={h.recordId}>
                      <td className="px-4 py-2">{h.sessionDate}</td>
                      <td className="px-4 py-2">{h.slot}</td>
                      <td className="px-4 py-2">{h.topic ?? '—'}</td>
                      <td className="px-4 py-2 font-medium">{h.status}</td>
                      <td className="px-4 py-2 text-slate-500">{h.remarks ?? '—'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </>
      )}
    </div>
  );
}
