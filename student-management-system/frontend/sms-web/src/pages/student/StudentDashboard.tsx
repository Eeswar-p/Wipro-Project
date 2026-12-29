import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Award, Bell, BookOpen, CalendarCheck, RefreshCw } from 'lucide-react';
import { attendanceApi } from '../../api/attendanceApi';
import { courseApi } from '../../api/courseApi';
import { notificationApi } from '../../api/notificationApi';
import { resultApi } from '../../api/resultApi';
import { studentApi } from '../../api/studentApi';
import { AlertBanner } from '../../components/AlertBanner';
import { StatCard } from '../../components/StatCard';
import type { StudentAttendanceSummaryResponse } from '../../types/attendance';
import type { StudentResponse } from '../../types/student';
import type { TranscriptResponse } from '../../types/result';
import { parseApiError } from '../../utils/errors';
import { formatGpa } from '../../utils/gpa';

export function StudentDashboard() {
  const [student, setStudent] = useState<StudentResponse | null>(null);
  const [provisioning, setProvisioning] = useState(false);
  const [enrolledCount, setEnrolledCount] = useState(0);
  const [attendance, setAttendance] = useState<StudentAttendanceSummaryResponse | null>(null);
  const [transcript, setTranscript] = useState<TranscriptResponse | null>(null);
  const [unreadCount, setUnreadCount] = useState(0);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  const loadDashboard = useCallback(async () => {
    setLoading(true);
    setError(null);
    setProvisioning(false);
    try {
      const profile = await studentApi.getMe();
      setStudent(profile);

      const [enrollments, attSummary, trans, unread] = await Promise.all([
        courseApi.getStudentEnrollments(profile.id).catch(() => []),
        attendanceApi.getMySummary().catch(() => null),
        resultApi.getMyTranscript().catch(() => null),
        notificationApi.getUnreadCount().catch(() => ({ unreadCount: 0 })),
      ]);

      setEnrolledCount(enrollments.filter((e) => e.status === 'ENROLLED').length);
      setAttendance(attSummary);
      setTranscript(trans);
      setUnreadCount(unread.unreadCount);
    } catch (err) {
      const parsed = parseApiError(err);
      if (parsed.status === 404) {
        setProvisioning(true);
      } else {
        setError(parsed.message);
      }
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  if (loading) {
    return <div className="p-6 text-sm text-slate-500">Loading student dashboard...</div>;
  }

  if (provisioning) {
    return (
      <div className="rounded-xl border border-indigo-200 bg-white p-8 text-center shadow-sm">
        <h2 className="text-lg font-semibold text-slate-900">Setting up your student profile...</h2>
        <p className="mt-2 text-sm text-slate-600">
          Your account was created and your academic profile is being provisioned asynchronously. Please retry in a moment.
        </p>
        <button
          type="button"
          onClick={loadDashboard}
          className="mt-4 inline-flex items-center gap-2 rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700"
        >
          <RefreshCw className="h-4 w-4" /> Retry
        </button>
      </div>
    );
  }

  const latestSemester = transcript?.semesters?.[transcript.semesters.length - 1];
  const lowOfferings = attendance?.offerings.filter((o) => o.belowThreshold) ?? [];

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Welcome, {student?.fullName}</h1>
        <p className="mt-1 text-sm text-slate-500">
          Roll No: <span className="font-medium text-slate-700">{student?.rollNumber}</span> • Semester{' '}
          {student?.currentSemester}
        </p>
      </div>

      {error && <AlertBanner variant="error" message={error} />}

      {lowOfferings.length > 0 && (
        <AlertBanner
          variant="warning"
          message={`Low attendance warning in ${lowOfferings.map((o) => o.courseCode || `Offering #${o.offeringId}`).join(', ')}.`}
        />
      )}

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard label="Enrolled Courses" value={enrolledCount} icon={<BookOpen className="h-5 w-5" />} />
        <StatCard
          label="Overall Attendance"
          value={attendance ? `${attendance.overallPercentage.toFixed(1)}%` : '0.0%'}
          hint={attendance ? `${attendance.totalAttended}/${attendance.totalSessions} sessions` : undefined}
          icon={<CalendarCheck className="h-5 w-5" />}
        />
        <StatCard
          label="CGPA / Latest SGPA"
          value={`${formatGpa(transcript?.cgpa)} / ${formatGpa(latestSemester?.sgpa)}`}
          icon={<Award className="h-5 w-5" />}
        />
        <StatCard label="Unread Alerts" value={unreadCount} icon={<Bell className="h-5 w-5" />} />
      </div>

      <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
        <Link
          to="/student/enrollment"
          className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm transition hover:border-indigo-300"
        >
          <h3 className="font-semibold text-slate-900">Course Enrollment</h3>
          <p className="mt-1 text-xs text-slate-500">Browse open offerings and manage your active enrollments.</p>
        </Link>
        <Link
          to="/student/attendance"
          className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm transition hover:border-indigo-300"
        >
          <h3 className="font-semibold text-slate-900">Attendance Tracker</h3>
          <p className="mt-1 text-xs text-slate-500">View course-wise percentages and session-by-session history.</p>
        </Link>
        <Link
          to="/student/results"
          className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm transition hover:border-indigo-300"
        >
          <h3 className="font-semibold text-slate-900">Results &amp; Transcript</h3>
          <p className="mt-1 text-xs text-slate-500">Inspect published semester grades and print your transcript.</p>
        </Link>
      </div>
    </div>
  );
}
