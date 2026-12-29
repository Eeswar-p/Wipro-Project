import { useCallback, useEffect, useState } from 'react';
import { courseApi } from '../../api/courseApi';
import { facultyApi } from '../../api/facultyApi';
import { AlertBanner } from '../../components/AlertBanner';
import { DataTable, type Column } from '../../components/DataTable';
import type { OfferingResponse } from '../../types/course';
import type { FacultyResponse } from '../../types/faculty';
import { parseApiError } from '../../utils/errors';

export function ManageFaculty() {
  const [facultyList, setFacultyList] = useState<FacultyResponse[]>([]);
  const [offerings, setOfferings] = useState<OfferingResponse[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [q, setQ] = useState('');
  const [loading, setLoading] = useState(true);
  const [assignTarget, setAssignTarget] = useState<FacultyResponse | null>(null);
  const [selectedOfferingId, setSelectedOfferingId] = useState<string>('');
  const [banner, setBanner] = useState<{ variant: 'success' | 'error'; message: string } | null>(null);

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const [facRes, offRes] = await Promise.all([
        facultyApi.list({ q: q || undefined, page, size: 20 }),
        courseApi.listOfferings(),
      ]);
      setFacultyList(facRes.content);
      setTotalPages(facRes.totalPages);
      setOfferings(offRes);
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    } finally {
      setLoading(false);
    }
  }, [page, q]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handleAssign = async () => {
    if (!assignTarget || !selectedOfferingId) return;
    try {
      await facultyApi.assignOffering(assignTarget.id, { offeringId: Number(selectedOfferingId) });
      setBanner({ variant: 'success', message: `Assigned offering #${selectedOfferingId} to ${assignTarget.fullName}.` });
      setAssignTarget(null);
      setSelectedOfferingId('');
    } catch (err) {
      setBanner({ variant: 'error', message: parseApiError(err).message });
    }
  };

  const columns: Column<FacultyResponse>[] = [
    { key: 'code', header: 'Code', render: (f) => <span className="font-medium">{f.employeeCode}</span> },
    { key: 'name', header: 'Full Name', render: (f) => f.fullName },
    { key: 'email', header: 'Email', render: (f) => f.email },
    { key: 'status', header: 'Status', render: (f) => f.status },
    {
      key: 'actions',
      header: 'Actions',
      render: (f) => (
        <button
          type="button"
          onClick={() => setAssignTarget(f)}
          className="rounded-md border border-indigo-200 bg-indigo-50 px-2.5 py-1 text-xs font-medium text-indigo-700 hover:bg-indigo-100"
        >
          Assign Offering
        </button>
      ),
    },
  ];

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">Manage Faculty</h1>

      {banner && <AlertBanner variant={banner.variant} message={banner.message} onDismiss={() => setBanner(null)} />}

      <DataTable
        columns={columns}
        data={facultyList}
        loading={loading}
        searchValue={q}
        onSearchChange={(v) => {
          setPage(0);
          setQ(v);
        }}
        searchPlaceholder="Search faculty..."
        page={page}
        totalPages={totalPages}
        onPageChange={setPage}
      />

      {assignTarget && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="w-full max-w-md rounded-xl bg-white p-6 shadow-xl">
            <h2 className="text-lg font-semibold text-slate-900">Assign Offering to {assignTarget.fullName}</h2>
            <select
              value={selectedOfferingId}
              onChange={(e) => setSelectedOfferingId(e.target.value)}
              className="mt-4 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            >
              <option value="">Select offering...</option>
              {offerings.map((o) => (
                <option key={o.id} value={o.id}>
                  {o.courseCode} — {o.courseTitle} ({o.academicTerm} Sec {o.section})
                </option>
              ))}
            </select>
            <div className="mt-5 flex justify-end gap-2">
              <button type="button" onClick={() => setAssignTarget(null)} className="rounded-lg border border-slate-200 px-4 py-2 text-sm">
                Cancel
              </button>
              <button type="button" onClick={handleAssign} className="rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white">
                Assign
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
