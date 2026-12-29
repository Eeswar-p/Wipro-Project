import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Eye, EyeOff, GraduationCap, Lock, Mail } from 'lucide-react';
import { useAuth } from '../../auth/AuthContext';
import { AlertBanner } from '../../components/AlertBanner';
import { loginSchema, type LoginFormValues } from '../../schemas/authSchemas';
import { parseApiError } from '../../utils/errors';
import { getDefaultRouteForRole } from '../../utils/roleNav';

const DEMO_ACCOUNTS = [
  { label: 'Admin', email: 'admin@sms.local', password: 'ChangeMe@123!' },
  { label: 'Faculty', email: 'faculty@sms.local', password: 'Password@123' },
  { label: 'Student', email: 'alice@sms.local', password: 'Password@123' },
];

export function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [showPassword, setShowPassword] = useState(false);
  const [apiError, setApiError] = useState<string | null>(null);
  const state = location.state as { registered?: boolean; from?: string } | null;

  const {
    register,
    handleSubmit,
    setError,
    setValue,
    formState: { errors, isSubmitting },
  } = useForm<LoginFormValues>({
    resolver: zodResolver(loginSchema),
  });

  const fillDemo = (email: string, password: string) => {
    setValue('email', email, { shouldValidate: true });
    setValue('password', password, { shouldValidate: true });
    setApiError(null);
  };

  const onSubmit = async (data: LoginFormValues) => {
    setApiError(null);
    try {
      const user = await login(data);
      const target = state?.from && state.from !== '/login' ? state.from : getDefaultRouteForRole(user.role);
      navigate(target, { replace: true });
    } catch (err) {
      const parsed = parseApiError(err, 'Invalid email or password');
      setApiError(parsed.message);
      if (parsed.errors) {
        Object.entries(parsed.errors).forEach(([field, msg]) => {
          if (field === 'email' || field === 'password') {
            setError(field, { message: msg });
          }
        });
      }
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-gradient-to-br from-slate-900 via-indigo-950 to-slate-900 px-4 py-10">
      <div className="w-full max-w-md rounded-2xl border border-white/10 bg-white/95 p-8 shadow-2xl backdrop-blur-md">
        <div className="mb-6 flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-gradient-to-br from-indigo-600 to-violet-600 shadow-md shadow-indigo-500/25">
            <GraduationCap className="h-6 w-6 text-white" />
          </div>
          <div>
            <span className="block text-lg font-bold tracking-tight text-slate-900">SMS Portal</span>
            <span className="block text-xs font-medium text-slate-500">Student Management System</span>
          </div>
        </div>

        <h1 className="text-2xl font-bold tracking-tight text-slate-900">Welcome back</h1>
        <p className="mt-1 text-sm text-slate-500">Sign in with your institutional email and password.</p>

        <div className="mt-4 space-y-3">
          {state?.registered && (
            <AlertBanner variant="success" message="Registration successful! Please sign in with your credentials." />
          )}
          {apiError && <AlertBanner variant="error" message={apiError} onDismiss={() => setApiError(null)} />}
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="mt-5 space-y-4">
          <div>
            <label className="block text-sm font-medium text-slate-700">Email</label>
            <div className="relative mt-1">
              <Mail className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
              <input
                type="email"
                {...register('email')}
                placeholder="student@sms.local"
                className="w-full rounded-xl border border-slate-300 py-2 pl-9 pr-3 text-sm transition-colors focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-500/20"
              />
            </div>
            {errors.email && <p className="mt-1 text-xs text-rose-600">{errors.email.message}</p>}
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700">Password</label>
            <div className="relative mt-1">
              <Lock className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
              <input
                type={showPassword ? 'text' : 'password'}
                {...register('password')}
                placeholder="••••••••"
                className="w-full rounded-xl border border-slate-300 py-2 pl-9 pr-10 text-sm transition-colors focus:border-indigo-500 focus:outline-none focus:ring-2 focus:ring-indigo-500/20"
              />
              <button
                type="button"
                onClick={() => setShowPassword((v) => !v)}
                className="absolute right-2.5 top-2.5 text-slate-400 hover:text-slate-600"
                aria-label="Toggle password visibility"
              >
                {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
              </button>
            </div>
            {errors.password && <p className="mt-1 text-xs text-rose-600">{errors.password.message}</p>}
          </div>

          <button
            type="submit"
            disabled={isSubmitting}
            className="w-full rounded-xl bg-gradient-to-r from-indigo-600 to-violet-600 px-4 py-2.5 text-sm font-semibold text-white shadow-md shadow-indigo-500/25 transition-all hover:from-indigo-700 hover:to-violet-700 disabled:opacity-50"
          >
            {isSubmitting ? 'Signing in...' : 'Sign in'}
          </button>
        </form>

        <div className="mt-5 border-t border-slate-100 pt-4">
          <p className="mb-2 text-center text-xs font-medium text-slate-400">Quick-fill demo accounts</p>
          <div className="flex justify-center gap-2">
            {DEMO_ACCOUNTS.map((acc) => (
              <button
                key={acc.label}
                type="button"
                onClick={() => fillDemo(acc.email, acc.password)}
                className="rounded-lg border border-slate-200 bg-slate-50 px-2.5 py-1 text-xs font-medium text-slate-600 transition-colors hover:border-indigo-300 hover:bg-indigo-50 hover:text-indigo-700"
              >
                {acc.label}
              </button>
            ))}
          </div>
        </div>

        <p className="mt-5 text-center text-sm text-slate-600">
          New student?{' '}
          <Link to="/register" className="font-semibold text-indigo-600 hover:underline">
            Create an account
          </Link>
        </p>
      </div>
    </div>
  );
}
