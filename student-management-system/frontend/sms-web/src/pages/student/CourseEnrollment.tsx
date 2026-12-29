import { useCallback, useEffect, useState } from 'react';
import { courseApi } from '../../api/courseApi';
import { studentApi } from '../../api/studentApi';
import { AlertBanner } from '../../components/AlertBanner';
import { ConfirmModal } from '../../components/ConfirmModal';
import type { DepartmentResponse, EnrollmentResponse, OfferingResponse } from '../../types/course';
import { parseApiError } from '../../utils/errors';

export function CourseEnrollment() {
  const [tab, setTab] = useState<'catalog' | 'mine'>('catalog');
  const [departments, setDepartments] = useState<DepartmentResponse[]>([]);
  const [offerings, setOfferings] = useState<OfferingResponse[]>([]);
  const [enrollments, setEnrollments] = useState<EnrollmentResponse[]>([]);
  const [departmentId, setDepartmentId] = useState<string>('');
  const [semester, setSemester] = useState<string>('');
  const [academicTerm, setAcademicTerm] = useState<string>('');
  const [banner, setBanner] = useState<{ variant: 'success' | 'error'; message: string } | null>(null);
  const [dropTarget, setDropTarget] = useState<EnrollmentResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [busyId, setBusyId] = useState<number | null>(null);

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const [depts, me, offs] = await Promise.all([
        courseApi.listDepartments(),
        studentApi.getMe(),
        courseApi.listOfferings({
          enrollmentOpen: true,
          departmentId: departmentId ? Number(departmentId) : undefined,
          semester: semester ? Number(semester) : undefined,
          academicTerm: academicTerm || undefined,
        }),
      ]);
      setDepartments(depts);
      setOfferings(offs);
      const myEnrollments = await courseApi.getStudentEnrollments(me.id);
      setEnrollments(myEnrollments);
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    } finally {
      setLoading(false);
    }
  }, [academicTerm, departmentId, semester]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handleEnroll = async (offeringId: number) => {
    setBusyId(offeringId);
    setBanner(null);
    try {
      await courseApi.enroll({ offeringId });
      setBanner({ variant: 'success', message: 'Enrolled successfully!' });
      await loadData();
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    } finally {
      setBusyId(null);
    }
  };

  const handleConfirmDrop = async () => {
    if (!dropTarget) return;
    setBusyId(dropTarget.id);
    setBanner(null);
    try {
      await courseApi.dropEnrollment(dropTarget.id);
      setBanner({ variant: 'success', message: `Dropped ${dropTarget.courseCode}.` });
      setDropTarget(null);
      await loadData();
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
      setDropTarget(null);
    } finally {
      setBusyId(null);
    }
  };

  const enrolledOfferingIds = new Set(enrollments.filter((e) => e.status === 'ENROLLED').map((e) => e.offeringId));

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-900">Course Enrollment</h1>
        <div className="inline-flex rounded-lg border border-slate-200 bg-white p-1">
          <button
            type="button"
            onClick={() => setTab('catalog')}
            className={`rounded-md px-3 py-1.5 text-sm font-medium ${tab === 'catalog' ? 'bg-indigo-600 text-white' : 'text-slate-600'}`}
          >
            Open Offerings
          </button>
          <button
            type="button"
            onClick={() => setTab('mine')}
            className={`rounded-md px-3 py-1.5 text-sm font-medium ${tab === 'mine' ? 'bg-indigo-600 text-white' : 'text-slate-600'}`}
          >
            My Enrollments ({enrollments.filter((e) => e.status === 'ENROLLED').length})
          </button>
        </div>
      </div>

      {banner && <AlertBanner variant={banner.variant} message={banner.message} onDismiss={() => setBanner(null)} />}

      {tab === 'catalog' && (
        <>
          <div className="grid grid-cols-1 gap-3 rounded-xl border border-slate-200 bg-white p-4 sm:grid-cols-3">
            <select
              value={departmentId}
              onChange={(e) => setDepartmentId(e.target.value)}
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
            >
              <option value="">All Departments</option>
              {departments.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.code} — {d.name}
                </option>
              ))}
            </select>
            <input
              type="number"
              min={1}
              max={10}
              value={semester}
              onChange={(e) => setSemester(e.target.value)}
              placeholder="Filter by Semester (1-10)"
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
            <input
              type="text"
              value={academicTerm}
              onChange={(e) => setAcademicTerm(e.target.value)}
              placeholder="Academic Term (e.g. 2026-FALL)"
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>

          {loading ? (
            <div className="text-sm text-slate-500">Loading offerings...</div>
          ) : offerings.length === 0 ? (
            <div className="rounded-xl border border-slate-200 bg-white p-8 text-center text-sm text-slate-500">
              No open course offerings match your filters.
            </div>
          ) : (
            <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
              {offerings.map((o) => {
                const seatsLeft = Math.max(0, o.maxSeats - o.enrolledCount);
                const alreadyEnrolled = enrolledOfferingIds.has(o.id);
                return (
                  <div key={o.id} className="flex flex-col justify-between rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
                    <div>
                      <div className="flex items-center justify-between">
                        <span className="rounded bg-indigo-50 px-2 py-0.5 text-xs font-semibold text-indigo-700">
                          {o.courseCode}
                        </span>
                        <span className="text-xs text-slate-500">
                          {o.academicTerm} • Sec {o.section}
                        </span>
                      </div>
                      <h3 className="mt-2 font-semibold text-slate-900">{o.courseTitle}</h3>
                      <p className="mt-1 text-xs text-slate-500">
                        Seats available: <span className="font-medium text-slate-800">{seatsLeft}</span> / {o.maxSeats}
                      </p>
                    </div>
                    <button
                      type="button"
                      disabled={alreadyEnrolled || seatsLeft === 0 || busyId === o.id}
                      onClick={() => handleEnroll(o.id)}
                      className="mt-4 w-full rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:bg-slate-200 disabled:text-slate-500"
                    >
                      {alreadyEnrolled ? 'Enrolled' : seatsLeft === 0 ? 'Full' : busyId === o.id ? 'Enrolling...' : 'Enroll'}
                    </button>
                  </div>
                );
              })}
            </div>
          )}
        </>
      )}

      {tab === 'mine' && (
        <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-sm">
          <table className="min-w-full divide-y divide-slate-200 text-sm">
            <thead className="bg-slate-50">
              <tr>
                <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Course</th>
                <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Term</th>
                <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Status</th>
                <th className="px-4 py-3 text-right text-xs font-semibold uppercase text-slate-500">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {enrollments.length === 0 ? (
                <tr>
                  <td colSpan={4} className="px-4 py-8 text-center text-slate-500">
                    No enrollments yet.
                  </td>
                </tr>
              ) : (
                enrollments.map((e) => (
                  <tr key={e.id}>
                    <td className="px-4 py-3 font-medium text-slate-900">
                      {e.courseCode} — {e.courseTitle}
                    </td>
                    <td className="px-4 py-3 text-slate-600">{e.academicTerm}</td>
                    <td className="px-4 py-3">
                      <span
                        className={`rounded-full px-2.5 py-0.5 text-xs font-medium ${
                          e.status === 'ENROLLED' ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-100 text-slate-600'
                        }`}
                      >
                        {e.status}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-right">
                      {e.status === 'ENROLLED' && (
                        <button
                          type="button"
                          onClick={() => setDropTarget(e)}
                          className="rounded-md border border-rose-200 px-3 py-1 text-xs font-medium text-rose-700 hover:bg-rose-50"
                        >
                          Drop
                        </button>
                      )}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}

      <ConfirmModal
        open={Boolean(dropTarget)}
        title="Drop Course"
        message={`Are you sure you want to drop ${dropTarget?.courseCode ?? ''}?`}
        confirmLabel="Drop Course"
        danger
        loading={busyId === dropTarget?.id}
        onConfirm={handleConfirmDrop}
        onCancel={() => setDropTarget(null)}
      />
    </div>
  );
}
