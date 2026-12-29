import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { BookOpen, CalendarCheck, ClipboardEdit } from 'lucide-react';
import { facultyApi } from '../../api/facultyApi';
import { notificationApi } from '../../api/notificationApi';
import { AlertBanner } from '../../components/AlertBanner';
import { StatCard } from '../../components/StatCard';
import type { FacultyAssignmentResponse } from '../../types/faculty';
import type { NotificationResponse } from '../../types/notification';
import { parseApiError } from '../../utils/errors';

export function FacultyDashboard() {
  const [courses, setCourses] = useState<FacultyAssignmentResponse[]>([]);
  const [notifications, setNotifications] = useState<NotificationResponse[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      facultyApi.getMyCourses(),
      notificationApi.getMine({ page: 0, size: 5 }).catch(() => ({ content: [] })),
    ])
      .then(([assigned, notifs]) => {
        setCourses(assigned);
        setNotifications(notifs.content);
      })
      .catch((err) => setError(parseApiError(err).message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="p-6 text-sm text-slate-500">Loading faculty dashboard...</div>;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Faculty Dashboard</h1>

      {error && <AlertBanner variant="error" message={error} onDismiss={() => setError(null)} />}

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <StatCard label="Assigned Offerings" value={courses.length} icon={<BookOpen className="h-5 w-5" />} />
        <Link
          to="/faculty/attendance"
          className="flex flex-col justify-between rounded-xl border border-slate-200 bg-white p-5 shadow-sm transition hover:border-indigo-300"
        >
          <div className="flex items-center justify-between">
            <span className="text-sm font-semibold text-slate-900">Mark Attendance</span>
            <CalendarCheck className="h-5 w-5 text-indigo-600" />
          </div>
          <p className="mt-2 text-xs text-slate-500">Record daily class attendance or update past records.</p>
        </Link>
        <Link
          to="/faculty/marks"
          className="flex flex-col justify-between rounded-xl border border-slate-200 bg-white p-5 shadow-sm transition hover:border-indigo-300"
        >
          <div className="flex items-center justify-between">
            <span className="text-sm font-semibold text-slate-900">Enter Marks</span>
            <ClipboardEdit className="h-5 w-5 text-indigo-600" />
          </div>
          <p className="mt-2 text-xs text-slate-500">Submit internal (0–40) and external (0–60) marks.</p>
        </Link>
      </div>

      <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
        <h2 className="text-base font-semibold text-slate-900">Recent Notifications</h2>
        {notifications.length === 0 ? (
          <p className="mt-2 text-sm text-slate-500">No recent notifications.</p>
        ) : (
          <ul className="mt-3 divide-y divide-slate-100 text-sm">
            {notifications.map((n) => (
              <li key={n.id} className="py-2.5">
                <p className="font-medium text-slate-900">{n.title}</p>
                <p className="text-xs text-slate-500">{n.message}</p>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
