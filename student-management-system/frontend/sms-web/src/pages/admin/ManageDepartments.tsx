import { useCallback, useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { courseApi } from '../../api/courseApi';
import { AlertBanner } from '../../components/AlertBanner';
import { departmentSchema, type DepartmentFormValues } from '../../schemas/courseSchemas';
import type { DepartmentResponse } from '../../types/course';
import { parseApiError } from '../../utils/errors';

export function ManageDepartments() {
  const [departments, setDepartments] = useState<DepartmentResponse[]>([]);
  const [editing, setEditing] = useState<DepartmentResponse | null>(null);
  const [banner, setBanner] = useState<{ variant: 'success' | 'error'; message: string } | null>(null);

  const form = useForm<DepartmentFormValues>({ resolver: zodResolver(departmentSchema) });

  const loadDepartments = useCallback(async () => {
    try {
      setDepartments(await courseApi.listDepartments());
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  }, []);

  useEffect(() => {
    loadDepartments();
  }, [loadDepartments]);

  const onSubmit = async (values: DepartmentFormValues) => {
    setBanner(null);
    try {
      if (editing) {
        await courseApi.updateDepartment(editing.id, values);
        setBanner({ variant: 'success', message: `Updated ${values.code}.` });
      } else {
        await courseApi.createDepartment(values);
        setBanner({ variant: 'success', message: `Created ${values.code}.` });
      }
      setEditing(null);
      form.reset({ code: '', name: '', hodFacultyId: undefined });
      await loadDepartments();
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  };

  const handleDeactivate = async (id: number) => {
    try {
      await courseApi.deactivateDepartment(id);
      setBanner({ variant: 'success', message: 'Department deactivated.' });
      await loadDepartments();
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Manage Departments</h1>

      {banner && <AlertBanner variant={banner.variant} message={banner.message} onDismiss={() => setBanner(null)} />}

      <form onSubmit={form.handleSubmit(onSubmit)} className="grid grid-cols-1 gap-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm sm:grid-cols-4">
        <input {...form.register('code')} placeholder="Code (e.g. CSE)" className="rounded-lg border border-slate-300 px-3 py-2 text-sm" />
        <input {...form.register('name')} placeholder="Department Name" className="rounded-lg border border-slate-300 px-3 py-2 text-sm sm:col-span-2" />
        <button type="submit" disabled={form.formState.isSubmitting} className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700">
          {editing ? 'Update Department' : 'Add Department'}
        </button>
      </form>

      <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-sm">
        <table className="min-w-full divide-y divide-slate-200 text-sm">
          <thead className="bg-slate-50">
            <tr>
              <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Code</th>
              <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Name</th>
              <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Status</th>
              <th className="px-4 py-3 text-right text-xs font-semibold uppercase text-slate-500">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {departments.map((d) => (
              <tr key={d.id}>
                <td className="px-4 py-3 font-medium">{d.code}</td>
                <td className="px-4 py-3">{d.name}</td>
                <td className="px-4 py-3">{d.active ? 'Active' : 'Inactive'}</td>
                <td className="space-x-2 px-4 py-3 text-right">
                  <button
                    type="button"
                    onClick={() => {
                      setEditing(d);
                      form.reset({ code: d.code, name: d.name, hodFacultyId: d.hodFacultyId });
                    }}
                    className="rounded border border-slate-200 px-2.5 py-1 text-xs font-medium text-slate-700"
                  >
                    Edit
                  </button>
                  {d.active && (
                    <button
                      type="button"
                      onClick={() => handleDeactivate(d.id)}
                      className="rounded border border-rose-200 px-2.5 py-1 text-xs font-medium text-rose-700"
                    >
                      Deactivate
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
