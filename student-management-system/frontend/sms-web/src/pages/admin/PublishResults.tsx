import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { resultApi } from '../../api/resultApi';
import { AlertBanner } from '../../components/AlertBanner';
import { ConfirmModal } from '../../components/ConfirmModal';
import { publishResultsSchema, type PublishResultsFormValues } from '../../schemas/resultSchemas';
import type { SemesterSummaryResponse } from '../../types/result';
import { parseApiError } from '../../utils/errors';
import { formatGpa } from '../../utils/gpa';

export function PublishResults() {
  const [pendingValues, setPendingValues] = useState<PublishResultsFormValues | null>(null);
  const [summaries, setSummaries] = useState<SemesterSummaryResponse[]>([]);
  const [banner, setBanner] = useState<{ variant: 'success' | 'error'; message: string } | null>(null);
  const [publishing, setPublishing] = useState(false);

  const form = useForm<PublishResultsFormValues>({
    resolver: zodResolver(publishResultsSchema),
    defaultValues: { academicTerm: '2026-FALL', semester: 1 },
  });

  const handleConfirmPublish = async () => {
    if (!pendingValues) return;
    setPublishing(true);
    setBanner(null);
    try {
      const res = await resultApi.publish(pendingValues);
      setSummaries(res);
      setBanner({ variant: 'success', message: `Published results for ${res.length} student(s).` });
      setPendingValues(null);
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
      setPendingValues(null);
    } finally {
      setPublishing(false);
    }
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Publish Results</h1>

      {banner && <AlertBanner variant={banner.variant} message={banner.message} onDismiss={() => setBanner(null)} />}

      <form
        onSubmit={form.handleSubmit((vals) => setPendingValues(vals))}
        className="grid grid-cols-1 gap-4 rounded-xl border border-slate-200 bg-white p-6 shadow-sm sm:grid-cols-4"
      >
        <div>
          <label className="block text-xs font-semibold uppercase text-slate-500">Academic Term</label>
          <input {...form.register('academicTerm')} className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div>
          <label className="block text-xs font-semibold uppercase text-slate-500">Semester</label>
          <input type="number" min={1} max={10} {...form.register('semester')} className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div>
          <label className="block text-xs font-semibold uppercase text-slate-500">Offering ID (optional)</label>
          <input type="number" {...form.register('offeringId')} className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm" />
        </div>
        <div className="flex items-end">
          <button type="submit" className="w-full rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700">
            Publish Results
          </button>
        </div>
      </form>

      {summaries.length > 0 && (
        <div className="overflow-x-auto rounded-xl border border-slate-200 bg-white shadow-sm">
          <table className="min-w-full divide-y divide-slate-200 text-sm">
            <thead className="bg-slate-50">
              <tr>
                <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Student ID</th>
                <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">SGPA</th>
                <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">CGPA</th>
                <th className="px-4 py-3 text-left text-xs font-semibold uppercase text-slate-500">Outcome</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {summaries.map((s) => (
                <tr key={s.id}>
                  <td className="px-4 py-3 font-medium">#{s.studentId}</td>
                  <td className="px-4 py-3">{formatGpa(s.sgpa)}</td>
                  <td className="px-4 py-3">{formatGpa(s.cgpa)}</td>
                  <td className="px-4 py-3">{s.resultStatus}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <ConfirmModal
        open={Boolean(pendingValues)}
        title="Confirm Result Publication"
        message={`Publish all draft results for ${pendingValues?.academicTerm ?? ''} Semester ${pendingValues?.semester ?? ''}? Published results cannot be edited.`}
        confirmLabel="Publish Now"
        loading={publishing}
        onConfirm={handleConfirmPublish}
        onCancel={() => setPendingValues(null)}
      />
    </div>
  );
}
