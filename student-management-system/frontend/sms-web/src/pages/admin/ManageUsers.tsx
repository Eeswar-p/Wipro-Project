import { useCallback, useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Plus } from 'lucide-react';
import { authApi } from '../../api/authApi';
import { userApi } from '../../api/userApi';
import { AlertBanner } from '../../components/AlertBanner';
import { DataTable, type Column } from '../../components/DataTable';
import { adminCreateAccountSchema, type AdminCreateAccountValues } from '../../schemas/authSchemas';
import type { UserResponse, UserStatus } from '../../types/user';
import { parseApiError } from '../../utils/errors';

export function ManageUsers() {
  const [users, setUsers] = useState<UserResponse[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);
  const [roleFilter, setRoleFilter] = useState('');
  const [statusFilter, setStatusFilter] = useState<UserStatus | ''>('');
  const [q, setQ] = useState('');
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [banner, setBanner] = useState<{ variant: 'success' | 'error'; message: string } | null>(null);

  const form = useForm<AdminCreateAccountValues>({
    resolver: zodResolver(adminCreateAccountSchema),
    defaultValues: { role: 'ROLE_FACULTY' },
  });

  const loadUsers = useCallback(async () => {
    setLoading(true);
    try {
      const res = await userApi.list({
        role: roleFilter || undefined,
        status: statusFilter || undefined,
        q: q || undefined,
        page,
        size: 20,
      });
      setUsers(res.content);
      setTotalPages(res.totalPages);
      setTotalElements(res.totalElements);
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    } finally {
      setLoading(false);
    }
  }, [page, q, roleFilter, statusFilter]);

  useEffect(() => {
    loadUsers();
  }, [loadUsers]);

  const handleToggleStatus = async (u: UserResponse) => {
    const nextStatus: UserStatus = u.status === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE';
    try {
      await userApi.updateStatus(u.id, nextStatus);
      setBanner({ variant: 'success', message: `User ${u.email} set to ${nextStatus}.` });
      await loadUsers();
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  };

  const onCreateAccount = async (values: AdminCreateAccountValues) => {
    try {
      await authApi.register({
        email: values.email,
        password: values.password,
        fullName: values.fullName,
        phone: values.phone || undefined,
        departmentId: values.departmentId,
        batchYear: values.batchYear,
        role: values.role,
      });
      setShowModal(false);
      form.reset({ role: 'ROLE_FACULTY' });
      setBanner({ variant: 'success', message: `Account created for ${values.email}.` });
      await loadUsers();
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  };

  const columns: Column<UserResponse>[] = [
    { key: 'fullName', header: 'Name', render: (u) => <span className="font-medium text-slate-900">{u.fullName}</span> },
    { key: 'email', header: 'Email', render: (u) => u.email },
    { key: 'role', header: 'Role', render: (u) => u.role.replace('ROLE_', '') },
    {
      key: 'status',
      header: 'Status',
      render: (u) => (
        <span
          className={`rounded-full px-2.5 py-0.5 text-xs font-medium ${
            u.status === 'ACTIVE' ? 'bg-emerald-100 text-emerald-700' : 'bg-rose-100 text-rose-700'
          }`}
        >
          {u.status}
        </span>
      ),
    },
    {
      key: 'actions',
      header: 'Actions',
      render: (u) => (
        <button
          type="button"
          onClick={() => handleToggleStatus(u)}
          className="rounded-md border border-slate-200 px-2.5 py-1 text-xs font-medium text-slate-700 hover:bg-slate-50"
        >
          {u.status === 'ACTIVE' ? 'Suspend' : 'Activate'}
        </button>
      ),
    },
  ];

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-900">Manage Users</h1>
        <button
          type="button"
          onClick={() => setShowModal(true)}
          className="inline-flex items-center gap-1.5 rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700"
        >
          <Plus className="h-4 w-4" /> Create Faculty / Admin
        </button>
      </div>

      {banner && <AlertBanner variant={banner.variant} message={banner.message} onDismiss={() => setBanner(null)} />}

      <div className="flex flex-wrap gap-3">
        <select
          value={roleFilter}
          onChange={(e) => {
            setPage(0);
            setRoleFilter(e.target.value);
          }}
          className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
        >
          <option value="">All Roles</option>
          <option value="ROLE_STUDENT">Student</option>
          <option value="ROLE_FACULTY">Faculty</option>
          <option value="ROLE_ADMIN">Admin</option>
        </select>
        <select
          value={statusFilter}
          onChange={(e) => {
            setPage(0);
            setStatusFilter(e.target.value as UserStatus | '');
          }}
          className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm"
        >
          <option value="">All Statuses</option>
          <option value="ACTIVE">ACTIVE</option>
          <option value="SUSPENDED">SUSPENDED</option>
        </select>
      </div>

      <DataTable
        columns={columns}
        data={users}
        loading={loading}
        searchValue={q}
        onSearchChange={(val) => {
          setPage(0);
          setQ(val);
        }}
        searchPlaceholder="Search by name or email..."
        page={page}
        totalPages={totalPages}
        totalElements={totalElements}
        onPageChange={setPage}
      />

      {showModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="w-full max-w-md rounded-xl bg-white p-6 shadow-xl">
            <h2 className="text-lg font-semibold text-slate-900">Create Account</h2>
            <form onSubmit={form.handleSubmit(onCreateAccount)} className="mt-4 space-y-3">
              <div>
                <label className="block text-sm font-medium text-slate-700">Role</label>
                <select {...form.register('role')} className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm">
                  <option value="ROLE_FACULTY">ROLE_FACULTY</option>
                  <option value="ROLE_ADMIN">ROLE_ADMIN</option>
                  <option value="ROLE_STUDENT">ROLE_STUDENT</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700">Full Name</label>
                <input {...form.register('fullName')} className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm" />
                {form.formState.errors.fullName && <p className="text-xs text-rose-600">{form.formState.errors.fullName.message}</p>}
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700">Email</label>
                <input type="email" {...form.register('email')} className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm" />
                {form.formState.errors.email && <p className="text-xs text-rose-600">{form.formState.errors.email.message}</p>}
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700">Password</label>
                <input type="password" {...form.register('password')} className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm" />
                {form.formState.errors.password && <p className="text-xs text-rose-600">{form.formState.errors.password.message}</p>}
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700">Department ID (optional)</label>
                <input type="number" {...form.register('departmentId')} className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm" />
              </div>
              <div className="flex justify-end gap-2 pt-2">
                <button type="button" onClick={() => setShowModal(false)} className="rounded-lg border border-slate-200 px-4 py-2 text-sm">
                  Cancel
                </button>
                <button type="submit" disabled={form.formState.isSubmitting} className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white">
                  Create
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
