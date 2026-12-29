function Welcome() {
  const student = {
    studentId: 101,
    studentName: 'Aarav Sharma',
    department: 'Computer Science (CSE)',
    email: 'aarav.sharma@example.com',
    marks: 88.5,
  };

  return (
    <section
      style={{
        maxWidth: '480px',
        margin: '2rem auto',
        padding: '1.5rem',
        borderRadius: '12px',
        border: '1px solid #d1d5db',
        backgroundColor: '#f9fafb',
        color: '#111827',
        textAlign: 'left',
        boxShadow: '0 4px 12px rgba(0,0,0,0.08)',
      }}
    >
      <h2 style={{ marginTop: 0, color: '#1d4ed8' }}>
        Welcome, {student.studentName}!
      </h2>
      <p><strong>Student ID:</strong> {student.studentId}</p>
      <p><strong>Department:</strong> {student.department}</p>
      <p><strong>Email:</strong> {student.email}</p>
      <p><strong>Marks:</strong> {student.marks}%</p>
    </section>
  );
}

export default Welcome;
