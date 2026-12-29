const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/students';

export async function fetchStudents() {
  const res = await fetch(API_BASE);
  if (!res.ok) throw new Error(`Failed to load students (${res.status})`);
  return res.json();
}

export async function createStudent(student) {
  const res = await fetch(API_BASE, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(student),
  });
  if (!res.ok) throw new Error(`Failed to create student (${res.status})`);
  return res.json();
}

export async function updateStudent(id, student) {
  const res = await fetch(`${API_BASE}/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(student),
  });
  if (!res.ok) throw new Error(`Failed to update student (${res.status})`);
  return res.json();
}

export async function deleteStudent(id) {
  const res = await fetch(`${API_BASE}/${id}`, { method: 'DELETE' });
  if (!res.ok) throw new Error(`Failed to delete student (${res.status})`);
}
