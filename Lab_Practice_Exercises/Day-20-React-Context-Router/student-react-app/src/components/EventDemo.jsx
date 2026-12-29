import { useState } from 'react';

function EventDemo() {
  const [name, setName] = useState('');
  const [submitted, setSubmitted] = useState([]);
  const [clicks, setClicks] = useState(0);

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!name.trim()) return;
    setSubmitted((prev) => [...prev, name.trim()]);
    setName('');
  };

  return (
    <section style={{ border: '1px solid #d1d5db', borderRadius: '10px', padding: '1rem', marginBottom: '1rem', textAlign: 'left' }}>
      <h2 style={{ marginTop: 0 }}>Exercise 1: Events (onClick, onChange, onSubmit)</h2>
      <form onSubmit={handleSubmit} style={{ display: 'flex', gap: '0.5rem', marginBottom: '0.75rem' }}>
        <input
          type="text"
          value={name}
          onChange={(e) => setName(e.target.value)}
          placeholder="Enter student name"
          style={{ padding: '0.4rem 0.6rem', flex: 1 }}
        />
        <button type="submit">Submit</button>
        <button type="button" onClick={() => setClicks((c) => c + 1)}>
          Clicks: {clicks}
        </button>
      </form>
      <p style={{ margin: '0.25rem 0' }}><strong>Live Typing:</strong> {name || '(empty)'}</p>
      {submitted.length > 0 && (
        <ul>
          {submitted.map((item, idx) => (
            <li key={idx}>{item}</li>
          ))}
        </ul>
      )}
    </section>
  );
}

export default EventDemo;
