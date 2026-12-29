const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/students';

export const SEED_STUDENTS = [
  { studentId: 1, studentName: 'Aarav Sharma', department: 'CSE', email: 'aarav.sharma@example.com', marks: 88.5 },
  { studentId: 2, studentName: 'Priya Nair', department: 'ECE', email: 'priya.nair@example.com', marks: 92.0 },
  { studentId: 3, studentName: 'Rohan Verma', department: 'IT', email: 'rohan.verma@example.com', marks: 76.5 },
];

export async function apiListStudents() {
  const res = await fetch(API_BASE);
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  return res.json();
}

export async function apiCreateStudent(student) {
  const res = await fetch(API_BASE, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(student),
  });
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  return res.json();
}

export async function apiUpdateStudent(id, student) {
  const res = await fetch(`${API_BASE}/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(student),
  });
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  return res.json();
}

export async function apiDeleteStudent(id) {
  const res = await fetch(`${API_BASE}/${id}`, { method: 'DELETE' });
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
}
