import withLogger from './hoc/withLogger';
import StudentList from './components/StudentList';
import CourseList from './components/CourseList';
import StudentFilterProvider from './components/StudentFilterProvider';

const STUDENTS = [
  { id: 1, name: 'Aarav Sharma', department: 'CSE', marks: 88.5 },
  { id: 2, name: 'Priya Nair', department: 'ECE', marks: 91.0 },
  { id: 3, name: 'Rohan Verma', department: 'IT', marks: 76.5 },
];

const COURSES = [
  { id: 1, title: 'Spring Boot Microservices', credits: 4 },
  { id: 2, title: 'React JS Fundamentals', credits: 3 },
];

const LoggedStudentList = withLogger(StudentList, 'StudentList');
const LoggedCourseList = withLogger(CourseList, 'CourseList');

function App() {
  return (
    <main style={{ fontFamily: 'system-ui, sans-serif', maxWidth: '800px', margin: '0 auto', padding: '1.5rem', color: '#111827' }}>
      <h1>Day 19: Higher Order Components &amp; Render Props</h1>
      <LoggedStudentList students={STUDENTS} />
      <LoggedCourseList courses={COURSES} />
      <StudentFilterProvider
        items={STUDENTS}
        render={(filtered) => (
          <ul>
            {filtered.map((s) => (
              <li key={s.id}>{s.name} — {s.department}</li>
            ))}
          </ul>
        )}
      />
      <p style={{ marginTop: '1rem', fontSize: '0.9rem', color: '#4b5563' }}>
        Open browser console to see <code>withLogger</code> mount/unmount logs.
      </p>
    </main>
  );
}

export default App;
