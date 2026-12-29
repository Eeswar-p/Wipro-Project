function StudentCard({ student, isSelected, onSelect }) {
  return (
    <article
      onClick={() => onSelect(student)}
      style={{
        padding: '1rem',
        borderRadius: '10px',
        border: isSelected ? '2px solid #2563eb' : '1px solid #d1d5db',
        backgroundColor: isSelected ? '#eff6ff' : '#ffffff',
        cursor: 'pointer',
        textAlign: 'left',
        boxShadow: '0 2px 6px rgba(0,0,0,0.06)',
      }}
    >
      <h3 style={{ margin: '0 0 0.5rem', color: '#1d4ed8' }}>{student.studentName}</h3>
      <p style={{ margin: '0.2rem 0' }}><strong>ID:</strong> {student.studentId}</p>
      <p style={{ margin: '0.2rem 0' }}><strong>Department:</strong> {student.department}</p>
      <p style={{ margin: '0.2rem 0' }}><strong>Marks:</strong> {student.marks}%</p>
    </article>
  );
}

export default StudentCard;
