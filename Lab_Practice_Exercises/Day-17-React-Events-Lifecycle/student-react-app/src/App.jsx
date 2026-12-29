import { useState } from 'react';
import EventDemo from './components/EventDemo';
import RefDemo from './components/RefDemo';
import ClassLifecycleDemo from './components/ClassLifecycleDemo';
import EffectLifecycleDemo from './components/EffectLifecycleDemo';

function App() {
  const [showClass, setShowClass] = useState(true);
  const [showEffect, setShowEffect] = useState(true);

  return (
    <main style={{ fontFamily: 'system-ui, sans-serif', maxWidth: '800px', margin: '0 auto', padding: '1.5rem', color: '#111827' }}>
      <h1>Day 17: React Events, Refs, and Lifecycle</h1>
      <EventDemo />
      <RefDemo />
      <section style={{ border: '1px solid #d1d5db', borderRadius: '10px', padding: '1rem', textAlign: 'left' }}>
        <h2 style={{ marginTop: 0 }}>Exercises 3 &amp; 4: Class Lifecycle vs. useEffect</h2>
        <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '0.5rem' }}>
          <button type="button" onClick={() => setShowClass((v) => !v)}>
            {showClass ? 'Unmount' : 'Mount'} Class Component
          </button>
          <button type="button" onClick={() => setShowEffect((v) => !v)}>
            {showEffect ? 'Unmount' : 'Mount'} useEffect Component
          </button>
        </div>
        {showClass && <ClassLifecycleDemo />}
        {showEffect && <EffectLifecycleDemo />}
      </section>
    </main>
  );
}

export default App;
