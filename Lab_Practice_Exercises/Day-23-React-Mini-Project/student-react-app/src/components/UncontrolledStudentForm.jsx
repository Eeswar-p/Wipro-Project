import { useRef, useState } from 'react';

function UncontrolledStudentForm({ onSubmitStudent }) {
  const nameRef = useRef(null);
  const rollRef = useRef(null);
  const emailRef = useRef(null);
  const deptRef = useRef(null);
  const [gender, setGender] = useState('Male');
  const [error, setError] = useState('');

  const handleSubmit = (e) => {
    e.preventDefault();
    const studentName = nameRef.current.value.trim();
    const rollNumber = rollRef.current.value.trim();
    const email = emailRef.current.value.trim();
    const department = deptRef.current.value;

    if (!studentName || !rollNumber || !email || !department) {
      setError('All fields are required');
      return;
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      setError('Enter a valid email address');
      return;
    }
    setError('');
    onSubmitStudent({ studentName, rollNumber, email, department, gender, mode: 'Uncontrolled' });
    e.target.reset();
    setGender('Male');
  };

  return (
    <form onSubmit={handleSubmit} noValidate style={{ border: '1px solid #d1d5db', borderRadius: '10px', padding: '1rem', textAlign: 'left', marginTop: '1rem' }}>
      <h2 style={{ marginTop: 0 }}>Uncontrolled Student Registration Form (useRef)</h2>
      {error && <p style={{ color: '#dc2626' }}>{error}</p>}

      <label style={{ display: 'block', marginBottom: '0.5rem' }}>
        Student Name:
        <input ref={nameRef} type="text" style={{ width: '100%', padding: '0.4rem', marginTop: '0.2rem' }} />
      </label>

      <label style={{ display: 'block', marginBottom: '0.5rem' }}>
        Roll Number:
        <input ref={rollRef} type="text" placeholder="e.g. ECE-202" style={{ width: '100%', padding: '0.4rem', marginTop: '0.2rem' }} />
      </label>

      <label style={{ display: 'block', marginBottom: '0.5rem' }}>
        Email:
        <input ref={emailRef} type="email" style={{ width: '100%', padding: '0.4rem', marginTop: '0.2rem' }} />
      </label>

      <label style={{ display: 'block', marginBottom: '0.5rem' }}>
        Department:
        <select ref={deptRef} defaultValue="" style={{ width: '100%', padding: '0.4rem', marginTop: '0.2rem' }}>
          <option value="">-- Select Department --</option>
          <option value="CSE">CSE</option>
          <option value="ECE">ECE</option>
          <option value="IT">IT</option>
          <option value="MECH">MECH</option>
        </select>
      </label>

      <label style={{ display: 'block', marginBottom: '0.75rem' }}>
        Gender:
        <select value={gender} onChange={(e) => setGender(e.target.value)} style={{ width: '100%', padding: '0.4rem', marginTop: '0.2rem' }}>
          <option value="Male">Male</option>
          <option value="Female">Female</option>
          <option value="Other">Other</option>
        </select>
      </label>

      <button type="submit">Register (Uncontrolled)</button>
    </form>
  );
}

export default UncontrolledStudentForm;
