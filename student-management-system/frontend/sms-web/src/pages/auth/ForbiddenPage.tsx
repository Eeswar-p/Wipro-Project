import { Link } from 'react-router-dom';
import { useAuth } from '../../auth/AuthContext';
import { getDefaultRouteForRole } from '../../utils/roleNav';

export function ForbiddenPage() {
  const { user, isAuthenticated } = useAuth();
  const home = isAuthenticated ? getDefaultRouteForRole(user?.role) : '/login';

  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-slate-50 px-4 text-center">
      <h1 className="text-4xl font-bold text-slate-900">403 — Forbidden</h1>
      <p className="mt-2 text-sm text-slate-600">You do not have permission to access this page.</p>
      <Link
        to={home}
        className="mt-5 rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700"
      >
        Back to Dashboard
      </Link>
    </div>
  );
}
