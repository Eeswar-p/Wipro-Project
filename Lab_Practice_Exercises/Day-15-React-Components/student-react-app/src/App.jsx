import { useState } from 'react';
import Header from './components/Header';
import Footer from './components/Footer';
import StudentList from './components/StudentList';
import StudentDetails from './components/StudentDetails';

const STUDENTS = [
  { studentId: 101, studentName: 'Aarav Sharma', department: 'CSE', email: 'aarav@example.com', marks: 88.5 },
  { studentId: 102, studentName: 'Priya Nair', department: 'ECE', email: 'priya@example.com', marks: 91.0 },
  { studentId: 103, studentName: 'Rohan Verma', department: 'IT', email: 'rohan@example.com', marks: 76.5 },
  { studentId: 104, studentName: 'Sneha Iyer', department: 'CSE', email: 'sneha@example.com', marks: 95.0 },
  { studentId: 105, studentName: 'Karthik Rao', department: 'MECH', email: 'karthik@example.com', marks: 82.0 },
];

function App() {
  const [selectedStudent, setSelectedStudent] = useState(STUDENTS[0]);

  return (
    <div style={{ fontFamily: 'system-ui, sans-serif', minHeight: '100vh', display: 'flex', flexDirection: 'column', color: '#111827' }}>
      <Header />
      <main style={{ flex: 1, maxWidth: '1000px', width: '100%', margin: '0 auto', padding: '1.5rem' }}>
        <StudentList
          students={STUDENTS}
          selectedId={selectedStudent.studentId}
          onSelect={setSelectedStudent}
        />
        <StudentDetails student={selectedStudent} />
      </main>
      <Footer />
    </div>
  );
}

export default App;
