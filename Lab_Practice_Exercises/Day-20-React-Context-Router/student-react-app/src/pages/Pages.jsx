import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export function HomePage() {
  return (
    <section>
      <h2>Home</h2>
      <p>Welcome to the Wipro TalentNext Student Management Portal (Day 20: Context API &amp; React Router).</p>
    </section>
  );
}

export function StudentPage() {
  return (
    <section>
      <h2>Students</h2>
      <ul>
        <li>101 — Aarav Sharma (CSE)</li>
        <li>102 — Priya Nair (ECE)</li>
        <li>103 — Rohan Verma (IT)</li>
      </ul>
    </section>
  );
}

export function CoursesPage() {
  return (
    <section>
      <h2>Courses</h2>
      <ul>
        <li>Spring Boot Microservices (4 credits)</li>
        <li>React JS Fundamentals (3 credits)</li>
        <li>Angular &amp; TypeScript (3 credits)</li>
      </ul>
    </section>
  );
}

export function AboutPage() {
  return (
    <section>
      <h2>About</h2>
      <p>Demonstrates navigation with React Router, shared auth state via Context API, and protected routes.</p>
    </section>
  );
}

export function LoginPage() {
  const [username, setUsername] = useState('Aarav');
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = (e) => {
    e.preventDefault();
    login(username.trim() || 'Student');
    navigate('/dashboard');
  };

  return (
    <section>
      <h2>Login</h2>
      <form onSubmit={handleSubmit} style={{ display: 'flex', gap: '0.5rem' }}>
        <input value={username} onChange={(e) => setUsername(e.target.value)} placeholder="Username" style={{ padding: '0.4rem' }} />
        <button type="submit">Sign In</button>
      </form>
    </section>
  );
}

export function DashboardPage() {
  const { user, logout } = useAuth();
  return (
    <section style={{ padding: '1rem', borderRadius: '8px', backgroundColor: '#eff6ff', border: '1px solid #93c5fd' }}>
      <h2 style={{ marginTop: 0 }}>Protected Student Dashboard</h2>
      <p>Logged in as: <strong>{user?.username}</strong> ({user?.role})</p>
      <button type="button" onClick={logout}>Logout</button>
    </section>
  );
}
