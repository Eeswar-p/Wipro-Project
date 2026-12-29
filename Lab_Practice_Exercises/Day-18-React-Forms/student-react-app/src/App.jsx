import { useState } from 'react';
import ControlledStudentForm from './components/ControlledStudentForm';
import UncontrolledStudentForm from './components/UncontrolledStudentForm';

function App() {
  const [students, setStudents] = useState([]);

  const handleAddStudent = (student) => {
    setStudents((prev) => [{ ...student, id: Date.now() }, ...prev]);
  };

  return (
    <main style={{ fontFamily: 'system-ui, sans-serif', maxWidth: '800px', margin: '0 auto', padding: '1.5rem', color: '#111827' }}>
      <h1>Day 18: Composable Components &amp; Form Handling</h1>
      <ControlledStudentForm onSubmitStudent={handleAddStudent} />
      <UncontrolledStudentForm onSubmitStudent={handleAddStudent} />

      <section style={{ marginTop: '1.5rem', textAlign: 'left' }}>
        <h2>Submitted Student Details ({students.length})</h2>
        {students.length === 0 ? (
          <p>No students submitted yet.</p>
        ) : (
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr style={{ backgroundColor: '#f3f4f6' }}>
                <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Name</th>
                <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Roll No</th>
                <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Email</th>
                <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Dept</th>
                <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Gender</th>
                <th style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>Mode</th>
              </tr>
            </thead>
            <tbody>
              {students.map((s) => (
                <tr key={s.id}>
                  <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>{s.studentName}</td>
                  <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>{s.rollNumber}</td>
                  <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>{s.email}</td>
                  <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>{s.department}</td>
                  <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>{s.gender}</td>
                  <td style={{ border: '1px solid #d1d5db', padding: '0.5rem' }}>{s.mode}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </main>
  );
}

export default App;
