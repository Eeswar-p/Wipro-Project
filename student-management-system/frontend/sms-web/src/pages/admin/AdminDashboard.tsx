import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { BookOpen, Building2, GraduationCap, Users } from 'lucide-react';
import { courseApi } from '../../api/courseApi';
import { facultyApi } from '../../api/facultyApi';
import { studentApi } from '../../api/studentApi';
import { userApi } from '../../api/userApi';
import { StatCard } from '../../components/StatCard';

export function AdminDashboard() {
  const [counts, setCounts] = useState({ users: 0, students: 0, faculty: 0, courses: 0, offerings: 0 });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      userApi.list({ page: 0, size: 1 }).catch(() => ({ totalElements: 0 })),
      studentApi.list({ page: 0, size: 1 }).catch(() => ({ totalElements: 0 })),
      facultyApi.list({ page: 0, size: 1 }).catch(() => ({ totalElements: 0 })),
      courseApi.listCourses({ page: 0, size: 1 }).catch(() => ({ totalElements: 0 })),
      courseApi.listOfferings().catch(() => []),
    ])
      .then(([u, s, f, c, o]) => {
        setCounts({
          users: u.totalElements,
          students: s.totalElements,
          faculty: f.totalElements,
          courses: c.totalElements,
          offerings: o.length,
        });
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="p-6 text-sm text-slate-500">Loading admin dashboard...</div>;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Admin Dashboard</h1>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard label="Total Users" value={counts.users} icon={<Users className="h-5 w-5" />} />
        <StatCard label="Students" value={counts.students} icon={<GraduationCap className="h-5 w-5" />} />
        <StatCard label="Faculty" value={counts.faculty} icon={<Building2 className="h-5 w-5" />} />
        <StatCard
          label="Courses / Offerings"
          value={`${counts.courses} / ${counts.offerings}`}
          icon={<BookOpen className="h-5 w-5" />}
        />
      </div>

      <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
        <Link to="/admin/users" className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm hover:border-indigo-300">
          <h3 className="font-semibold text-slate-900">Manage Users</h3>
          <p className="mt-1 text-xs text-slate-500">Provision faculty/admin accounts and manage user statuses.</p>
        </Link>
        <Link to="/admin/courses" className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm hover:border-indigo-300">
          <h3 className="font-semibold text-slate-900">Courses &amp; Offerings</h3>
          <p className="mt-1 text-xs text-slate-500">Configure catalog courses, term offerings, and seat caps.</p>
        </Link>
        <Link to="/admin/publish-results" className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm hover:border-indigo-300">
          <h3 className="font-semibold text-slate-900">Publish Results</h3>
          <p className="mt-1 text-xs text-slate-500">Finalize semester grades and compute SGPA/CGPA summaries.</p>
        </Link>
      </div>
    </div>
  );
}
