import { useCallback, useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { studentApi } from '../../api/studentApi';
import { userApi } from '../../api/userApi';
import { AlertBanner } from '../../components/AlertBanner';
import {
  studentGuardianSchema,
  userProfileSchema,
  type StudentGuardianFormValues,
  type UserProfileFormValues,
} from '../../schemas/profileSchemas';
import type { StudentResponse } from '../../types/student';
import { parseApiError } from '../../utils/errors';

export function StudentProfile() {
  const [student, setStudent] = useState<StudentResponse | null>(null);
  const [banner, setBanner] = useState<{ variant: 'success' | 'error'; message: string } | null>(null);
  const [loading, setLoading] = useState(true);

  const userForm = useForm<UserProfileFormValues>({ resolver: zodResolver(userProfileSchema) });
  const guardianForm = useForm<StudentGuardianFormValues>({ resolver: zodResolver(studentGuardianSchema) });

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const [userRes, studentRes] = await Promise.all([userApi.getMe(), studentApi.getMe()]);
      setStudent(studentRes);
      userForm.reset({
        fullName: userRes.fullName,
        phone: userRes.phone ?? '',
        avatarUrl: userRes.avatarUrl ?? '',
      });
      guardianForm.reset({
        guardianName: studentRes.guardianName ?? '',
        guardianPhone: studentRes.guardianPhone ?? '',
      });
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    } finally {
      setLoading(false);
    }
  }, [guardianForm, userForm]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const onSaveUser = async (values: UserProfileFormValues) => {
    setBanner(null);
    try {
      await userApi.updateMe({
        fullName: values.fullName,
        phone: values.phone || undefined,
        avatarUrl: values.avatarUrl || undefined,
      });
      setBanner({ variant: 'success', message: 'User profile updated.' });
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  };

  const onSaveGuardian = async (values: StudentGuardianFormValues) => {
    setBanner(null);
    try {
      const updated = await studentApi.updateMe({
        guardianName: values.guardianName || undefined,
        guardianPhone: values.guardianPhone || undefined,
      });
      setStudent(updated);
      setBanner({ variant: 'success', message: 'Guardian contact details updated.' });
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  };

  if (loading) return <div className="p-6 text-sm text-slate-500">Loading profile...</div>;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Student Profile</h1>

      {banner && <AlertBanner variant={banner.variant} message={banner.message} onDismiss={() => setBanner(null)} />}

      {student && (
        <div className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
          <h2 className="text-base font-semibold text-slate-900">Academic Identity (Read-only)</h2>
          <dl className="mt-4 grid grid-cols-1 gap-4 text-sm sm:grid-cols-3">
            <div>
              <dt className="text-slate-500">Roll Number</dt>
              <dd className="font-medium text-slate-900">{student.rollNumber}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Email</dt>
              <dd className="font-medium text-slate-900">{student.email}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Batch Year</dt>
              <dd className="font-medium text-slate-900">{student.batchYear ?? '—'}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Department ID</dt>
              <dd className="font-medium text-slate-900">{student.departmentId ?? 'Unassigned'}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Current Semester</dt>
              <dd className="font-medium text-slate-900">{student.currentSemester}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Academic Status</dt>
              <dd className="font-medium text-slate-900">{student.academicStatus}</dd>
            </div>
          </dl>
        </div>
      )}

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <form onSubmit={userForm.handleSubmit(onSaveUser)} className="space-y-4 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
          <h2 className="text-base font-semibold text-slate-900">Personal Info</h2>
          <div>
            <label className="block text-sm font-medium text-slate-700">Full Name</label>
            <input
              {...userForm.register('fullName')}
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
            {userForm.formState.errors.fullName && (
              <p className="mt-1 text-xs text-rose-600">{userForm.formState.errors.fullName.message}</p>
            )}
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700">Phone</label>
            <input
              {...userForm.register('phone')}
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700">Avatar URL</label>
            <input
              {...userForm.register('avatarUrl')}
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <button
            type="submit"
            disabled={userForm.formState.isSubmitting}
            className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
          >
            Save Personal Info
          </button>
        </form>

        <form onSubmit={guardianForm.handleSubmit(onSaveGuardian)} className="space-y-4 rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
          <h2 className="text-base font-semibold text-slate-900">Guardian Contact</h2>
          <div>
            <label className="block text-sm font-medium text-slate-700">Guardian Name</label>
            <input
              {...guardianForm.register('guardianName')}
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700">Guardian Phone</label>
            <input
              {...guardianForm.register('guardianPhone')}
              className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <button
            type="submit"
            disabled={guardianForm.formState.isSubmitting}
            className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 disabled:opacity-50"
          >
            Save Guardian Contact
          </button>
        </form>
      </div>
    </div>
  );
}
