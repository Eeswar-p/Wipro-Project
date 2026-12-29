import { BrowserRouter, Link, Outlet, Route, Routes, useNavigate, useParams } from 'react-router-dom';

const STUDENTS = [
  { id: '101', name: 'Aarav Sharma', department: 'CSE', email: 'aarav@example.com', marks: 88.5 },
  { id: '102', name: 'Priya Nair', department: 'ECE', email: 'priya@example.com', marks: 91.0 },
  { id: '103', name: 'Rohan Verma', department: 'IT', email: 'rohan@example.com', marks: 76.5 },
];

function Home() {
  return (
    <section>
      <h2>Home</h2>
      <p>Day 21: Nested Routing, Dynamic Routing (<code>/students/:id</code>), and Node.js HTTP JSON Server.</p>
    </section>
  );
}

function StudentsLayout() {
  return (
    <section>
      <h2>Students (Nested Route Layout)</h2>
      <nav style={{ display: 'flex', gap: '0.75rem', marginBottom: '1rem' }}>
        {STUDENTS.map((s) => (
          <Link key={s.id} to={`/students/${s.id}`}>{s.name} (#{s.id})</Link>
        ))}
      </nav>
      <div style={{ border: '1px solid #d1d5db', borderRadius: '8px', padding: '1rem' }}>
        <Outlet />
      </div>
    </section>
  );
}

function StudentIndex() {
  return <p>Select a student above to view dynamic route details.</p>;
}

function StudentDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const student = STUDENTS.find((s) => s.id === id);

  if (!student) {
    return <p>Student with ID {id} not found.</p>;
  }

  return (
    <div>
      <h3 style={{ marginTop: 0 }}>{student.name}</h3>
      <p><strong>ID:</strong> {student.id}</p>
      <p><strong>Department:</strong> {student.department}</p>
      <p><strong>Email:</strong> {student.email}</p>
      <p><strong>Marks:</strong> {student.marks}%</p>
      <button type="button" onClick={() => navigate('/students')}>Back to Students</button>
    </div>
  );
}

function App() {
  return (
    <BrowserRouter>
      <div style={{ fontFamily: 'system-ui, sans-serif', color: '#111827' }}>
        <nav style={{ display: 'flex', gap: '1rem', padding: '0.75rem 1rem', backgroundColor: '#1e3a8a', color: '#fff' }}>
          <Link to="/" style={{ color: '#fff', textDecoration: 'none' }}>Home</Link>
          <Link to="/students" style={{ color: '#fff', textDecoration: 'none' }}>Students</Link>
        </nav>
        <main style={{ maxWidth: '800px', margin: '0 auto', padding: '1.5rem', textAlign: 'left' }}>
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/students" element={<StudentsLayout />}>
              <Route index element={<StudentIndex />} />
              <Route path=":id" element={<StudentDetail />} />
            </Route>
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  );
}

export default App;
