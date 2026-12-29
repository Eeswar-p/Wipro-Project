function StudentDetails({ student }) {
  if (!student) {
    return <p>Select a student card to view details.</p>;
  }

  return (
    <section
      style={{
        marginTop: '1.5rem',
        padding: '1.25rem',
        borderRadius: '10px',
        backgroundColor: '#f9fafb',
        border: '1px solid #d1d5db',
        textAlign: 'left',
      }}
    >
      <h2 style={{ marginTop: 0 }}>Student Details</h2>
      <p><strong>Student ID:</strong> {student.studentId}</p>
      <p><strong>Name:</strong> {student.studentName}</p>
      <p><strong>Department:</strong> {student.department}</p>
      <p><strong>Email:</strong> {student.email}</p>
      <p><strong>Marks:</strong> {student.marks}%</p>
      <p><strong>Status:</strong> {student.marks >= 40 ? 'Pass' : 'Fail'}</p>
    </section>
  );
}

export default StudentDetails;
