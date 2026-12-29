import { useEffect, useState } from 'react';
import { createStudent, deleteStudent, fetchStudents, updateStudent } from './api/studentApi';

const EMPTY = { studentName: '', department: '', email: '', marks: '' };

function App() {
  const [students, setStudents] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const loadStudents = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await fetchStudents();
      setStudents(data);
    } catch (err) {
      setError(`${err.message}. Start the Spring Boot backend on port 8080 (or set VITE_API_URL).`);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadStudents();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    const payload = { ...form, marks: Number(form.marks) };
    try {
      if (editingId != null) {
        await updateStudent(editingId, payload);
      } else {
        await createStudent(payload);
      }
      setForm(EMPTY);
      setEditingId(null);
      await loadStudents();
    } catch (err) {
      setError(err.message);
      setLoading(false);
    }
  };

  const handleEdit = (s) => {
    setEditingId(s.studentId);
    setForm({
      studentName: s.studentName,
      department: s.department,
      email: s.email,
      marks: String(s.marks),
    });
  };

  const handleDelete = async (id) => {
    setLoading(true);
    setError('');
    try {
      await deleteStudent(id);
      await loadStudents();
    } catch (err) {
      setError(err.message);
      setLoading(false);
    }
  };

  const filtered = students.filter(
    (s) =>
      s.studentName?.toLowerCase().includes(search.toLowerCase()) ||
      s.department?.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <main style={{ fontFamily: 'system-ui, sans-serif', maxWidth: '900px', margin: '0 auto', padding: '1.5rem', color: '#111827', textAlign: 'left' }}>
      <h1>Day 22: React &amp; Spring Boot Backend Integration</h1>

      {error && (
        <div style={{ padding: '0.75rem', backgroundColor: '#fee2e2', color: '#991b1b', borderRadius: '8px', marginBottom: '1rem' }}>
          <strong>Error:</strong> {error}
        </div>
      )}
      {loading && <p style={{ color: '#1d4ed8' }}>Loading...</p>}

      <form onSubmit={handleSubmit} style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(160px, 1fr))', gap: '0.5rem', marginBottom: '1rem' }}>
        <input required placeholder="Name" value={form.studentName} onChange={(e) => setForm({ ...form, studentName: e.target.value })} />
        <input required placeholder="Department" value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} />
        <input required type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
        <input required type="number" min="0" max="100" step="0.1" placeholder="Marks" value={form.marks} onChange={(e) => setForm({ ...form, marks: e.target.value })} />
        <button type="submit">{editingId != null ? 'Update Student' : 'Add Student'}</button>
        {editingId != null && (
          <button type="button" onClick={() => { setEditingId(null); setForm(EMPTY); }}>Cancel</button>
        )}
      </form>

      <input
        type="search"
        placeholder="Search by name or department..."
        value={search}
        onChange={(e) => setSearch(e.target.value)}
        style={{ width: '100%', maxWidth: '320px', padding: '0.4rem 0.6rem', marginBottom: '1rem' }}
      />

      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr style={{ backgroundColor: '#f3f4f6' }}>
            <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>ID</th>
            <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Name</th>
            <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Department</th>
            <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Email</th>
            <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Marks</th>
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
              <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>{s.marks}</td>
              <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>
                <button type="button" onClick={() => handleEdit(s)}>Edit</button>{' '}
                <button type="button" onClick={() => handleDelete(s.studentId)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </main>
  );
}

export default App;
