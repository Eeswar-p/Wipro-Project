import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { ProtectedRoute } from '../auth/ProtectedRoute';
import { Layout } from '../components/Layout';
import { LoginPage } from '../pages/auth/LoginPage';
import { RegisterPage } from '../pages/auth/RegisterPage';
import { ForbiddenPage } from '../pages/auth/ForbiddenPage';
import { StudentDashboard } from '../pages/student/StudentDashboard';
import { StudentProfile } from '../pages/student/StudentProfile';
import { CourseEnrollment } from '../pages/student/CourseEnrollment';
import { StudentAttendance } from '../pages/student/StudentAttendance';
import { StudentResults } from '../pages/student/StudentResults';
import { FacultyDashboard } from '../pages/faculty/FacultyDashboard';
import { AssignedCourses } from '../pages/faculty/AssignedCourses';
import { MarkAttendance } from '../pages/faculty/MarkAttendance';
import { MarksEntry } from '../pages/faculty/MarksEntry';
import { AdminDashboard } from '../pages/admin/AdminDashboard';
import { ManageUsers } from '../pages/admin/ManageUsers';
import { ManageDepartments } from '../pages/admin/ManageDepartments';
import { ManageCourses } from '../pages/admin/ManageCourses';
import { ManageFaculty } from '../pages/admin/ManageFaculty';
import { PublishResults } from '../pages/admin/PublishResults';
import { AcademicReports } from '../pages/admin/AcademicReports';
import { getDefaultRouteForRole } from '../utils/roleNav';

function RootRedirect() {
  const { isAuthenticated, isInitializing, user } = useAuth();
  if (isInitializing) return null;
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  return <Navigate to={getDefaultRouteForRole(user?.role)} replace />;
}

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<RootRedirect />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/forbidden" element={<ForbiddenPage />} />

      <Route element={<ProtectedRoute allowedRoles={['ROLE_STUDENT']} />}>
        <Route element={<Layout />}>
          <Route path="/student/dashboard" element={<StudentDashboard />} />
          <Route path="/student/profile" element={<StudentProfile />} />
          <Route path="/student/enrollment" element={<CourseEnrollment />} />
          <Route path="/student/attendance" element={<StudentAttendance />} />
          <Route path="/student/results" element={<StudentResults />} />
        </Route>
      </Route>

      <Route element={<ProtectedRoute allowedRoles={['ROLE_FACULTY']} />}>
        <Route element={<Layout />}>
          <Route path="/faculty/dashboard" element={<FacultyDashboard />} />
          <Route path="/faculty/courses" element={<AssignedCourses />} />
          <Route path="/faculty/attendance" element={<MarkAttendance />} />
          <Route path="/faculty/marks" element={<MarksEntry />} />
        </Route>
      </Route>

      <Route element={<ProtectedRoute allowedRoles={['ROLE_ADMIN']} />}>
        <Route element={<Layout />}>
          <Route path="/admin/dashboard" element={<AdminDashboard />} />
          <Route path="/admin/users" element={<ManageUsers />} />
          <Route path="/admin/departments" element={<ManageDepartments />} />
          <Route path="/admin/courses" element={<ManageCourses />} />
          <Route path="/admin/faculty" element={<ManageFaculty />} />
          <Route path="/admin/publish-results" element={<PublishResults />} />
          <Route path="/admin/reports" element={<AcademicReports />} />
        </Route>
      </Route>

      <Route path="*" element={<RootRedirect />} />
    </Routes>
  );
}
