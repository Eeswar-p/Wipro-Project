import { useEffect, useState } from 'react';
import { apiCreateStudent, apiDeleteStudent, apiListStudents, apiUpdateStudent, SEED_STUDENTS } from './api/studentApi';

const EMPTY = { studentName: '', department: 'CSE', email: '', marks: '' };

function App() {
  const [students, setStudents] = useState(SEED_STUDENTS);
  const [offlineMode, setOfflineMode] = useState(false);
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);
  const [search, setSearch] = useState('');
  const [deptFilter, setDeptFilter] = useState('ALL');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    const init = async () => {
      setLoading(true);
      try {
        const data = await apiListStudents();
        setStudents(data);
        setOfflineMode(false);
      } catch {
        setOfflineMode(true);
        setError('Backend unreachable — running in local demo mode.');
      } finally {
        setLoading(false);
      }
    };
    init();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const payload = {
      studentName: form.studentName.trim(),
      department: form.department,
      email: form.email.trim(),
      marks: Number(form.marks),
    };
    if (!payload.studentName || !payload.email || Number.isNaN(payload.marks)) return;

    if (offlineMode) {
      if (editingId != null) {
        setStudents((prev) => prev.map((s) => (s.studentId === editingId ? { ...payload, studentId: editingId } : s)));
      } else {
        const nextId = students.reduce((m, s) => Math.max(m, s.studentId), 0) + 1;
        setStudents((prev) => [...prev, { ...payload, studentId: nextId }]);
      }
      setForm(EMPTY);
      setEditingId(null);
      return;
    }

    setLoading(true);
    try {
      if (editingId != null) {
        const updated = await apiUpdateStudent(editingId, payload);
        setStudents((prev) => prev.map((s) => (s.studentId === editingId ? updated : s)));
      } else {
        const created = await apiCreateStudent(payload);
        setStudents((prev) => [...prev, created]);
      }
      setForm(EMPTY);
      setEditingId(null);
      setError('');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id) => {
    if (offlineMode) {
      setStudents((prev) => prev.filter((s) => s.studentId !== id));
      return;
    }
    setLoading(true);
    try {
      await apiDeleteStudent(id);
      setStudents((prev) => prev.filter((s) => s.studentId !== id));
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const filtered = students.filter((s) => {
    const matchesSearch = s.studentName.toLowerCase().includes(search.toLowerCase()) ||
      s.email.toLowerCase().includes(search.toLowerCase());
    const matchesDept = deptFilter === 'ALL' || s.department === deptFilter;
    return matchesSearch && matchesDept;
  });

  const avgMarks = filtered.length
    ? (filtered.reduce((sum, s) => sum + Number(s.marks), 0) / filtered.length).toFixed(1)
    : '0.0';

  return (
    <div style={{ fontFamily: 'system-ui, sans-serif', color: '#111827', minHeight: '100vh', backgroundColor: '#f9fafb' }}>
      <header style={{ backgroundColor: '#1e3a8a', color: '#fff', padding: '1rem 2rem' }}>
        <h1 style={{ margin: 0, fontSize: '1.5rem' }}>Student Management Mini-Project (React)</h1>
        <p style={{ margin: '0.25rem 0 0', opacity: 0.9 }}>
          Mode: {offlineMode ? 'Local Demo' : 'Connected to Spring Boot API'}
        </p>
      </header>

      <main style={{ maxWidth: '1000px', margin: '0 auto', padding: '1.5rem', textAlign: 'left' }}>
        {error && <div style={{ padding: '0.6rem 0.9rem', backgroundColor: '#fef3c7', borderRadius: '6px', marginBottom: '1rem' }}>{error}</div>}
        {loading && <p>Loading...</p>}

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '1rem', marginBottom: '1rem' }}>
          <div style={{ background: '#fff', padding: '1rem', borderRadius: '8px', border: '1px solid #e5e7eb' }}>
            <div style={{ color: '#6b7280', fontSize: '0.85rem' }}>Visible Students</div>
            <div style={{ fontSize: '1.5rem', fontWeight: 700 }}>{filtered.length}</div>
          </div>
          <div style={{ background: '#fff', padding: '1rem', borderRadius: '8px', border: '1px solid #e5e7eb' }}>
            <div style={{ color: '#6b7280', fontSize: '0.85rem' }}>Average Marks</div>
            <div style={{ fontSize: '1.5rem', fontWeight: 700 }}>{avgMarks}%</div>
          </div>
          <div style={{ background: '#fff', padding: '1rem', borderRadius: '8px', border: '1px solid #e5e7eb' }}>
            <div style={{ color: '#6b7280', fontSize: '0.85rem' }}>Passed (&ge; 40%)</div>
            <div style={{ fontSize: '1.5rem', fontWeight: 700 }}>{filtered.filter((s) => s.marks >= 40).length}</div>
          </div>
        </div>

        <form onSubmit={handleSubmit} style={{ display: 'grid', gridTemplateColumns: '2fr 1fr 2fr 1fr auto', gap: '0.5rem', marginBottom: '1rem' }}>
          <input required placeholder="Student Name" value={form.studentName} onChange={(e) => setForm({ ...form, studentName: e.target.value })} />
          <select value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })}>
            <option value="CSE">CSE</option>
            <option value="ECE">ECE</option>
            <option value="IT">IT</option>
            <option value="MECH">MECH</option>
          </select>
          <input required type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          <input required type="number" min="0" max="100" step="0.1" placeholder="Marks" value={form.marks} onChange={(e) => setForm({ ...form, marks: e.target.value })} />
          <button type="submit">{editingId != null ? 'Update' : 'Add'}</button>
        </form>

        <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
          <input type="search" placeholder="Search name or email..." value={search} onChange={(e) => setSearch(e.target.value)} style={{ flex: 1, padding: '0.4rem' }} />
          <select value={deptFilter} onChange={(e) => setDeptFilter(e.target.value)}>
            <option value="ALL">All Departments</option>
            <option value="CSE">CSE</option>
            <option value="ECE">ECE</option>
            <option value="IT">IT</option>
            <option value="MECH">MECH</option>
          </select>
        </div>

        <table style={{ width: '100%', borderCollapse: 'collapse', backgroundColor: '#fff' }}>
          <thead>
            <tr style={{ backgroundColor: '#f3f4f6' }}>
              <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>ID</th>
              <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Name</th>
              <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Dept</th>
              <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Email</th>
              <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Marks</th>
              <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Status</th>
              <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map((s) => (
              <tr key={s.studentId}>
                <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>{s.studentId}</td>
                <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>{s.studentName}</td>
                <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>{s.department}</td>
                <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>{s.email}</td>
                <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>{s.marks}%</td>
                <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>{s.marks >= 40 ? 'Pass' : 'Fail'}</td>
                <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>
                  <button type="button" onClick={() => { setEditingId(s.studentId); setForm({ studentName: s.studentName, department: s.department, email: s.email, marks: String(s.marks) }); }}>Edit</button>{' '}
                  <button type="button" onClick={() => handleDelete(s.studentId)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </main>
    </div>
  );
}

export default App;
