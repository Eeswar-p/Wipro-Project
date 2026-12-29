import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { courseApi } from '../../api/courseApi';
import { facultyApi } from '../../api/facultyApi';
import { AlertBanner } from '../../components/AlertBanner';
import type { EnrollmentResponse } from '../../types/course';
import type { FacultyAssignmentResponse } from '../../types/faculty';
import { parseApiError } from '../../utils/errors';

export function AssignedCourses() {
  const [courses, setCourses] = useState<FacultyAssignmentResponse[]>([]);
  const [rosterOfferingId, setRosterOfferingId] = useState<number | null>(null);
  const [roster, setRoster] = useState<EnrollmentResponse[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    facultyApi
      .getMyCourses()
      .then(setCourses)
      .catch((err) => setError(parseApiError(err).message))
      .finally(() => setLoading(false));
  }, []);

  const handleToggleRoster = async (offeringId: number) => {
    if (rosterOfferingId === offeringId) {
      setRosterOfferingId(null);
      return;
    }
    setRosterOfferingId(offeringId);
    try {
      const data = await courseApi.getOfferingEnrollments(offeringId);
      setRoster(data);
    } catch (err) {
      setError(parseApiError(err).message);
    }
  };

  if (loading) return <div className="p-6 text-sm text-slate-500">Loading assigned courses...</div>;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Assigned Courses</h1>

      {error && <AlertBanner variant="error" message={error} onDismiss={() => setError(null)} />}

      {courses.length === 0 ? (
        <div className="rounded-xl border border-slate-200 bg-white p-8 text-center text-sm text-slate-500">
          You have no assigned course offerings yet.
        </div>
      ) : (
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
          {courses.map((a) => (
            <div key={a.id} className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
              <div className="flex items-center justify-between">
                <span className="rounded bg-indigo-50 px-2 py-0.5 text-xs font-semibold text-indigo-700">
                  {a.offering?.courseCode ?? `Offering #${a.offeringId}`}
                </span>
                <span className="text-xs text-slate-500">
                  {a.academicTerm} {a.offering ? `• Sec ${a.offering.section}` : ''}
                </span>
              </div>
              <h3 className="mt-2 font-semibold text-slate-900">{a.offering?.courseTitle ?? 'Course Offering'}</h3>
              {a.offering && (
                <p className="mt-1 text-xs text-slate-500">
                  Enrolled: {a.offering.enrolledCount} / {a.offering.maxSeats}
                </p>
              )}
              <div className="mt-4 flex flex-wrap gap-2">
                <button
                  type="button"
                  onClick={() => handleToggleRoster(a.offeringId)}
                  className="rounded-md border border-slate-200 px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50"
                >
                  {rosterOfferingId === a.offeringId ? 'Hide Roster' : 'View Roster'}
                </button>
                <Link
                  to={`/faculty/attendance?offeringId=${a.offeringId}`}
                  className="rounded-md bg-indigo-50 px-3 py-1.5 text-xs font-medium text-indigo-700 hover:bg-indigo-100"
                >
                  Mark Attendance
                </Link>
                <Link
                  to={`/faculty/marks?offeringId=${a.offeringId}`}
                  className="rounded-md bg-emerald-50 px-3 py-1.5 text-xs font-medium text-emerald-700 hover:bg-emerald-100"
                >
                  Enter Marks
                </Link>
              </div>
            </div>
          ))}
        </div>
      )}

      {rosterOfferingId && (
        <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
          <h3 className="mb-3 text-sm font-semibold text-slate-900">Enrolled Roster (Offering #{rosterOfferingId})</h3>
          <table className="min-w-full divide-y divide-slate-200 text-sm">
            <thead className="bg-slate-50">
              <tr>
                <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Student ID</th>
                <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Status</th>
                <th className="px-4 py-2 text-left text-xs font-semibold uppercase text-slate-500">Enrolled At</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {roster.map((e) => (
                <tr key={e.id}>
                  <td className="px-4 py-2 font-medium">#{e.studentId}</td>
                  <td className="px-4 py-2">{e.status}</td>
                  <td className="px-4 py-2 text-slate-500">{new Date(e.enrolledAt).toLocaleDateString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
