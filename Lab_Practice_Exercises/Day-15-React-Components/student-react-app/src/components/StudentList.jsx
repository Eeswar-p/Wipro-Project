import StudentCard from './StudentCard';

function StudentList({ students, selectedId, onSelect }) {
  return (
    <section>
      <h2>Student List ({students.length} Records)</h2>
      <div
        style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))',
          gap: '1rem',
        }}
      >
        {students.map((student) => (
          <StudentCard
            key={student.studentId}
            student={student}
            isSelected={student.studentId === selectedId}
            onSelect={onSelect}
          />
        ))}
      </div>
    </section>
  );
}

export default StudentList;
