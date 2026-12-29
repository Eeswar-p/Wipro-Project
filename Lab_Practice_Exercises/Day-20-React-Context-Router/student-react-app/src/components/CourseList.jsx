function CourseList({ courses }) {
  return (
    <section style={{ border: '1px solid #d1d5db', borderRadius: '8px', padding: '1rem', marginBottom: '1rem', textAlign: 'left' }}>
      <h2 style={{ marginTop: 0 }}>Course List (Wrapped with withLogger HOC)</h2>
      <ul>
        {courses.map((c) => (
          <li key={c.id}>{c.title} ({c.credits} credits)</li>
        ))}
      </ul>
    </section>
  );
}

export default CourseList;
