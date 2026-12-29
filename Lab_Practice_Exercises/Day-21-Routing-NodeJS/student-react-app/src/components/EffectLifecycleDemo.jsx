import { useEffect, useState } from 'react';

function EffectLifecycleDemo() {
  const [count, setCount] = useState(0);

  // Equivalent to componentDidMount + componentWillUnmount
  useEffect(() => {
    console.log('[useEffect] Mount: Component mounted');
    return () => {
      console.log('[useEffect] Cleanup (Unmount): Component will unmount');
    };
  }, []);

  // Equivalent to componentDidUpdate for `count`
  useEffect(() => {
    if (count > 0) {
      console.log(`[useEffect] Update: count changed to ${count}`);
    }
  }, [count]);

  return (
    <div style={{ padding: '0.75rem', backgroundColor: '#dcfce7', borderRadius: '8px', marginTop: '0.5rem' }}>
      <strong>useEffect Counter:</strong> {count}{' '}
      <button type="button" onClick={() => setCount((c) => c + 1)}>
        Increment
      </button>
      <p style={{ margin: '0.25rem 0 0', fontSize: '0.85rem' }}>Open browser console to view useEffect logs.</p>
    </div>
  );
}

export default EffectLifecycleDemo;
