import { useState } from 'react';

const initialForm = {
  studentName: '',
  rollNumber: '',
  email: '',
  department: '',
  gender: '',
};

function ControlledStudentForm({ onSubmitStudent }) {
  const [form, setForm] = useState(initialForm);
  const [errors, setErrors] = useState({});

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const validate = () => {
    const nextErrors = {};
    if (!form.studentName.trim()) nextErrors.studentName = 'Student Name is required';
    if (!form.rollNumber.trim()) {
      nextErrors.rollNumber = 'Roll Number is required';
    } else if (!/^[A-Za-z0-9-]{4,12}$/.test(form.rollNumber.trim())) {
      nextErrors.rollNumber = 'Roll Number must be 4-12 alphanumeric characters';
    }
    if (!form.email.trim()) {
      nextErrors.email = 'Email is required';
    } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim())) {
      nextErrors.email = 'Enter a valid email address';
    }
    if (!form.department) nextErrors.department = 'Department is required';
    if (!form.gender) nextErrors.gender = 'Gender is required';
    return nextErrors;
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const validationErrors = validate();
    setErrors(validationErrors);
    if (Object.keys(validationErrors).length === 0) {
      onSubmitStudent({ ...form, mode: 'Controlled' });
      setForm(initialForm);
    }
  };

  return (
    <form onSubmit={handleSubmit} noValidate style={{ border: '1px solid #d1d5db', borderRadius: '10px', padding: '1rem', textAlign: 'left' }}>
      <h2 style={{ marginTop: 0 }}>Controlled Student Registration Form</h2>

      <label style={{ display: 'block', marginBottom: '0.6rem' }}>
        Student Name:
        <input name="studentName" value={form.studentName} onChange={handleChange} style={{ width: '100%', padding: '0.4rem', marginTop: '0.2rem' }} />
        {errors.studentName && <span style={{ color: '#dc2626', fontSize: '0.85rem' }}>{errors.studentName}</span>}
      </label>

      <label style={{ display: 'block', marginBottom: '0.6rem' }}>
        Roll Number:
        <input name="rollNumber" value={form.rollNumber} onChange={handleChange} placeholder="e.g. CSE-101" style={{ width: '100%', padding: '0.4rem', marginTop: '0.2rem' }} />
        {errors.rollNumber && <span style={{ color: '#dc2626', fontSize: '0.85rem' }}>{errors.rollNumber}</span>}
      </label>

      <label style={{ display: 'block', marginBottom: '0.6rem' }}>
        Email:
        <input name="email" type="email" value={form.email} onChange={handleChange} style={{ width: '100%', padding: '0.4rem', marginTop: '0.2rem' }} />
        {errors.email && <span style={{ color: '#dc2626', fontSize: '0.85rem' }}>{errors.email}</span>}
      </label>

      <label style={{ display: 'block', marginBottom: '0.6rem' }}>
        Department:
        <select name="department" value={form.department} onChange={handleChange} style={{ width: '100%', padding: '0.4rem', marginTop: '0.2rem' }}>
          <option value="">-- Select Department --</option>
          <option value="CSE">CSE</option>
          <option value="ECE">ECE</option>
          <option value="IT">IT</option>
          <option value="MECH">MECH</option>
        </select>
        {errors.department && <span style={{ color: '#dc2626', fontSize: '0.85rem' }}>{errors.department}</span>}
      </label>

      <fieldset style={{ border: '1px solid #e5e7eb', borderRadius: '6px', marginBottom: '0.75rem' }}>
        <legend>Gender</legend>
        {['Male', 'Female', 'Other'].map((g) => (
          <label key={g} style={{ marginRight: '1rem' }}>
            <input type="radio" name="gender" value={g} checked={form.gender === g} onChange={handleChange} /> {g}
          </label>
        ))}
        {errors.gender && <div style={{ color: '#dc2626', fontSize: '0.85rem' }}>{errors.gender}</div>}
      </fieldset>

      <button type="submit">Register (Controlled)</button>
    </form>
  );
}

export default ControlledStudentForm;
