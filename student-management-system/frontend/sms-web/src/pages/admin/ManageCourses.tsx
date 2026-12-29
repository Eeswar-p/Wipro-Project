import { useCallback, useEffect, useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { courseApi } from '../../api/courseApi';
import { AlertBanner } from '../../components/AlertBanner';
import { courseSchema, offeringSchema, type CourseFormValues, type OfferingFormValues } from '../../schemas/courseSchemas';
import type { CourseResponse, DepartmentResponse, OfferingResponse } from '../../types/course';
import { parseApiError } from '../../utils/errors';

export function ManageCourses() {
  const [tab, setTab] = useState<'courses' | 'offerings'>('courses');
  const [departments, setDepartments] = useState<DepartmentResponse[]>([]);
  const [courses, setCourses] = useState<CourseResponse[]>([]);
  const [offerings, setOfferings] = useState<OfferingResponse[]>([]);
  const [banner, setBanner] = useState<{ variant: 'success' | 'error'; message: string } | null>(null);

  const courseForm = useForm<CourseFormValues>({
    resolver: zodResolver(courseSchema),
    defaultValues: { credits: 3, semester: 1 },
  });
  const offeringForm = useForm<OfferingFormValues>({
    resolver: zodResolver(offeringSchema),
    defaultValues: { section: 'A', maxSeats: 60, enrollmentOpen: true },
  });

  const loadAll = useCallback(async () => {
    try {
      const [depts, crs, offs] = await Promise.all([
        courseApi.listDepartments(),
        courseApi.listCourses({ page: 0, size: 100 }),
        courseApi.listOfferings(),
      ]);
      setDepartments(depts);
      setCourses(crs.content);
      setOfferings(offs);
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const onCreateCourse = async (values: CourseFormValues) => {
    try {
      await courseApi.createCourse({ ...values, description: values.description || undefined });
      courseForm.reset({ credits: 3, semester: 1 });
      setBanner({ variant: 'success', message: `Course ${values.code} created.` });
      await loadAll();
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  };

  const onCreateOffering = async (values: OfferingFormValues) => {
    try {
      await courseApi.createOffering(values);
      offeringForm.reset({ section: 'A', maxSeats: 60, enrollmentOpen: true });
      setBanner({ variant: 'success', message: 'Course offering created.' });
      await loadAll();
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  };

  const handleToggleOffering = async (o: OfferingResponse) => {
    try {
      await courseApi.updateOfferingStatus(o.id, !o.enrollmentOpen);
      setBanner({ variant: 'success', message: `${o.courseCode} enrollment ${!o.enrollmentOpen ? 'opened' : 'closed'}.` });
      await loadAll();
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-slate-900">Courses &amp; Offerings</h1>
        <div className="inline-flex rounded-lg border border-slate-200 bg-white p-1">
          <button
            type="button"
            onClick={() => setTab('courses')}
            className={`rounded-md px-3 py-1.5 text-sm font-medium ${tab === 'courses' ? 'bg-indigo-600 text-white' : 'text-slate-600'}`}
          >
            Courses
          </button>
          <button
            type="button"
            onClick={() => setTab('offerings')}
            className={`rounded-md px-3 py-1.5 text-sm font-medium ${tab === 'offerings' ? 'bg-indigo-600 text-white' : 'text-slate-600'}`}
          >
            Offerings
          </button>
        </div>
      </div>

      {banner && <AlertBanner variant={banner.variant} message={banner.message} onDismiss={() => setBanner(null)} />}

      {tab === 'courses' && (
        <div className="space-y-5">
          <form onSubmit={courseForm.handleSubmit(onCreateCourse)} className="grid grid-cols-1 gap-3 rounded-xl border border-slate-200 bg-white p-5 shadow-sm sm:grid-cols-6">
            <select {...courseForm.register('departmentId')} className="rounded-lg border border-slate-300 px-3 py-2 text-sm">
              <option value="">Dept...</option>
              {departments.map((d) => (
                <option key={d.id} value={d.id}>{d.code}</option>
              ))}
            </select>
            <input {...courseForm.register('code')} placeholder="Code (CS101)" className="rounded-lg border border-slate-300 px-3 py-2 text-sm" />
            <input {...courseForm.register('title')} placeholder="Title" className="rounded-lg border border-slate-300 px-3 py-2 text-sm sm:col-span-2" />
            <input type="number" {...courseForm.register('credits')} placeholder="Credits" className="rounded-lg border border-slate-300 px-3 py-2 text-sm" />
            <button type="submit" className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white">Add Course</button>
          </form>

          <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-sm">
            <table className="min-w-full divide-y divide-slate-200 text-sm">
              <thead className="bg-slate-50">
                <tr>
                  <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Code</th>
                  <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Title</th>
                  <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Dept</th>
                  <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Credits / Sem</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {courses.map((c) => (
                  <tr key={c.id}>
                    <td className="px-4 py-3 font-medium">{c.code}</td>
                    <td className="px-4 py-3">{c.title}</td>
                    <td className="px-4 py-3">{c.departmentCode}</td>
                    <td className="px-4 py-3">{c.credits} cr • Sem {c.semester}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'offerings' && (
        <div className="space-y-5">
          <form onSubmit={offeringForm.handleSubmit(onCreateOffering)} className="grid grid-cols-1 gap-3 rounded-xl border border-slate-200 bg-white p-5 shadow-sm sm:grid-cols-5">
            <select {...offeringForm.register('courseId')} className="rounded-lg border border-slate-300 px-3 py-2 text-sm">
              <option value="">Course...</option>
              {courses.map((c) => (
                <option key={c.id} value={c.id}>{c.code} — {c.title}</option>
              ))}
            </select>
            <input {...offeringForm.register('academicTerm')} placeholder="2026-FALL" className="rounded-lg border border-slate-300 px-3 py-2 text-sm" />
            <input {...offeringForm.register('section')} placeholder="Section (A)" className="rounded-lg border border-slate-300 px-3 py-2 text-sm" />
            <input type="number" {...offeringForm.register('maxSeats')} placeholder="Max Seats" className="rounded-lg border border-slate-300 px-3 py-2 text-sm" />
            <button type="submit" className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white">Add Offering</button>
          </form>

          <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-sm">
            <table className="min-w-full divide-y divide-slate-200 text-sm">
              <thead className="bg-slate-50">
                <tr>
                  <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Course</th>
                  <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Term / Sec</th>
                  <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Seats</th>
                  <th className="px-4 py-3 text-right text-xs font-semibold uppercase text-slate-500">Enrollment</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {offerings.map((o) => (
                  <tr key={o.id}>
                    <td className="px-4 py-3 font-medium">{o.courseCode} — {o.courseTitle}</td>
                    <td className="px-4 py-3">{o.academicTerm} • {o.section}</td>
                    <td className="px-4 py-3">{o.enrolledCount} / {o.maxSeats}</td>
                    <td className="px-4 py-3 text-right">
                      <button
                        type="button"
                        onClick={() => handleToggleOffering(o)}
                        className={`rounded-full px-3 py-1 text-xs font-medium ${
                          o.enrollmentOpen ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-100 text-slate-600'
                        }`}
                      >
                        {o.enrollmentOpen ? 'Open (Click to Close)' : 'Closed (Click to Open)'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
