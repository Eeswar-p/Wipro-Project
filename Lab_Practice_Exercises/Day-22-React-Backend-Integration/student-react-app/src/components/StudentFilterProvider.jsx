import { useState } from 'react';

function StudentFilterProvider({ items, render }) {
  const [query, setQuery] = useState('');
  const filtered = items.filter((item) =>
    item.name.toLowerCase().includes(query.toLowerCase())
  );

  return (
    <section style={{ border: '1px solid #d1d5db', borderRadius: '8px', padding: '1rem', textAlign: 'left' }}>
      <h2 style={{ marginTop: 0 }}>Exercise 3: Render Props Example</h2>
      <input
        type="text"
        value={query}
        onChange={(e) => setQuery(e.target.value)}
        placeholder="Filter students..."
        style={{ padding: '0.4rem 0.6rem', marginBottom: '0.75rem', width: '100%', maxWidth: '300px' }}
      />
      {render(filtered)}
    </section>
  );
}

export default StudentFilterProvider;
