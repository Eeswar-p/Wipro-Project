export type AcademicStatus = 'ACTIVE' | 'SUSPENDED' | 'GRADUATED' | 'WITHDRAWN';

export interface StudentResponse {
  id: number;
  authUserId: number;
  rollNumber: string;
  fullName: string;
  email: string;
  departmentId?: number;
  batchYear?: number;
  currentSemester: number;
  advisorFacultyId?: number;
  guardianName?: string;
  guardianPhone?: string;
  academicStatus: AcademicStatus;
  createdAt: string;
  updatedAt: string;
}
