export interface DepartmentResponse {
  id: number;
  code: string;
  name: string;
  hodFacultyId?: number;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CourseResponse {
  id: number;
  departmentId: number;
  departmentCode: string;
  code: string;
  title: string;
  credits: number;
  semester: number;
  description?: string;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface OfferingResponse {
  id: number;
  courseId: number;
  courseCode: string;
  courseTitle: string;
  academicTerm: string;
  section: string;
  maxSeats: number;
  enrolledCount: number;
  enrollmentOpen: boolean;
}

export type EnrollmentStatus = 'ENROLLED' | 'DROPPED';

export interface EnrollmentResponse {
  id: number;
  studentId: number;
  authUserId: number;
  offeringId: number;
  courseCode: string;
  courseTitle: string;
  academicTerm: string;
  status: EnrollmentStatus;
  enrolledAt: string;
  droppedAt?: string;
}
