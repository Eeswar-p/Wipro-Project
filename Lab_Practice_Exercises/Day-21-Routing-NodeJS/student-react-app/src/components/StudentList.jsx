function StudentList({ students }) {
  return (
    <section style={{ border: '1px solid #d1d5db', borderRadius: '8px', padding: '1rem', marginBottom: '1rem', textAlign: 'left' }}>
      <h2 style={{ marginTop: 0 }}>Student List (Wrapped with withLogger HOC)</h2>
      <ul>
        {students.map((s) => (
          <li key={s.id}>{s.name} — {s.department} ({s.marks}%)</li>
        ))}
      </ul>
    </section>
  );
}

export default StudentList;
