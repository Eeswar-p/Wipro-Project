import { useState } from 'react';

const STUDENTS = [
  { studentId: 101, studentName: 'Aarav Sharma', department: 'CSE', email: 'aarav@example.com', marks: 88.5 },
  { studentId: 102, studentName: 'Priya Nair', department: 'ECE', email: 'priya@example.com', marks: 91.0 },
  { studentId: 103, studentName: 'Rohan Verma', department: 'IT', email: 'rohan@example.com', marks: 76.5 },
  { studentId: 104, studentName: 'Sneha Iyer', department: 'CSE', email: 'sneha@example.com', marks: 95.0 },
  { studentId: 105, studentName: 'Karthik Rao', department: 'MECH', email: 'karthik@example.com', marks: 82.0 },
];

function App() {
  const [count, setCount] = useState(0);
  const [marksText, setMarksText] = useState('');
  const [search, setSearch] = useState('');

  const marks = marksText
    .split(',')
    .map((value) => Number(value.trim()))
    .filter((value) => Number.isFinite(value));
  const total = marks.reduce((sum, mark) => sum + mark, 0);
  const average = marks.length ? total / marks.length : 0;
  const visibleStudents = STUDENTS.filter((student) =>
    `${student.studentName} ${student.department}`
      .toLowerCase()
      .includes(search.toLowerCase()),
  );

  return (
    <div style={{ maxWidth: '1000px', margin: '0 auto', padding: '24px', fontFamily: 'system-ui, sans-serif' }}>
      <h1>React Props and State</h1>

      <section>
        <h2>Counter</h2>
        <button type="button" onClick={() => setCount((value) => value - 1)}>-</button>
        <strong style={{ margin: '0 12px' }}>{count}</strong>
        <button type="button" onClick={() => setCount((value) => value + 1)}>+</button>
      </section>

      <section>
        <h2>Marks Calculator</h2>
        <input
          value={marksText}
          onChange={(event) => setMarksText(event.target.value)}
          placeholder="Enter comma-separated marks"
        />
        <p>Total: {total}</p>
        <p>Average: {average.toFixed(2)}</p>
        <p><strong>{average >= 40 ? 'Pass' : 'Fail'}</strong></p>
      </section>

      <section>
        <h2>Student Search</h2>
        <input
          value={search}
          onChange={(event) => setSearch(event.target.value)}
          placeholder="Search name or department"
        />
        {visibleStudents.map((student) => (
          <article key={student.studentId} style={{ border: '1px solid #ddd', margin: '8px 0', padding: '12px' }}>
            <strong>{student.studentName}</strong> ({student.studentId})
            <div>{student.department} - {student.marks}</div>
          </article>
        ))}
      </section>
    </div>
  );
}

export default App;
