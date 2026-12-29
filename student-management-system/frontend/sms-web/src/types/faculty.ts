import type { OfferingResponse } from './course';

export type FacultyStatus = 'ACTIVE' | 'ON_LEAVE' | 'INACTIVE';

export interface FacultyResponse {
  id: number;
  authUserId: number;
  employeeCode: string;
  fullName: string;
  email: string;
  departmentId?: number;
  designation?: string;
  joiningDate?: string;
  status: FacultyStatus;
  createdAt: string;
  updatedAt: string;
}

export interface FacultyAssignmentResponse {
  id: number;
  facultyId: number;
  offeringId: number;
  academicTerm: string;
  assignedAt: string;
  offering?: OfferingResponse;
}
