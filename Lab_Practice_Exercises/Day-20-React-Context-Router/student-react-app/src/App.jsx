import { BrowserRouter, Link, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import { AboutPage, CoursesPage, DashboardPage, HomePage, LoginPage, StudentPage } from './pages/Pages';

function Navbar() {
  const { isAuthenticated, user } = useAuth();
  return (
    <nav style={{ display: 'flex', gap: '1rem', padding: '0.75rem 1rem', backgroundColor: '#1e3a8a', color: '#fff', alignItems: 'center' }}>
      <Link to="/" style={{ color: '#fff', textDecoration: 'none' }}>Home</Link>
      <Link to="/students" style={{ color: '#fff', textDecoration: 'none' }}>Student</Link>
      <Link to="/courses" style={{ color: '#fff', textDecoration: 'none' }}>Courses</Link>
      <Link to="/about" style={{ color: '#fff', textDecoration: 'none' }}>About</Link>
      <Link to="/dashboard" style={{ color: '#fff', textDecoration: 'none' }}>Dashboard</Link>
      <span style={{ marginLeft: 'auto', fontSize: '0.9rem' }}>
        {isAuthenticated ? `Hi, ${user.username}` : <Link to="/login" style={{ color: '#fde68a' }}>Login</Link>}
      </span>
    </nav>
  );
}

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <div style={{ fontFamily: 'system-ui, sans-serif', color: '#111827' }}>
          <Navbar />
          <main style={{ maxWidth: '800px', margin: '0 auto', padding: '1.5rem', textAlign: 'left' }}>
            <Routes>
              <Route path="/" element={<HomePage />} />
              <Route path="/students" element={<StudentPage />} />
              <Route path="/courses" element={<CoursesPage />} />
              <Route path="/about" element={<AboutPage />} />
              <Route path="/login" element={<LoginPage />} />
              <Route
                path="/dashboard"
                element={
                  <ProtectedRoute>
                    <DashboardPage />
                  </ProtectedRoute>
                }
              />
            </Routes>
          </main>
        </div>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
