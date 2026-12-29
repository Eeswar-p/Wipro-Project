import { useRef, useState } from 'react';

function RefDemo() {
  const inputRef = useRef(null);
  const boxRef = useRef(null);
  const [readValue, setReadValue] = useState('');

  const handleFocus = () => {
    inputRef.current?.focus();
  };

  const handleReadValue = () => {
    setReadValue(inputRef.current?.value || '');
  };

  const handleHighlightBox = () => {
    if (boxRef.current) {
      boxRef.current.style.backgroundColor = '#dbeafe';
      boxRef.current.style.borderColor = '#2563eb';
    }
  };

  return (
    <section
      ref={boxRef}
      style={{ border: '1px solid #d1d5db', borderRadius: '10px', padding: '1rem', marginBottom: '1rem', textAlign: 'left', transition: 'all 0.2s' }}
    >
      <h2 style={{ marginTop: 0 }}>Exercise 2: useRef (Focus, Read Value, DOM Access)</h2>
      <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
        <input ref={inputRef} type="text" placeholder="Type roll number..." style={{ padding: '0.4rem 0.6rem' }} />
        <button type="button" onClick={handleFocus}>Focus Input</button>
        <button type="button" onClick={handleReadValue}>Read Input Value</button>
        <button type="button" onClick={handleHighlightBox}>Highlight DOM Box</button>
      </div>
      <p style={{ marginBottom: 0 }}><strong>Value read via ref:</strong> {readValue || '(none yet)'}</p>
    </section>
  );
}

export default RefDemo;
