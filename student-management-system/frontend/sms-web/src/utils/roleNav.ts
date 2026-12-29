import type { LucideIcon } from 'lucide-react';
import {
  Award,
  BarChart3,
  BookOpen,
  Building2,
  CalendarCheck,
  ClipboardCheck,
  FileCheck2,
  GraduationCap,
  LayoutDashboard,
  PenSquare,
  User,
  Users,
} from 'lucide-react';
import type { Role } from '../types/auth';

export interface NavItem {
  label: string;
  to: string;
  icon: LucideIcon;
}

export const ROLE_NAV_ITEMS: Record<Role, NavItem[]> = {
  ROLE_STUDENT: [
    { label: 'Dashboard', to: '/student/dashboard', icon: LayoutDashboard },
    { label: 'Profile', to: '/student/profile', icon: User },
    { label: 'Course Enrollment', to: '/student/enrollment', icon: BookOpen },
    { label: 'Attendance', to: '/student/attendance', icon: CalendarCheck },
    { label: 'Results & Transcript', to: '/student/results', icon: Award },
  ],
  ROLE_FACULTY: [
    { label: 'Dashboard', to: '/faculty/dashboard', icon: LayoutDashboard },
    { label: 'Assigned Courses', to: '/faculty/courses', icon: BookOpen },
    { label: 'Mark Attendance', to: '/faculty/attendance', icon: ClipboardCheck },
    { label: 'Marks Entry', to: '/faculty/marks', icon: PenSquare },
  ],
  ROLE_ADMIN: [
    { label: 'Dashboard', to: '/admin/dashboard', icon: LayoutDashboard },
    { label: 'Manage Users', to: '/admin/users', icon: Users },
    { label: 'Departments', to: '/admin/departments', icon: Building2 },
    { label: 'Courses & Offerings', to: '/admin/courses', icon: BookOpen },
    { label: 'Faculty', to: '/admin/faculty', icon: GraduationCap },
    { label: 'Publish Results', to: '/admin/publish-results', icon: FileCheck2 },
    { label: 'Academic Reports', to: '/admin/reports', icon: BarChart3 },
  ],
};

export function getDefaultRouteForRole(role?: Role | null): string {
  if (role === 'ROLE_ADMIN') return '/admin/dashboard';
  if (role === 'ROLE_FACULTY') return '/faculty/dashboard';
  return '/student/dashboard';
}
